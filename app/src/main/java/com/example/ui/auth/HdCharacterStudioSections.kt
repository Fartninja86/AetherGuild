package com.example.ui.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Hd
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.HdTextureRuntimeCache
import com.example.data.LocalUseDownloadedHdTextures
import com.example.model.ArmorTextureFinish
import com.example.model.BodyBuildOption
import com.example.model.CharacterAppearanceCustom
import com.example.model.HairStyleOption
import com.example.model.HeroAuraPreset
import com.example.model.HeroGender
import com.example.model.HeroIdentityCatalog
import com.example.model.HeroOrnamentStyle
import com.example.model.HeroRace
import com.example.model.HeroVoiceArchetype
import com.example.model.StudioLightingMood
import com.example.ui.theme.AetherCyan
import com.example.ui.theme.AmethystArcane
import com.example.ui.theme.EmberCoral
import com.example.ui.theme.GuildGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh
import kotlin.math.roundToInt

/**
 * Renders the HD studio backdrop behind the pinned hero showcase portrait.
 * Automatically falls back to a crisp lightweight obsidian gradient when
 * HD textures are disabled or when Android Lite mode is engaged.
 */
@Composable
internal fun HdStudioShowcaseBackdrop(
    mood: StudioLightingMood,
    hdEnabled: Boolean,
    lowGraphicsMode: Boolean,
    modifier: Modifier = Modifier
) {
    val useHd = hdEnabled && !lowGraphicsMode && mood.backdropResId != null
    val isPreview = LocalInspectionMode.current
    val useDownloadedHd = LocalUseDownloadedHdTextures.current
    val context = LocalContext.current
    Box(modifier = modifier) {
        if (useHd && mood.backdropResId != null) {
            if (isPreview) {
                Image(
                    painter = painterResource(id = mood.backdropResId),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().alpha(0.55f)
                )
            } else {
                val hdFile = if (useDownloadedHd) {
                    HdTextureRuntimeCache.resolveCachedFile(context, mood.backdropResId)
                } else null
                AsyncImage(
                    model = hdFile ?: mood.backdropResId,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().alpha(0.55f)
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                ObsidianBg.copy(alpha = 0.60f),
                                Color(mood.tintHex).copy(alpha = 0.28f),
                                ObsidianBg.copy(alpha = 0.88f)
                            )
                        )
                    )
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF0E1328),
                                Color(0xFF0A0D1C),
                                Color(0xFF131830)
                            )
                        )
                    )
            )
        }
    }
}

/**
 * Subtle brushed-metal / damask rune micro-texture overlay layered around the
 * portrait frame when HD Armor Finish is active and Lite mode is off.
 */
@Composable
internal fun HdArmorTextureOverlay(
    armorFinish: ArmorTextureFinish,
    hdEnabled: Boolean,
    lowGraphicsMode: Boolean,
    modifier: Modifier = Modifier
) {
    if (!hdEnabled || lowGraphicsMode || !armorFinish.usesHdOverlay) return
    val isPreview = LocalInspectionMode.current
    val useDownloadedHd = LocalUseDownloadedHdTextures.current
    val context = LocalContext.current
    val tint = Color(armorFinish.tintHex)
    val filter = ColorFilter.tint(tint, BlendMode.Modulate)
    if (isPreview) {
        Image(
            painter = painterResource(id = R.drawable.img_armor_hd_texture_1798541079706),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            colorFilter = filter,
            modifier = modifier.alpha(armorFinish.sheenAlpha * 0.45f)
        )
    } else {
        val hdFile = if (useDownloadedHd) {
            HdTextureRuntimeCache.resolveCachedFile(context, R.drawable.img_armor_hd_texture_1798541079706)
        } else null
        AsyncImage(
            model = hdFile ?: R.drawable.img_armor_hd_texture_1798541079706,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            colorFilter = filter,
            modifier = modifier.alpha(armorFinish.sheenAlpha * 0.45f)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun HdCustomizationPanel(
    selectedRace: HeroRace,
    selectedGender: HeroGender,
    customLook: CharacterAppearanceCustom,
    lowGraphicsMode: Boolean,
    isVoiceSynthesizing: Boolean = false,
    isVoiceSpeaking: Boolean = false,
    voiceStatusError: String? = null,
    onUpdateLook: (CharacterAppearanceCustom) -> Unit,
    onPreviewVoice: (() -> Unit)? = null,
    onStopVoice: (() -> Unit)? = null
) {
    val effectiveHd = customLook.hdTexturesEnabled && !lowGraphicsMode
    val voiceSpec = remember(selectedRace, selectedGender, customLook.voiceArchetype) {
        HeroIdentityCatalog.resolveHeroVoiceSpec(selectedRace, selectedGender, customLook.voiceArchetype)
    }
    val voiceActive = isVoiceSynthesizing || isVoiceSpeaking

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // HD Textures / Lite Toggle Card
        Surface(
            color = if (effectiveHd) ObsidianSurfaceHigh else ObsidianSurface,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.2.dp, if (effectiveHd) GuildGold.copy(alpha = 0.75f) else ObsidianOutline),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("hd_textures_toggle_card")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = if (effectiveHd) Icons.Rounded.Hd else Icons.Rounded.Speed,
                    contentDescription = null,
                    tint = if (effectiveHd) GuildGold else AetherCyan,
                    modifier = Modifier.size(28.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (lowGraphicsMode) "Android Lite Mode Active" else "HD Studio Textures",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (effectiveHd) GuildGold else AetherCyan,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (lowGraphicsMode) {
                            "Simplified gradients engaged for smooth FPS on low-RAM hardware."
                        } else if (customLook.hdTexturesEnabled) {
                            "Painted studio backdrops & brushed-metal armor sheen enabled."
                        } else {
                            "Lite gradient backdrop enabled to save memory and battery."
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = customLook.hdTexturesEnabled && !lowGraphicsMode,
                    enabled = !lowGraphicsMode,
                    onCheckedChange = { onUpdateLook(customLook.copy(hdTexturesEnabled = it)) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = ObsidianBg,
                        checkedTrackColor = GuildGold
                    ),
                    modifier = Modifier.testTag("hd_textures_switch")
                )
            }
        }

        // Lighting Mood Backdrop Selector
        StudioSectionLabel("Studio Lighting & Backdrop")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            StudioLightingMood.entries.forEach { mood ->
                val selected = customLook.lightingMood == mood
                FilterChip(
                    selected = selected,
                    onClick = { onUpdateLook(customLook.copy(lightingMood = mood)) },
                    label = { Text(mood.label, style = MaterialTheme.typography.labelSmall, maxLines = 1) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = GuildGold.copy(alpha = 0.22f),
                        selectedLabelColor = GuildGold
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("lighting_mood_${mood.name.lowercase()}")
                )
            }
        }

        // Armor Material & HD Texture Finish
        StudioSectionLabel("Armor Texture Finish")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            ArmorTextureFinish.entries.forEach { finish ->
                val selected = customLook.armorFinish == finish
                FilterChip(
                    selected = selected,
                    onClick = { onUpdateLook(customLook.copy(armorFinish = finish)) },
                    leadingIcon = {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(Color(finish.tintHex))
                        )
                    },
                    label = { Text(finish.label, style = MaterialTheme.typography.labelSmall, maxLines = 1) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = AetherCyan.copy(alpha = 0.22f),
                        selectedLabelColor = AetherCyan
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("armor_finish_${finish.name.lowercase()}")
                )
            }
        }

        // Hair Style & Hair Color
        StudioSectionLabel("Hair Style")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            HairStyleOption.entries.forEach { style ->
                val selected = customLook.hairStyle == style
                FilterChip(
                    selected = selected,
                    onClick = { onUpdateLook(customLook.copy(hairStyle = style)) },
                    label = { Text(style.label, style = MaterialTheme.typography.labelSmall, maxLines = 1) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = GuildGold.copy(alpha = 0.22f),
                        selectedLabelColor = GuildGold
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("hair_style_${style.name.lowercase()}")
                )
            }
        }

        StudioSectionLabel("Hair Dye")
        HdColorSwatchRow(
            colors = HeroIdentityCatalog.hairColorPalette,
            selectedIndex = customLook.hairColorIndex,
            tagPrefix = "hair_color_swatch",
            onSelect = { onUpdateLook(customLook.copy(hairColorIndex = it)) }
        )

        // Eye Glow Color
        StudioSectionLabel("Eye Glow Resonance")
        HdColorSwatchRow(
            colors = HeroIdentityCatalog.eyeGlowPalette,
            selectedIndex = customLook.eyeGlowIndex,
            tagPrefix = "eye_glow_swatch",
            onSelect = { onUpdateLook(customLook.copy(eyeGlowIndex = it)) }
        )

        // Ornaments & Aura Presets
        StudioSectionLabel("Head Ornament & Regalia")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            HeroOrnamentStyle.entries.forEach { ornament ->
                val selected = customLook.ornamentStyle == ornament
                FilterChip(
                    selected = selected,
                    onClick = { onUpdateLook(customLook.copy(ornamentStyle = ornament)) },
                    label = { Text(ornament.label, style = MaterialTheme.typography.labelSmall, maxLines = 1) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = AmethystArcane.copy(alpha = 0.24f),
                        selectedLabelColor = AmethystArcane
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("ornament_${ornament.name.lowercase()}")
                )
            }
        }

        StudioSectionLabel("Aura Particle Preset")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            HeroAuraPreset.entries.forEach { aura ->
                val selected = customLook.auraPreset == aura
                FilterChip(
                    selected = selected,
                    onClick = { onUpdateLook(customLook.copy(auraPreset = aura)) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = if (selected) GuildGold else AetherCyan
                        )
                    },
                    label = { Text(aura.label, style = MaterialTheme.typography.labelSmall, maxLines = 1) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = GuildGold.copy(alpha = 0.22f),
                        selectedLabelColor = GuildGold
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("aura_preset_${aura.name.lowercase()}")
                )
            }
        }

        // Body Build & Stature Scale
        StudioSectionLabel("Body Build & Stature")
        Card(
            colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
            border = BorderStroke(1.dp, ObsidianOutline),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BodyBuildOption.entries.forEach { build ->
                        val selected = customLook.bodyBuild == build
                        Surface(
                            color = if (selected) GuildGold.copy(alpha = 0.20f) else ObsidianSurfaceHigh,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) GuildGold else ObsidianOutline),
                            onClick = { onUpdateLook(customLook.copy(bodyBuild = build)) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("body_build_${build.name.lowercase()}")
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
                                Text(
                                    text = build.label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = if (selected) GuildGold else Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
                Column {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Stature Scale", style = MaterialTheme.typography.labelMedium, color = Color(0xFFD5DCF0))
                        Text(
                            text = "${(customLook.statureScale * 100f).roundToInt()}%",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = AetherCyan
                        )
                    }
                    Slider(
                        value = customLook.statureScale,
                        onValueChange = { onUpdateLook(customLook.copy(statureScale = it)) },
                        valueRange = 0.88f..1.14f,
                        colors = SliderDefaults.colors(
                            thumbColor = GuildGold,
                            activeTrackColor = AetherCyan
                        ),
                        modifier = Modifier.testTag("stature_scale_slider")
                    )
                }
            }
        }

        // Voice Archetype & Race/Gender Voice Audition
        StudioSectionLabel("Voice Archetype & Battle Cry")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            HeroVoiceArchetype.entries.forEach { voice ->
                val selected = customLook.voiceArchetype == voice
                FilterChip(
                    selected = selected,
                    onClick = { onUpdateLook(customLook.copy(voiceArchetype = voice)) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.RecordVoiceOver,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = if (selected) GuildGold else Color(0xFF9EA8C7)
                        )
                    },
                    label = { Text(voice.label, style = MaterialTheme.typography.labelSmall, maxLines = 1) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = GuildGold.copy(alpha = 0.22f),
                        selectedLabelColor = GuildGold
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("voice_archetype_${voice.name.lowercase()}")
                )
            }
        }
        Surface(
            color = ObsidianSurface,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(if (voiceActive) 1.5.dp else 1.dp, if (voiceActive) GuildGold else ObsidianOutline),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("hero_voice_audition_card")
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.RecordVoiceOver,
                        contentDescription = null,
                        tint = if (voiceActive) GuildGold else AetherCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = voiceSpec.actorLabel,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = GuildGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "\"${voiceSpec.sampleLine}\"",
                            style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                            color = Color(0xFFE3E8F7)
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = when {
                            voiceStatusError != null -> voiceStatusError
                            isVoiceSynthesizing -> "Synthesizing voice clip..."
                            isVoiceSpeaking -> "Playing voice preview..."
                            else -> "Tap Hear Voice to audition"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (voiceStatusError != null) EmberCoral else AetherCyan,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f).padding(end = 8.dp)
                    )
                    Button(
                        onClick = {
                            if (voiceActive && onStopVoice != null) {
                                onStopVoice()
                            } else {
                                onPreviewVoice?.invoke()
                            }
                        },
                        enabled = onPreviewVoice != null,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (voiceActive) EmberCoral else GuildGold,
                            contentColor = ObsidianBg
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("hero_voice_audition_button")
                    ) {
                        if (isVoiceSynthesizing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = ObsidianBg
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Stop", style = MaterialTheme.typography.labelLarge)
                        } else {
                            Icon(
                                imageVector = if (isVoiceSpeaking) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = if (isVoiceSpeaking) "Stop voice audition" else "Hear character voice",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (isVoiceSpeaking) "Stop" else "Hear Voice",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HdColorSwatchRow(
    colors: List<Color>,
    selectedIndex: Int,
    tagPrefix: String,
    onSelect: (Int) -> Unit
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        colors.forEachIndexed { idx, color ->
            val selected = idx == selectedIndex
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable { onSelect(idx) }
                    .testTag("${tagPrefix}_$idx"),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(if (selected) 36.dp else 30.dp)
                        .clip(CircleShape)
                        .background(color)
                        .border(
                            width = if (selected) 2.5.dp else 1.dp,
                            color = if (selected) Color.White else ObsidianOutline,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (selected) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Selected color",
                            tint = if (color.red * 0.299f + color.green * 0.587f + color.blue * 0.114f > 0.6f) Color.Black else Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}
