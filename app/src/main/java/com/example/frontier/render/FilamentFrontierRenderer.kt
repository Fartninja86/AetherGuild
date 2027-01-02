package com.example.frontier.render

import android.util.Log
import android.view.Choreographer
import android.view.Surface
import android.view.SurfaceView
import com.example.data.GraphicsApiBackend
import com.example.model.survival.SectorScar
import com.example.ui.frontier.FrontierJuiceEvent
import com.google.android.filament.Camera
import com.google.android.filament.Engine
import com.google.android.filament.EntityManager
import com.google.android.filament.Filament
import com.google.android.filament.LightManager
import com.google.android.filament.Renderer
import com.google.android.filament.Scene
import com.google.android.filament.SwapChain
import com.google.android.filament.View
import com.google.android.filament.Viewport
import com.google.android.filament.android.UiHelper
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.cos
import kotlin.math.sin

/**
 * Pure-Kotlin lighting & fog snapshot derived from [SectorScar], unrest,
 * [FrontierQualityTier], and fallback status. Testable without native Filament libs.
 */
data class FilamentLightingProfile(
    val sunR: Float,
    val sunG: Float,
    val sunB: Float,
    val sunLux: Float,
    val fogR: Float,
    val fogG: Float,
    val fogB: Float,
    val fogDensity: Float
) {
    companion object {
        fun fromFrame(
            frame: FrontierSceneFrame,
            tier: FrontierQualityTier,
            usedFallback: Boolean = false
        ): FilamentLightingProfile {
            val (rgb, baseLux, fogHex) = when (frame.scar) {
                SectorScar.CLEAR -> Triple(floatArrayOf(0.92f, 0.96f, 1.0f), 72_000f, 0xFF1A2533L)
                SectorScar.RIFT_VEINS -> Triple(floatArrayOf(0.68f, 0.45f, 1.0f), 58_000f, 0xFF1F1633L)
                SectorScar.FLOODED -> Triple(floatArrayOf(0.45f, 0.78f, 0.95f), 66_000f, 0xFF13263BL)
                SectorScar.ASHFALL -> Triple(floatArrayOf(0.95f, 0.72f, 0.52f), 52_000f, 0xFF331B1AL)
                SectorScar.SIEGED -> Triple(floatArrayOf(1.0f, 0.36f, 0.30f), 48_000f, 0xFF2B2214L)
            }
            val unrestNorm = frame.unrest.coerceIn(0, 100) / 100f
            val unrestDim = (1f - (frame.unrest.coerceIn(0, 100) / 250f)).coerceAtLeast(0.6f)
            val tierMult = when (tier) {
                FrontierQualityTier.LITE -> 0.85f
                FrontierQualityTier.STANDARD -> 1.0f
                FrontierQualityTier.HIGH -> 1.1f
            }
            val fallbackMult = if (usedFallback) 0.95f else 1.0f
            val fogR = ((fogHex shr 16) and 0xFF) / 255f
            val fogG = ((fogHex shr 8) and 0xFF) / 255f
            val fogB = (fogHex and 0xFF) / 255f
            val baseFogDensity = when (frame.scar) {
                SectorScar.CLEAR -> 0.012f
                SectorScar.FLOODED -> 0.022f
                SectorScar.ASHFALL -> 0.030f
                SectorScar.SIEGED -> 0.026f
                SectorScar.RIFT_VEINS -> 0.025f
            }
            return FilamentLightingProfile(
                sunR = rgb[0],
                sunG = rgb[1],
                sunB = rgb[2],
                sunLux = baseLux * unrestDim * tierMult * fallbackMult,
                fogR = fogR,
                fogG = fogG,
                fogB = fogB,
                fogDensity = baseFogDensity + unrestNorm * 0.014f
            )
        }
    }
}

/**
 * Pure-Kotlin camera shake + hitstop state decayed on the render loop
 * (even during brief hitstop windows so recovery remains smooth).
 */
class FilamentFeedbackController {
    @Volatile
    var pendingHitstopUntilNs: Long = 0L
        private set

    @Volatile
    var shakeAmplitude: Float = 0f
        private set

    private var shakePhase: Float = 0f

    fun enqueue(clamped: TierClampedFeedback, nowNs: Long) {
        if (clamped.hitstopMs > 0L) {
            val candidate = nowNs + clamped.hitstopMs * 1_000_000L
            pendingHitstopUntilNs = if (clamped.stackedHitstopAllowed) {
                maxOf(pendingHitstopUntilNs, candidate)
            } else {
                candidate
            }
        }
        val normalizedShake = (clamped.shakeStrength / 14f).coerceIn(0f, 1f)
        if (normalizedShake > 0f) {
            shakeAmplitude = maxOf(shakeAmplitude, normalizedShake)
        }
    }

    /**
     * Advances shake decay and returns `(jitterX, jitterY, inHitstop)`.
     */
    fun step(nowNs: Long, dtSec: Float): Triple<Float, Float, Boolean> {
        val dt = dtSec.coerceIn(0f, 0.05f)
        if (shakeAmplitude > 0f) {
            shakePhase += dt * 42f
            shakeAmplitude = (shakeAmplitude - dt * 3.2f).coerceAtLeast(0f)
        }
        val jitterX = cos(shakePhase) * shakeAmplitude * 0.18f
        val jitterY = sin(shakePhase * 1.3f) * shakeAmplitude * 0.12f
        val inHitstop = nowNs < pendingHitstopUntilNs
        return Triple(jitterX, jitterY, inHitstop)
    }

    fun reset() {
        pendingHitstopUntilNs = 0L
        shakeAmplitude = 0f
        shakePhase = 0f
    }
}

/**
 * Minimal Filament-backed implementation of [Frontier3DRenderer].
 * - Prefers [Engine.Backend.VULKAN] when [GraphicsApiBackend.VULKAN_PRIMARY] is requested,
 *   automatically falling back to [Engine.Backend.OPENGL] (OpenGL ES 3.0) if Vulkan fails.
 * - Wraps Android `UiHelper` + `Choreographer` frame loop.
 * - Maps [SectorScar] onto directional sunlight color/intensity and scene fog.
 * - Resolves KTX2 PBR bundles through [FrontierMaterialResolver] inside `syncFrame(...)`.
 * - Decays `FrontierJuiceEvent` camera shake/hitstop cleanly without touching `FrontierSnapshot`
 *   or frozen legacy monoliths.
 */
class FilamentFrontierRenderer(
    private val materialResolver: FrontierMaterialResolver,
    preferredBackend: GraphicsApiBackend = GraphicsApiBackend.VULKAN_PRIMARY,
    initialTier: FrontierQualityTier = FrontierQualityTier.STANDARD
) : Frontier3DRenderer {

    override var backend: GraphicsApiBackend = preferredBackend
        private set

    override var qualityTier: FrontierQualityTier = initialTier
        private set

    private val _renderState = MutableStateFlow(
        FrontierRenderState(backend = backend, tier = qualityTier)
    )
    override val renderState: StateFlow<FrontierRenderState> = _renderState.asStateFlow()

    val feedbackController = FilamentFeedbackController()

    private var engine: Engine? = null
    private var renderer: Renderer? = null
    private var scene: Scene? = null
    private var view: View? = null
    private var cameraEntity: Int = 0
    private var camera: Camera? = null
    private var sunEntity: Int = 0
    private var swapChain: SwapChain? = null
    private var uiHelper: UiHelper? = null

    private var currentFrame: FrontierSceneFrame? = null
    private var activeTextures: LoadedMaterialTextures? = null
    private var lastFrameKey: String? = null
    private var lastBundleUsedFallback: Boolean = false
    private var lastFrameNs: Long = 0L
    private var running: Boolean = false

    @Volatile
    var lastResolvedBundle: FrontierMaterialBundle? = null
        private set

    private val frameCallback = object : Choreographer.FrameCallback {
        override fun doFrame(frameTimeNanos: Long) {
            if (!running) return
            val dtSec = if (lastFrameNs == 0L) {
                0.016f
            } else {
                ((frameTimeNanos - lastFrameNs) / 1_000_000_000f).coerceIn(0f, 0.05f)
            }
            lastFrameNs = frameTimeNanos
            renderFrame(frameTimeNanos, dtSec)
            Choreographer.getInstance().postFrameCallback(this)
        }
    }

    /**
     * Attaches Filament to a live Android [SurfaceView] using the active [qualityTier].
     * Automatically calls [ensureFilamentInitialized] once per process.
     */
    fun attach(surfaceView: SurfaceView, qualityTier: FrontierQualityTier) {
        if (engine != null) release()
        this.qualityTier = qualityTier
        ensureFilamentInitialized()

        val (eng, actualBackend) = createEngineWithFallback(backend)
        backend = actualBackend
        if (eng == null) {
            Log.w(TAG, "Filament native engine unavailable; running in headless state mode.")
            _renderState.value = _renderState.value.copy(
                backend = actualBackend,
                tier = qualityTier
            )
            return
        }

        val rnd = eng.createRenderer()
        val scn = eng.createScene()
        val camEnt = EntityManager.get().create()
        val cam = eng.createCamera(camEnt).apply {
            setExposure(16f, 1f / 125f, 100f)
        }
        val vw = eng.createView().apply {
            this.scene = scn
            this.camera = cam
        }
        val sun = EntityManager.get().create()
        LightManager.Builder(LightManager.Type.DIRECTIONAL)
            .castShadows(qualityTier != FrontierQualityTier.LITE)
            .direction(-0.4f, -0.85f, -0.3f)
            .build(eng, sun)
        scn.addEntity(sun)

        engine = eng
        renderer = rnd
        scene = scn
        view = vw
        cameraEntity = camEnt
        camera = cam
        sunEntity = sun

        val helper = UiHelper(UiHelper.ContextErrorPolicy.DONT_CHECK).apply {
            renderCallback = object : UiHelper.RendererCallback {
                override fun onNativeWindowChanged(surface: Surface) {
                    swapChain?.let { eng.destroySwapChain(it) }
                    swapChain = eng.createSwapChain(surface)
                }

                override fun onDetachedFromSurface() {
                    swapChain?.let { eng.destroySwapChain(it) }
                    swapChain = null
                }

                override fun onResized(width: Int, height: Int) {
                    val aspect = width.toDouble() / height.coerceAtLeast(1).toDouble()
                    cam.setProjection(45.0, aspect, 0.1, 250.0, Camera.Fov.VERTICAL)
                    vw.viewport = Viewport(0, 0, width, height)
                }
            }
            attachTo(surfaceView)
        }
        uiHelper = helper

        _renderState.value = _renderState.value.copy(
            backend = backend,
            tier = qualityTier,
            released = false
        )
        currentFrame?.let { applyLightingForFrame(it, lastBundleUsedFallback) }
        resume()
    }

    override fun syncFrame(frame: FrontierSceneFrame) {
        val current = _renderState.value
        if (current.released) return

        val key = frame.deduplicationKey
        if (key == lastFrameKey) {
            _renderState.value = current.copy(
                skippedDuplicateSyncCount = current.skippedDuplicateSyncCount + 1
            )
            return
        }
        lastFrameKey = key
        currentFrame = frame

        // Texture swap seam: plug KTX2 Filament Texture/MaterialInstance upload here.
        val bundle = materialResolver.resolveSectorBundle(frame.sectorId, frame.scar, qualityTier)
        lastResolvedBundle = bundle
        lastBundleUsedFallback = bundle.usedFallbackVariant
        applyLightingForFrame(frame, bundle.usedFallbackVariant)

        val atmosphere = FrontierAtmosphereProfile.forSector(
            scar = frame.scar,
            outpostStatus = frame.outpostStatus,
            unrest = frame.unrest,
            tier = qualityTier
        )
        _renderState.value = current.copy(
            activeFrame = frame,
            atmosphere = atmosphere,
            syncCount = current.syncCount + 1,
            warnings = if (bundle.usedFallbackVariant) {
                listOf("KTX2 fallback to 'base' variant for ${bundle.sectorId}")
            } else {
                emptyList()
            }
        )
    }

    /**
     * Atomically swaps GPU material textures: keeps the previous bundle alive until
     * the new bundle finishes decoding, then destroys old GPU handles to avoid blank
     * frames or VRAM leaks during sector/scar transitions.
     */
    fun applyMaterialBundle(bundle: FrontierMaterialBundle, loader: KtxTextureLoader) {
        val eng = engine ?: return
        val next = loader.loadBundle(eng, bundle)
        if (next.textures.isEmpty()) return
        val previous = activeTextures
        activeTextures = next
        // Bind next.textures[MaterialMapSlot.ALBEDO / NORMAL / ORM / EMISSIVE] to your MaterialInstance here.
        previous?.destroy(eng)
    }

    override fun applyFeedback(event: FrontierJuiceEvent) {
        val current = _renderState.value
        if (current.released) return

        val existingHitstop = current.lastFeedback?.hitstopMs ?: 0L
        val clamped = qualityTier.clampFeedback(event, existingHitstopMs = existingHitstop)
        feedbackController.enqueue(clamped, System.nanoTime())
        _renderState.value = current.copy(
            lastFeedback = clamped,
            feedbackEventCount = current.feedbackEventCount + 1
        )
    }

    fun pause() {
        running = false
        runCatching { Choreographer.getInstance().removeFrameCallback(frameCallback) }
    }

    fun resume() {
        if (engine == null || running) return
        running = true
        lastFrameNs = 0L
        runCatching { Choreographer.getInstance().postFrameCallback(frameCallback) }
    }

    override fun release() {
        pause()
        feedbackController.reset()
        uiHelper?.detach()
        uiHelper = null
        val eng = engine
        if (eng != null) {
            activeTextures?.destroy(eng)
            activeTextures = null
            swapChain?.let { eng.destroySwapChain(it) }
            view?.let { eng.destroyView(it) }
            scene?.let { eng.destroyScene(it) }
            if (sunEntity != 0) {
                eng.destroyEntity(sunEntity)
                EntityManager.get().destroy(sunEntity)
                sunEntity = 0
            }
            if (cameraEntity != 0) {
                eng.destroyCameraComponent(cameraEntity)
                eng.destroyEntity(cameraEntity)
                EntityManager.get().destroy(cameraEntity)
                cameraEntity = 0
            }
            eng.destroy()
        }
        engine = null
        renderer = null
        scene = null
        view = null
        camera = null
        swapChain = null
        lastFrameKey = null
        _renderState.value = _renderState.value.copy(released = true)
    }

    private fun applyLightingForFrame(frame: FrontierSceneFrame, usedFallback: Boolean) {
        val eng = engine ?: return
        val profile = FilamentLightingProfile.fromFrame(frame, qualityTier, usedFallback)
        val lightManager = eng.lightManager
        val inst = lightManager.getInstance(sunEntity)
        if (inst != 0) {
            lightManager.setColor(inst, profile.sunR, profile.sunG, profile.sunB)
            lightManager.setIntensity(inst, profile.sunLux)
        }
        view?.fogOptions = View.FogOptions().apply {
            enabled = true
            color = floatArrayOf(profile.fogR, profile.fogG, profile.fogB)
            density = profile.fogDensity
            distance = if (qualityTier == FrontierQualityTier.LITE) 14f else 10f
            maximumOpacity = 0.85f
        }
    }

    private fun renderFrame(nowNs: Long, dtSec: Float) {
        val rnd = renderer ?: return
        val vw = view ?: return
        val cam = camera ?: return
        val sc = swapChain ?: return
        if (uiHelper?.isReadyToRender != true) return

        val (jitterX, jitterY, inHitstop) = feedbackController.step(nowNs, dtSec)
        cam.lookAt(
            jitterX.toDouble(), (6.0 + jitterY).toDouble(), 11.0,
            0.0, 0.5, 0.0,
            0.0, 1.0, 0.0
        )
        if (inHitstop) return

        if (rnd.beginFrame(sc, nowNs)) {
            rnd.render(vw)
            rnd.endFrame()
        }
    }

    private fun createEngineWithFallback(
        preferred: GraphicsApiBackend
    ): Pair<Engine?, GraphicsApiBackend> {
        if (preferred == GraphicsApiBackend.VULKAN_PRIMARY) {
            val vkEngine = runCatching { Engine.create(Engine.Backend.VULKAN) }.getOrNull()
            if (vkEngine != null) return vkEngine to GraphicsApiBackend.VULKAN_PRIMARY
            Log.w(TAG, "Vulkan Filament engine init failed; falling back to OpenGL ES 3.0.")
        }
        val glEngine = runCatching { Engine.create(Engine.Backend.OPENGL) }.getOrNull()
        val resolvedBackend = if (glEngine != null) {
            GraphicsApiBackend.OPENGLES_3_0_FALLBACK
        } else {
            GraphicsApiBackend.SOFTWARE_LITE_FALLBACK
        }
        return glEngine to resolvedBackend
    }

    companion object {
        private const val TAG = "FilamentFrontier"
        private val initialized = AtomicBoolean(false)

        fun ensureFilamentInitialized(): Boolean {
            if (initialized.get()) return true
            val ok = runCatching {
                Filament.init()
                true
            }.getOrDefault(false)
            if (ok) initialized.set(true)
            return ok
        }
    }
}
