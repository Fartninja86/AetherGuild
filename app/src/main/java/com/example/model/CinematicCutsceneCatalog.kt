package com.example.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.audio.AmbientMusicZone
import com.example.audio.SoundEffectKind

enum class CutsceneFxKind {
    RAIN,
    EMBERS,
    LANTERNS,
    STARLIGHT_RIFT,
    GOLDEN_PETALS
}

data class CutsceneVoiceCue(
    val speakerTag: String,
    val prebuiltVoiceName: String,
    val actingDirection: String
)

data class CutsceneSlide(
    @DrawableRes val backdropResId: Int,
    val fxKind: CutsceneFxKind,
    val moodBadge: String,
    val speakerLabel: String,
    val caption: String,
    val sfxCue: SoundEffectKind,
    val musicZone: AmbientMusicZone,
    val voiceCue: CutsceneVoiceCue? = null,
    val shakeOnEnter: Boolean = false,
    val flashColorHex: Long? = null,
    val panDirection: Float = 1f, // 1f = pan right, -1f = pan left
    val autoAdvanceMs: Long = 5200L
)

data class CinematicCutscene(
    val id: String,
    val title: String,
    val subtitle: String,
    val accentHex: Long,
    val slides: List<CutsceneSlide>
) {
    val accent: Color get() = Color(accentHex)
}

/**
 * Builds emotionally rich, multi-shot Final Fantasy-style movie scenes with bespoke painted
 * backdrops, atmospheric weather/light FX, PCM16 cinematic audio cues, and unique neural voices.
 */
object CinematicCutsceneCatalog {

    fun forOpeningPrologue(heroName: String): CinematicCutscene {
        val name = heroName.ifBlank { "Nomad" }
        return CinematicCutscene(
            id = "cutscene_opening_prologue",
            title = "A Stranger in the Rain",
            subtitle = "Opening Movie • The Nomad's Reckoning",
            accentHex = 0xFFE3B341,
            slides = listOf(
                CutsceneSlide(
                    backdropResId = R.drawable.img_scene_rain_refuge_1798522413705,
                    fxKind = CutsceneFxKind.RAIN,
                    moodBadge = "EXILE & SURVIVAL",
                    speakerLabel = "Prologue",
                    caption = "Cast out with torn boots and a sealed exile warrant, $name walked through endless rain with nowhere left to call home.",
                    sfxCue = SoundEffectKind.CINEMATIC_CHIME,
                    musicZone = AmbientMusicZone.DUNGEON
                ),
                CutsceneSlide(
                    backdropResId = R.drawable.img_scene_rain_refuge_1798522413705,
                    fxKind = CutsceneFxKind.EMBERS,
                    moodBadge = "FIRST SHELTER",
                    speakerLabel = "Oakhaven Crossing",
                    caption = "One battered timber gate stood open against the dark. Strangers offered no riches—only warm embers, hard work, and a chance to breathe.",
                    sfxCue = SoundEffectKind.HEARTWARMING_SWELL,
                    musicZone = AmbientMusicZone.TOWN,
                    panDirection = -1f
                ),
                CutsceneSlide(
                    backdropResId = R.drawable.img_scene_found_family_1798522415170,
                    fxKind = CutsceneFxKind.LANTERNS,
                    moodBadge = "FOUND FAMILY",
                    speakerLabel = "The Promise",
                    caption = "You came looking for a roof to survive the night. Somewhere between the laughter and the scars, you found a family worth fighting for.",
                    sfxCue = SoundEffectKind.CINEMATIC_CHIME,
                    musicZone = AmbientMusicZone.TOWN
                ),
                CutsceneSlide(
                    backdropResId = R.drawable.img_scene_cosmic_rift_1798522414188,
                    fxKind = CutsceneFxKind.STARLIGHT_RIFT,
                    moodBadge = "BEYOND THE SKY",
                    speakerLabel = "Destiny Awakens",
                    caption = "Yet ruthless villains and rifts beyond the stars are watching. Cultivate your spirit, stand with those you love, and rewrite your own legend!",
                    sfxCue = SoundEffectKind.DRAMATIC_BOOM,
                    musicZone = AmbientMusicZone.GUILD,
                    shakeOnEnter = true,
                    flashColorHex = 0x55A28CFF,
                    panDirection = -1f
                )
            )
        )
    }

    fun forNomadChapter(
        chapter: StoryChapter,
        villain: StoryVillainProfile?
    ): CinematicCutscene {
        val backdrop = when (chapter.townId) {
            StoryTownId.OAKHAVEN -> when {
                chapter.isPlotTwist -> R.drawable.img_dungeon_sanctum_1797824845367
                chapter.bossBattle != null -> R.drawable.img_town_evolving_1797824842905
                else -> R.drawable.img_scene_rain_refuge_1798522413705
            }
            StoryTownId.CINDERWATCH -> R.drawable.img_arena_colosseum_1797824846098
            StoryTownId.AURELIA_CAPITAL -> if (chapter.bossBattle != null) R.drawable.img_scene_cosmic_rift_1798522414188 else R.drawable.img_town_evolving_1797824842905
        }
        val fx = when {
            chapter.isPlotTwist -> CutsceneFxKind.STARLIGHT_RIFT
            chapter.townId == StoryTownId.CINDERWATCH -> CutsceneFxKind.EMBERS
            chapter.townId == StoryTownId.AURELIA_CAPITAL -> CutsceneFxKind.GOLDEN_PETALS
            chapter.chapterNumber == 1 -> CutsceneFxKind.RAIN
            else -> CutsceneFxKind.LANTERNS
        }
        val music = when {
            chapter.bossBattle != null || chapter.isPlotTwist -> AmbientMusicZone.DUNGEON
            chapter.chapterNumber == 9 -> AmbientMusicZone.GUILD
            else -> AmbientMusicZone.TOWN
        }

        val slides = mutableListOf<CutsceneSlide>()
        chapter.narrativeBeats.forEachIndexed { idx, beat ->
            slides += CutsceneSlide(
                backdropResId = if (idx == 0 && chapter.chapterNumber == 9) R.drawable.img_scene_found_family_1798522415170 else backdrop,
                fxKind = fx,
                moodBadge = chapter.twistBanner ?: "ACT ${chapter.actNumber} • CHAPTER ${chapter.chapterNumber}",
                speakerLabel = if (idx == 0) NomadStoryCatalog.townSpec(chapter.townId).name else chapter.title,
                caption = beat,
                sfxCue = when {
                    chapter.isPlotTwist && idx == 0 -> SoundEffectKind.DRAMATIC_BOOM
                    idx == 0 -> SoundEffectKind.CINEMATIC_CHIME
                    else -> SoundEffectKind.PUZZLE_TAP
                },
                musicZone = music,
                shakeOnEnter = chapter.isPlotTwist && idx == 0,
                flashColorHex = if (chapter.isPlotTwist && idx == 0) 0x55FF7043 else null,
                panDirection = if (idx % 2 == 0) 1f else -1f
            )
        }

        // Climax voiced dialogue shot
        slides += CutsceneSlide(
            backdropResId = if (chapter.bossBattle != null) R.drawable.img_arena_colosseum_1797824846098 else backdrop,
            fxKind = if (chapter.bossBattle != null) CutsceneFxKind.EMBERS else fx,
            moodBadge = if (chapter.bossBattle != null) "CONFRONTATION" else if (chapter.isPlotTwist) "PLOT TWIST" else "HEARTBEAT",
            speakerLabel = chapter.speakerLabel,
            caption = "\"${chapter.spokenLine}\"",
            sfxCue = if (chapter.bossBattle != null || chapter.isPlotTwist) SoundEffectKind.DRAMATIC_BOOM else SoundEffectKind.HEARTWARMING_SWELL,
            musicZone = if (chapter.bossBattle != null) AmbientMusicZone.DUNGEON else music,
            voiceCue = villain?.let {
                CutsceneVoiceCue(
                    speakerTag = "villain:${it.id}",
                    prebuiltVoiceName = it.prebuiltVoiceName,
                    actingDirection = it.actingDirection
                )
            },
            shakeOnEnter = chapter.bossBattle != null || chapter.isPlotTwist,
            flashColorHex = if (chapter.bossBattle != null) 0x44FF7043 else null,
            autoAdvanceMs = 7400L
        )

        return CinematicCutscene(
            id = "cutscene_${chapter.id}",
            title = chapter.title,
            subtitle = "Act ${chapter.actNumber} Movie Scene • ${NomadStoryCatalog.townSpec(chapter.townId).name}",
            accentHex = if (chapter.isPlotTwist) 0xFFFF7043 else NomadStoryCatalog.townSpec(chapter.townId).accentHex,
            slides = slides
        )
    }

    fun forFamilyEvent(
        event: FamilyEmotionalEvent,
        leadNpc: TownNpcProfile?
    ): CinematicCutscene {
        val primaryBackdrop = when (event.id) {
            "fam_rain_roof" -> R.drawable.img_scene_rain_refuge_1798522413705
            "fam_lantern_dinner" -> R.drawable.img_scene_found_family_1798522415170
            "fam_empty_chair" -> R.drawable.img_sanctuary_grove_1797824845029
            else -> R.drawable.img_scene_found_family_1798522415170
        }
        val slides = mutableListOf<CutsceneSlide>()
        event.sceneBeats.forEachIndexed { idx, beat ->
            slides += CutsceneSlide(
                backdropResId = if (idx == event.sceneBeats.lastIndex && event.id == "fam_rain_roof") {
                    R.drawable.img_scene_found_family_1798522415170
                } else primaryBackdrop,
                fxKind = if (event.id == "fam_rain_roof" && idx == 0) CutsceneFxKind.RAIN else CutsceneFxKind.LANTERNS,
                moodBadge = "${event.fromEmotion.label.uppercase()} -> ${event.toEmotion.label.uppercase()}",
                speakerLabel = event.title,
                caption = beat,
                sfxCue = if (idx == 0) SoundEffectKind.CINEMATIC_CHIME else SoundEffectKind.HEARTWARMING_SWELL,
                musicZone = AmbientMusicZone.TOWN,
                panDirection = if (idx % 2 == 0) 1f else -1f
            )
        }
        slides += CutsceneSlide(
            backdropResId = R.drawable.img_scene_found_family_1798522415170,
            fxKind = CutsceneFxKind.LANTERNS,
            moodBadge = "VOICE FROM THE HEART",
            speakerLabel = event.leadNpcName,
            caption = "\"${event.emotionalQuote}\"",
            sfxCue = SoundEffectKind.HEARTWARMING_SWELL,
            musicZone = AmbientMusicZone.TOWN,
            voiceCue = leadNpc?.let {
                CutsceneVoiceCue(
                    speakerTag = "town:${it.id}",
                    prebuiltVoiceName = it.prebuiltVoiceName,
                    actingDirection = it.actingDirection
                )
            },
            autoAdvanceMs = 7400L
        )
        return CinematicCutscene(
            id = "cutscene_${event.id}",
            title = event.title,
            subtitle = "Found-Family Heart Scene • ${event.leadNpcName}",
            accentHex = event.toEmotion.colorHex,
            slides = slides
        )
    }

    fun forSagaChapter(
        saga: GeneratedSaga,
        chapter: SagaChapter,
        villain: SagaVillainCast?
    ): CinematicCutscene {
        val town = saga.townById(chapter.townId)
        val backdrop = when (chapter.kind) {
            SagaChapterKind.RESCUE -> R.drawable.img_scene_rain_refuge_1798522413705
            SagaChapterKind.BOSS_DUEL -> R.drawable.img_scene_cosmic_rift_1798522414188
            SagaChapterKind.PLOT_TWIST -> R.drawable.img_scene_cosmic_rift_1798522414188
            SagaChapterKind.SURVIVAL -> R.drawable.img_scene_found_family_1798522415170
        }
        val fx = when (chapter.kind) {
            SagaChapterKind.RESCUE -> CutsceneFxKind.EMBERS
            SagaChapterKind.BOSS_DUEL -> CutsceneFxKind.STARLIGHT_RIFT
            SagaChapterKind.PLOT_TWIST -> CutsceneFxKind.STARLIGHT_RIFT
            SagaChapterKind.SURVIVAL -> CutsceneFxKind.GOLDEN_PETALS
        }
        val slides = mutableListOf<CutsceneSlide>()
        chapter.beats.forEachIndexed { idx, beat ->
            val shotBackdrop = if (chapter.kind == SagaChapterKind.RESCUE && idx > 0 && saga.theme != SagaTheme.OTHERWORLD_RIFT) {
                R.drawable.img_scene_cosmic_rift_1798522414188
            } else backdrop
            slides += CutsceneSlide(
                backdropResId = shotBackdrop,
                fxKind = fx,
                moodBadge = chapter.twistBanner ?: "${saga.theme.label.uppercase()} • ${chapter.kind.badgeLabel}",
                speakerLabel = town.name,
                caption = beat,
                sfxCue = when {
                    chapter.kind == SagaChapterKind.PLOT_TWIST && idx == 0 -> SoundEffectKind.DRAMATIC_BOOM
                    chapter.kind == SagaChapterKind.SURVIVAL -> SoundEffectKind.HEARTWARMING_SWELL
                    else -> SoundEffectKind.CINEMATIC_CHIME
                },
                musicZone = if (chapter.kind == SagaChapterKind.SURVIVAL) AmbientMusicZone.TOWN else AmbientMusicZone.DUNGEON,
                shakeOnEnter = chapter.kind == SagaChapterKind.PLOT_TWIST && idx == 0,
                flashColorHex = if (chapter.kind == SagaChapterKind.PLOT_TWIST && idx == 0) 0x554CC4E8 else null,
                panDirection = if (idx % 2 == 0) 1f else -1f
            )
        }
        slides += CutsceneSlide(
            backdropResId = backdrop,
            fxKind = fx,
            moodBadge = if (chapter.bossBattle != null) "VILLAIN ARRIVES" else chapter.kind.badgeLabel,
            speakerLabel = chapter.speakerLabel,
            caption = "\"${chapter.spokenLine}\"",
            sfxCue = if (chapter.bossBattle != null || chapter.kind == SagaChapterKind.PLOT_TWIST) {
                SoundEffectKind.DRAMATIC_BOOM
            } else {
                SoundEffectKind.HEARTWARMING_SWELL
            },
            musicZone = if (chapter.kind == SagaChapterKind.SURVIVAL) AmbientMusicZone.TOWN else AmbientMusicZone.DUNGEON,
            voiceCue = villain?.let {
                CutsceneVoiceCue(
                    speakerTag = "saga:${it.id}",
                    prebuiltVoiceName = it.baseVoiceActorName,
                    actingDirection = it.actingDirection
                )
            },
            shakeOnEnter = chapter.bossBattle != null || chapter.kind == SagaChapterKind.PLOT_TWIST,
            autoAdvanceMs = 7400L
        )
        return CinematicCutscene(
            id = "cutscene_${chapter.id}",
            title = chapter.title,
            subtitle = "${saga.title} • ${town.name}",
            accentHex = saga.theme.accentHex,
            slides = slides
        )
    }
}
