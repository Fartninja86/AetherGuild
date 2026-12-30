package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.InlineDataPart
import com.google.firebase.ai.type.PublicPreviewAPI
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.SpeechConfig
import com.google.firebase.ai.type.Voice
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.cancel
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.withTimeoutOrNull
import java.io.ByteArrayOutputStream
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.MessageDigest
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

/**
 * Character voice definition backed by Gemini 3.1 Flash TTS neural voice actors,
 * with tuned pitch/rate hints if an offline on-device speech fallback is ever needed.
 */
data class NeuralVoiceSpec(
    val voiceId: String,
    val prebuiltVoiceName: String,
    val actingDirection: String,
    val fallbackPitch: Float = 1.0f,
    val fallbackRate: Float = 1.0f
)

/**
 * Parsed raw 16-bit signed little-endian mono PCM ready for AudioTrack playback.
 */
data class DecodedPcmAudio(
    val pcmBytes: ByteArray,
    val sampleRateHz: Int
)

/**
 * Pure audio parsing & prompt formatting helpers (unit-testable on JVM without Android runtime).
 */
object NeuralVoiceCodec {
    const val DEFAULT_SAMPLE_RATE_HZ = 24_000
    const val MAX_CACHE_BYTES = 12L * 1024L * 1024L // 12 MB disk cap (Android Lite safe)

    private val RATE_REGEX = Regex("""rate=(\d+)""", RegexOption.IGNORE_CASE)

    /**
     * Wraps style notes with `#### TRANSCRIPT` so `gemini-3.1-flash-tts-preview`
     * performs the character's acting style without reading the directions aloud.
     * Note: this model rejects separate `systemInstruction`, so all notes live inline.
     */
    fun buildTtsPrompt(actingDirection: String, rawLine: String): String {
        val cleanedLine = sanitizeTranscript(rawLine)
        return buildString {
            append("Synthesize speech for the character performance below. ")
            append("Audio Profile: ")
            append(actingDirection.trim())
            append("\n#### TRANSCRIPT\n")
            append(cleanedLine)
        }
    }

    fun sanitizeTranscript(raw: String): String =
        raw.replace("•", ",")
            .replace("—", ", ")
            .replace("->", " to ")
            .replace("\"", "")
            .replace(Regex("\\s+"), " ")
            .trim()

    fun parseSampleRate(mimeType: String?): Int {
        if (mimeType.isNullOrBlank()) return DEFAULT_SAMPLE_RATE_HZ
        val parsed = RATE_REGEX.find(mimeType)?.groupValues?.getOrNull(1)?.toIntOrNull()
        return if (parsed != null && parsed in 8_000..48_000) parsed else DEFAULT_SAMPLE_RATE_HZ
    }

    /**
     * Handles both RIFF/WAV containers (parsing header sample rate & skipping data header)
     * and headerless raw LINEAR16 (`audio/L16;codec=pcm;rate=24000`) chunks.
     */
    fun decodeToPcm(rawBytes: ByteArray, mimeType: String?): DecodedPcmAudio? {
        if (rawBytes.size < 2) return null

        // Check for RIFF....WAVE container
        if (rawBytes.size >= 44 &&
            rawBytes[0] == 'R'.code.toByte() &&
            rawBytes[1] == 'I'.code.toByte() &&
            rawBytes[2] == 'F'.code.toByte() &&
            rawBytes[3] == 'F'.code.toByte() &&
            rawBytes[8] == 'W'.code.toByte() &&
            rawBytes[9] == 'A'.code.toByte() &&
            rawBytes[10] == 'V'.code.toByte() &&
            rawBytes[11] == 'E'.code.toByte()
        ) {
            val buf = ByteBuffer.wrap(rawBytes).order(ByteOrder.LITTLE_ENDIAN)
            val sampleRate = buf.getInt(24).takeIf { it in 8_000..48_000 } ?: DEFAULT_SAMPLE_RATE_HZ
            var offset = 12
            while (offset + 8 <= rawBytes.size) {
                val chunkId = String(rawBytes, offset, 4, Charsets.US_ASCII)
                val chunkSize = buf.getInt(offset + 4)
                val dataStart = offset + 8
                if (chunkId == "data" && chunkSize >= 0) {
                    val end = (dataStart + chunkSize).coerceAtMost(rawBytes.size)
                    val evenLen = (end - dataStart) and 1.inv()
                    if (evenLen <= 0) return null
                    return DecodedPcmAudio(
                        pcmBytes = rawBytes.copyOfRange(dataStart, dataStart + evenLen),
                        sampleRateHz = sampleRate
                    )
                }
                if (chunkSize < 0) break
                offset = dataStart + chunkSize + (chunkSize and 1)
            }
            // Fallback strip standard 44-byte header
            val evenLen = (rawBytes.size - 44) and 1.inv()
            return if (evenLen > 0) {
                DecodedPcmAudio(rawBytes.copyOfRange(44, 44 + evenLen), sampleRate)
            } else null
        }

        // Raw headerless LINEAR16 PCM
        val evenLen = rawBytes.size and 1.inv()
        if (evenLen <= 0) return null
        return DecodedPcmAudio(
            pcmBytes = if (evenLen == rawBytes.size) rawBytes else rawBytes.copyOf(evenLen),
            sampleRateHz = parseSampleRate(mimeType)
        )
    }

    fun cacheKey(voiceName: String, actingDirection: String, line: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val input = "$voiceName|$actingDirection|${sanitizeTranscript(line)}"
        return digest.digest(input.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
            .take(32)
    }
}

/**
 * Shared Firebase AI Logic neural voice engine powered by `gemini-3.1-flash-tts-preview`.
 * - Distinct neural voice actor per character (no robotic system TextToSpeech)
 * - Lazy model initialization per voice name
 * - Streaming audio synthesis with bounded disk caching for instant replays & Android Lite safety
 * - Plays 16-bit mono PCM via AudioTrack off the main thread
 */
class CharacterVoiceEngine(context: Context) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val cacheDir = File(appContext.cacheDir, CACHE_FOLDER).apply { mkdirs() }
    private val modelCache = ConcurrentHashMap<String, GenerativeModel>()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _isSynthesizing = MutableStateFlow(false)
    val isSynthesizing: StateFlow<Boolean> = _isSynthesizing.asStateFlow()

    private val _activeSpeakerTag = MutableStateFlow<String?>(null)
    val activeSpeakerTag: StateFlow<String?> = _activeSpeakerTag.asStateFlow()

    private val _lastError = MutableStateFlow<String?>(null)
    val lastError: StateFlow<String?> = _lastError.asStateFlow()

    private val _isUsingFallbackVoice = MutableStateFlow(false)
    val isUsingFallbackVoice: StateFlow<Boolean> = _isUsingFallbackVoice.asStateFlow()

    @Volatile
    private var activeJob: Job? = null
    @Volatile
    private var activeTrack: AudioTrack? = null
    @Volatile
    private var fallbackTts: TextToSpeech? = null
    @Volatile
    private var fallbackTtsReady: Boolean = false
    @Volatile
    private var lastAutoKey: String? = null
    @Volatile
    private var released = false

    @OptIn(PublicPreviewAPI::class)
    private fun modelForVoice(voiceName: String): GenerativeModel =
        modelCache.getOrPut(voiceName) {
            Firebase.ai.generativeModel(
                modelName = TTS_MODEL_NAME,
                generationConfig = generationConfig {
                    responseModalities = listOf(ResponseModality.AUDIO)
                    speechConfig = SpeechConfig(voice = Voice(voiceName))
                }
            )
        }

    fun speak(
        speakerTag: String,
        spec: NeuralVoiceSpec,
        rawLine: String,
        force: Boolean = false
    ) {
        if (released) return
        val cleaned = NeuralVoiceCodec.sanitizeTranscript(rawLine)
        if (cleaned.isBlank()) return

        val key = NeuralVoiceCodec.cacheKey(spec.prebuiltVoiceName, spec.actingDirection, cleaned)
        if (!force && key == lastAutoKey) return
        lastAutoKey = key

        stopPlaybackOnly()
        _lastError.value = null
        _isUsingFallbackVoice.value = false
        _activeSpeakerTag.value = speakerTag

        activeJob = scope.launch {
            var cloudFailureMessage: String? = null
            try {
                // 1. Check bounded disk cache first for instant replay (zero network cost)
                val cached = readFromCache(key)
                val audio = if (cached != null) {
                    cached
                } else {
                    _isSynthesizing.value = true
                    var fetched: DecodedPcmAudio? = null
                    try {
                        fetched = synthesizeFromGemini(spec, cleaned)
                    } catch (e: TimeoutCancellationException) {
                        Log.w(TAG, "Gemini TTS timed out for $speakerTag (${spec.prebuiltVoiceName}); trying device voice fallback", e)
                        cloudFailureMessage = "Character voice timed out. Tap Hear Voice to retry."
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        Log.w(TAG, "Gemini TTS failed for $speakerTag (${spec.prebuiltVoiceName}); trying device voice fallback", e)
                        cloudFailureMessage = e.localizedMessage ?: "Character voice unavailable right now."
                    } finally {
                        _isSynthesizing.value = false
                    }
                    if (fetched != null) {
                        writeToCache(key, fetched)
                    }
                    fetched
                }

                currentCoroutineContext().ensureActive()
                if (audio != null && audio.pcmBytes.isNotEmpty()) {
                    _isUsingFallbackVoice.value = false
                    playPcm(audio, speakerTag)
                    return@launch
                }

                // 2. Resilient on-device TextToSpeech fallback when offline or cloud TTS returned empty/errored
                val spokeLocally = speakWithSystemTtsFallback(cleaned, spec, speakerTag)
                if (!spokeLocally) {
                    _lastError.value = cloudFailureMessage ?: "Voice clip returned empty audio."
                    clearActiveState(speakerTag)
                }
            } catch (e: CancellationException) {
                clearActiveState(speakerTag)
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Character voice failed for $speakerTag (${spec.prebuiltVoiceName})", e)
                _lastError.value = e.localizedMessage ?: "Character voice unavailable right now."
                clearActiveState(speakerTag)
            }
        }
    }

    private suspend fun synthesizeFromGemini(spec: NeuralVoiceSpec, cleanedLine: String): DecodedPcmAudio? {
        val model = modelForVoice(spec.prebuiltVoiceName)
        val prompt = NeuralVoiceCodec.buildTtsPrompt(spec.actingDirection, cleanedLine)

        return withTimeout(SYNTH_TIMEOUT_MS) {
            // Try streaming first for low latency; concatenate all InlineDataPart audio chunks
            val pcmOut = ByteArrayOutputStream()
            var sampleRate = NeuralVoiceCodec.DEFAULT_SAMPLE_RATE_HZ
            var sawAudioChunk = false

            model.generateContentStream(prompt).collect { chunk ->
                currentCoroutineContext().ensureActive()
                chunk.inlineDataParts.forEach { part: InlineDataPart ->
                    if (part.mimeType.startsWith("audio/", ignoreCase = true) || part.inlineData.isNotEmpty()) {
                        val decoded = NeuralVoiceCodec.decodeToPcm(part.inlineData, part.mimeType)
                        if (decoded != null && decoded.pcmBytes.isNotEmpty()) {
                            sampleRate = decoded.sampleRateHz
                            pcmOut.write(decoded.pcmBytes)
                            sawAudioChunk = true
                        }
                    }
                }
            }

            if (sawAudioChunk && pcmOut.size() > 0) {
                DecodedPcmAudio(pcmOut.toByteArray(), sampleRate)
            } else {
                // Unary fallback if backend returned complete container only on generateContent
                val response = model.generateContent(prompt)
                val firstAudio = response.inlineDataParts.firstOrNull {
                    it.mimeType.startsWith("audio/", ignoreCase = true) || it.inlineData.isNotEmpty()
                } ?: return@withTimeout null
                NeuralVoiceCodec.decodeToPcm(firstAudio.inlineData, firstAudio.mimeType)
            }
        }
    }

    private suspend fun playPcm(audio: DecodedPcmAudio, speakerTag: String) = withContext(Dispatchers.IO) {
        val minBuf = AudioTrack.getMinBufferSize(
            audio.sampleRateHz,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(4096)

        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(audio.sampleRateHz)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(maxOf(minBuf, audio.pcmBytes.size.coerceAtMost(minBuf * 4)))
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()

        activeTrack = track
        _isSpeaking.value = true
        try {
            track.play()
            var offset = 0
            val chunkSize = minBuf
            while (offset < audio.pcmBytes.size && !released) {
                currentCoroutineContext().ensureActive()
                val toWrite = minOf(chunkSize, audio.pcmBytes.size - offset)
                val written = runCatching {
                    track.write(audio.pcmBytes, offset, toWrite)
                }.getOrDefault(-1)
                if (written <= 0) break
                offset += written
            }
            // Wait briefly for buffered tail samples to finish playing
            val tailBytes = minBuf.toLong()
            val tailMs = ((tailBytes * 1000L) / (audio.sampleRateHz * 2L)).coerceIn(80L, 450L)
            kotlinx.coroutines.delay(tailMs)
        } finally {
            runCatching {
                track.stop()
                track.release()
            }
            if (activeTrack === track) activeTrack = null
            clearActiveState(speakerTag)
        }
    }

    private suspend fun ensureSystemTts(): TextToSpeech? = withContext(Dispatchers.Main) {
        if (released) return@withContext null
        val existing = fallbackTts
        if (existing != null && fallbackTtsReady) return@withContext existing

        val ready = CompletableDeferred<Boolean>()
        var instance: TextToSpeech? = null
        val created = runCatching {
            instance = TextToSpeech(appContext) { status ->
                val ok = status == TextToSpeech.SUCCESS
                fallbackTtsReady = ok
                if (ok) {
                    runCatching {
                        instance?.setAudioAttributes(
                            AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_GAME)
                                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                                .build()
                        )
                        val langRes = instance?.isLanguageAvailable(Locale.US) ?: TextToSpeech.LANG_NOT_SUPPORTED
                        if (langRes >= TextToSpeech.LANG_AVAILABLE) {
                            instance?.language = Locale.US
                        }
                    }
                }
                if (!ready.isCompleted) ready.complete(ok)
            }
            instance
        }.getOrNull() ?: return@withContext null

        val ok = withTimeoutOrNull(SYSTEM_TTS_INIT_TIMEOUT_MS) { ready.await() } == true
        if (!ok || released) {
            runCatching { created.shutdown() }
            if (fallbackTts === created) {
                fallbackTts = null
                fallbackTtsReady = false
            }
            return@withContext null
        }
        fallbackTts = created
        created
    }

    private suspend fun speakWithSystemTtsFallback(
        cleanedLine: String,
        spec: NeuralVoiceSpec,
        speakerTag: String
    ): Boolean {
        val tts = ensureSystemTts() ?: return false
        currentCoroutineContext().ensureActive()

        val utteranceId = "${speakerTag}_${System.nanoTime()}"
        val done = CompletableDeferred<Boolean>()

        return withContext(Dispatchers.Main) {
            if (released) return@withContext false
            _isUsingFallbackVoice.value = true
            _isSpeaking.value = true
            try {
                tts.setPitch(spec.fallbackPitch.coerceIn(0.62f, 1.45f))
                tts.setSpeechRate(spec.fallbackRate.coerceIn(0.80f, 1.25f))
                tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(id: String?) {
                        if (id == utteranceId) {
                            _isSpeaking.value = true
                        }
                    }

                    override fun onDone(id: String?) {
                        if (id == utteranceId && !done.isCompleted) {
                            done.complete(true)
                        }
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(id: String?) {
                        if (id == utteranceId && !done.isCompleted) {
                            done.complete(false)
                        }
                    }

                    override fun onError(id: String?, errorCode: Int) {
                        if (id == utteranceId && !done.isCompleted) {
                            done.complete(false)
                        }
                    }
                })
                val result = tts.speak(cleanedLine, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
                if (result != TextToSpeech.SUCCESS) {
                    return@withContext false
                }
                withTimeoutOrNull(SYSTEM_TTS_SPEAK_TIMEOUT_MS) { done.await() } ?: true
            } catch (e: CancellationException) {
                runCatching { tts.stop() }
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "System TTS fallback playback failed for $speakerTag", e)
                false
            } finally {
                clearActiveState(speakerTag)
            }
        }
    }

    private fun clearActiveState(speakerTag: String) {
        if (_activeSpeakerTag.value == speakerTag) {
            _isSynthesizing.value = false
            _isSpeaking.value = false
            _activeSpeakerTag.value = null
        }
    }

    private fun readFromCache(key: String): DecodedPcmAudio? = runCatching {
        val file = File(cacheDir, "$key.pcm")
        if (!file.exists() || file.length() <= 4L) return null
        val bytes = file.readBytes()
        val buf = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
        val sampleRate = buf.getInt(0)
        if (sampleRate !in 8_000..48_000) return null
        val pcm = bytes.copyOfRange(4, bytes.size)
        file.setLastModified(System.currentTimeMillis())
        DecodedPcmAudio(pcm, sampleRate)
    }.getOrNull()

    private fun writeToCache(key: String, audio: DecodedPcmAudio) {
        runCatching {
            val file = File(cacheDir, "$key.pcm")
            val out = ByteBuffer.allocate(4 + audio.pcmBytes.size).order(ByteOrder.LITTLE_ENDIAN)
            out.putInt(audio.sampleRateHz)
            out.put(audio.pcmBytes)
            file.writeBytes(out.array())
            pruneCacheIfNeeded()
        }.onFailure { err ->
            Log.w(TAG, "Could not cache character voice clip", err)
        }
    }

    private fun pruneCacheIfNeeded() {
        val files = cacheDir.listFiles()?.toList() ?: return
        var total = files.sumOf { it.length() }
        if (total <= NeuralVoiceCodec.MAX_CACHE_BYTES) return
        val oldestFirst = files.sortedBy { it.lastModified() }
        for (f in oldestFirst) {
            if (total <= NeuralVoiceCodec.MAX_CACHE_BYTES * 3L / 4L) break
            val len = f.length()
            if (f.delete()) total -= len
        }
    }

    fun clearError() {
        _lastError.value = null
    }

    fun stop() {
        lastAutoKey = null
        stopPlaybackOnly()
    }

    private fun stopPlaybackOnly() {
        activeJob?.cancel()
        activeJob = null
        activeTrack?.let { track ->
            runCatching {
                track.pause()
                track.flush()
                track.stop()
                track.release()
            }
        }
        activeTrack = null
        runCatching { fallbackTts?.stop() }
        _isSynthesizing.value = false
        _isSpeaking.value = false
        _isUsingFallbackVoice.value = false
        _activeSpeakerTag.value = null
    }

    fun release() {
        released = true
        stopPlaybackOnly()
        runCatching { fallbackTts?.shutdown() }
        fallbackTts = null
        fallbackTtsReady = false
        modelCache.clear()
        scope.cancel()
    }

    companion object {
        private const val TAG = "CharacterVoiceEngine"
        private const val TTS_MODEL_NAME = "gemini-3.1-flash-tts-preview"
        private const val CACHE_FOLDER = "ai_character_voices"
        private const val SYNTH_TIMEOUT_MS = 18_000L
        private const val SYSTEM_TTS_INIT_TIMEOUT_MS = 4_000L
        private const val SYSTEM_TTS_SPEAK_TIMEOUT_MS = 14_000L
    }
}
