package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.model.MasterySubLevel
import com.example.model.StageRating
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurfaceHigh

@Composable
fun StageRatingBadge(
    rating: StageRating,
    modifier: Modifier = Modifier
) {
    val accent = Color(rating.stage.colorHex)
    Surface(
        color = accent.copy(alpha = 0.16f),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, accent),
        modifier = modifier
    ) {
        Text(
            text = rating.shortLabel,
            style = MaterialTheme.typography.labelSmall,
            color = accent,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun StageSubLevelMeter(
    rating: StageRating,
    stepProgress: Float,
    progressDetail: String,
    modifier: Modifier = Modifier
) {
    val accent = Color(rating.stage.colorHex)
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            MasterySubLevel.entries.forEach { sub ->
                val isCompleted = sub.step < rating.subLevel.step
                val isCurrent = sub.step == rating.subLevel.step
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(if (isCompleted) accent else ObsidianBg)
                    ) {
                        if (isCurrent) {
                            LinearProgressIndicator(
                                progress = { stepProgress.coerceIn(0.08f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp),
                                color = accent,
                                trackColor = ObsidianSurfaceHigh
                            )
                        }
                    }
                    Text(
                        text = sub.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = when {
                            isCurrent -> accent
                            isCompleted -> accent.copy(alpha = 0.78f)
                            else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                        }
                    )
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = progressDetail,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = rating.nextAdvanceSummary(),
                style = MaterialTheme.typography.labelSmall,
                color = accent
            )
        }
    }
}

@Composable
fun SkillCapBadge(
    eval: com.example.model.SkillStageEvaluation,
    modifier: Modifier = Modifier
) {
    val accent = if (eval.isAtMaxCap) {
        Color(0xFFFF884D)
    } else {
        Color(eval.currentRating.stage.colorHex)
    }
    Surface(
        color = accent.copy(alpha = if (eval.isAtMaxCap) 0.22f else 0.14f),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, accent),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = if (eval.isAtMaxCap) "MAX ${eval.maxRating.shortLabel}" else eval.currentRating.shortLabel,
                style = MaterialTheme.typography.labelSmall,
                color = accent
            )
            Text(
                text = if (eval.isAtMaxCap) "CAP REACHED" else "Max ${eval.maxRating.shortLabel}",
                style = MaterialTheme.typography.labelSmall,
                color = accent.copy(alpha = 0.8f)
            )
        }
    }
}

