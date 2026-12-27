package com.example.ui.screens

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.model.BattleAnimationStyle
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal fun DrawScope.drawBattleVfx(
    style: BattleAnimationStyle,
    progress: Float, // 0f..1f
    heroPos: Offset,
    companionPos: Offset,
    enemyPos: Offset,
    accentColor: Color
) {
    val p = progress.coerceIn(0f, 1f)
    val fade = (1f - (p - 0.65f).coerceAtLeast(0f) / 0.35f).coerceIn(0f, 1f)

    when (style) {
        BattleAnimationStyle.BASIC_STRIKE -> {
            val r = 24f + p * 56f
            drawLine(
                color = Color.White.copy(alpha = fade),
                start = Offset(enemyPos.x - r, enemyPos.y - r * 0.6f),
                end = Offset(enemyPos.x + r, enemyPos.y + r * 0.6f),
                strokeWidth = 10f * fade + 2f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color(0xFFFFD54F).copy(alpha = fade),
                start = Offset(enemyPos.x + r * 0.7f, enemyPos.y - r * 0.7f),
                end = Offset(enemyPos.x - r * 0.7f, enemyPos.y + r * 0.7f),
                strokeWidth = 7f * fade + 1f,
                cap = StrokeCap.Round
            )
        }

        BattleAnimationStyle.SLASH_ARC -> {
            val sweep = 160f * (p * 1.4f).coerceAtMost(1f)
            val rad = 64f + p * 28f
            drawArc(
                color = accentColor.copy(alpha = fade),
                startAngle = -140f + p * 40f,
                sweepAngle = sweep,
                useCenter = false,
                topLeft = Offset(enemyPos.x - rad, enemyPos.y - rad),
                size = Size(rad * 2f, rad * 2f),
                style = Stroke(width = 16f * fade + 3f, cap = StrokeCap.Round)
            )
            drawArc(
                color = Color.White.copy(alpha = fade * 0.9f),
                startAngle = -110f + p * 55f,
                sweepAngle = sweep * 0.75f,
                useCenter = false,
                topLeft = Offset(enemyPos.x - rad * 0.76f, enemyPos.y - rad * 0.76f),
                size = Size(rad * 1.52f, rad * 1.52f),
                style = Stroke(width = 8f * fade + 2f, cap = StrokeCap.Round)
            )
        }

        BattleAnimationStyle.HEAVY_SUNDER -> {
            val slamP = (p * 1.8f).coerceAtMost(1f)
            val topY = enemyPos.y - 160f * (1f - slamP)
            drawLine(
                color = Color(0xFFFF8F00).copy(alpha = fade),
                start = Offset(enemyPos.x, topY),
                end = Offset(enemyPos.x, enemyPos.y + 42f),
                strokeWidth = 18f * fade + 4f,
                cap = StrokeCap.Round
            )
            if (p > 0.3f) {
                val ringR = (p - 0.3f) * 140f
                drawCircle(
                    color = Color(0xFFFFD54F).copy(alpha = fade),
                    radius = ringR,
                    center = Offset(enemyPos.x, enemyPos.y + 18f),
                    style = Stroke(width = 6f * fade + 1f)
                )
            }
        }

        BattleAnimationStyle.CHRONO_BOLT -> {
            // Rotating clockwork dial around enemy + jagged temporal bolt
            val dialR = 32f + p * 58f
            drawCircle(
                color = Color(0xFF80DEEA).copy(alpha = fade * 0.85f),
                radius = dialR,
                center = enemyPos,
                style = Stroke(width = 4f)
            )
            val handAngle = p * PI.toFloat() * 4f
            drawLine(
                color = Color(0xFFB388FF).copy(alpha = fade),
                start = enemyPos,
                end = Offset(enemyPos.x + cos(handAngle) * dialR, enemyPos.y + sin(handAngle) * dialR),
                strokeWidth = 5f,
                cap = StrokeCap.Round
            )
            val bolt = Path().apply {
                moveTo(heroPos.x + 20f, heroPos.y - 12f)
                lineTo((heroPos.x + enemyPos.x) * 0.45f, enemyPos.y - 46f)
                lineTo((heroPos.x + enemyPos.x) * 0.62f, enemyPos.y + 18f)
                lineTo(enemyPos.x, enemyPos.y)
            }
            drawPath(
                path = bolt,
                color = Color(0xFFE0F7FA).copy(alpha = fade),
                style = Stroke(width = 7f * fade + 1f, cap = StrokeCap.Round)
            )
        }

        BattleAnimationStyle.ASTRAL_NOVA -> {
            val r = 18f + p * 120f
            drawCircle(
                color = Color(0xFFB388FF).copy(alpha = 0.28f * fade),
                radius = r,
                center = enemyPos
            )
            drawCircle(
                color = Color(0xFF5CE1E6).copy(alpha = fade),
                radius = r * 0.85f,
                center = enemyPos,
                style = Stroke(width = 6f * fade + 1f)
            )
            for (i in 0 until 8) {
                val a = i * (PI.toFloat() / 4f) + p * 1.4f
                val inner = r * 0.28f
                drawLine(
                    color = Color(0xFFFFE082).copy(alpha = fade),
                    start = Offset(enemyPos.x + cos(a) * inner, enemyPos.y + sin(a) * inner),
                    end = Offset(enemyPos.x + cos(a) * r, enemyPos.y + sin(a) * r),
                    strokeWidth = 4f * fade + 1f,
                    cap = StrokeCap.Round
                )
            }
        }

        BattleAnimationStyle.VERDANT_GALE -> {
            for (i in 0 until 7) {
                val angle = p * PI.toFloat() * 5f + i * (2f * PI.toFloat() / 7f)
                val dist = (18f + p * 66f) * (0.7f + (i % 2) * 0.3f)
                val lx = enemyPos.x + cos(angle) * dist
                val ly = enemyPos.y + sin(angle) * dist * 0.55f - p * 24f
                drawOval(
                    color = (if (i % 2 == 0) Color(0xFF69F0AE) else Color(0xFF2E7D32)).copy(alpha = fade),
                    topLeft = Offset(lx - 10f, ly - 5f),
                    size = Size(20f, 10f)
                )
            }
            drawArc(
                color = Color(0xFF81C784).copy(alpha = fade),
                startAngle = p * 360f,
                sweepAngle = 220f,
                useCenter = false,
                topLeft = Offset(enemyPos.x - 56f, enemyPos.y - 34f),
                size = Size(112f, 68f),
                style = Stroke(width = 6f * fade + 1f)
            )
        }

        BattleAnimationStyle.RUNE_METEOR -> {
            val startX = enemyPos.x + 110f
            val startY = enemyPos.y - 165f
            val curX = startX + (enemyPos.x - startX) * p
            val curY = startY + (enemyPos.y - startY) * p
            if (p < 0.7f) {
                drawLine(
                    color = Color(0xFFFF7043).copy(alpha = 0.85f),
                    start = Offset(curX + 42f, curY - 62f),
                    end = Offset(curX, curY),
                    strokeWidth = 14f,
                    cap = StrokeCap.Round
                )
                drawCircle(Color(0xFFFFD54F), 18f, Offset(curX, curY))
                drawCircle(Color.White, 8f, Offset(curX, curY))
            } else {
                val blastR = ((p - 0.7f) / 0.3f) * 95f + 22f
                drawCircle(Color(0xFFFF5722).copy(alpha = fade * 0.45f), blastR, enemyPos)
                drawCircle(Color(0xFFFFE082).copy(alpha = fade), blastR * 0.6f, enemyPos, style = Stroke(width = 6f))
            }
        }

        BattleAnimationStyle.HEAL_BLOOM -> {
            val r = 24f + p * 48f
            drawCircle(
                color = Color(0xFF69F0AE).copy(alpha = 0.25f * fade),
                radius = r,
                center = heroPos
            )
            for (i in 0 until 8) {
                val a = i * (2f * PI.toFloat() / 8f) + p * 2f
                val px = heroPos.x + cos(a) * (20f + p * 28f)
                val py = heroPos.y + 18f - p * 68f + sin(a) * 10f
                drawCircle(
                    color = (if (i % 2 == 0) Color(0xFF80ED99) else Color(0xFFFFE082)).copy(alpha = fade),
                    radius = 6f,
                    center = Offset(px, py)
                )
            }
        }

        BattleAnimationStyle.BEAST_ASSIST -> {
            val travel = p.coerceIn(0f, 1f)
            val cx = companionPos.x + (enemyPos.x - companionPos.x) * travel
            val cy = companionPos.y + (enemyPos.y - companionPos.y) * travel - sin(travel * PI.toFloat()) * 48f
            drawLine(
                color = accentColor.copy(alpha = fade * 0.8f),
                start = Offset(cx - 28f, cy + 8f),
                end = Offset(cx, cy),
                strokeWidth = 10f * fade + 2f,
                cap = StrokeCap.Round
            )
            drawCircle(accentColor.copy(alpha = fade), 14f, Offset(cx, cy))
            drawCircle(Color.White.copy(alpha = fade), 6f, Offset(cx, cy))
        }

        BattleAnimationStyle.GUARD_STANCE -> {
            val r = 36f + sin(p * PI.toFloat()) * 18f
            drawCircle(Color(0xFF4CC9F0).copy(alpha = 0.28f * fade), r, heroPos)
            drawCircle(Color(0xFF80ED99).copy(alpha = fade), r, heroPos, style = Stroke(width = 5f))
        }

        BattleAnimationStyle.ENEMY_STRIKE -> {
            val slashLen = 36f + p * 38f
            for (i in -1..1) {
                val oy = i * 16f
                drawLine(
                    color = Color(0xFFFF5252).copy(alpha = fade),
                    start = Offset(heroPos.x + slashLen, heroPos.y - slashLen * 0.65f + oy),
                    end = Offset(heroPos.x - slashLen, heroPos.y + slashLen * 0.65f + oy),
                    strokeWidth = 7f * fade + 1.5f,
                    cap = StrokeCap.Round
                )
            }
        }
    }
}
