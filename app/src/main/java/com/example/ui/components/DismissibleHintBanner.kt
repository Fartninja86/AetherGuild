package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AetherCyan
import com.example.ui.theme.ObsidianSurfaceHigh

object GameHintIds {
    const val TOWN_OVERVIEW = "hint_town_overview"
    const val GRID_NAV = "hint_grid_nav"
    const val DUNGEON_EXPLORE = "hint_dungeon_explore"
    const val ARENA_DUELS = "hint_arena_duels"
    const val BEAST_SANCTUARY = "hint_beast_sanctuary"
    const val COMBAT_TACTICS = "hint_combat_tactics"
}

@Composable
fun DismissibleHintBanner(
    hintId: String,
    text: String,
    visible: Boolean,
    animationsEnabled: Boolean = true,
    accentColor: Color = AetherCyan,
    onDismiss: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val content: @Composable () -> Unit = {
        Surface(
            color = ObsidianSurfaceHigh.copy(alpha = 0.94f),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, accentColor.copy(alpha = 0.55f)),
            modifier = modifier
                .fillMaxWidth()
                .testTag("hint_banner_$hintId")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, top = 4.dp, bottom = 4.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lightbulb,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = { onDismiss(hintId) },
                    modifier = Modifier.testTag("dismiss_hint_$hintId")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Hide this hint",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }

    if (animationsEnabled) {
        AnimatedVisibility(visible = visible) {
            content()
        }
    } else if (visible) {
        content()
    }
}
