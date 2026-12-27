package com.example.ui.screens

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.model.HiddenSceneTheme
import com.example.model.RelicShape

fun DrawScope.drawHiddenSceneBackdrop(
    theme: HiddenSceneTheme,
    lowGraphicsMode: Boolean
) {
    when (theme) {
        HiddenSceneTheme.HARBOR -> drawHarborScene(lowGraphicsMode)
        HiddenSceneTheme.MARKET_PLAZA -> drawMarketPlazaScene(lowGraphicsMode)
        HiddenSceneTheme.ARCHIVE -> drawArchiveScene(lowGraphicsMode)
    }
}

fun DrawScope.drawHiddenSceneForeground(
    theme: HiddenSceneTheme,
    lowGraphicsMode: Boolean
) {
    val w = size.width
    val h = size.height
    when (theme) {
        HiddenSceneTheme.HARBOR -> {
            // Subtle dockside piling silhouettes & foreground rope lines
            drawLine(
                color = Color(0xFF4A3728).copy(alpha = 0.42f),
                start = Offset(0f, h * 0.90f),
                end = Offset(w * 0.36f, h * 0.95f),
                strokeWidth = 4f
            )
            drawLine(
                color = Color(0xFF4A3728).copy(alpha = 0.38f),
                start = Offset(w * 0.65f, h * 0.94f),
                end = Offset(w, h * 0.89f),
                strokeWidth = 4f
            )
            if (!lowGraphicsMode) {
                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(Color.Transparent, Color(0xFF0A1424).copy(alpha = 0.28f))
                    ),
                    topLeft = Offset(0f, h * 0.82f),
                    size = Size(w, h * 0.18f)
                )
            }
        }
        HiddenSceneTheme.MARKET_PLAZA -> {
            // Scalloped corner awning fringe shadow
            for (i in 0..4) {
                drawCircle(
                    color = Color(0xFF2B1B1B).copy(alpha = 0.28f),
                    radius = w * 0.032f,
                    center = Offset(w * (0.04f + i * 0.06f), h * 0.56f)
                )
            }
        }
        HiddenSceneTheme.ARCHIVE -> {
            // Hanging iron chandelier chains & soft amber dust beam
            drawLine(
                color = Color(0xFF3A3F54).copy(alpha = 0.55f),
                start = Offset(w * 0.50f, 0f),
                end = Offset(w * 0.50f, h * 0.10f),
                strokeWidth = 3f
            )
            if (!lowGraphicsMode) {
                val beam = Path().apply {
                    moveTo(w * 0.42f, h * 0.14f)
                    lineTo(w * 0.58f, h * 0.14f)
                    lineTo(w * 0.72f, h * 0.92f)
                    lineTo(w * 0.28f, h * 0.92f)
                    close()
                }
                drawPath(beam, color = Color(0xFF9EE4FA).copy(alpha = 0.055f))
            }
        }
    }
}

private fun DrawScope.drawHarborScene(lowGraphicsMode: Boolean) {
    val w = size.width
    val h = size.height

    // Sky
    drawRect(
        brush = Brush.verticalGradient(
            listOf(Color(0xFF0A1124), Color(0xFF132240), Color(0xFF162C47))
        )
    )
    // Stars
    val stars = listOf(
        0.12f to 0.08f, 0.24f to 0.14f, 0.38f to 0.07f, 0.52f to 0.12f,
        0.66f to 0.06f, 0.74f to 0.15f, 0.91f to 0.10f, 0.44f to 0.18f
    )
    stars.forEach { (sx, sy) ->
        drawCircle(Color(0xFFEAF4FF).copy(alpha = 0.65f), radius = 1.6f, center = Offset(w * sx, h * sy))
    }
    // Crescent Moon
    val moonCenter = Offset(w * 0.84f, h * 0.14f)
    if (!lowGraphicsMode) {
        drawCircle(Color(0xFFF3D78D).copy(alpha = 0.14f), radius = w * 0.09f, center = moonCenter)
    }
    drawCircle(Color(0xFFF3D78D).copy(alpha = 0.88f), radius = w * 0.042f, center = moonCenter)
    drawCircle(Color(0xFF101C36), radius = w * 0.035f, center = Offset(moonCenter.x + w * 0.015f, moonCenter.y - h * 0.008f))

    // Distant headland & lighthouse
    val headland = Path().apply {
        moveTo(0f, h * 0.46f)
        lineTo(w * 0.25f, h * 0.39f)
        lineTo(w * 0.58f, h * 0.44f)
        lineTo(w, h * 0.42f)
        lineTo(w, h * 0.56f)
        lineTo(0f, h * 0.56f)
        close()
    }
    drawPath(headland, Color(0xFF0E1A2E))

    // Harbor sea
    drawRect(
        brush = Brush.verticalGradient(listOf(Color(0xFF10243C), Color(0xFF0B1A2E))),
        topLeft = Offset(0f, h * 0.44f),
        size = Size(w, h * 0.24f)
    )
    for (row in 0..7) {
        val ry = h * (0.47f + row * 0.025f)
        val rx = w * (0.34f + (row % 3) * 0.12f)
        drawLine(
            color = Color(0xFF7EC8E0).copy(alpha = 0.18f),
            start = Offset(rx, ry),
            end = Offset(rx + w * 0.14f, ry),
            strokeWidth = 2f
        )
    }

    // Left timber warehouse & dock crane
    drawRoundRect(
        color = Color(0xFF212536),
        topLeft = Offset(w * 0.03f, h * 0.24f),
        size = Size(w * 0.29f, h * 0.40f),
        cornerRadius = CornerRadius(6f, 6f)
    )
    val roof = Path().apply {
        moveTo(w * 0.01f, h * 0.25f)
        lineTo(w * 0.17f, h * 0.14f)
        lineTo(w * 0.34f, h * 0.25f)
        close()
    }
    drawPath(roof, Color(0xFF2E222A))
    // Warehouse timber beams & warm windows
    drawLine(Color(0xFF3E3028), Offset(w * 0.05f, h * 0.36f), Offset(w * 0.30f, h * 0.36f), strokeWidth = 4f)
    drawLine(Color(0xFF3E3028), Offset(w * 0.17f, h * 0.25f), Offset(w * 0.17f, h * 0.62f), strokeWidth = 4f)
    drawRoundRect(
        color = Color(0xFFE0A954).copy(alpha = 0.58f),
        topLeft = Offset(w * 0.08f, h * 0.30f),
        size = Size(w * 0.06f, h * 0.07f),
        cornerRadius = CornerRadius(4f, 4f)
    )
    drawRoundRect(
        color = Color(0xFFE0A954).copy(alpha = 0.48f),
        topLeft = Offset(w * 0.21f, h * 0.30f),
        size = Size(w * 0.06f, h * 0.07f),
        cornerRadius = CornerRadius(4f, 4f)
    )
    // Crane jib
    drawLine(Color(0xFF4A382A), Offset(w * 0.31f, h * 0.58f), Offset(w * 0.39f, h * 0.24f), strokeWidth = 5f)
    drawLine(Color(0xFF6B5340), Offset(w * 0.39f, h * 0.24f), Offset(w * 0.39f, h * 0.44f), strokeWidth = 2f)

    // Right Galleon Ship
    val hull = Path().apply {
        moveTo(w * 0.54f, h * 0.46f)
        lineTo(w * 0.96f, h * 0.42f)
        lineTo(w * 0.90f, h * 0.60f)
        lineTo(w * 0.60f, h * 0.60f)
        close()
    }
    drawPath(hull, Color(0xFF3B2822))
    drawLine(Color(0xFF5D4133), Offset(w * 0.55f, h * 0.48f), Offset(w * 0.95f, h * 0.45f), strokeWidth = 3f)
    for (p in 0..3) {
        drawCircle(
            color = Color(0xFFE6B760).copy(alpha = 0.52f),
            radius = 5f,
            center = Offset(w * (0.64f + p * 0.07f), h * 0.53f)
        )
    }
    // Masts, sails & rigging
    drawLine(Color(0xFF4D382B), Offset(w * 0.72f, h * 0.14f), Offset(w * 0.72f, h * 0.46f), strokeWidth = 5f)
    drawLine(Color(0xFF4D382B), Offset(w * 0.87f, h * 0.19f), Offset(w * 0.87f, h * 0.44f), strokeWidth = 4f)
    drawLine(Color(0xFF6E5C4E), Offset(w * 0.61f, h * 0.24f), Offset(w * 0.84f, h * 0.22f), strokeWidth = 3f)
    drawRoundRect(
        color = Color(0xFFCBBFA6).copy(alpha = 0.35f),
        topLeft = Offset(w * 0.62f, h * 0.24f),
        size = Size(w * 0.21f, h * 0.08f),
        cornerRadius = CornerRadius(6f, 6f)
    )
    drawLine(Color(0xFF59647A), Offset(w * 0.72f, h * 0.16f), Offset(w * 0.56f, h * 0.46f), strokeWidth = 1.5f)
    drawLine(Color(0xFF59647A), Offset(w * 0.72f, h * 0.16f), Offset(w * 0.94f, h * 0.42f), strokeWidth = 1.5f)

    // Wooden Pier Planks
    drawRect(
        brush = Brush.verticalGradient(listOf(Color(0xFF3A2A22), Color(0xFF281D18))),
        topLeft = Offset(0f, h * 0.60f),
        size = Size(w, h * 0.40f)
    )
    for (i in 0..8) {
        val py = h * (0.62f + i * 0.045f)
        drawLine(Color(0xFF1F1612), Offset(0f, py), Offset(w, py), strokeWidth = 2f)
    }
    for (i in 0..6) {
        val px = w * (0.08f + i * 0.14f)
        drawLine(Color(0xFF241A15), Offset(px, h * 0.60f), Offset(px - 18f, h), strokeWidth = 2f)
    }
    // Mooring posts & crates
    listOf(0.09f, 0.46f, 0.90f).forEach { postX ->
        drawRoundRect(
            color = Color(0xFF4D3729),
            topLeft = Offset(w * postX - 9f, h * 0.56f),
            size = Size(18f, h * 0.18f),
            cornerRadius = CornerRadius(4f, 4f)
        )
    }
    drawCargoCrate(Offset(w * 0.28f, h * 0.63f), Size(w * 0.11f, h * 0.12f))
    drawCargoCrate(Offset(w * 0.67f, h * 0.64f), Size(w * 0.12f, h * 0.13f))
    drawCargoBarrel(Offset(w * 0.78f, h * 0.72f), w * 0.045f)
    drawCargoBarrel(Offset(w * 0.22f, h * 0.75f), w * 0.042f)

    // Hanging lanterns
    listOf(0.39f to 0.44f, 0.82f to 0.25f).forEach { (lx, ly) ->
        if (!lowGraphicsMode) {
            drawCircle(Color(0xFF6CD9EE).copy(alpha = 0.20f), radius = w * 0.07f, center = Offset(w * lx, h * ly))
        }
    }
}

private fun DrawScope.drawMarketPlazaScene(lowGraphicsMode: Boolean) {
    val w = size.width
    val h = size.height

    // Twilight sky
    drawRect(
        brush = Brush.verticalGradient(
            listOf(Color(0xFF151E3A), Color(0xFF243158), Color(0xFF2B304D))
        )
    )
    listOf(0.18f to 0.08f, 0.42f to 0.06f, 0.68f to 0.10f, 0.88f to 0.08f).forEach { (sx, sy) ->
        drawCircle(Color(0xFFF0EEFF).copy(alpha = 0.60f), radius = 1.6f, center = Offset(w * sx, h * sy))
    }

    // Distant plaza arches & clocktower silhouette
    drawRoundRect(
        color = Color(0xFF1E243B),
        topLeft = Offset(w * 0.36f, h * 0.14f),
        size = Size(w * 0.28f, h * 0.40f),
        cornerRadius = CornerRadius(8f, 8f)
    )
    val spire = Path().apply {
        moveTo(w * 0.42f, h * 0.15f)
        lineTo(w * 0.50f, h * 0.04f)
        lineTo(w * 0.58f, h * 0.15f)
        close()
    }
    drawPath(spire, Color(0xFF272E48))
    drawCircle(Color(0xFFE7C26E).copy(alpha = 0.60f), radius = w * 0.03f, center = Offset(w * 0.50f, h * 0.22f))

    // Left Apothecary Timber House
    drawRect(Color(0xFF282D42), topLeft = Offset(w * 0.02f, h * 0.24f), size = Size(w * 0.31f, h * 0.34f))
    val leftRoof = Path().apply {
        moveTo(0f, h * 0.25f); lineTo(w * 0.17f, h * 0.12f); lineTo(w * 0.35f, h * 0.25f); close()
    }
    drawPath(leftRoof, Color(0xFF422A2E))
    drawLine(Color(0xFF4E3B2F), Offset(w * 0.03f, h * 0.39f), Offset(w * 0.32f, h * 0.39f), strokeWidth = 4f)
    drawLine(Color(0xFF4E3B2F), Offset(w * 0.18f, h * 0.25f), Offset(w * 0.18f, h * 0.56f), strokeWidth = 4f)
    drawRoundRect(
        color = Color(0xFFF0BE68).copy(alpha = 0.58f),
        topLeft = Offset(w * 0.08f, h * 0.29f),
        size = Size(w * 0.07f, h * 0.08f),
        cornerRadius = CornerRadius(6f, 6f)
    )
    drawRoundRect(
        color = Color(0xFF6CD9C4).copy(alpha = 0.45f),
        topLeft = Offset(w * 0.22f, h * 0.30f),
        size = Size(w * 0.07f, h * 0.07f),
        cornerRadius = CornerRadius(6f, 6f)
    )

    // Right Guildhall Timber House
    drawRect(Color(0xFF262D45), topLeft = Offset(w * 0.67f, h * 0.21f), size = Size(w * 0.31f, h * 0.37f))
    val rightRoof = Path().apply {
        moveTo(w * 0.65f, h * 0.22f); lineTo(w * 0.83f, h * 0.10f); lineTo(w, h * 0.22f); close()
    }
    drawPath(rightRoof, Color(0xFF2A3B48))
    drawLine(Color(0xFF4E3B2F), Offset(w * 0.68f, h * 0.37f), Offset(w * 0.96f, h * 0.37f), strokeWidth = 4f)
    drawRoundRect(
        color = Color(0xFFF0BE68).copy(alpha = 0.58f),
        topLeft = Offset(w * 0.72f, h * 0.26f),
        size = Size(w * 0.07f, h * 0.08f),
        cornerRadius = CornerRadius(6f, 6f)
    )
    drawRoundRect(
        color = Color(0xFFF0BE68).copy(alpha = 0.58f),
        topLeft = Offset(w * 0.85f, h * 0.26f),
        size = Size(w * 0.07f, h * 0.08f),
        cornerRadius = CornerRadius(6f, 6f)
    )

    // Cobblestone Plaza Ground
    drawRect(
        brush = Brush.verticalGradient(listOf(Color(0xFF262837), Color(0xFF1A1C27))),
        topLeft = Offset(0f, h * 0.54f),
        size = Size(w, h * 0.46f)
    )
    for (row in 0..7) {
        val cy = h * (0.57f + row * 0.055f)
        drawLine(Color(0xFF33364A), Offset(0f, cy), Offset(w, cy), strokeWidth = 1.5f)
        for (col in 0..7) {
            val offset = if (row % 2 == 0) 0f else w * 0.06f
            val cx = w * (col * 0.13f) + offset
            drawLine(Color(0xFF2E3144), Offset(cx, cy), Offset(cx, cy + h * 0.055f), strokeWidth = 1.5f)
        }
    }

    // Striped Market Awnings
    for (i in 0..5) {
        val stripeColor = if (i % 2 == 0) Color(0xFF7D3438) else Color(0xFFCBB182)
        drawRect(stripeColor, topLeft = Offset(w * (0.03f + i * 0.048f), h * 0.47f), size = Size(w * 0.048f, h * 0.09f))
    }
    for (i in 0..5) {
        val stripeColor = if (i % 2 == 0) Color(0xFF2B6153) else Color(0xFFCBB182)
        drawRect(stripeColor, topLeft = Offset(w * (0.68f + i * 0.048f), h * 0.47f), size = Size(w * 0.048f, h * 0.09f))
    }

    // Central Stone Fountain
    val fountainCenter = Offset(w * 0.50f, h * 0.68f)
    drawOval(
        color = Color(0xFF3E455B),
        topLeft = Offset(fountainCenter.x - w * 0.17f, fountainCenter.y - h * 0.08f),
        size = Size(w * 0.34f, h * 0.16f)
    )
    drawOval(
        color = Color(0xFF2B6E82).copy(alpha = 0.72f),
        topLeft = Offset(fountainCenter.x - w * 0.13f, fountainCenter.y - h * 0.055f),
        size = Size(w * 0.26f, h * 0.11f)
    )
    drawRoundRect(
        color = Color(0xFF4F5770),
        topLeft = Offset(fountainCenter.x - w * 0.035f, fountainCenter.y - h * 0.14f),
        size = Size(w * 0.07f, h * 0.13f),
        cornerRadius = CornerRadius(6f, 6f)
    )
    if (!lowGraphicsMode) {
        drawCircle(Color(0xFF7CE8F8).copy(alpha = 0.16f), radius = w * 0.15f, center = fountainCenter)
    }

    // Carts, Crates & Barrels
    drawCargoCrate(Offset(w * 0.06f, h * 0.67f), Size(w * 0.11f, h * 0.11f))
    drawCargoCrate(Offset(w * 0.76f, h * 0.68f), Size(w * 0.12f, h * 0.12f))
    drawCargoBarrel(Offset(w * 0.19f, h * 0.64f), w * 0.04f)
    drawCircle(Color(0xFF5A402E), radius = w * 0.048f, center = Offset(w * 0.66f, h * 0.85f), style = Stroke(width = 4f))
}

private fun DrawScope.drawArchiveScene(lowGraphicsMode: Boolean) {
    val w = size.width
    val h = size.height

    // Stone vaulted walls
    drawRect(
        brush = Brush.verticalGradient(
            listOf(Color(0xFF14182B), Color(0xFF1D233B), Color(0xFF181C2E))
        )
    )
    // Stained-glass Starlight Rose Window
    val winCenter = Offset(w * 0.50f, h * 0.22f)
    drawRoundRect(
        color = Color(0xFF19304E),
        topLeft = Offset(winCenter.x - w * 0.11f, h * 0.06f),
        size = Size(w * 0.22f, h * 0.30f),
        cornerRadius = CornerRadius(w * 0.11f, w * 0.11f)
    )
    drawCircle(Color(0xFF7ADBF5).copy(alpha = 0.35f), radius = w * 0.08f, center = winCenter, style = Stroke(width = 3f))
    drawLine(Color(0xFF284D70), Offset(winCenter.x, h * 0.07f), Offset(winCenter.x, h * 0.36f), strokeWidth = 2.5f)
    drawLine(Color(0xFF284D70), Offset(winCenter.x - w * 0.10f, winCenter.y), Offset(winCenter.x + w * 0.10f, winCenter.y), strokeWidth = 2.5f)
    if (!lowGraphicsMode) {
        drawCircle(Color(0xFF7ADBF5).copy(alpha = 0.14f), radius = w * 0.15f, center = winCenter)
    }

    // Left & Right Towering Bookshelves
    listOf(0.03f to 0.32f, 0.66f to 0.96f).forEach { (startX, endX) ->
        val shelfW = w * (endX - startX)
        drawRoundRect(
            color = Color(0xFF33231D),
            topLeft = Offset(w * startX, h * 0.14f),
            size = Size(shelfW, h * 0.48f),
            cornerRadius = CornerRadius(6f, 6f)
        )
        val bookColors = listOf(Color(0xFF7B383C), Color(0xFF355C70), Color(0xFF436A4B), Color(0xFF8A6B38), Color(0xFF5D4678))
        for (row in 0..3) {
            val sy = h * (0.17f + row * 0.105f)
            drawLine(Color(0xFF4D362B), Offset(w * startX, sy + h * 0.075f), Offset(w * endX, sy + h * 0.075f), strokeWidth = 4f)
            for (b in 0..7) {
                val bx = w * startX + 8f + b * ((shelfW - 16f) / 8f)
                val bh = h * (0.055f + ((row + b) % 3) * 0.008f)
                drawRect(
                    color = bookColors[(row * 3 + b) % bookColors.size].copy(alpha = 0.85f),
                    topLeft = Offset(bx, sy + h * 0.072f - bh),
                    size = Size((shelfW - 24f) / 9f, bh)
                )
            }
        }
    }

    // Stone floor & Woven Crimson Runner Carpet
    drawRect(
        brush = Brush.verticalGradient(listOf(Color(0xFF212436), Color(0xFF161826))),
        topLeft = Offset(0f, h * 0.60f),
        size = Size(w, h * 0.40f)
    )
    for (row in 0..5) {
        val fy = h * (0.63f + row * 0.065f)
        drawLine(Color(0xFF2D3148), Offset(0f, fy), Offset(w, fy), strokeWidth = 1.5f)
    }
    val carpet = Path().apply {
        moveTo(w * 0.40f, h * 0.60f)
        lineTo(w * 0.60f, h * 0.60f)
        lineTo(w * 0.68f, h)
        lineTo(w * 0.32f, h)
        close()
    }
    drawPath(carpet, Color(0xFF54252E))
    drawPath(carpet, Color(0xFFC59B4F).copy(alpha = 0.45f), style = Stroke(width = 3f))

    // Study Desk & Orrery Pedestal
    drawRoundRect(
        color = Color(0xFF473226),
        topLeft = Offset(w * 0.09f, h * 0.68f),
        size = Size(w * 0.24f, h * 0.14f),
        cornerRadius = CornerRadius(6f, 6f)
    )
    drawCircle(Color(0xFFB59352).copy(alpha = 0.65f), radius = w * 0.055f, center = Offset(w * 0.78f, h * 0.54f), style = Stroke(width = 2.5f))
    drawCircle(Color(0xFFB59352).copy(alpha = 0.45f), radius = w * 0.036f, center = Offset(w * 0.78f, h * 0.54f), style = Stroke(width = 2f))
}

private fun DrawScope.drawCargoCrate(topLeft: Offset, boxSize: Size) {
    drawRoundRect(
        color = Color(0xFF4E3727),
        topLeft = topLeft,
        size = boxSize,
        cornerRadius = CornerRadius(4f, 4f)
    )
    drawRoundRect(
        color = Color(0xFF2D1E14),
        topLeft = topLeft,
        size = boxSize,
        cornerRadius = CornerRadius(4f, 4f),
        style = Stroke(width = 2f)
    )
    drawLine(
        color = Color(0xFF6B4D37),
        start = topLeft,
        end = Offset(topLeft.x + boxSize.width, topLeft.y + boxSize.height),
        strokeWidth = 2f
    )
}

private fun DrawScope.drawCargoBarrel(center: Offset, radius: Float) {
    drawCircle(Color(0xFF4C3526), radius = radius, center = center)
    drawCircle(Color(0xFF261A13), radius = radius, center = center, style = Stroke(width = 2f))
    drawCircle(Color(0xFF6F7585), radius = radius * 0.72f, center = center, style = Stroke(width = 1.6f))
}

fun DrawScope.drawRelicShape(
    shape: RelicShape,
    center: Offset,
    radiusPx: Float,
    color: Color,
    rotationDeg: Float,
    alpha: Float = 0.78f,
    isFound: Boolean = false
) {
    val drawColor = color.copy(alpha = if (isFound) 1f else alpha)
    val rimColor = Color(0xFF10131E).copy(alpha = if (isFound) 0.85f else 0.65f)
    val strokeW = (radiusPx * 0.16f).coerceAtLeast(1.8f)

    rotate(degrees = rotationDeg, pivot = center) {
        when (shape) {
            RelicShape.KEY -> {
                val bow = Offset(center.x - radiusPx * 0.45f, center.y)
                drawCircle(rimColor, radius = radiusPx * 0.34f, center = bow, style = Stroke(width = strokeW + 1.4f))
                drawCircle(drawColor, radius = radiusPx * 0.34f, center = bow, style = Stroke(width = strokeW))
                drawLine(rimColor, Offset(center.x - radiusPx * 0.12f, center.y), Offset(center.x + radiusPx * 0.72f, center.y), strokeWidth = strokeW + 1.4f, cap = StrokeCap.Round)
                drawLine(drawColor, Offset(center.x - radiusPx * 0.12f, center.y), Offset(center.x + radiusPx * 0.72f, center.y), strokeWidth = strokeW, cap = StrokeCap.Round)
                drawLine(drawColor, Offset(center.x + radiusPx * 0.40f, center.y), Offset(center.x + radiusPx * 0.40f, center.y + radiusPx * 0.30f), strokeWidth = strokeW)
                drawLine(drawColor, Offset(center.x + radiusPx * 0.65f, center.y), Offset(center.x + radiusPx * 0.65f, center.y + radiusPx * 0.34f), strokeWidth = strokeW)
            }
            RelicShape.SCROLL -> {
                drawRoundRect(
                    color = drawColor,
                    topLeft = Offset(center.x - radiusPx * 0.65f, center.y - radiusPx * 0.42f),
                    size = Size(radiusPx * 1.30f, radiusPx * 0.84f),
                    cornerRadius = CornerRadius(radiusPx * 0.2f, radiusPx * 0.2f)
                )
                drawRoundRect(
                    color = rimColor,
                    topLeft = Offset(center.x - radiusPx * 0.65f, center.y - radiusPx * 0.42f),
                    size = Size(radiusPx * 1.30f, radiusPx * 0.84f),
                    cornerRadius = CornerRadius(radiusPx * 0.2f, radiusPx * 0.2f),
                    style = Stroke(width = 1.6f)
                )
                drawCircle(Color(0xFFB64545).copy(alpha = alpha), radius = radiusPx * 0.20f, center = center)
            }
            RelicShape.LANTERN -> {
                drawCircle(drawColor, radius = radiusPx * 0.24f, center = Offset(center.x, center.y - radiusPx * 0.62f), style = Stroke(width = strokeW * 0.8f))
                drawRoundRect(
                    color = drawColor.copy(alpha = (alpha * 0.9f).coerceAtMost(1f)),
                    topLeft = Offset(center.x - radiusPx * 0.38f, center.y - radiusPx * 0.36f),
                    size = Size(radiusPx * 0.76f, radiusPx * 0.88f),
                    cornerRadius = CornerRadius(4f, 4f)
                )
                drawLine(rimColor, Offset(center.x - radiusPx * 0.46f, center.y - radiusPx * 0.36f), Offset(center.x + radiusPx * 0.46f, center.y - radiusPx * 0.36f), strokeWidth = strokeW)
                drawLine(rimColor, Offset(center.x - radiusPx * 0.46f, center.y + radiusPx * 0.52f), Offset(center.x + radiusPx * 0.46f, center.y + radiusPx * 0.52f), strokeWidth = strokeW)
            }
            RelicShape.FLASK -> {
                drawRect(Color(0xFF8C674B).copy(alpha = alpha), topLeft = Offset(center.x - radiusPx * 0.16f, center.y - radiusPx * 0.72f), size = Size(radiusPx * 0.32f, radiusPx * 0.24f))
                drawRect(drawColor, topLeft = Offset(center.x - radiusPx * 0.14f, center.y - radiusPx * 0.50f), size = Size(radiusPx * 0.28f, radiusPx * 0.30f))
                drawCircle(drawColor, radius = radiusPx * 0.46f, center = Offset(center.x, center.y + radiusPx * 0.18f))
                drawCircle(rimColor, radius = radiusPx * 0.46f, center = Offset(center.x, center.y + radiusPx * 0.18f), style = Stroke(width = 1.6f))
            }
            RelicShape.COMPASS -> {
                drawCircle(drawColor, radius = radiusPx * 0.62f, center = center, style = Stroke(width = strokeW))
                drawCircle(rimColor, radius = radiusPx * 0.48f, center = center)
                val needle = Path().apply {
                    moveTo(center.x, center.y - radiusPx * 0.42f)
                    lineTo(center.x + radiusPx * 0.16f, center.y)
                    lineTo(center.x, center.y + radiusPx * 0.42f)
                    lineTo(center.x - radiusPx * 0.16f, center.y)
                    close()
                }
                drawPath(needle, drawColor)
            }
            RelicShape.DAGGER -> {
                val blade = Path().apply {
                    moveTo(center.x, center.y - radiusPx * 0.78f)
                    lineTo(center.x + radiusPx * 0.20f, center.y + radiusPx * 0.16f)
                    lineTo(center.x - radiusPx * 0.20f, center.y + radiusPx * 0.16f)
                    close()
                }
                drawPath(blade, drawColor)
                drawLine(rimColor, Offset(center.x - radiusPx * 0.42f, center.y + radiusPx * 0.18f), Offset(center.x + radiusPx * 0.42f, center.y + radiusPx * 0.18f), strokeWidth = strokeW + 1f, cap = StrokeCap.Round)
                drawLine(drawColor, Offset(center.x, center.y + radiusPx * 0.20f), Offset(center.x, center.y + radiusPx * 0.72f), strokeWidth = strokeW + 0.5f, cap = StrokeCap.Round)
            }
            RelicShape.GOBLET -> {
                val cup = Path().apply {
                    moveTo(center.x - radiusPx * 0.48f, center.y - radiusPx * 0.60f)
                    lineTo(center.x + radiusPx * 0.48f, center.y - radiusPx * 0.60f)
                    lineTo(center.x + radiusPx * 0.24f, center.y + radiusPx * 0.08f)
                    lineTo(center.x - radiusPx * 0.24f, center.y + radiusPx * 0.08f)
                    close()
                }
                drawPath(cup, drawColor)
                drawLine(drawColor, Offset(center.x, center.y + radiusPx * 0.08f), Offset(center.x, center.y + radiusPx * 0.62f), strokeWidth = strokeW)
                drawLine(drawColor, Offset(center.x - radiusPx * 0.36f, center.y + radiusPx * 0.62f), Offset(center.x + radiusPx * 0.36f, center.y + radiusPx * 0.62f), strokeWidth = strokeW, cap = StrokeCap.Round)
            }
            RelicShape.PRISM -> {
                val diamond = Path().apply {
                    moveTo(center.x, center.y - radiusPx * 0.76f)
                    lineTo(center.x + radiusPx * 0.48f, center.y)
                    lineTo(center.x, center.y + radiusPx * 0.76f)
                    lineTo(center.x - radiusPx * 0.48f, center.y)
                    close()
                }
                drawPath(diamond, drawColor)
                drawPath(diamond, rimColor, style = Stroke(width = 1.6f))
                drawLine(Color.White.copy(alpha = 0.45f), Offset(center.x, center.y - radiusPx * 0.60f), Offset(center.x, center.y + radiusPx * 0.60f), strokeWidth = 1.4f)
            }
            RelicShape.SPYGLASS -> {
                drawLine(rimColor, Offset(center.x - radiusPx * 0.72f, center.y + radiusPx * 0.22f), Offset(center.x + radiusPx * 0.72f, center.y - radiusPx * 0.22f), strokeWidth = strokeW * 2.1f, cap = StrokeCap.Round)
                drawLine(drawColor, Offset(center.x - radiusPx * 0.72f, center.y + radiusPx * 0.22f), Offset(center.x + radiusPx * 0.72f, center.y - radiusPx * 0.22f), strokeWidth = strokeW * 1.4f, cap = StrokeCap.Round)
                drawCircle(Color(0xFF8BE4F5).copy(alpha = alpha), radius = radiusPx * 0.20f, center = Offset(center.x + radiusPx * 0.68f, center.y - radiusPx * 0.20f))
            }
            RelicShape.RING -> {
                drawCircle(rimColor, radius = radiusPx * 0.46f, center = center, style = Stroke(width = strokeW + 1.5f))
                drawCircle(drawColor, radius = radiusPx * 0.46f, center = center, style = Stroke(width = strokeW))
                drawCircle(Color(0xFF7BE2F2).copy(alpha = alpha), radius = radiusPx * 0.20f, center = Offset(center.x, center.y - radiusPx * 0.48f))
            }
            RelicShape.QUILL -> {
                val feather = Path().apply {
                    moveTo(center.x + radiusPx * 0.64f, center.y - radiusPx * 0.64f)
                    lineTo(center.x + radiusPx * 0.22f, center.y - radiusPx * 0.04f)
                    lineTo(center.x - radiusPx * 0.36f, center.y + radiusPx * 0.34f)
                    lineTo(center.x - radiusPx * 0.08f, center.y - radiusPx * 0.28f)
                    close()
                }
                drawPath(feather, drawColor)
                drawLine(rimColor, Offset(center.x + radiusPx * 0.56f, center.y - radiusPx * 0.56f), Offset(center.x - radiusPx * 0.64f, center.y + radiusPx * 0.64f), strokeWidth = 2f, cap = StrokeCap.Round)
            }
            RelicShape.ANCHOR -> {
                drawCircle(drawColor, radius = radiusPx * 0.18f, center = Offset(center.x, center.y - radiusPx * 0.58f), style = Stroke(width = strokeW * 0.8f))
                drawLine(drawColor, Offset(center.x, center.y - radiusPx * 0.42f), Offset(center.x, center.y + radiusPx * 0.62f), strokeWidth = strokeW)
                drawLine(drawColor, Offset(center.x - radiusPx * 0.40f, center.y - radiusPx * 0.18f), Offset(center.x + radiusPx * 0.40f, center.y - radiusPx * 0.18f), strokeWidth = strokeW, cap = StrokeCap.Round)
                drawArc(
                    color = drawColor,
                    startAngle = 15f,
                    sweepAngle = 150f,
                    useCenter = false,
                    topLeft = Offset(center.x - radiusPx * 0.54f, center.y - radiusPx * 0.10f),
                    size = Size(radiusPx * 1.08f, radiusPx * 0.80f),
                    style = Stroke(width = strokeW, cap = StrokeCap.Round)
                )
            }
            RelicShape.BOOK -> {
                drawRoundRect(
                    color = drawColor,
                    topLeft = Offset(center.x - radiusPx * 0.52f, center.y - radiusPx * 0.62f),
                    size = Size(radiusPx * 1.04f, radiusPx * 1.24f),
                    cornerRadius = CornerRadius(4f, 4f)
                )
                drawRoundRect(
                    color = rimColor,
                    topLeft = Offset(center.x - radiusPx * 0.52f, center.y - radiusPx * 0.62f),
                    size = Size(radiusPx * 1.04f, radiusPx * 1.24f),
                    cornerRadius = CornerRadius(4f, 4f),
                    style = Stroke(width = 1.6f)
                )
                drawLine(Color(0xFFE6C87A).copy(alpha = alpha), Offset(center.x - radiusPx * 0.30f, center.y - radiusPx * 0.45f), Offset(center.x - radiusPx * 0.30f, center.y + radiusPx * 0.45f), strokeWidth = 2f)
            }
            RelicShape.POUCH -> {
                drawCircle(drawColor, radius = radiusPx * 0.48f, center = Offset(center.x, center.y + radiusPx * 0.16f))
                drawCircle(rimColor, radius = radiusPx * 0.48f, center = Offset(center.x, center.y + radiusPx * 0.16f), style = Stroke(width = 1.5f))
                drawLine(Color(0xFFE0B45A).copy(alpha = alpha), Offset(center.x - radiusPx * 0.30f, center.y - radiusPx * 0.24f), Offset(center.x + radiusPx * 0.30f, center.y - radiusPx * 0.24f), strokeWidth = strokeW)
                drawLine(drawColor, Offset(center.x - radiusPx * 0.24f, center.y - radiusPx * 0.54f), Offset(center.x + radiusPx * 0.24f, center.y - radiusPx * 0.54f), strokeWidth = strokeW + 1f, cap = StrokeCap.Round)
            }
            RelicShape.SHIELD -> {
                val shield = Path().apply {
                    moveTo(center.x - radiusPx * 0.52f, center.y - radiusPx * 0.60f)
                    lineTo(center.x + radiusPx * 0.52f, center.y - radiusPx * 0.60f)
                    lineTo(center.x + radiusPx * 0.48f, center.y + radiusPx * 0.08f)
                    lineTo(center.x, center.y + radiusPx * 0.70f)
                    lineTo(center.x - radiusPx * 0.48f, center.y + radiusPx * 0.08f)
                    close()
                }
                drawPath(shield, drawColor)
                drawPath(shield, rimColor, style = Stroke(width = 1.8f))
            }
            RelicShape.HOURGLASS -> {
                val topGlass = Path().apply {
                    moveTo(center.x - radiusPx * 0.44f, center.y - radiusPx * 0.58f)
                    lineTo(center.x + radiusPx * 0.44f, center.y - radiusPx * 0.58f)
                    lineTo(center.x, center.y)
                    close()
                }
                val botGlass = Path().apply {
                    moveTo(center.x, center.y)
                    lineTo(center.x + radiusPx * 0.44f, center.y + radiusPx * 0.58f)
                    lineTo(center.x - radiusPx * 0.44f, center.y + radiusPx * 0.58f)
                    close()
                }
                drawPath(topGlass, drawColor)
                drawPath(botGlass, drawColor)
                drawLine(rimColor, Offset(center.x - radiusPx * 0.50f, center.y - radiusPx * 0.60f), Offset(center.x + radiusPx * 0.50f, center.y - radiusPx * 0.60f), strokeWidth = strokeW)
                drawLine(rimColor, Offset(center.x - radiusPx * 0.50f, center.y + radiusPx * 0.60f), Offset(center.x + radiusPx * 0.50f, center.y + radiusPx * 0.60f), strokeWidth = strokeW)
            }
        }
    }
}
