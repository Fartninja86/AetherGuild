package com.example.ui.auth

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Female
import androidx.compose.material.icons.rounded.Male
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.BattleAnimationStyle
import com.example.model.CharacterAppearanceCustom
import com.example.model.CharacterAppearanceDna
import com.example.model.ClassDifficulty
import com.example.model.ClassRoleCategory
import com.example.model.DistinguishingMark
import com.example.model.FfActionCombatEngine
import com.example.model.GameWorldCatalog
import com.example.model.HeroClass
import com.example.model.HeroCloakStyle
import com.example.model.HeroGender
import com.example.model.HeroIdentityCatalog
import com.example.model.HeroRace
import com.example.model.PortraitFrameStyle
import com.example.model.StartingStageRoll
import com.example.ui.components.StageRatingBadge
import com.example.ui.components.heroClassIcon
import com.example.ui.screens.drawBattleVfx
import com.example.ui.screens.drawCompanionBattleSprite
import com.example.ui.screens.drawEnemyBattleSprite
import com.example.ui.screens.drawHeroBattleSprite
import com.example.ui.theme.AetherCyan
import com.example.ui.theme.AmethystArcane
import com.example.ui.theme.EmberCoral
import com.example.ui.theme.EmeraldSage
import com.example.ui.theme.GuildGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun AppearanceStudioTab(
    selectedGender: HeroGender,
    selectedRace: HeroRace,
    customLook: CharacterAppearanceCustom,
    lowGraphicsMode: Boolean = false,
    isVoiceSynthesizing: Boolean = false,
    isVoiceSpeaking: Boolean = false,
    voiceStatusError: String? = null,
    onSelectGender: (HeroGender) -> Unit,
    onSelectRace: (HeroRace) -> Unit,
    onUpdateLook: (CharacterAppearanceCustom) -> Unit,
    onPreviewVoice: (() -> Unit)? = null,
    onStopVoice: (() -> Unit)? = null
) {
    val activeVoiceSpec = remember(selectedRace, selectedGender, customLook.voiceArchetype) {
        HeroIdentityCatalog.resolveHeroVoiceSpec(selectedRace, selectedGender, customLook.voiceArchetype)
    }
    val voiceActive = isVoiceSynthesizing || isVoiceSpeaking

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Gender / Body Silhouette
        StudioSectionLabel("Silhouette & Voice")
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            HeroGender.entries.forEach { gender ->
                val selected = selectedGender == gender
                Surface(
                    color = if (selected) ObsidianSurfaceHigh else ObsidianSurface,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) GuildGold else ObsidianOutline),
                    onClick = { onSelectGender(gender) },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("gender_option_${gender.id}")
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (gender == HeroGender.FEMALE) Icons.Rounded.Female else Icons.Rounded.Male,
                            contentDescription = gender.displayName,
                            tint = if (selected) GuildGold else AetherCyan,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = gender.displayName,
                            style = MaterialTheme.typography.titleSmall,
                            color = if (selected) GuildGold else Color.White
                        )
                    }
                }
            }
        }

        // Quick Race + Gender Voice Audition Bar (always visible above ancestry cards)
        Surface(
            color = ObsidianSurface,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(
                width = if (voiceActive) 1.5.dp else 1.dp,
                color = if (voiceActive) GuildGold else ObsidianOutline
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("gender_race_voice_bar")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.RecordVoiceOver,
                    contentDescription = null,
                    tint = if (voiceActive) GuildGold else AetherCyan,
                    modifier = Modifier.size(20.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = activeVoiceSpec.actorLabel,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = if (voiceActive) GuildGold else Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = when {
                            voiceStatusError != null -> voiceStatusError
                            isVoiceSynthesizing -> "Preparing ${selectedGender.displayName} ${selectedRace.displayName} voice..."
                            isVoiceSpeaking -> "Playing ${customLook.voiceArchetype.label} audition..."
                            else -> "Tap Female/Male, Race, or Hear Voice to audition"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (voiceStatusError != null) EmberCoral else AetherCyan,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                OutlinedButton(
                    onClick = {
                        if (voiceActive && onStopVoice != null) {
                            onStopVoice()
                        } else {
                            onPreviewVoice?.invoke()
                        }
                    },
                    enabled = onPreviewVoice != null,
                    border = BorderStroke(1.dp, if (voiceActive) EmberCoral else GuildGold),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("gender_voice_preview_button")
                ) {
                    if (isVoiceSynthesizing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(14.dp),
                            strokeWidth = 2.dp,
                            color = GuildGold
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Stop", color = GuildGold, maxLines = 1)
                    } else {
                        Icon(
                            imageVector = if (isVoiceSpeaking) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = if (isVoiceSpeaking) "Stop voice preview" else "Hear ${selectedGender.displayName} ${selectedRace.displayName} voice",
                            tint = if (isVoiceSpeaking) EmberCoral else GuildGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (isVoiceSpeaking) "Stop" else "Hear Voice",
                            color = if (isVoiceSpeaking) EmberCoral else GuildGold,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Visual Ancestry Portrait Carousel
        StudioSectionLabel("Ancestry (Live Hero updates above)")
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            HeroRace.entries.forEach { race ->
                val selected = selectedRace == race
                Surface(
                    color = if (selected) ObsidianSurfaceHigh else ObsidianSurface,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(if (selected) 2.2.dp else 1.dp, if (selected) GuildGold else ObsidianOutline),
                    onClick = { onSelectRace(race) },
                    modifier = Modifier
                        .width(104.dp)
                        .testTag("race_card_${race.id}")
                ) {
                    Column(
                        modifier = Modifier.padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Image(
                            painter = painterResource(id = race.portraitResId),
                            contentDescription = race.displayName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(68.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                        Text(
                            text = race.displayName.substringAfterLast(" "),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) GuildGold else Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = race.bonusSummary.substringBefore(","),
                            style = MaterialTheme.typography.labelSmall,
                            color = AetherCyan,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Cloak & Armor Trim
        StudioSectionLabel("Cloak & Armor Trim")
        HeroCloakStyle.entries.chunked(2).forEach { pair ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                pair.forEach { cloak ->
                    val selected = customLook.cloakStyle == cloak
                    Surface(
                        color = if (selected) ObsidianSurfaceHigh else ObsidianSurface,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) GuildGold else ObsidianOutline),
                        onClick = { onUpdateLook(customLook.copy(cloakStyle = cloak)) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("cloak_option_${cloak.name.lowercase()}")
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = cloak.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) GuildGold else Color.White,
                                maxLines = 1
                            )
                            Text(
                                text = cloak.tagline,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2
                            )
                        }
                    }
                }
            }
        }

        // Accent Palette Orbs
        StudioSectionLabel("Primary Trim Color")
        ColorSwatchRow(
            colors = HeroIdentityCatalog.accentPalette,
            selectedIndex = customLook.primaryAccentIndex,
            tagPrefix = "primary_swatch",
            onSelect = { onUpdateLook(customLook.copy(primaryAccentIndex = it)) }
        )

        StudioSectionLabel("Secondary Aura Glow")
        ColorSwatchRow(
            colors = HeroIdentityCatalog.secondaryPalette,
            selectedIndex = customLook.secondaryAccentIndex,
            tagPrefix = "secondary_swatch",
            onSelect = { onUpdateLook(customLook.copy(secondaryAccentIndex = it)) }
        )

        // Face & Aura Mark
        StudioSectionLabel("Signature Mark")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            DistinguishingMark.entries.forEach { mark ->
                val selected = customLook.distinguishingMark == mark
                FilterChip(
                    selected = selected,
                    onClick = { onUpdateLook(customLook.copy(distinguishingMark = mark)) },
                    label = { Text(mark.label, style = MaterialTheme.typography.labelSmall) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = GuildGold.copy(alpha = 0.22f),
                        selectedLabelColor = GuildGold
                    ),
                    modifier = Modifier.testTag("mark_option_${mark.name.lowercase()}")
                )
            }
        }

        // Frame Crest Shape
        StudioSectionLabel("Portrait Frame")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            PortraitFrameStyle.entries.forEach { frame ->
                val selected = customLook.frameStyle == frame
                FilterChip(
                    selected = selected,
                    onClick = { onUpdateLook(customLook.copy(frameStyle = frame)) },
                    label = { Text(frame.label, style = MaterialTheme.typography.labelSmall) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = AetherCyan.copy(alpha = 0.22f),
                        selectedLabelColor = AetherCyan
                    ),
                    modifier = Modifier.testTag("frame_option_${frame.name.lowercase()}")
                )
            }
        }

        // Lighting & Tone Sliders
        StudioSectionLabel("Color Tint & Aura Tuning")
        Card(
            colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
            border = BorderStroke(1.dp, ObsidianOutline),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                StudioSlider("Tint Shift", customLook.hueShiftDegrees, -36f..36f, "${customLook.hueShiftDegrees.roundToInt()}°") {
                    onUpdateLook(customLook.copy(hueShiftDegrees = it))
                }
                StudioSlider("Lighting", customLook.brightnessShift, -20f..20f, "${customLook.brightnessShift.roundToInt()}") {
                    onUpdateLook(customLook.copy(brightnessShift = it))
                }
                StudioSlider("Contrast", customLook.contrastFactor, 0.86f..1.24f, "${(customLook.contrastFactor * 100).roundToInt()}%") {
                    onUpdateLook(customLook.copy(contrastFactor = it))
                }
                StudioSlider("Orbit Stars", customLook.constellationCount.toFloat(), 0f..7f, "${customLook.constellationCount}") {
                    onUpdateLook(customLook.copy(constellationCount = it.roundToInt()))
                }
            }
        }

        // HD Studio Textures, Lighting, Hair, Eyes, Ornaments, Body Build, Aura & Voice
        HdCustomizationPanel(
            selectedRace = selectedRace,
            selectedGender = selectedGender,
            customLook = customLook,
            lowGraphicsMode = lowGraphicsMode,
            isVoiceSynthesizing = isVoiceSynthesizing,
            isVoiceSpeaking = isVoiceSpeaking,
            voiceStatusError = voiceStatusError,
            onUpdateLook = onUpdateLook,
            onPreviewVoice = onPreviewVoice,
            onStopVoice = onStopVoice
        )
    }
}

@Composable
internal fun ClassStudioTab(
    selectedClass: HeroClass,
    selectedRace: HeroRace,
    dna: CharacterAppearanceDna,
    lowGraphicsMode: Boolean,
    onSelectClass: (HeroClass) -> Unit
) {
    var roleFilter by remember { mutableStateOf<ClassRoleCategory?>(null) }
    var difficultyFilter by remember { mutableStateOf<ClassDifficulty?>(null) }
    var selectedSkillIdx by remember(selectedClass) { mutableIntStateOf(0) }
    var replayNonce by remember { mutableIntStateOf(0) }

    val previewOptions = selectedClass.skillPreviewOptions
    val activeSkill = previewOptions.getOrNull(selectedSkillIdx) ?: previewOptions.firstOrNull()
    val selectedBeast = remember(selectedClass) { GameWorldCatalog.speciesById(selectedClass.starterSpeciesId) }

    // Skill preview animation state (respects Lite Mode by showing a crisp static impact frame)
    val vfxProgress = remember { Animatable(0.55f) }
    val idleCycle = remember { Animatable(0f) }

    LaunchedEffect(selectedClass, selectedSkillIdx, replayNonce, lowGraphicsMode) {
        if (lowGraphicsMode) {
            vfxProgress.snapTo(0.55f)
            idleCycle.snapTo(0.4f)
        } else {
            while (true) {
                vfxProgress.snapTo(0f)
                vfxProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 1050, easing = FastOutSlowInEasing)
                )
                delay(750L)
            }
        }
    }
    LaunchedEffect(lowGraphicsMode) {
        if (!lowGraphicsMode) {
            while (true) {
                idleCycle.snapTo(0f)
                idleCycle.animateTo(1f, animationSpec = tween(durationMillis = 2200, easing = LinearEasing))
            }
        }
    }

    val roleCounts = remember {
        ClassRoleCategory.entries.associateWith { role -> HeroClass.entries.count { it.roleCategory == role } }
    }
    val filteredClasses = remember(roleFilter, difficultyFilter) {
        HeroClass.entries.filter { hc ->
            (roleFilter == null || hc.roleCategory == roleFilter) &&
                (difficultyFilter == null || hc.difficulty == difficultyFilter)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // ── Live Animated Skill Preview Theater ─────────────────────────────
        StudioSectionLabel("Live Class Skill Preview")
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0B1022)),
            border = BorderStroke(1.5.dp, dna.primaryAccent.copy(alpha = 0.85f)),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("class_skill_preview_card")
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${selectedClass.displayName} • ${selectedClass.weaponTypeLabel}",
                            style = MaterialTheme.typography.titleSmall,
                            color = GuildGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${selectedClass.roleCategory.displayName} • ${selectedClass.difficulty.displayName} Difficulty",
                            style = MaterialTheme.typography.labelSmall,
                            color = difficultyColor(selectedClass.difficulty)
                        )
                    }
                    IconButton(
                        onClick = { replayNonce++ },
                        modifier = Modifier.testTag("replay_skill_preview_button")
                    ) {
                        Icon(
                            imageVector = if (lowGraphicsMode) Icons.Rounded.PlayArrow else Icons.Rounded.Replay,
                            contentDescription = "Replay skill preview animation",
                            tint = AetherCyan
                        )
                    }
                }

                // Training Arena Canvas showing Hero + Esper + Target + Live Skill VFX
                val activeStyle = activeSkill?.animationStyle() ?: BattleAnimationStyle.SLASH_ARC
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(146.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF101733), Color(0xFF1A1330), Color(0xFF0A0D18))
                            )
                        )
                        .border(1.dp, ObsidianOutline, RoundedCornerShape(14.dp))
                ) {
                    SkillPreviewCanvas(
                        selectedClass = selectedClass,
                        dna = dna,
                        beastElement = selectedBeast.element.name,
                        activeStyle = activeStyle,
                        vfxProgress = vfxProgress,
                        idleCycle = idleCycle
                    )

                    // Overlay tags for skill & Lite mode status
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = ObsidianBg.copy(alpha = 0.84f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = activeSkill?.skillName ?: selectedClass.primaryAbility,
                                style = MaterialTheme.typography.labelSmall,
                                color = GuildGold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Surface(
                            color = ObsidianBg.copy(alpha = 0.84f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = if (lowGraphicsMode) "Lite Static Preview" else activeStyle.displayName,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (lowGraphicsMode) EmeraldSage else AetherCyan,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

                // Interactive Skill Preview Option Chips (3 per class)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .testTag("skill_preview_options_row"),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    previewOptions.forEachIndexed { idx, opt ->
                        val isPicked = idx == selectedSkillIdx
                        FilterChip(
                            selected = isPicked,
                            onClick = {
                                selectedSkillIdx = idx
                                replayNonce++
                            },
                            label = {
                                Text(
                                    text = "${opt.skillName} (${opt.roleTag})",
                                    maxLines = 1
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GuildGold.copy(alpha = 0.24f),
                                selectedLabelColor = GuildGold
                            ),
                            modifier = Modifier.testTag("skill_preview_option_$idx")
                        )
                    }
                }

                if (activeSkill != null) {
                    val costText = if (activeSkill.spCost > 0) "${activeSkill.spCost} SP" else "LIMIT BREAK"
                    Text(
                        text = "[$costText • ${activeSkill.animationStyle().displayName}] ${activeSkill.summary}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // ── Role Category Filter Row ────────────────────────────────────────
        StudioSectionLabel("Filter by Combat Role")
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = roleFilter == null,
                onClick = { roleFilter = null },
                label = { Text("All (${HeroClass.entries.size})") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = AetherCyan.copy(alpha = 0.22f),
                    selectedLabelColor = AetherCyan
                ),
                modifier = Modifier.testTag("role_filter_all")
            )
            ClassRoleCategory.entries.forEach { role ->
                val count = roleCounts[role] ?: 0
                val selected = roleFilter == role
                FilterChip(
                    selected = selected,
                    onClick = { roleFilter = if (selected) null else role },
                    label = { Text("${role.displayName} ($count)") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = AetherCyan.copy(alpha = 0.22f),
                        selectedLabelColor = AetherCyan
                    ),
                    modifier = Modifier.testTag("role_filter_${role.name.lowercase()}")
                )
            }
        }

        // ── Difficulty Tier Filter Row ──────────────────────────────────────
        StudioSectionLabel("Filter by Mastery Difficulty")
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = difficultyFilter == null,
                onClick = { difficultyFilter = null },
                label = { Text("All Tiers") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = GuildGold.copy(alpha = 0.20f),
                    selectedLabelColor = GuildGold
                ),
                modifier = Modifier.testTag("difficulty_filter_all")
            )
            ClassDifficulty.entries.forEach { diff ->
                val selected = difficultyFilter == diff
                val tint = difficultyColor(diff)
                val stars = "★".repeat(diff.stars)
                FilterChip(
                    selected = selected,
                    onClick = { difficultyFilter = if (selected) null else diff },
                    label = { Text("$stars ${diff.displayName}") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = tint.copy(alpha = 0.22f),
                        selectedLabelColor = tint
                    ),
                    modifier = Modifier.testTag("difficulty_filter_${diff.name.lowercase()}")
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Showing ${filteredClasses.size} of ${HeroClass.entries.size} Classes",
                style = MaterialTheme.typography.labelMedium,
                color = AetherCyan
            )
            if (roleFilter != null || difficultyFilter != null) {
                TextButton(
                    onClick = {
                        roleFilter = null
                        difficultyFilter = null
                    },
                    modifier = Modifier.testTag("clear_class_filters_button")
                ) {
                    Text("Show All", color = GuildGold)
                }
            }
        }

        if (filteredClasses.isEmpty()) {
            Card(
                colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                border = BorderStroke(1.dp, ObsidianOutline),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "No classes match that exact Role + Difficulty pairing yet.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White
                    )
                    OutlinedButton(
                        onClick = {
                            roleFilter = null
                            difficultyFilter = null
                        },
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text("Reset Filters", color = GuildGold)
                    }
                }
            }
        } else {
            filteredClasses.forEach { heroClass ->
                val selected = selectedClass == heroClass
                val icon = heroClassIcon(heroClass)
                val limit = FfActionCombatEngine.limitBreakFor(heroClass)
                val beast = GameWorldCatalog.speciesById(heroClass.starterSpeciesId)
                val diffColor = difficultyColor(heroClass.difficulty)

                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (selected) ObsidianSurfaceHigh else ObsidianSurface
                    ),
                    border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) GuildGold else ObsidianOutline),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            onSelectClass(heroClass)
                            selectedSkillIdx = 0
                            replayNonce++
                        }
                        .testTag("class_card_${heroClass.name.lowercase()}")
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Surface(
                                color = if (selected) GuildGold.copy(alpha = 0.2f) else ObsidianBg,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, if (selected) GuildGold else ObsidianOutline),
                                modifier = Modifier.size(46.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(icon, contentDescription = heroClass.displayName, tint = if (selected) GuildGold else AetherCyan)
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(heroClass.displayName, style = MaterialTheme.typography.titleMedium, color = if (selected) GuildGold else Color.White)
                                Text("${heroClass.title} • ${heroClass.weaponTypeLabel}", style = MaterialTheme.typography.labelSmall, color = EmeraldSage)
                            }
                            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Surface(
                                    color = diffColor.copy(alpha = 0.18f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = "${"★".repeat(heroClass.difficulty.stars)} ${heroClass.difficulty.displayName}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = diffColor,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                Surface(
                                    color = AmethystArcane.copy(alpha = 0.18f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = "${heroClass.roleCategory.displayName} • ${beast.element.displayName}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AmethystArcane,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }

                        Text(heroClass.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                        StatBarRow("HP", heroClass.baseHp + selectedRace.hpBonus, 200, EmeraldSage)
                        StatBarRow("ATK", heroClass.baseAtk + selectedRace.atkBonus, 30, EmberCoral)
                        StatBarRow("MAG", heroClass.baseMag + selectedRace.magBonus, 32, AetherCyan)
                        StatBarRow("DEF", heroClass.baseDef + selectedRace.defBonus, 30, GuildGold)
                        StatBarRow("SPD", heroClass.baseSpd + selectedRace.spdBonus, 28, AmethystArcane)

                        Text(
                            text = "Skills: ${heroClass.skillPreviewOptions.joinToString(" • ") { it.skillName }}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFD5DCF0)
                        )
                        Text(
                            text = "Limit Break: ${limit.name} • Esper: ${beast.archetypeName}",
                            style = MaterialTheme.typography.labelSmall,
                            color = AetherCyan
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SkillPreviewCanvas(
    selectedClass: HeroClass,
    dna: CharacterAppearanceDna,
    beastElement: String,
    activeStyle: BattleAnimationStyle,
    vfxProgress: Animatable<Float, *>,
    idleCycle: Animatable<Float, *>
) {
    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .testTag("class_skill_preview_canvas")
    ) {
        val progress = vfxProgress.value
        val timeSec = idleCycle.value * 4.5f
        val heroLunge = if (activeStyle != BattleAnimationStyle.HEAL_BLOOM &&
            activeStyle != BattleAnimationStyle.GUARD_STANCE &&
            activeStyle != BattleAnimationStyle.BEAST_ASSIST
        ) {
            sin(progress * Math.PI.toFloat()) * 24f
        } else 0f
        val beastLunge = if (activeStyle == BattleAnimationStyle.BEAST_ASSIST) {
            sin(progress * Math.PI.toFloat()) * 42f
        } else 0f
        val dummyHit = progress in 0.35f..0.72f &&
            activeStyle != BattleAnimationStyle.HEAL_BLOOM &&
            activeStyle != BattleAnimationStyle.GUARD_STANCE

        val floorY = size.height * 0.72f
        drawLine(
            color = Color(0xFF3E4D7A).copy(alpha = 0.55f),
            start = Offset(16f, floorY),
            end = Offset(size.width - 16f, floorY),
            strokeWidth = 2f
        )
        val heroCenter = Offset(size.width * 0.25f, size.height * 0.58f)
        val companionCenter = Offset(size.width * 0.13f, size.height * 0.68f)
        val dummyCenter = Offset(size.width * 0.76f, size.height * 0.56f)

        drawCompanionBattleSprite(
            center = companionCenter,
            spriteScale = 0.76f,
            element = beastElement,
            timeSec = timeSec,
            lungeX = beastLunge
        )
        drawHeroBattleSprite(
            center = heroCenter,
            spriteScale = 0.92f,
            heroClass = selectedClass,
            dna = dna,
            ascension = null,
            timeSec = timeSec,
            lungeX = heroLunge,
            hitFlash = false,
            guarding = activeStyle == BattleAnimationStyle.GUARD_STANCE,
            koAlpha = 1f
        )
        drawEnemyBattleSprite(
            center = dummyCenter,
            spriteScale = 0.88f,
            foeName = "Training Dummy",
            isBoss = false,
            isArena = false,
            isTrainingDummy = true,
            phaseTwo = false,
            timeSec = timeSec,
            lungeX = 0f,
            hitFlash = dummyHit,
            koAlpha = 1f
        )
        drawBattleVfx(
            style = activeStyle,
            progress = progress,
            heroPos = heroCenter,
            companionPos = companionCenter,
            enemyPos = dummyCenter,
            accentColor = dna.primaryAccent
        )
    }
}

private fun difficultyColor(difficulty: ClassDifficulty): Color = when (difficulty) {
    ClassDifficulty.EASY -> EmeraldSage
    ClassDifficulty.MEDIUM -> GuildGold
    ClassDifficulty.HARD -> EmberCoral
}

@Composable
internal fun DestinyStudioTab(
    heroName: String,
    startingStageRoll: StartingStageRoll,
    suggestedName: String,
    isGuest: Boolean,
    onNameChange: (String) -> Unit,
    onRerollStage: () -> Unit,
    onGoogleSignIn: (() -> Unit)?
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        StudioSectionLabel("Hero Name & Identity")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = heroName,
                onValueChange = { if (it.length <= 24) onNameChange(it) },
                label = { Text("Hero Name") },
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .testTag("hero_name_input")
            )
            OutlinedButton(
                onClick = {
                    val pool = HeroIdentityCatalog.sampleNames.filter { it != heroName }
                    onNameChange(pool.ifEmpty { HeroIdentityCatalog.sampleNames }.random())
                },
                modifier = Modifier
                    .height(54.dp)
                    .testTag("random_hero_name_button")
            ) {
                Icon(Icons.Rounded.Casino, contentDescription = "Random hero name", tint = GuildGold)
            }
        }

        if (isGuest && onGoogleSignIn != null) {
            Surface(
                color = ObsidianSurface,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, ObsidianOutline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Local Save Active", style = MaterialTheme.typography.labelMedium, color = AetherCyan)
                    TextButton(
                        onClick = onGoogleSignIn,
                        modifier = Modifier.testTag("hero_creation_google_sync_button")
                    ) {
                        Text("Link Google", color = GuildGold)
                    }
                }
            }
        } else if (!isGuest && suggestedName.isNotBlank()) {
            Text("Cloud Profile: $suggestedName", style = MaterialTheme.typography.labelMedium, color = EmeraldSage)
        }

        StudioSectionLabel("Rolled Starting Stage Destiny")
        Card(
            colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
            border = BorderStroke(1.6.dp, GuildGold),
            shape = RoundedCornerShape(18.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(startingStageRoll.affinity.label, style = MaterialTheme.typography.titleMedium, color = GuildGold)
                        Text("F • Low → E • Peak starting tier", style = MaterialTheme.typography.labelSmall, color = EmeraldSage)
                    }
                    StageRatingBadge(rating = startingStageRoll.rating)
                }
                Text(
                    text = startingStageRoll.affinity.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedButton(
                    onClick = onRerollStage,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("reroll_starting_stage_button")
                ) {
                    Icon(Icons.Rounded.Casino, contentDescription = null, modifier = Modifier.size(18.dp), tint = GuildGold)
                    Spacer(Modifier.width(8.dp))
                    Text("Re-Roll Starting Stage", color = GuildGold)
                }
            }
        }

        // Dynamic Random Saga teaser banner
        Card(
            colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
            border = BorderStroke(1.dp, AmethystArcane.copy(alpha = 0.7f)),
            shape = RoundedCornerShape(18.dp)
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = AmethystArcane, modifier = Modifier.size(28.dp))
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("Unique Saga Every New Game", style = MaterialTheme.typography.titleSmall, color = AmethystArcane)
                    Text(
                        "Face randomized cosmic rifts, supernatural invasions, cultivation realms, plot twists, and found-family bonds shaped uniquely for this hero.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
internal fun SummaryStudioTab(
    heroName: String,
    dna: CharacterAppearanceDna,
    startingStageRoll: StartingStageRoll
) {
    val hc = dna.heroClass
    val rc = dna.race
    val beast = GameWorldCatalog.speciesById(hc.starterSpeciesId)
    Card(
        colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
        border = BorderStroke(1.8.dp, dna.primaryAccent),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${dna.gender.titlePrefix} ${heroName.ifBlank { "Exile" }}",
                        style = MaterialTheme.typography.titleLarge,
                        color = GuildGold
                    )
                    Text(
                        text = "${rc.displayName} ${hc.displayName} • ${dna.cloakStyle.label}",
                        style = MaterialTheme.typography.bodySmall,
                        color = AetherCyan
                    )
                }
                StageRatingBadge(rating = startingStageRoll.rating)
            }

            StatBarRow("HP", hc.baseHp + rc.hpBonus, 200, EmeraldSage)
            StatBarRow("ATK", hc.baseAtk + rc.atkBonus, 30, EmberCoral)
            StatBarRow("MAG", hc.baseMag + rc.magBonus, 32, AetherCyan)
            StatBarRow("DEF", hc.baseDef + rc.defBonus, 30, GuildGold)
            StatBarRow("SPD", hc.baseSpd + rc.spdBonus, 28, AmethystArcane)

            Text("Signature Finisher: ${dna.signatureFinisherTitle}", style = MaterialTheme.typography.labelMedium, color = AmethystArcane)
            Text("Starter Companion: ${beast.archetypeName} (${beast.element.displayName})", style = MaterialTheme.typography.labelMedium, color = EmeraldSage)
            Text("Look: ${dna.uniqueLookSummary}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
internal fun StudioSectionLabel(text: String) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
        color = AetherCyan
    )
}

@Composable
private fun ColorSwatchRow(
    colors: List<Color>,
    selectedIndex: Int,
    tagPrefix: String,
    onSelect: (Int) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        colors.forEachIndexed { idx, color ->
            val selected = idx == selectedIndex
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(color)
                    .border(
                        width = if (selected) 3.dp else 1.5.dp,
                        color = if (selected) Color.White else Color.Black.copy(alpha = 0.5f),
                        shape = CircleShape
                    )
                    .clickable { onSelect(idx) }
                    .testTag("${tagPrefix}_$idx"),
                contentAlignment = Alignment.Center
            ) {
                if (selected) {
                    Icon(Icons.Rounded.Check, contentDescription = "Selected color", tint = Color(0xFF080A19), modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun StudioSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    readout: String,
    onValueChange: (Float) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White)
            Text(readout, style = MaterialTheme.typography.labelSmall, color = GuildGold)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = GuildGold,
                activeTrackColor = AetherCyan
            )
        )
    }
}

@Composable
private fun StatBarRow(label: String, value: Int, maxValue: Int, color: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = color, modifier = Modifier.width(34.dp))
        LinearProgressIndicator(
            progress = { (value.toFloat() / maxValue.toFloat()).coerceIn(0.05f, 1f) },
            color = color,
            trackColor = ObsidianBg,
            modifier = Modifier
                .weight(1f)
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
        )
        Text("$value", style = MaterialTheme.typography.labelSmall, color = Color.White, modifier = Modifier.width(30.dp))
    }
}
