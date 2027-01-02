package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import com.example.audio.AmbientAudioState
import com.example.audio.AmbientMusicZone
import com.example.audio.SoundEffectKind
import com.example.data.ActiveBeastErrand
import com.example.data.AiRivalIntro
import com.example.data.EndgameProgressionState
import com.example.model.AcademyCatalog
import com.example.model.AcademyGraduationPrize
import com.example.model.AcademyPaceTier
import com.example.model.AcademyTeacher
import com.example.model.AcademyTeacherReaction
import com.example.model.AcademyTutorialStatus
import com.example.model.AcademyTutorialStep
import com.example.model.AetherCreature
import com.example.model.ArenaRivalTemplate
import com.example.model.AscensionClass
import com.example.model.CraftRecipe
import com.example.model.DungeonPuzzle
import com.example.model.DungeonRoom
import com.example.model.DungeonRunState
import com.example.model.GameWorldCatalog
import com.example.model.HeroProfile
import com.example.model.HiddenDungeonTemplate
import com.example.model.ProfessionType
import com.example.model.QuestDungeonTemplate
import com.example.model.SanctuaryErrandTemplate
import com.example.model.SkillUpgradeOption
import com.example.model.SphereNode
import com.example.model.StageRatingCatalog
import com.example.ui.theme.AetherCyan
import com.example.ui.theme.EmeraldSage
import com.example.ui.theme.GuildGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh

/**
 * Full-screen forced Academy Campus & Practical Labs screen hosted by Professor Barnaby Quibble.
 * Locks the player out of the main Town/Guild hub until all 6 tutorial quests are cleared and
 * the player claims their personalized development-based Graduation Prize.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AcademyTutorialScreen(
    hero: HeroProfile,
    creatures: List<AetherCreature>,
    activeCreature: AetherCreature?,
    activeDungeon: DungeonRunState?,
    rivalIntros: Map<String, AiRivalIntro>,
    aiBusy: Boolean,
    flavorLoadingRoomIds: Set<String>,
    endgameState: EndgameProgressionState,
    audioState: AmbientAudioState,
    animationsEnabled: Boolean,
    lowGraphicsMode: Boolean,
    snackbarHostState: SnackbarHostState,
    onToggleZoneMute: (AmbientMusicZone) -> Unit,
    onPlayPuzzleSfx: (SoundEffectKind) -> Unit,
    // Professor Quibble voice & speed reactions
    lastTeacherReaction: AcademyTeacherReaction? = null,
    isTeacherSpeaking: Boolean = false,
    isTeacherVoiceMuted: Boolean = false,
    onSpeakTeacherLine: (String, AcademyPaceTier?) -> Unit = { _, _ -> },
    onReplayTeacherLine: (String, AcademyPaceTier?) -> Unit = { _, _ -> },
    onToggleTeacherVoiceMute: (String, AcademyPaceTier?) -> Unit = { _, _ -> },
    onLabEntered: (AcademyTutorialStep) -> Unit = {},
    // Tutorial actions
    onCompleteUiTour: () -> Unit,
    onGrantEmergencyTreatStipend: () -> Unit,
    onClaimPrizeAndGraduate: (AcademyGraduationPrize) -> Unit,
    // Profession lab actions
    onCompleteWatchMaster: (MasterMiniGameResult) -> Unit,
    onTrainWithTrainer: (ProfessionType) -> Unit,
    onCraftRecipe: (CraftRecipe) -> Unit,
    // Sphere Grid lab actions
    onConvertAp: () -> Unit,
    onSynthesizeSphere: (String) -> Unit,
    onMoveToNode: (SphereNode) -> Unit,
    onUnlockActiveNode: () -> Unit,
    onUnlockSkillUpgrade: (SkillUpgradeOption) -> Unit,
    onAscendClass: (AscensionClass) -> Unit,
    // Dungeon lab actions
    onStartAcademyDungeon: () -> Unit,
    onEnterEndlessSpire: (Boolean) -> Unit,
    onEnterHiddenDungeon: (HiddenDungeonTemplate) -> Unit,
    onEnterQuestDungeon: (QuestDungeonTemplate) -> Unit,
    onReturnToHub: () -> Unit,
    onMoveToRoom: (String) -> Unit,
    onUpdatePuzzle: (String, DungeonPuzzle) -> Unit,
    onClaimTreasure: (String) -> Unit,
    onClearShrine: (String) -> Unit,
    onBondWildCreature: (String) -> Unit,
    onStartDungeonCombat: (DungeonRoom) -> Unit,
    // Beasts lab actions
    onSetActiveCreature: (String) -> Unit,
    onBondWithCreature: (AetherCreature) -> Unit,
    onSummonCreature: () -> Unit,
    onEvolveCreature: (AetherCreature) -> Unit,
    onStartErrand: (AetherCreature, SanctuaryErrandTemplate) -> Unit,
    onClaimErrand: (ActiveBeastErrand) -> Unit,
    onMergeCreatures: (AetherCreature, AetherCreature) -> Unit,
    // Arena lab actions
    onScoutRival: (ArenaRivalTemplate) -> Unit,
    onStartArenaDuel: (ArenaRivalTemplate) -> Unit
) {
    val status: AcademyTutorialStatus = remember(hero.unlockedNodeIds) {
        AcademyCatalog.tutorialStatus(hero)
    }
    val academy = status.academy ?: return
    val accent = Color(academy.accentHex)
    var activeLab by remember { mutableStateOf<AcademyTutorialStep?>(null) }

    LaunchedEffect(status.completedSteps, activeLab) {
        val lab = activeLab
        if (lab != null && status.completedSteps.contains(lab)) {
            activeLab = null
        }
    }

    BackHandler(enabled = activeLab != null) {
        activeLab = null
    }

    val graduationPrize = remember(
        hero.blacksmithXp,
        hero.alchemyXp,
        hero.runeXp,
        hero.tamingXp,
        hero.heroClass,
        hero.weaponTier,
        hero.charmTier,
        hero.unlockedNodeIds,
        creatures
    ) {
        AcademyCatalog.computeGraduationPrize(hero, creatures)
    }

    Scaffold(
        containerColor = ObsidianBg,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = ObsidianSurface,
                    contentColor = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    ) { innerPadding ->
        val lab = activeLab
        if (lab == null) {
            // === FORCED ACADEMY CAMPUS HUB ===
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(Brush.verticalGradient(listOf(ObsidianBg, ObsidianSurface))),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 640.dp)
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Campus Top Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                Icons.Rounded.School,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(28.dp)
                            )
                            Column {
                                Text(
                                    text = academy.displayName,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = GuildGold
                                )
                                Text(
                                    text = "Mandatory Freshman Bootcamp • Main World Locked",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AetherCyan
                                )
                            }
                        }
                        Surface(
                            color = ObsidianSurfaceHigh,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, if (status.allLessonsDone) EmeraldSage else accent)
                        ) {
                            Text(
                                text = "${status.completedCount}/${status.totalSteps}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (status.allLessonsDone) EmeraldSage else accent,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }

                    // Progress bar
                    LinearProgressIndicator(
                        progress = { status.progressFraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp)),
                        color = if (status.allLessonsDone) EmeraldSage else GuildGold,
                        trackColor = ObsidianSurfaceHigh
                    )

                    // Professor Barnaby Quibble Live Dialogue Card (reacts to your speed!)
                    val nextStep = status.nextStep
                    val latestReaction = lastTeacherReaction?.takeIf { status.completedSteps.contains(it.step) }
                    val campusPace = when {
                        status.allLessonsDone -> status.overallPace
                        latestReaction != null -> latestReaction.pace
                        else -> null
                    }
                    val mood = when {
                        status.allLessonsDone -> campusPace?.moodLabel ?: AcademyTeacher.GRADUATION_READY_MOOD
                        latestReaction != null -> latestReaction.mood
                        nextStep != null -> nextStep.teacherMood
                        else -> AcademyTeacher.PLACEMENT_MOOD
                    }
                    val speech = when {
                        status.allLessonsDone -> AcademyCatalog.overallGraduationSpeech(graduationPrize, status.overallPace)
                        latestReaction != null -> latestReaction.speech
                        status.completedCount == 0 -> AcademyTeacher.CAMPUS_INTRO_LINE
                        nextStep != null -> nextStep.teacherQuip
                        else -> AcademyTeacher.CAMPUS_INTRO_LINE
                    }
                    var quibbleJokeSeed by remember { mutableStateOf(0) }
                    var quibbleJokeText by remember { mutableStateOf<String?>(null) }
                    val displayedMood = if (quibbleJokeText != null) "UNHINGED JOKE • ${academy.shortName.uppercase()}" else mood
                    val displayedSpeech = quibbleJokeText ?: speech
                    LaunchedEffect(speech, campusPace) {
                        if (quibbleJokeText == null) {
                            onSpeakTeacherLine(speech, campusPace)
                        }
                    }
                    AcademyTeacherDialogCard(
                        moodLabel = displayedMood,
                        speech = displayedSpeech,
                        accentColor = when {
                            status.allLessonsDone -> EmeraldSage
                            campusPace != null -> Color(campusPace.accentHex)
                            else -> accent
                        },
                        paceBadge = campusPace,
                        elapsedSeconds = if (!status.allLessonsDone) latestReaction?.elapsedSec else null,
                        isSpeaking = isTeacherSpeaking,
                        isVoiceMuted = isTeacherVoiceMuted,
                        animationsEnabled = animationsEnabled,
                        onReplayVoice = { onReplayTeacherLine(displayedSpeech, campusPace) },
                        onTellJoke = {
                            val joke = AcademyTeacher.unhingedJokeFor(
                                house = academy,
                                pace = campusPace ?: status.overallPace,
                                gold = hero.gold,
                                completedLessons = status.completedCount,
                                variantSeed = quibbleJokeSeed
                            )
                            quibbleJokeSeed += 1
                            quibbleJokeText = joke
                            onReplayTeacherLine(joke, campusPace)
                        },
                        onToggleVoiceMute = { onToggleTeacherVoiceMute(displayedSpeech, campusPace) }
                    )

                    // Personalized Graduation Prize Card when all 6 quests are cleared!
                    if (status.allLessonsDone) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                            border = BorderStroke(2.dp, GuildGold),
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("academy_graduation_prize_card")
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.CardGiftcard,
                                        contentDescription = null,
                                        tint = GuildGold,
                                        modifier = Modifier.size(26.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "PERSONALIZED GRADUATION PRIZE",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = EmeraldSage,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = graduationPrize.title,
                                            style = MaterialTheme.typography.titleLarge,
                                            color = GuildGold
                                        )
                                    }
                                }
                                Text(
                                    text = graduationPrize.reasonTag,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = AetherCyan
                                )
                                Text(
                                    text = "\"${graduationPrize.teacherSpeech}\"",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    graduationPrize.rewardBullets().forEach { bullet ->
                                        Surface(
                                            color = ObsidianSurfaceHigh,
                                            shape = RoundedCornerShape(8.dp),
                                            border = BorderStroke(1.dp, EmeraldSage.copy(alpha = 0.6f))
                                        ) {
                                            Text(
                                                text = bullet,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = EmeraldSage,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                                Button(
                                    onClick = { onClaimPrizeAndGraduate(graduationPrize) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = GuildGold,
                                        contentColor = ObsidianBg
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(54.dp)
                                        .testTag("academy_graduate_button")
                                ) {
                                    Icon(Icons.Rounded.EmojiEvents, contentDescription = null, modifier = Modifier.size(20.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = "Claim Prize & Unlock the Real Game!",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }
                        }
                    }

                    // Mandatory Sequential Quest List
                    Text(
                        text = "Mandatory Academy Quests (${status.completedCount}/${status.totalSteps})",
                        style = MaterialTheme.typography.titleSmall,
                        color = GuildGold
                    )

                    AcademyTutorialStep.entries.forEach { step ->
                        val isDone = status.completedSteps.contains(step)
                        val isUnlocked = status.isStepUnlocked(step)
                        val isCurrent = step == status.nextStep
                        val borderColor = when {
                            isDone -> EmeraldSage
                            isCurrent -> GuildGold
                            else -> ObsidianOutline
                        }
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (isCurrent) ObsidianSurfaceHigh else ObsidianSurface
                            ),
                            border = BorderStroke(if (isCurrent) 2.dp else 1.dp, borderColor),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("academy_quest_card_${step.id}")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = when {
                                                isDone -> Icons.Rounded.CheckCircle
                                                isUnlocked -> Icons.Rounded.PlayArrow
                                                else -> Icons.Rounded.Lock
                                            },
                                            contentDescription = null,
                                            tint = when {
                                                isDone -> EmeraldSage
                                                isCurrent -> GuildGold
                                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                            modifier = Modifier.size(22.dp)
                                        )
                                        Column {
                                            Text(
                                                text = "Quest ${step.order}: ${step.title}",
                                                style = MaterialTheme.typography.titleSmall,
                                                color = when {
                                                    isDone -> EmeraldSage
                                                    isCurrent -> GuildGold
                                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                                }
                                            )
                                            Text(
                                                text = when {
                                                    isDone -> {
                                                        val pace = status.stepPaces[step]
                                                        if (pace != null) "PASSED (${pace.badgeLabel}) — ${step.shortLabel}"
                                                        else "PASSED — ${step.shortLabel}"
                                                    }
                                                    isCurrent -> "ACTIVE NOW"
                                                    else -> "Locked — pass Quest ${step.order - 1} first"
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = when {
                                                    isDone -> status.stepPaces[step]?.let { Color(it.accentHex) } ?: EmeraldSage
                                                    isCurrent -> AetherCyan
                                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                                }
                                            )
                                        }
                                    }
                                }

                                Text(
                                    text = step.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isUnlocked) {
                                        MaterialTheme.colorScheme.onSurface
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )

                                if (isUnlocked) {
                                    Button(
                                        onClick = {
                                            onLabEntered(step)
                                            if (step == AcademyTutorialStep.BEGINNER_DUNGEON && activeDungeon == null) {
                                                onStartAcademyDungeon()
                                            }
                                            activeLab = step
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (isDone) ObsidianSurface else GuildGold,
                                            contentColor = if (isDone) EmeraldSage else ObsidianBg
                                        ),
                                        border = if (isDone) BorderStroke(1.dp, EmeraldSage) else null,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("academy_launch_${step.id}")
                                    ) {
                                        Text(
                                            text = if (isDone) "Revisit ${step.shortLabel} Lab" else step.actionLabel
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                }
            }
        } else {
            // === FOCUSED ACADEMY PRACTICAL LAB (NO MAIN NAV / NO GUILD ACCESS) ===
            val isLabDone = status.completedSteps.contains(lab)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                // Professor Barnaby Quibble Coaching Header Bar
                Surface(
                    color = ObsidianSurface,
                    border = BorderStroke(1.dp, if (isLabDone) EmeraldSage else accent),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = { activeLab = null },
                                border = BorderStroke(1.dp, if (isLabDone) EmeraldSage else accent),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("academy_lab_back_button")
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Back to Academy Campus",
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(if (isLabDone) "Done! Campus" else "Campus")
                            }

                            Column(
                                horizontalAlignment = Alignment.End,
                                modifier = Modifier.weight(1f).padding(start = 10.dp)
                            ) {
                                Text(
                                    text = "Quest ${lab.order}/6 • ${lab.shortLabel}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (isLabDone) EmeraldSage else GuildGold
                                )
                                Text(
                                    text = if (isLabDone) "QUEST CLEARED!" else "${hero.gold}G • ${hero.ap} AP • Lv.${hero.level}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isLabDone) EmeraldSage else AetherCyan
                                )
                            }
                        }

                        val labReaction = lastTeacherReaction?.takeIf { it.step == lab && isLabDone }
                        val labPace = if (isLabDone) labReaction?.pace ?: status.stepPaces[lab] else null
                        val labMood = when {
                            labReaction != null -> labReaction.mood
                            isLabDone -> "SHOCKED APPLAUSE"
                            else -> lab.teacherMood
                        }
                        val labSpeech = when {
                            labReaction != null -> labReaction.speech
                            isLabDone -> lab.teacherCompleteQuip
                            else -> lab.teacherLabBanner
                        }
                        LaunchedEffect(lab, isLabDone, labSpeech) {
                            onSpeakTeacherLine(labSpeech, labPace)
                        }
                        AcademyTeacherDialogCard(
                            moodLabel = labMood,
                            speech = labSpeech,
                            accentColor = when {
                                labPace != null -> Color(labPace.accentHex)
                                isLabDone -> EmeraldSage
                                else -> accent
                            },
                            compact = true,
                            paceBadge = labPace,
                            elapsedSeconds = labReaction?.elapsedSec,
                            isSpeaking = isTeacherSpeaking,
                            isVoiceMuted = isTeacherVoiceMuted,
                            animationsEnabled = animationsEnabled,
                            onReplayVoice = { onReplayTeacherLine(labSpeech, labPace) },
                            onToggleVoiceMute = { onToggleTeacherVoiceMute(labSpeech, labPace) }
                        )

                        // Emergency anti-softlock stipend if student spent all gold before Beast Bonding
                        if (lab == AcademyTutorialStep.BEAST_SANCTUARY_LESSON && !isLabDone && hero.gold < 25L) {
                            Button(
                                onClick = onGrantEmergencyTreatStipend,
                                colors = ButtonDefaults.buttonColors(containerColor = GuildGold, contentColor = ObsidianBg),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("academy_emergency_stipend_button")
                            ) {
                                Text("Prof. Quibble's Emergency Treat Stipend (+30G)")
                            }
                        }
                    }
                }

                // Lab Body
                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    when (lab) {
                        AcademyTutorialStep.EXPLORE_UI -> AcademyUiTourLab(
                            alreadyDone = isLabDone,
                            accent = accent,
                            onCompleteTour = {
                                onCompleteUiTour()
                                activeLab = null
                            }
                        )

                        AcademyTutorialStep.BEGINNER_PROFESSION -> AcademyProfessionsLab(
                            hero = hero,
                            audioState = audioState,
                            onToggleZoneMute = onToggleZoneMute,
                            onCompleteWatchMaster = onCompleteWatchMaster,
                            onTrainWithTrainer = onTrainWithTrainer,
                            onCraftRecipe = onCraftRecipe
                        )

                        AcademyTutorialStep.SPHERE_GRID_LESSON -> SphereGridScreen(
                            hero = hero,
                            activeCreature = activeCreature,
                            showGridHint = false,
                            animationsEnabled = animationsEnabled,
                            onDismissGridHint = {},
                            onConvertAp = onConvertAp,
                            onSynthesizeSphere = onSynthesizeSphere,
                            onMoveToNode = onMoveToNode,
                            onUnlockActiveNode = onUnlockActiveNode,
                            onUnlockSkillUpgrade = onUnlockSkillUpgrade,
                            onAscendClass = onAscendClass
                        )

                        AcademyTutorialStep.BEGINNER_DUNGEON -> MysteryDungeonScreen(
                            hero = hero,
                            dungeon = activeDungeon,
                            aiBusy = aiBusy,
                            flavorLoadingRoomIds = flavorLoadingRoomIds,
                            isMusicMuted = !audioState.isZoneAudible(AmbientMusicZone.DUNGEON),
                            endgameState = endgameState,
                            showDungeonHint = false,
                            animationsEnabled = animationsEnabled,
                            lowGraphicsMode = lowGraphicsMode,
                            onDismissDungeonHint = {},
                            onToggleMusicMute = { onToggleZoneMute(AmbientMusicZone.DUNGEON) },
                            onEnterNewDungeon = onStartAcademyDungeon,
                            onEnterEndlessSpire = onEnterEndlessSpire,
                            onEnterHiddenDungeon = onEnterHiddenDungeon,
                            onEnterQuestDungeon = onEnterQuestDungeon,
                            onReturnToHub = onReturnToHub,
                            onMoveToRoom = onMoveToRoom,
                            onUpdatePuzzle = onUpdatePuzzle,
                            onPlayPuzzleSfx = onPlayPuzzleSfx,
                            onClaimTreasure = onClaimTreasure,
                            onClearShrine = onClearShrine,
                            onBondWildCreature = onBondWildCreature,
                            onStartCombat = onStartDungeonCombat
                        )

                        AcademyTutorialStep.BEAST_SANCTUARY_LESSON -> CreatureSanctuaryScreen(
                            hero = hero,
                            creatures = creatures,
                            aiBusy = aiBusy,
                            endgameState = endgameState,
                            showBeastHint = false,
                            animationsEnabled = animationsEnabled,
                            onDismissBeastHint = {},
                            onSetActiveCreature = onSetActiveCreature,
                            onBondWithCreature = onBondWithCreature,
                            onSummonCreature = onSummonCreature,
                            onEvolveCreature = onEvolveCreature,
                            onStartErrand = onStartErrand,
                            onClaimErrand = onClaimErrand,
                            onMergeCreatures = onMergeCreatures,
                            onOpenBeastGearGuide = { activeLab = AcademyTutorialStep.BEGINNER_PROFESSION }
                        )

                        AcademyTutorialStep.BEGINNER_ARENA -> RivalArenaScreen(
                            hero = hero,
                            rivalIntros = rivalIntros,
                            aiBusy = aiBusy,
                            showArenaHint = false,
                            animationsEnabled = animationsEnabled,
                            onDismissArenaHint = {},
                            onScoutRival = onScoutRival,
                            onStartDuel = onStartArenaDuel
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AcademyUiTourLab(
    alreadyDone: Boolean,
    accent: Color,
    onCompleteTour: () -> Unit
) {
    val cards = AcademyCatalog.uiTourCards
    var seenCardIds by remember { mutableStateOf(if (alreadyDone) cards.map { it.id }.toSet() else setOf(cards.first().id)) }
    val allSeen = seenCardIds.size >= cards.size

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Read all 3 briefing cards (${seenCardIds.size}/${cards.size} checked)",
            style = MaterialTheme.typography.labelLarge,
            color = if (allSeen) EmeraldSage else GuildGold
        )
        cards.forEach { card ->
            val seen = seenCardIds.contains(card.id)
            Card(
                onClick = { seenCardIds = seenCardIds + card.id },
                colors = CardDefaults.cardColors(
                    containerColor = if (seen) ObsidianSurfaceHigh else ObsidianSurface
                ),
                border = BorderStroke(if (seen) 1.5.dp else 1.dp, if (seen) EmeraldSage else accent.copy(alpha = 0.6f)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("academy_tour_card_${card.id}")
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = card.badge,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (seen) EmeraldSage else accent,
                            fontWeight = FontWeight.Bold
                        )
                        if (seen) {
                            Icon(
                                Icons.Rounded.CheckCircle,
                                contentDescription = "Read",
                                tint = EmeraldSage,
                                modifier = Modifier.size(18.dp)
                            )
                        } else {
                            Text(
                                text = "Tap to acknowledge",
                                style = MaterialTheme.typography.labelSmall,
                                color = GuildGold
                            )
                        }
                    }
                    Text(
                        text = card.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = GuildGold
                    )
                    Text(
                        text = card.summary,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Prof. Quibble: \"${card.teacherQuip}\"",
                        style = MaterialTheme.typography.labelSmall,
                        color = AetherCyan
                    )
                }
            }
        }

        Button(
            onClick = onCompleteTour,
            enabled = allSeen,
            colors = ButtonDefaults.buttonColors(
                containerColor = EmeraldSage,
                contentColor = ObsidianBg
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("academy_complete_tour_button")
        ) {
            Text(
                text = when {
                    alreadyDone -> "Already Passed — Back to Campus"
                    allSeen -> "I Read It, Honest! Unlock Quest 2"
                    else -> "Tap All 3 Flashcards First (${seenCardIds.size}/${cards.size})"
                }
            )
        }
    }
}

@Composable
private fun AcademyProfessionsLab(
    hero: HeroProfile,
    audioState: AmbientAudioState,
    onToggleZoneMute: (AmbientMusicZone) -> Unit,
    onCompleteWatchMaster: (MasterMiniGameResult) -> Unit,
    onTrainWithTrainer: (ProfessionType) -> Unit,
    onCraftRecipe: (CraftRecipe) -> Unit
) {
    var activeWatchMaster by remember { mutableStateOf<ProfessionType?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Academy Craft Lab — Pick any Profession to start",
            style = MaterialTheme.typography.titleMedium,
            color = GuildGold
        )
        Text(
            text = "Tip: Watching a Master is 100% FREE and awards XP, AP, and a Sphere!",
            style = MaterialTheme.typography.bodySmall,
            color = AetherCyan
        )

        ProfessionType.entries.forEach { profession ->
            val xp = GameWorldCatalog.professionXpFor(hero, profession)
            val rating = StageRatingCatalog.forProfessionXp(xp)
            Card(
                colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                border = BorderStroke(1.dp, ObsidianOutline),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = profession.displayName,
                                style = MaterialTheme.typography.titleSmall,
                                color = GuildGold
                            )
                            Text(
                                text = "Master: ${profession.masterName} • Trainer: ${profession.trainerName}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            color = ObsidianSurfaceHigh,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, AetherCyan.copy(alpha = 0.6f))
                        ) {
                            Text(
                                text = rating.shortLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = AetherCyan,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { activeWatchMaster = profession },
                            colors = ButtonDefaults.buttonColors(containerColor = GuildGold, contentColor = ObsidianBg),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("academy_watch_${profession.name.lowercase()}")
                        ) {
                            Icon(Icons.Rounded.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Watch Master (Free)", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { onTrainWithTrainer(profession) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("academy_train_${profession.name.lowercase()}")
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Train (35G)", maxLines = 1)
                        }
                    }
                }
            }
        }

        Text(
            text = "Quick Starter Recipes",
            style = MaterialTheme.typography.titleSmall,
            color = GuildGold
        )
        GameWorldCatalog.craftRecipes.take(4).forEach { recipe ->
            Card(
                colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                border = BorderStroke(1.dp, ObsidianOutline),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(recipe.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                        Text(recipe.rewardSummary, style = MaterialTheme.typography.labelSmall, color = EmeraldSage)
                    }
                    OutlinedButton(
                        onClick = { onCraftRecipe(recipe) },
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("academy_craft_${recipe.id}")
                    ) {
                        Text("${recipe.goldCost}G")
                    }
                }
            }
        }
    }

    activeWatchMaster?.let { profession ->
        MasterMiniGameDialog(
            profession = profession,
            heroLevel = hero.level.toInt(),
            isMusicMuted = !audioState.isZoneAudible(AmbientMusicZone.MINI_GAME),
            onToggleMusicMute = { onToggleZoneMute(AmbientMusicZone.MINI_GAME) },
            onDismiss = { activeWatchMaster = null },
            onComplete = { result ->
                activeWatchMaster = null
                onCompleteWatchMaster(result)
            }
        )
    }
}
