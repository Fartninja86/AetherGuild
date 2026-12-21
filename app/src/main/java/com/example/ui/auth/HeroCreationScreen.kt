package com.example.ui.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.HeroClass
import com.example.ui.theme.AetherCyan
import com.example.ui.theme.EmeraldSage
import com.example.ui.theme.GuildGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh

@Composable
fun HeroCreationScreen(
    isBusy: Boolean,
    statusMessage: String?,
    errorMessage: String?,
    suggestedName: String = "",
    isGuest: Boolean = true,
    onGoogleSignIn: (() -> Unit)? = null,
    onCreateHero: (String, HeroClass) -> Unit
) {
    var heroName by remember(suggestedName) {
        mutableStateOf(suggestedName.trim().ifBlank { "Aldric" }.take(24))
    }
    var selectedClass by remember { mutableStateOf(HeroClass.AETHERBLADE) }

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
                    text = "Choose your starting quadrant on the Sphere Grid. Later, you can unlock Key Locks to master any class's skills.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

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
                    onClick = { onCreateHero(heroName, selectedClass) },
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
                            text = "Enter Oakhaven as ${selectedClass.displayName}",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}
