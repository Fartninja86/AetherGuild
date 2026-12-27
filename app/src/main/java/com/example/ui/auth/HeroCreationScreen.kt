package com.example.ui.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Female
import androidx.compose.material.icons.rounded.Male
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.model.HeroClass
import com.example.model.HeroGender
import com.example.model.HeroIdentityCatalog
import com.example.model.HeroRace
import com.example.model.StageRatingCatalog
import com.example.model.StartingStageRoll
import com.example.ui.components.HeroPortraitAvatarFromDna
import com.example.ui.components.StageRatingBadge
import com.example.ui.theme.AetherCyan
import com.example.ui.theme.AmethystArcane
import com.example.ui.theme.EmeraldSage
import com.example.ui.theme.GuildGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HeroCreationScreen(
    isBusy: Boolean,
    statusMessage: String?,
    errorMessage: String?,
    suggestedName: String = "",
    isGuest: Boolean = true,
    lowGraphicsMode: Boolean = false,
    onGoogleSignIn: (() -> Unit)? = null,
    onCreateHero: (String, HeroClass, HeroRace, HeroGender, String, StartingStageRoll) -> Unit
) {
    var heroName by remember(suggestedName) {
        mutableStateOf(suggestedName.trim().ifBlank { "Aldric" }.take(24))
    }
    var selectedClass by remember { mutableStateOf(HeroClass.AETHERBLADE) }
    var selectedRace by remember { mutableStateOf(HeroRace.HUMAN) }
    var selectedGender by remember { mutableStateOf(HeroGender.MALE) }
    var uniqueSeed by remember { mutableStateOf(HeroIdentityCatalog.generateUniqueSeedCode(heroName)) }
    var startingStageRoll by remember { mutableStateOf(StageRatingCatalog.rollStartingStage()) }

    val previewDna = remember(uniqueSeed, selectedRace, selectedGender, selectedClass, heroName) {
        HeroIdentityCatalog.resolveDnaFromParts(
            seedCode = uniqueSeed,
            race = selectedRace,
            gender = selectedGender,
            heroClass = selectedClass,
            heroName = heroName
        )
    }

    Scaffold(containerColor = ObsidianBg) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Brush.verticalGradient(listOf(ObsidianBg, ObsidianSurface))),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Forge Your Guild Adventurer",
                    style = MaterialTheme.typography.headlineMedium,
                    color = GuildGold
                )
                Text(
                    text = "Every hero receives a one-of-a-kind portrait, racial heritage, gender crest, and unique battle finisher.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Live Unique Portrait Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                    border = BorderStroke(1.5.dp, previewDna.primaryAccent),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HeroPortraitAvatarFromDna(
                            dna = previewDna,
                            size = 96.dp,
                            lowGraphicsMode = lowGraphicsMode,
                            showBadges = true
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = heroName.ifBlank { "Adventurer" },
                                style = MaterialTheme.typography.titleMedium,
                                color = GuildGold
                            )
                            Text(
                                text = previewDna.uniqueLookSummary,
                                style = MaterialTheme.typography.labelSmall,
                                color = AetherCyan
                            )
                            Text(
                                text = "Finisher: ${previewDna.signatureFinisherTitle}",
                                style = MaterialTheme.typography.labelSmall,
                                color = AmethystArcane
                            )
                            OutlinedButton(
                                onClick = {
                                    uniqueSeed = HeroIdentityCatalog.generateUniqueSeedCode(heroName + System.nanoTime())
                                },
                                modifier = Modifier
                                    .padding(top = 4.dp)
                                    .height(48.dp)
                                    .testTag("shuffle_unique_look_button")
                            ) {
                                Icon(Icons.Rounded.Casino, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Shuffle Unique Look", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }

                // Random Starting Stage Progression Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                    border = BorderStroke(1.5.dp, GuildGold),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Rolled Starting Stage Destiny",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = GuildGold
                                )
                                Text(
                                    text = startingStageRoll.affinity.label,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = AetherCyan
                                )
                            }
                            StageRatingBadge(rating = startingStageRoll.rating)
                        }
                        Text(
                            text = startingStageRoll.affinity.summary,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Roll range: F • Low → E • Peak (skills cap by tier)",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldSage,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedButton(
                                onClick = {
                                    startingStageRoll = StageRatingCatalog.rollStartingStage(System.nanoTime())
                                },
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("reroll_starting_stage_button")
                            ) {
                                Icon(Icons.Rounded.Casino, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Roll Stage", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = heroName,
                    onValueChange = { if (it.length <= 24) heroName = it },
                    label = { Text("Hero Name") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("hero_name_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (!isGuest && suggestedName.isNotBlank()) {
                            "Auto-detected profile: $suggestedName"
                        } else if (isGuest) {
                            "Guest Mode (local save — link Google anytime)"
                        } else {
                            "Cloud Profile Active"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isGuest) MaterialTheme.colorScheme.onSurfaceVariant else EmeraldSage,
                        modifier = Modifier.weight(1f)
                    )
                    if (isGuest && onGoogleSignIn != null) {
                        TextButton(
                            onClick = onGoogleSignIn,
                            modifier = Modifier.testTag("hero_creation_google_sync_button")
                        ) {
                            Text("Link Google", color = AetherCyan)
                        }
                    }
                }

                // Gender Selection
                Text(
                    text = "Select Gender",
                    style = MaterialTheme.typography.titleMedium,
                    color = AetherCyan
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HeroGender.entries.forEach { gender ->
                        val isSelected = selectedGender == gender
                        Surface(
                            color = if (isSelected) ObsidianSurfaceHigh else ObsidianSurface,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) GuildGold else ObsidianOutline
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .clickable { selectedGender = gender }
                                .testTag("gender_option_${gender.id}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = if (gender == HeroGender.FEMALE) Icons.Rounded.Female else Icons.Rounded.Male,
                                    contentDescription = gender.displayName,
                                    tint = if (isSelected) GuildGold else AetherCyan,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = gender.displayName,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (isSelected) GuildGold else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                // Race Selection
                Text(
                    text = "Select Ancestry / Race",
                    style = MaterialTheme.typography.titleLarge,
                    color = AetherCyan
                )

                HeroRace.entries.forEach { race ->
                    val isSelected = selectedRace == race
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedRace = race }
                            .testTag("race_card_${race.id}"),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) ObsidianSurfaceHigh else ObsidianSurface
                        ),
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) GuildGold else ObsidianOutline
                        ),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(id = race.portraitResId),
                                contentDescription = race.displayName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = race.displayName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (isSelected) GuildGold else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = race.homeland,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = EmeraldSage
                                    )
                                }
                                Text(
                                    text = race.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "Heritage: ${race.bonusSummary}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AetherCyan
                                )
                            }
                        }
                    }
                }

                Text(
                    text = "Select Starting Class",
                    style = MaterialTheme.typography.titleLarge,
                    color = AetherCyan
                )

                HeroClass.entries.forEach { heroClass ->
                    val isSelected = selectedClass == heroClass
                    val icon = when (heroClass) {
                        HeroClass.AETHERBLADE -> Icons.Rounded.Shield
                        HeroClass.CHRONOMANCER -> Icons.Rounded.AutoFixHigh
                        HeroClass.VERDANT_WARDEN -> Icons.Rounded.Eco
                        HeroClass.RUNESMITH -> Icons.Rounded.Build
                    }
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedClass = heroClass }
                            .testTag("class_card_${heroClass.name.lowercase()}"),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) ObsidianSurfaceHigh else ObsidianSurface
                        ),
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) GuildGold else ObsidianOutline
                        ),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = heroClass.displayName,
                                tint = if (isSelected) GuildGold else AetherCyan,
                                modifier = Modifier.size(32.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = heroClass.displayName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (isSelected) GuildGold else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = heroClass.title,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = EmeraldSage
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = heroClass.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "HP ${heroClass.baseHp} • ATK ${heroClass.baseAtk} • MAG ${heroClass.baseMag} • Skill: ${heroClass.primaryAbility}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AetherCyan
                                )
                            }
                        }
                    }
                }

                if (errorMessage != null) {
                    Text(
                        text = errorMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Button(
                    onClick = { onCreateHero(heroName, selectedClass, selectedRace, selectedGender, uniqueSeed, startingStageRoll) },
                    enabled = !isBusy && heroName.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GuildGold,
                        contentColor = ObsidianBg
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("create_hero_button")
                ) {
                    if (isBusy) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = ObsidianBg,
                                strokeWidth = 2.dp
                            )
                            Text(statusMessage ?: "Awakening...")
                        }
                    } else {
                        Text(
                            text = "Enter Oakhaven as ${selectedGender.displayName} ${selectedRace.displayName} ${selectedClass.displayName}",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}
