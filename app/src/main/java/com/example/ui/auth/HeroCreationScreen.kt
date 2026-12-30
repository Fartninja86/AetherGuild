package com.example.ui.auth

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.CharacterAppearanceCustom
import com.example.model.HeroClass
import com.example.model.HeroGender
import com.example.model.HeroIdentityCatalog
import com.example.model.HeroRace
import com.example.model.HeroVoiceArchetype
import com.example.model.StageRatingCatalog
import com.example.model.StartingStageRoll
import com.example.ui.components.HeroPortraitAvatarFromDna
import com.example.ui.theme.AetherCyan
import com.example.ui.theme.AmethystArcane
import com.example.ui.theme.GuildGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh

private enum class StudioStep(val label: String, val icon: ImageVector) {
    LOOK("Look", Icons.Rounded.Face),
    CLASS("Class", Icons.Rounded.Shield),
    DESTINY("Destiny", Icons.Rounded.AutoAwesome),
    READY("Ready", Icons.Rounded.CheckCircle)
}

/**
 * Polished visual RPG Character Creation Studio with a pinned live portrait showcase,
 * direct visual appearance customization (race, gender, cloak trim, color swatches, marks,
 * frame crest, lighting sliders), class stat bars, destiny roll, and Back-to-Title support.
 */
@Composable
fun HeroCreationScreen(
    isBusy: Boolean,
    statusMessage: String?,
    errorMessage: String?,
    suggestedName: String = "",
    isGuest: Boolean = true,
    lowGraphicsMode: Boolean = false,
    isVoiceSynthesizing: Boolean = false,
    isVoiceSpeaking: Boolean = false,
    voiceStatusError: String? = null,
    onPreviewHeroVoice: ((HeroRace, HeroGender, HeroVoiceArchetype) -> Unit)? = null,
    onStopHeroVoice: (() -> Unit)? = null,
    onBackToTitle: (() -> Unit)? = null,
    onGoogleSignIn: (() -> Unit)? = null,
    onCreateHero: (
        heroName: String,
        heroClass: HeroClass,
        race: HeroRace,
        gender: HeroGender,
        seedCode: String,
        startingStageRoll: StartingStageRoll,
        customAppearance: CharacterAppearanceCustom
    ) -> Unit
) {
    BackHandler(enabled = onBackToTitle != null) {
        onStopHeroVoice?.invoke()
        onBackToTitle?.invoke()
    }

    var activeStep by remember { mutableStateOf(StudioStep.LOOK) }
    var heroName by remember(suggestedName) {
        mutableStateOf(suggestedName.trim().ifBlank { "Aldric" }.take(24))
    }
    var selectedClass by remember { mutableStateOf(HeroClass.AETHERBLADE) }
    var selectedRace by remember { mutableStateOf(HeroRace.HUMAN) }
    var selectedGender by remember { mutableStateOf(HeroGender.MALE) }
    var uniqueSeed by remember { mutableStateOf(HeroIdentityCatalog.generateUniqueSeedCode(heroName)) }
    var customLook by remember {
        mutableStateOf(HeroIdentityCatalog.customFromSeed(uniqueSeed, selectedRace, selectedGender, selectedClass, heroName))
    }
    var startingStageRoll by remember { mutableStateOf(StageRatingCatalog.rollStartingStage()) }
    var showLiveFigure by remember { mutableStateOf(true) }

    val previewDna = remember(uniqueSeed, selectedRace, selectedGender, selectedClass, heroName, customLook) {
        HeroIdentityCatalog.resolveDnaFromParts(
            seedCode = uniqueSeed,
            race = selectedRace,
            gender = selectedGender,
            heroClass = selectedClass,
            heroName = heroName,
            custom = customLook
        )
    }

    val stageAuraBrush = remember(previewDna.primaryAccent, previewDna.secondaryAccent) {
        Brush.radialGradient(
            colors = listOf(
                previewDna.primaryAccent.copy(alpha = 0.28f),
                previewDna.secondaryAccent.copy(alpha = 0.14f),
                Color.Transparent
            )
        )
    }

    Scaffold(
        containerColor = ObsidianBg,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Brush.verticalGradient(listOf(Color(0xFF0A0D1D), ObsidianBg)))
                .testTag("hero_creation_studio"),
            contentAlignment = Alignment.TopCenter
        ) {
            val isLandscapeWide = maxWidth >= 660.dp && maxWidth > maxHeight

            val headerBar: @Composable () -> Unit = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f).padding(end = 8.dp)
                    ) {
                        if (onBackToTitle != null) {
                            IconButton(
                                onClick = {
                                    onStopHeroVoice?.invoke()
                                    onBackToTitle()
                                },
                                modifier = Modifier.testTag("studio_back_to_title")
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to title screen", tint = GuildGold)
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "CHARACTER STUDIO",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = GuildGold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Craft your hero before entering Oakhaven",
                                style = MaterialTheme.typography.labelSmall,
                                color = AetherCyan,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            val newSeed = HeroIdentityCatalog.generateUniqueSeedCode(heroName + System.nanoTime())
                            uniqueSeed = newSeed
                            customLook = HeroIdentityCatalog.customFromSeed(newSeed, selectedRace, selectedGender, selectedClass, heroName)
                        },
                        border = BorderStroke(1.dp, previewDna.primaryAccent.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("shuffle_unique_look_button")
                    ) {
                        Icon(Icons.Rounded.Casino, contentDescription = "Randomize hero look", modifier = Modifier.size(16.dp), tint = GuildGold)
                        Spacer(Modifier.width(4.dp))
                        Text("Random", style = MaterialTheme.typography.labelSmall, color = GuildGold, maxLines = 1)
                    }
                }
            }

            val showcaseStage: @Composable (Modifier) -> Unit = { mod ->
                val effectiveHd = customLook.hdTexturesEnabled && !lowGraphicsMode
                val stageHeight = when {
                    isLandscapeWide -> 186.dp
                    maxHeight < 640.dp -> 152.dp
                    else -> 204.dp
                }
                Surface(
                    color = Color(0xCC0D1124),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.5.dp, previewDna.primaryAccent.copy(alpha = 0.85f)),
                    modifier = mod
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(stageHeight)
                    ) {
                        HdStudioShowcaseBackdrop(
                            mood = customLook.lightingMood,
                            hdEnabled = customLook.hdTexturesEnabled,
                            lowGraphicsMode = lowGraphicsMode,
                            modifier = Modifier.matchParentSize()
                        )
                        HdArmorTextureOverlay(
                            armorFinish = customLook.armorFinish,
                            hdEnabled = customLook.hdTexturesEnabled,
                            lowGraphicsMode = lowGraphicsMode,
                            modifier = Modifier.matchParentSize()
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(stageAuraBrush)
                        )

                        if (showLiveFigure) {
                            HeroLivePreviewCanvas(
                                dna = previewDna,
                                lowGraphicsMode = lowGraphicsMode,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(top = 4.dp, bottom = 32.dp)
                                    .testTag("hero_live_preview_canvas")
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(bottom = 32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                HeroPortraitAvatarFromDna(
                                    dna = previewDna,
                                    size = if (isLandscapeWide) 126.dp else 132.dp,
                                    lowGraphicsMode = lowGraphicsMode,
                                    showBadges = true
                                )
                            }
                        }

                        // Top-start identity badge
                        Column(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(start = 12.dp, top = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    color = if (effectiveHd) GuildGold.copy(alpha = 0.24f) else AetherCyan.copy(alpha = 0.20f),
                                    shape = RoundedCornerShape(6.dp),
                                    border = BorderStroke(
                                        1.dp,
                                        if (effectiveHd) GuildGold.copy(alpha = 0.85f) else AetherCyan.copy(alpha = 0.7f)
                                    )
                                ) {
                                    Text(
                                        text = if (effectiveHd) "HD" else "LITE",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (effectiveHd) GuildGold else AetherCyan,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                                Surface(
                                    color = Color(0xAA0A0E1E),
                                    shape = RoundedCornerShape(6.dp),
                                    border = BorderStroke(1.dp, previewDna.secondaryAccent.copy(alpha = 0.65f))
                                ) {
                                    Text(
                                        text = "${selectedGender.displayName} ${selectedRace.displayName.substringAfterLast(" ")}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }

                        // Top-end Live / Art toggle pill (48dp touch target)
                        Surface(
                            color = Color(0xCC0A0E1E),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, previewDna.primaryAccent.copy(alpha = 0.75f)),
                            onClick = { showLiveFigure = !showLiveFigure },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(end = 8.dp, top = 4.dp)
                                .height(48.dp)
                                .testTag("preview_mode_toggle")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = if (showLiveFigure) Icons.Rounded.Person else Icons.Rounded.Image,
                                    contentDescription = if (showLiveFigure) "Showing live hero figure. Tap for art card." else "Showing art card. Tap for live hero figure.",
                                    tint = GuildGold,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (showLiveFigure) "Live" else "Art",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = GuildGold,
                                    maxLines = 1
                                )
                            }
                        }

                        // Bottom translucent hero info bar
                        Surface(
                            color = Color(0xC8090C1A),
                            shape = RoundedCornerShape(bottomStart = 19.dp, bottomEnd = 19.dp),
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = heroName.ifBlank { "Exile" },
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = GuildGold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${selectedClass.displayName} • ${customLook.bodyBuild.label} • ${customLook.armorFinish.label}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFD5DCF0),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = customLook.hairStyle.label,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                                    color = AetherCyan,
                                    maxLines = 1,
                                    modifier = Modifier.padding(start = 8.dp)
                                )
                            }
                        }
                    }
                }
            }

            val stepTabsRow: @Composable (Modifier) -> Unit = { mod ->
                Row(
                    modifier = mod,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    StudioStep.entries.forEach { step ->
                        val selected = activeStep == step
                        Surface(
                            color = if (selected) GuildGold.copy(alpha = 0.20f) else ObsidianSurface,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) GuildGold else ObsidianOutline),
                            onClick = { activeStep = step },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("studio_tab_${step.name.lowercase()}")
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = step.icon,
                                    contentDescription = step.label,
                                    tint = if (selected) GuildGold else Color(0xFF9EA8C7),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = step.label,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium),
                                    color = if (selected) GuildGold else Color(0xFFBCC4DC),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            val activeTabContent: @Composable (Modifier) -> Unit = { mod ->
                Column(
                    modifier = mod
                        .verticalScroll(rememberScrollState())
                ) {
                    AnimatedContent(
                        targetState = activeStep,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "studio_tab_switch"
                    ) { step ->
                        when (step) {
                            StudioStep.LOOK -> AppearanceStudioTab(
                                selectedGender = selectedGender,
                                selectedRace = selectedRace,
                                customLook = customLook,
                                lowGraphicsMode = lowGraphicsMode,
                                isVoiceSynthesizing = isVoiceSynthesizing,
                                isVoiceSpeaking = isVoiceSpeaking,
                                voiceStatusError = voiceStatusError,
                                onSelectGender = { gender ->
                                    selectedGender = gender
                                    onPreviewHeroVoice?.invoke(selectedRace, gender, customLook.voiceArchetype)
                                },
                                onSelectRace = { race ->
                                    selectedRace = race
                                    onPreviewHeroVoice?.invoke(race, selectedGender, customLook.voiceArchetype)
                                },
                                onUpdateLook = { updated ->
                                    val voiceChanged = updated.voiceArchetype != customLook.voiceArchetype
                                    customLook = updated
                                    if (voiceChanged) {
                                        onPreviewHeroVoice?.invoke(selectedRace, selectedGender, updated.voiceArchetype)
                                    }
                                },
                                onPreviewVoice = {
                                    onPreviewHeroVoice?.invoke(selectedRace, selectedGender, customLook.voiceArchetype)
                                },
                                onStopVoice = onStopHeroVoice
                            )
                            StudioStep.CLASS -> ClassStudioTab(
                                selectedClass = selectedClass,
                                selectedRace = selectedRace,
                                dna = previewDna,
                                lowGraphicsMode = lowGraphicsMode,
                                onSelectClass = { selectedClass = it }
                            )
                            StudioStep.DESTINY -> DestinyStudioTab(
                                heroName = heroName,
                                startingStageRoll = startingStageRoll,
                                suggestedName = suggestedName,
                                isGuest = isGuest,
                                onNameChange = { heroName = it },
                                onRerollStage = { startingStageRoll = StageRatingCatalog.rollStartingStage(System.nanoTime()) },
                                onGoogleSignIn = onGoogleSignIn
                            )
                            StudioStep.READY -> SummaryStudioTab(
                                heroName = heroName,
                                dna = previewDna,
                                startingStageRoll = startingStageRoll
                            )
                        }
                    }

                    if (errorMessage != null) {
                        Spacer(Modifier.height(10.dp))
                        Text(errorMessage, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    }
                }
            }

            val actionBar: @Composable () -> Unit = {
                Surface(
                    color = ObsidianSurfaceHigh,
                    border = BorderStroke(1.dp, ObsidianOutline),
                    shape = if (isLandscapeWide) RoundedCornerShape(16.dp) else RoundedCornerShape(0.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (activeStep.ordinal > 0) {
                            OutlinedButton(
                                onClick = { activeStep = StudioStep.entries[activeStep.ordinal - 1] },
                                modifier = Modifier
                                    .height(50.dp)
                                    .testTag("studio_prev_step")
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Previous step")
                            }
                        }

                        if (activeStep != StudioStep.READY) {
                            Button(
                                onClick = { activeStep = StudioStep.entries[activeStep.ordinal + 1] },
                                colors = ButtonDefaults.buttonColors(containerColor = GuildGold, contentColor = ObsidianBg),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("studio_next_step")
                            ) {
                                Text(
                                    text = "Next: ${StudioStep.entries[activeStep.ordinal + 1].label}",
                                    style = MaterialTheme.typography.labelLarge
                                )
                                Spacer(Modifier.width(6.dp))
                                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                            }
                        } else {
                            Button(
                                onClick = {
                                    onStopHeroVoice?.invoke()
                                    onCreateHero(
                                        heroName.trim().ifBlank { "Aldric" },
                                        selectedClass,
                                        selectedRace,
                                        selectedGender,
                                        uniqueSeed,
                                        startingStageRoll,
                                        customLook
                                    )
                                },
                                enabled = !isBusy && heroName.isNotBlank(),
                                colors = ButtonDefaults.buttonColors(containerColor = GuildGold, contentColor = ObsidianBg),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp)
                                    .testTag("create_hero_button")
                            ) {
                                if (isBusy) {
                                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = ObsidianBg, strokeWidth = 2.dp)
                                    Spacer(Modifier.width(8.dp))
                                    Text(statusMessage ?: "Awakening...")
                                } else {
                                    Text("BEGIN JOURNEY", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                }
                            }
                        }
                    }
                }
            }

            if (isLandscapeWide) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 1040.dp)
                        .fillMaxSize()
                ) {
                    headerBar()
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(0.85f)
                                .fillMaxHeight()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            showcaseStage(Modifier.fillMaxWidth())
                            stepTabsRow(Modifier.fillMaxWidth())
                            actionBar()
                        }
                        activeTabContent(
                            Modifier
                                .weight(1.25f)
                                .fillMaxHeight()
                                .padding(horizontal = 4.dp)
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxSize()
                ) {
                    headerBar()
                    showcaseStage(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    )
                    Spacer(Modifier.height(10.dp))
                    stepTabsRow(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    )
                    activeTabContent(
                        Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    )
                    actionBar()
                }
            }
        }
    }
}
