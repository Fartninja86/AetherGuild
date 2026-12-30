package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AcademyCatalog
import com.example.model.AcademyHouse
import com.example.model.AcademyTeacher
import com.example.model.HeroProfile
import com.example.model.StageRatingCatalog
import com.example.ui.components.DepthCameraPreset
import com.example.ui.components.DepthParallaxStage
import com.example.ui.components.StageRatingBadge
import com.example.ui.theme.AetherCyan
import com.example.ui.theme.EmeraldSage
import com.example.ui.theme.GuildGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh

@Composable
fun AcademySortingScreen(
    hero: HeroProfile,
    animationsEnabled: Boolean = true,
    isTeacherSpeaking: Boolean = false,
    isTeacherVoiceMuted: Boolean = false,
    onSpeakTeacherLine: (String) -> Unit = {},
    onReplayTeacherLine: (String) -> Unit = {},
    onToggleTeacherVoiceMute: (String) -> Unit = {},
    onEnrollAcademy: (AcademyHouse) -> Unit
) {
    val questions = AcademyCatalog.quizQuestions
    var currentIndex by remember { mutableIntStateOf(0) }
    var answers by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var showResult by remember { mutableStateOf(false) }
    var selectedOverride by remember { mutableStateOf<AcademyHouse?>(null) }

    val startRoll = remember(hero.userId, hero.heroName, hero.heroClass, hero.unlockedNodeIds) {
        StageRatingCatalog.resolveStartingStage(hero)
    }
    val matchedAcademy = remember(answers) { AcademyCatalog.scoreQuiz(answers) }
    val chosenAcademy = selectedOverride ?: matchedAcademy

    Scaffold(
        containerColor = ObsidianBg,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        val backdropRes = when {
            showResult -> R.drawable.img_scene_found_family_1798522415170
            currentIndex % 3 == 0 -> R.drawable.img_sphere_grid_nexus_1797831323906
            currentIndex % 3 == 1 -> R.drawable.img_scene_cosmic_rift_1798522414188
            else -> R.drawable.img_sanctuary_grove_1797824845029
        }
        val backdropAccent = if (showResult) Color(chosenAcademy.accentHex) else GuildGold
        val backdropPreset = when {
            showResult -> DepthCameraPreset.CRANE_REVEAL
            currentIndex % 2 == 0 -> DepthCameraPreset.ORBIT_DRIFT
            else -> DepthCameraPreset.DOLLY_PUSH
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(ObsidianBg),
            contentAlignment = Alignment.TopCenter
        ) {
            DepthParallaxStage(
                imageResId = backdropRes,
                contentDescription = null,
                animationsEnabled = animationsEnabled,
                lowGraphicsMode = !animationsEnabled,
                accentColor = backdropAccent,
                secondaryAccent = AetherCyan,
                cameraPreset = backdropPreset,
                baseAlpha = 0.55f,
                showHorizonGrid = !showResult,
                showVolumetricRays = true,
                showDepthParticles = true,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                ObsidianBg.copy(alpha = 0.52f),
                                ObsidianBg.copy(alpha = 0.72f),
                                ObsidianBg.copy(alpha = 0.90f)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .widthIn(max = 620.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.School,
                            contentDescription = null,
                            tint = GuildGold,
                            modifier = Modifier.size(28.dp)
                        )
                        Column {
                            Text(
                                text = "Mandatory Academy Sorting",
                                style = MaterialTheme.typography.titleLarge,
                                color = GuildGold
                            )
                            Text(
                                text = "${hero.heroName} • Main game locked until Graduation",
                                style = MaterialTheme.typography.bodySmall,
                                color = AetherCyan
                            )
                        }
                    }
                    StageRatingBadge(rating = startRoll.rating)
                }

                // Professor Barnaby Quibble intro/reaction
                val teacherMood = if (showResult) AcademyTeacher.PLACEMENT_MOOD else AcademyTeacher.EXAM_INTRO_MOOD
                val teacherSpeech = when {
                    showResult -> chosenAcademy.teacherPlacementRoast
                    currentIndex == 0 && answers.isEmpty() -> AcademyTeacher.EXAM_INTRO_LINE
                    else -> questions[currentIndex].teacherQuip
                }
                LaunchedEffect(teacherSpeech) {
                    onSpeakTeacherLine(teacherSpeech)
                }
                AcademyTeacherDialogCard(
                    moodLabel = teacherMood,
                    speech = teacherSpeech,
                    accentColor = if (showResult) Color(chosenAcademy.accentHex) else GuildGold,
                    isSpeaking = isTeacherSpeaking,
                    isVoiceMuted = isTeacherVoiceMuted,
                    animationsEnabled = animationsEnabled,
                    onReplayVoice = { onReplayTeacherLine(teacherSpeech) },
                    onToggleVoiceMute = { onToggleTeacherVoiceMute(teacherSpeech) }
                )

                // Progress bar
                val progress = if (showResult) 1f else (currentIndex + 1).toFloat() / questions.size.toFloat()
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (showResult) "Placement Ready" else "Question ${currentIndex + 1} of ${questions.size}",
                            style = MaterialTheme.typography.labelSmall,
                            color = GuildGold
                        )
                        Text(
                            text = "No Skipping — Quibble's Orders",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = if (showResult) EmeraldSage else GuildGold,
                        trackColor = ObsidianSurfaceHigh
                    )
                }

                val quizBody: @Composable (Int) -> Unit = { idx ->
                    if (!showResult) {
                        val question = questions[idx]
                        val currentPickedId = answers[question.id]

                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                                border = BorderStroke(1.5.dp, GuildGold.copy(alpha = 0.7f)),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Text(
                                    text = question.prompt,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }

                            question.options.forEach { option ->
                                val isSelected = currentPickedId == option.id
                                Card(
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isSelected) ObsidianSurfaceHigh else ObsidianSurface
                                    ),
                                    border = BorderStroke(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) GuildGold else ObsidianOutline
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            answers = answers + (question.id to option.id)
                                            if (currentIndex < questions.lastIndex) {
                                                currentIndex += 1
                                            } else {
                                                showResult = true
                                            }
                                        }
                                        .testTag("academy_option_${option.id}")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                            Text(
                                                text = option.label,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = if (isSelected) GuildGold else MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = option.detail,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        if (isSelected) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = "Selected",
                                                tint = GuildGold,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                OutlinedButton(
                                    onClick = { if (currentIndex > 0) currentIndex -= 1 },
                                    enabled = currentIndex > 0,
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("academy_prev_button")
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Back")
                                }
                                if (currentPickedId != null) {
                                    Button(
                                        onClick = {
                                            if (currentIndex < questions.lastIndex) currentIndex += 1 else showResult = true
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = GuildGold, contentColor = ObsidianBg),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("academy_next_button")
                                    ) {
                                        Text(if (currentIndex < questions.lastIndex) "Next" else "See Placement")
                                    }
                                }
                            }
                        }
                    } else {
                        val accent = Color(chosenAcademy.accentHex)
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                                border = BorderStroke(2.dp, accent),
                                shape = RoundedCornerShape(18.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = if (chosenAcademy == matchedAcademy) "Recommended Match" else "Selected Academy",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = accent
                                        )
                                        Surface(
                                            color = accent.copy(alpha = 0.16f),
                                            shape = RoundedCornerShape(8.dp),
                                            border = BorderStroke(1.dp, accent)
                                        ) {
                                            Text(
                                                text = chosenAcademy.recommendedProfession.displayName,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = accent,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = chosenAcademy.displayName,
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = GuildGold
                                    )
                                    Text(
                                        text = "\"${chosenAcademy.motto}\"",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = AetherCyan
                                    )
                                    Text(
                                        text = chosenAcademy.focusSummary,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Headmaster: ${chosenAcademy.headmasterName}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Surface(
                                        color = ObsidianSurfaceHigh,
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "Academy Bonus: +${chosenAcademy.bonusHp} HP • +${chosenAcademy.bonusAtk} ATK • +${chosenAcademy.bonusMag} MAG • +${chosenAcademy.bonusDef} DEF • +${chosenAcademy.bonusSpd} SPD • +${chosenAcademy.starterBonusGold}G",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = EmeraldSage,
                                            modifier = Modifier.padding(10.dp)
                                        )
                                    }
                                }
                            }

                            Text(
                                text = "Or pick another Academy:",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AcademyHouse.entries.forEach { house ->
                                    val isChosen = house == chosenAcademy
                                    val hAccent = Color(house.accentHex)
                                    val icon = when (house) {
                                        AcademyHouse.SOLARIS_VANGUARD -> Icons.Rounded.Shield
                                        AcademyHouse.AETHER_LYCEUM -> Icons.Rounded.AutoAwesome
                                        AcademyHouse.VERDANT_COLLEGIUM -> Icons.Rounded.Eco
                                    }
                                    Surface(
                                        color = if (isChosen) ObsidianSurfaceHigh else ObsidianSurface,
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(if (isChosen) 2.dp else 1.dp, if (isChosen) hAccent else ObsidianOutline),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(64.dp)
                                            .clickable { selectedOverride = house }
                                            .testTag("academy_pick_${house.id}")
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(6.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Icon(icon, contentDescription = house.shortName, tint = hAccent, modifier = Modifier.size(18.dp))
                                            Text(
                                                text = house.shortName.substringBefore(" "),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (isChosen) hAccent else MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }

                            Button(
                                onClick = { onEnrollAcademy(chosenAcademy) },
                                colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = ObsidianBg),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .testTag("academy_enroll_button")
                            ) {
                                Icon(Icons.Rounded.School, contentDescription = null, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Enroll in ${chosenAcademy.shortName} & Begin Bootcamp",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }

                            OutlinedButton(
                                onClick = {
                                    showResult = false
                                    currentIndex = 0
                                    selectedOverride = null
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("academy_retake_quiz_button")
                            ) {
                                Text("Retake Entrance Questions")
                            }
                        }
                    }
                }

                if (animationsEnabled) {
                    AnimatedContent(
                        targetState = if (showResult) -1 else currentIndex,
                        label = "academy_quiz_step"
                    ) { targetIdx ->
                        quizBody(targetIdx.coerceAtLeast(0))
                    }
                } else {
                    quizBody(currentIndex)
                }
            }
        }
    }
}
