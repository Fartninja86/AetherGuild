package com.example.ui.screens

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import com.example.model.AscensionClass
import com.example.model.CharacterAppearanceDna
import com.example.model.HeroClass
import com.example.model.HeroGender
import com.example.model.HeroRace
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal enum class RetroEnemyArchetype {
    TRAINING_DUMMY,
    SLIME_WISP,
    GOLEM_CONSTRUCT,
    DRAKE_WYRM,
    DUELIST_RIVAL,
    ARCANE_BOSS
}

internal fun resolveEnemyArchetype(
    foeName: String,
    isBoss: Boolean,
    isArena: Boolean,
    isTrainingDummy: Boolean
): RetroEnemyArchetype {
    if (isTrainingDummy) return RetroEnemyArchetype.TRAINING_DUMMY
    if (isArena) return RetroEnemyArchetype.DUELIST_RIVAL
    val lower = foeName.lowercase()
    return when {
        lower.contains("dummy") || lower.contains("scarecrow") -> RetroEnemyArchetype.TRAINING_DUMMY
        lower.contains("wyrm") || lower.contains("drake") || lower.contains("dragon") || lower.contains("serpent") -> RetroEnemyArchetype.DRAKE_WYRM
        lower.contains("golem") || lower.contains("construct") || lower.contains("anvil") || lower.contains("titan") || lower.contains("sentinel") || lower.contains("automaton") -> RetroEnemyArchetype.GOLEM_CONSTRUCT
        lower.contains("slime") || lower.contains("wisp") || lower.contains("sprite") || lower.contains("ooze") || lower.contains("shade") -> RetroEnemyArchetype.SLIME_WISP
        lower.contains("cutpurse") || lower.contains("bandit") || lower.contains("rogue") || lower.contains("duelist") || lower.contains("knight") || lower.contains("captain") -> RetroEnemyArchetype.DUELIST_RIVAL
        isBoss -> RetroEnemyArchetype.ARCANE_BOSS
        else -> RetroEnemyArchetype.SLIME_WISP
    }
}

internal fun DrawScope.drawRetroBattleBackdrop(
    foeName: String,
    isBoss: Boolean,
    isArena: Boolean,
    isTrainingDummy: Boolean,
    phaseTwo: Boolean,
    timeSec: Float,
    lowGraphicsMode: Boolean,
    animationsEnabled: Boolean
) {
    val lower = foeName.lowercase()
    val (bgTop, bgMid, stripeA, stripeB) = when {
        isTrainingDummy -> listOf(
            Color(0xFF1F2B24), Color(0xFF2D3A2A), Color(0xFF4F6B43), Color(0xFFD5A94E)
        )
        phaseTwo -> listOf(
            Color(0xFF2A0918), Color(0xFF4A0F28), Color(0xFF9C1E4A), Color(0xFFFF6E40)
        )
        isArena -> listOf(
            Color(0xFF1C1732), Color(0xFF341E4A), Color(0xFF6B3A82), Color(0xFFE3B341)
        )
        lower.contains("ember") || lower.contains("wyrm") || lower.contains("crucible") -> listOf(
            Color(0xFF2A120F), Color(0xFF4D1E14), Color(0xFF8C361B), Color(0xFFFF8F42)
        )
        lower.contains("frost") || lower.contains("prism") || lower.contains("mirror") -> listOf(
            Color(0xFF0E1E2E), Color(0xFF16334E), Color(0xFF2A628F), Color(0xFF5CE1E6)
        )
        lower.contains("verdant") || lower.contains("briar") || lower.contains("grove") || lower.contains("forest") -> listOf(
            Color(0xFF10241A), Color(0xFF1A3E2A), Color(0xFF2D6A4F), Color(0xFF74C69D)
        )
        isBoss -> listOf(
            Color(0xFF180E2B), Color(0xFF2E1650), Color(0xFF5C2A9D), Color(0xFFF39C12)
        )
        else -> listOf(
            Color(0xFF121629), Color(0xFF1E2746), Color(0xFF304473), Color(0xFF4CC9F0)
        )
    }

    drawRect(
        brush = Brush.verticalGradient(colors = listOf(bgTop, bgMid, bgTop)),
        size = size
    )

    // Android Lite mode: crisp static geometric bands, no heavy per-frame sine waves
    if (lowGraphicsMode || !animationsEnabled) {
        val bandCount = 6
        val bandH = size.height / bandCount
        for (i in 0 until bandCount) {
            drawRect(
                color = (if (i % 2 == 0) stripeA else stripeB).copy(alpha = 0.14f),
                topLeft = Offset(0f, i * bandH),
                size = Size(size.width, bandH * 0.45f)
            )
        }
        // Subtle floor horizon line
        val horizonY = size.height * 0.62f
        drawLine(
            color = stripeB.copy(alpha = 0.35f),
            start = Offset(0f, horizonY),
            end = Offset(size.width, horizonY),
            strokeWidth = 2f
        )
        return
    }

    // Animated EarthBound-style undulating sine-wave ribbons
    val ribbonCount = 10
    val stepX = (size.width / 18f).coerceAtLeast(16f)
    for (r in 0 until ribbonCount) {
        val baseY = (r.toFloat() / ribbonCount) * size.height
        val amp = 10f + (r % 3) * 6f
        val freq = 0.012f + (r % 2) * 0.005f
        val phase = timeSec * (1.5f + (r % 3) * 0.4f) + r * 0.9f
        val path = Path()
        var x = -stepX
        while (x <= size.width + stepX) {
            val y = baseY + sin(x * freq + phase) * amp
            if (x < 0f) path.moveTo(x, y) else path.lineTo(x, y)
            x += stepX
        }
        drawPath(
            path = path,
            color = (if (r % 2 == 0) stripeA else stripeB).copy(alpha = if (phaseTwo) 0.30f else 0.22f),
            style = Stroke(width = 16f)
        )
    }

    // Subtle checkered diamond pulse in background center
    val cols = 8
    val rows = 5
    val cellW = size.width / cols
    val cellH = size.height / rows
    for (row in 0 until rows) {
        for (col in 0 until cols) {
            if ((row + col) % 2 == 0) {
                val shift = sin(timeSec * 1.4f + row * 0.7f + col * 0.5f) * 6f
                drawRect(
                    color = stripeB.copy(alpha = 0.06f),
                    topLeft = Offset(col * cellW + shift, row * cellH),
                    size = Size(cellW * 0.55f, cellH * 0.45f)
                )
            }
        }
    }

    // Grounded perspective horizon strip for clear sprite staging
    val floorY = size.height * 0.64f
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color.Black.copy(alpha = 0.0f), Color.Black.copy(alpha = 0.42f)),
            startY = floorY - 12f,
            endY = size.height
        ),
        topLeft = Offset(0f, floorY - 12f),
        size = Size(size.width, size.height - floorY + 12f)
    )
    drawLine(
        color = stripeB.copy(alpha = 0.4f),
        start = Offset(0f, floorY),
        end = Offset(size.width, floorY),
        strokeWidth = 2f
    )
}

internal fun DrawScope.drawHeroBattleSprite(
    center: Offset,
    spriteScale: Float,
    heroClass: HeroClass,
    dna: CharacterAppearanceDna,
    ascension: AscensionClass?,
    timeSec: Float,
    lungeX: Float,
    hitFlash: Boolean,
    guarding: Boolean,
    koAlpha: Float
) {
    val bob = sin(timeSec * 4.2f) * 3.5f * spriteScale
    val basePos = Offset(center.x + lungeX, center.y + bob)
    val s = spriteScale

    // Contact shadow
    drawOval(
        color = Color.Black.copy(alpha = 0.42f * koAlpha),
        topLeft = Offset(center.x - 26f * s + lungeX * 0.5f, center.y + 30f * s),
        size = Size(52f * s, 14f * s)
    )

    val armorColor = if (hitFlash) Color.White else dna.primaryAccent
    val accentColor = if (hitFlash) Color(0xFFFFF3B0) else dna.secondaryAccent
    val skinColor = if (hitFlash) Color.White else when (dna.race) {
        HeroRace.SYLVAN_ELF -> Color(0xFFF3DAC4)
        HeroRace.DRAKKIN -> Color(0xFFE29D7B)
        HeroRace.IRONHEART_DWARF -> Color(0xFFE8B898)
        HeroRace.STARBOUND_ASTRALI -> Color(0xFFC9D5E8)
        HeroRace.HUMAN -> Color(0xFFF0C9A4)
    }

    withTransform({
        translate(left = basePos.x, top = basePos.y)
    }) {
        // Ascension wings aura
        if (ascension != null && koAlpha > 0.2f) {
            val wingSpan = 34f * s + sin(timeSec * 6f) * 3f * s
            val wingColor = Color(0xFFFFD54F).copy(alpha = 0.65f * koAlpha)
            val leftWing = Path().apply {
                moveTo(-6f * s, -12f * s)
                lineTo(-wingSpan, -30f * s)
                lineTo(-wingSpan * 0.72f, -2f * s)
                close()
            }
            val rightWing = Path().apply {
                moveTo(6f * s, -12f * s)
                lineTo(wingSpan, -30f * s)
                lineTo(wingSpan * 0.72f, -2f * s)
                close()
            }
            drawPath(leftWing, wingColor)
            drawPath(rightWing, wingColor)
        }

        // Flowing cape
        val capeWave = sin(timeSec * 5f) * 4f * s
        val cape = Path().apply {
            moveTo(-10f * s, -8f * s)
            lineTo(-26f * s - capeWave, 24f * s)
            lineTo(-4f * s, 20f * s)
            close()
        }
        drawPath(cape, accentColor.copy(alpha = 0.85f * koAlpha))

        // Boots & legs
        drawRoundRect(
            color = Color(0xFF282230).copy(alpha = koAlpha),
            topLeft = Offset(-12f * s, 14f * s),
            size = Size(9f * s, 18f * s),
            cornerRadius = CornerRadius(3f * s, 3f * s)
        )
        drawRoundRect(
            color = Color(0xFF282230).copy(alpha = koAlpha),
            topLeft = Offset(3f * s, 14f * s),
            size = Size(9f * s, 18f * s),
            cornerRadius = CornerRadius(3f * s, 3f * s)
        )

        // Torso armor / tunic
        drawRoundRect(
            color = armorColor.copy(alpha = koAlpha),
            topLeft = Offset(-14f * s, -10f * s),
            size = Size(28f * s, 28f * s),
            cornerRadius = CornerRadius(6f * s, 6f * s)
        )
        // Belt & crest
        drawRect(
            color = accentColor.copy(alpha = koAlpha),
            topLeft = Offset(-14f * s, 8f * s),
            size = Size(28f * s, 5f * s)
        )
        drawCircle(
            color = Color(0xFFFFE082).copy(alpha = koAlpha),
            radius = 4f * s,
            center = Offset(0f, -1f * s)
        )

        // Head
        drawCircle(
            color = skinColor.copy(alpha = koAlpha),
            radius = 12f * s,
            center = Offset(0f, -21f * s)
        )
        // Hair / helmet styled by gender & class
        val hairColor = if (hitFlash) Color.White else if (dna.race == HeroRace.SYLVAN_ELF) Color(0xFFE6F2D9) else Color(0xFF3E2723)
        drawArc(
            color = hairColor.copy(alpha = koAlpha),
            startAngle = 175f,
            sweepAngle = 190f,
            useCenter = true,
            topLeft = Offset(-13f * s, -34f * s),
            size = Size(26f * s, 18f * s)
        )
        if (dna.gender == HeroGender.FEMALE) {
            drawRoundRect(
                color = hairColor.copy(alpha = koAlpha),
                topLeft = Offset(-15f * s, -22f * s),
                size = Size(7f * s, 18f * s),
                cornerRadius = CornerRadius(4f * s, 4f * s)
            )
        }
        // Drakkin horns
        if (dna.race == HeroRace.DRAKKIN) {
            val hornPath = Path().apply {
                moveTo(-8f * s, -30f * s)
                lineTo(-14f * s, -41f * s)
                lineTo(-4f * s, -33f * s)
                close()
            }
            drawPath(hornPath, Color(0xFFFFD180).copy(alpha = koAlpha))
        }
        // Eyes facing right toward enemy
        drawCircle(Color(0xFF1A1A1A).copy(alpha = koAlpha), radius = 2.2f * s, center = Offset(3f * s, -21f * s))
        drawCircle(Color(0xFF1A1A1A).copy(alpha = koAlpha), radius = 2.2f * s, center = Offset(8f * s, -21f * s))

        // Class weapon silhouette
        when (heroClass) {
            HeroClass.AETHERBLADE -> {
                // Radiant greatsword
                drawLine(
                    color = Color(0xFFE0F7FA).copy(alpha = koAlpha),
                    start = Offset(14f * s, 4f * s),
                    end = Offset(34f * s, -26f * s),
                    strokeWidth = 5f * s
                )
                drawLine(
                    color = Color(0xFFFFD54F).copy(alpha = koAlpha),
                    start = Offset(9f * s, 0f),
                    end = Offset(20f * s, 8f * s),
                    strokeWidth = 4f * s
                )
            }
            HeroClass.SHADOW_ASSASSIN -> {
                // Twin astral kris daggers
                drawLine(
                    color = Color(0xFFB388FF).copy(alpha = koAlpha),
                    start = Offset(12f * s, 6f * s),
                    end = Offset(32f * s, -12f * s),
                    strokeWidth = 3.5f * s
                )
                drawLine(
                    color = Color(0xFF80DEEA).copy(alpha = koAlpha),
                    start = Offset(-14f * s, 10f * s),
                    end = Offset(-28f * s, -6f * s),
                    strokeWidth = 3.5f * s
                )
            }
            HeroClass.BERSERKER -> {
                // Heavy rift greataxe
                drawLine(
                    color = Color(0xFF6D4C41).copy(alpha = koAlpha),
                    start = Offset(12f * s, 20f * s),
                    end = Offset(28f * s, -24f * s),
                    strokeWidth = 4.5f * s
                )
                drawArc(
                    color = Color(0xFFFF7043).copy(alpha = koAlpha),
                    startAngle = -55f,
                    sweepAngle = 125f,
                    useCenter = true,
                    topLeft = Offset(16f * s, -32f * s),
                    size = Size(24f * s, 24f * s)
                )
            }
            HeroClass.DRAGOON -> {
                // Long skybound lance
                drawLine(
                    color = Color(0xFF8D6E63).copy(alpha = koAlpha),
                    start = Offset(-6f * s, 22f * s),
                    end = Offset(38f * s, -32f * s),
                    strokeWidth = 3.5f * s
                )
                drawCircle(
                    color = Color(0xFF5CE1E6).copy(alpha = koAlpha),
                    radius = 4.5f * s,
                    center = Offset(38f * s, -32f * s)
                )
            }
            HeroClass.VERDANT_WARDEN, HeroClass.STARFALL_ARCHER -> {
                // Longbow / Celestial Greatbow
                val bowColor = if (heroClass == HeroClass.STARFALL_ARCHER) Color(0xFFFFE082) else Color(0xFF81C784)
                drawArc(
                    color = bowColor.copy(alpha = koAlpha),
                    startAngle = -65f,
                    sweepAngle = 130f,
                    useCenter = false,
                    topLeft = Offset(2f * s, -24f * s),
                    size = Size(24f * s, 44f * s),
                    style = Stroke(width = 4f * s)
                )
                drawLine(
                    color = Color.White.copy(alpha = 0.8f * koAlpha),
                    start = Offset(16f * s, -21f * s),
                    end = Offset(16f * s, 17f * s),
                    strokeWidth = 1.5f * s
                )
            }
            HeroClass.SPELLGUNNER -> {
                // Twin aether spell-revolvers
                drawRoundRect(
                    color = Color(0xFFFFB74D).copy(alpha = koAlpha),
                    topLeft = Offset(14f * s, -4f * s),
                    size = Size(16f * s, 6f * s),
                    cornerRadius = CornerRadius(2f * s, 2f * s)
                )
                drawCircle(
                    color = Color(0xFF5CE1E6).copy(alpha = koAlpha),
                    radius = 3.2f * s,
                    center = Offset(31f * s, -1f * s)
                )
            }
            HeroClass.AEGIS_PALADIN, HeroClass.IRON_BASTION -> {
                // Tower shield + mace/crest
                val shieldFill = if (heroClass == HeroClass.AEGIS_PALADIN) Color(0xFFFFD54F) else Color(0xFF90A4AE)
                drawRoundRect(
                    color = shieldFill.copy(alpha = koAlpha),
                    topLeft = Offset(12f * s, -14f * s),
                    size = Size(16f * s, 28f * s),
                    cornerRadius = CornerRadius(5f * s, 5f * s)
                )
                drawRoundRect(
                    color = Color(0xFF5CE1E6).copy(alpha = koAlpha),
                    topLeft = Offset(15f * s, -9f * s),
                    size = Size(10f * s, 18f * s),
                    cornerRadius = CornerRadius(3f * s, 3f * s),
                    style = Stroke(width = 2f * s)
                )
            }
            HeroClass.RUNESMITH -> {
                // Forge warhammer + buckler
                drawLine(
                    color = Color(0xFF6D4C41).copy(alpha = koAlpha),
                    start = Offset(14f * s, 18f * s),
                    end = Offset(26f * s, -20f * s),
                    strokeWidth = 4f * s
                )
                drawRoundRect(
                    color = Color(0xFFFFB74D).copy(alpha = koAlpha),
                    topLeft = Offset(16f * s, -30f * s),
                    size = Size(20f * s, 13f * s),
                    cornerRadius = CornerRadius(3f * s, 3f * s)
                )
            }
            HeroClass.CHRONOMANCER, HeroClass.PYROMANCER, HeroClass.FROSTWEAVER -> {
                // Arcane / Ignis / Frost staff
                val orbColor = when (heroClass) {
                    HeroClass.PYROMANCER -> Color(0xFFFF7043)
                    HeroClass.FROSTWEAVER -> Color(0xFF4FC3F7)
                    else -> Color(0xFFB388FF)
                }
                drawLine(
                    color = Color(0xFF8D6E63).copy(alpha = koAlpha),
                    start = Offset(16f * s, 26f * s),
                    end = Offset(22f * s, -28f * s),
                    strokeWidth = 3.5f * s
                )
                drawCircle(
                    color = orbColor.copy(alpha = koAlpha),
                    radius = 7.5f * s,
                    center = Offset(22f * s, -31f * s)
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.85f * koAlpha),
                    radius = 3f * s,
                    center = Offset(22f * s, -31f * s)
                )
            }
            HeroClass.SPELLBLADE -> {
                // Enchanted runic scimitar
                drawArc(
                    color = Color(0xFF5CE1E6).copy(alpha = koAlpha),
                    startAngle = -75f,
                    sweepAngle = 110f,
                    useCenter = false,
                    topLeft = Offset(10f * s, -26f * s),
                    size = Size(24f * s, 34f * s),
                    style = Stroke(width = 4.5f * s)
                )
            }
            HeroClass.SOUL_REAVER -> {
                // Crescent rift scythe
                drawLine(
                    color = Color(0xFF4A148C).copy(alpha = koAlpha),
                    start = Offset(12f * s, 26f * s),
                    end = Offset(24f * s, -28f * s),
                    strokeWidth = 3.8f * s
                )
                drawArc(
                    color = Color(0xFFCE93D8).copy(alpha = koAlpha),
                    startAngle = -140f,
                    sweepAngle = 135f,
                    useCenter = false,
                    topLeft = Offset(12f * s, -34f * s),
                    size = Size(26f * s, 18f * s),
                    style = Stroke(width = 4.5f * s)
                )
            }
            HeroClass.BEAST_CALLER, HeroClass.ALCHEMIST_TACTICIAN -> {
                // Bell-staff / Elixir Flask-Cane
                val accent = if (heroClass == HeroClass.BEAST_CALLER) Color(0xFFFFE082) else Color(0xFF69F0AE)
                drawLine(
                    color = Color(0xFF795548).copy(alpha = koAlpha),
                    start = Offset(15f * s, 24f * s),
                    end = Offset(22f * s, -22f * s),
                    strokeWidth = 3.5f * s
                )
                drawRoundRect(
                    color = accent.copy(alpha = koAlpha),
                    topLeft = Offset(16f * s, -30f * s),
                    size = Size(12f * s, 11f * s),
                    cornerRadius = CornerRadius(4f * s, 4f * s)
                )
            }
        }

        // Active Guard barrier ring
        if (guarding) {
            drawCircle(
                color = Color(0xFF4CC9F0).copy(alpha = 0.25f),
                radius = 40f * s,
                center = Offset(0f, -4f * s)
            )
            drawCircle(
                color = Color(0xFF80ED99),
                radius = 40f * s,
                center = Offset(0f, -4f * s),
                style = Stroke(width = 3f * s)
            )
        }
    }
}

internal fun DrawScope.drawCompanionBattleSprite(
    center: Offset,
    spriteScale: Float,
    element: String,
    timeSec: Float,
    lungeX: Float
) {
    val hover = sin(timeSec * 5.2f + 1.2f) * 5f * spriteScale
    val pos = Offset(center.x + lungeX, center.y + hover)
    val s = spriteScale

    val bodyColor = when (element.uppercase()) {
        "EMBER", "FIRE" -> Color(0xFFFF7043)
        "FROST", "ICE", "WATER" -> Color(0xFF4FC3F7)
        "VERDANT", "NATURE", "WIND" -> Color(0xFF66BB6A)
        "ASTRAL", "LIGHT" -> Color(0xFFCE93D8)
        else -> Color(0xFFFFD54F)
    }

    // Shadow
    drawOval(
        color = Color.Black.copy(alpha = 0.30f),
        topLeft = Offset(center.x - 16f * s, center.y + 20f * s),
        size = Size(32f * s, 9f * s)
    )

    withTransform({
        translate(left = pos.x, top = pos.y)
    }) {
        // Twin spirit ears / fins
        val leftEar = Path().apply {
            moveTo(-10f * s, -8f * s)
            lineTo(-16f * s, -22f * s)
            lineTo(-2f * s, -12f * s)
            close()
        }
        val rightEar = Path().apply {
            moveTo(2f * s, -12f * s)
            lineTo(14f * s, -22f * s)
            lineTo(10f * s, -8f * s)
            close()
        }
        drawPath(leftEar, bodyColor)
        drawPath(rightEar, bodyColor)

        // Tail orb
        drawCircle(
            color = Color.White.copy(alpha = 0.85f),
            radius = 5f * s,
            center = Offset(-18f * s, 4f * s + sin(timeSec * 8f) * 3f * s)
        )

        // Round body
        drawCircle(color = bodyColor, radius = 15f * s, center = Offset.Zero)
        drawCircle(color = Color.White.copy(alpha = 0.32f), radius = 10f * s, center = Offset(-3f * s, -4f * s))

        // Cute eyes
        drawCircle(Color(0xFF1A1A2E), radius = 2.4f * s, center = Offset(3f * s, -2f * s))
        drawCircle(Color(0xFF1A1A2E), radius = 2.4f * s, center = Offset(9f * s, -2f * s))
        drawCircle(Color.White, radius = 1.0f * s, center = Offset(3.5f * s, -3f * s))
        drawCircle(Color.White, radius = 1.0f * s, center = Offset(9.5f * s, -3f * s))
    }
}

internal fun DrawScope.drawEnemyBattleSprite(
    center: Offset,
    spriteScale: Float,
    foeName: String,
    isBoss: Boolean,
    isArena: Boolean,
    isTrainingDummy: Boolean,
    phaseTwo: Boolean,
    timeSec: Float,
    lungeX: Float,
    hitFlash: Boolean,
    koAlpha: Float
) {
    val archetype = resolveEnemyArchetype(foeName, isBoss, isArena, isTrainingDummy)
    val bob = sin(timeSec * 3.4f + 0.5f) * (if (isBoss) 5f else 4f) * spriteScale
    val base = Offset(center.x - lungeX, center.y + bob)
    val s = spriteScale * (if (isBoss) 1.24f else 1.05f)

    // Ground shadow
    drawOval(
        color = Color.Black.copy(alpha = 0.48f * koAlpha),
        topLeft = Offset(center.x - 36f * s - lungeX * 0.4f, center.y + 34f * s),
        size = Size(72f * s, 16f * s)
    )

    withTransform({
        translate(left = base.x, top = base.y)
    }) {
        // Phase II boss aura ring
        if (phaseTwo && koAlpha > 0.2f) {
            drawCircle(
                color = Color(0xFFFF5252).copy(alpha = 0.24f * koAlpha),
                radius = 52f * s + sin(timeSec * 9f) * 4f * s,
                center = Offset(0f, -4f * s)
            )
            drawCircle(
                color = Color(0xFFFFAB40).copy(alpha = 0.72f * koAlpha),
                radius = 52f * s,
                center = Offset(0f, -4f * s),
                style = Stroke(width = 3f * s)
            )
        }

        when (archetype) {
            RetroEnemyArchetype.TRAINING_DUMMY -> {
                val wood = if (hitFlash) Color.White else Color(0xFF9C6644)
                val straw = if (hitFlash) Color(0xFFFFF8E1) else Color(0xFFDDA15E)
                // Stand & crossbar
                drawRect(wood.copy(alpha = koAlpha), Offset(-5f * s, -22f * s), Size(10f * s, 58f * s))
                drawRect(wood.copy(alpha = koAlpha), Offset(-32f * s, -12f * s), Size(64f * s, 8f * s))
                drawRoundRect(wood.copy(alpha = koAlpha), Offset(-20f * s, 30f * s), Size(40f * s, 8f * s), CornerRadius(3f * s, 3f * s))
                // Burlap torso with bullseye target
                drawRoundRect(straw.copy(alpha = koAlpha), Offset(-18f * s, -16f * s), Size(36f * s, 38f * s), CornerRadius(9f * s, 9f * s))
                drawCircle(Color(0xFFD32F2F).copy(alpha = koAlpha), 11f * s, Offset(0f, 3f * s))
                drawCircle(Color.White.copy(alpha = koAlpha), 7f * s, Offset(0f, 3f * s))
                drawCircle(Color(0xFFD32F2F).copy(alpha = koAlpha), 3.5f * s, Offset(0f, 3f * s))
                // Sack head
                drawCircle(straw.copy(alpha = koAlpha), 13f * s, Offset(0f, -29f * s))
                // Stitched X eyes
                drawLine(Color(0xFF3E2723).copy(alpha = koAlpha), Offset(-6f * s, -32f * s), Offset(-2f * s, -28f * s), 2.5f * s)
                drawLine(Color(0xFF3E2723).copy(alpha = koAlpha), Offset(-2f * s, -32f * s), Offset(-6f * s, -28f * s), 2.5f * s)
                drawLine(Color(0xFF3E2723).copy(alpha = koAlpha), Offset(2f * s, -32f * s), Offset(6f * s, -28f * s), 2.5f * s)
                drawLine(Color(0xFF3E2723).copy(alpha = koAlpha), Offset(6f * s, -32f * s), Offset(2f * s, -28f * s), 2.5f * s)
            }
            RetroEnemyArchetype.SLIME_WISP -> {
                val slimeBody = if (hitFlash) Color.White else if (isBoss) Color(0xFFAB47BC) else Color(0xFF29B6F6)
                val path = Path().apply {
                    moveTo(0f, -34f * s)
                    cubicTo(12f * s, -14f * s, 32f * s, -2f * s, 28f * s, 18f * s)
                    cubicTo(24f * s, 32f * s, -24f * s, 32f * s, -28f * s, 18f * s)
                    cubicTo(-32f * s, -2f * s, -12f * s, -14f * s, 0f, -34f * s)
                    close()
                }
                drawPath(path, slimeBody.copy(alpha = koAlpha))
                drawCircle(Color.White.copy(alpha = 0.45f * koAlpha), 6f * s, Offset(-11f * s, -4f * s))
                // Iconic JRPG wide smile & eyes
                drawCircle(Color.White.copy(alpha = koAlpha), 6f * s, Offset(-9f * s, 6f * s))
                drawCircle(Color.White.copy(alpha = koAlpha), 6f * s, Offset(9f * s, 6f * s))
                drawCircle(Color.Black.copy(alpha = koAlpha), 2.8f * s, Offset(-9f * s, 6f * s))
                drawCircle(Color.Black.copy(alpha = koAlpha), 2.8f * s, Offset(9f * s, 6f * s))
                drawArc(
                    color = Color(0xFFD32F2F).copy(alpha = koAlpha),
                    startAngle = 15f,
                    sweepAngle = 150f,
                    useCenter = false,
                    topLeft = Offset(-13f * s, 12f * s),
                    size = Size(26f * s, 12f * s),
                    style = Stroke(width = 3f * s)
                )
                if (isBoss) {
                    val crown = Path().apply {
                        moveTo(-12f * s, -26f * s)
                        lineTo(-10f * s, -42f * s)
                        lineTo(-3f * s, -32f * s)
                        lineTo(0f, -45f * s)
                        lineTo(3f * s, -32f * s)
                        lineTo(10f * s, -42f * s)
                        lineTo(12f * s, -26f * s)
                        close()
                    }
                    drawPath(crown, Color(0xFFFFD54F).copy(alpha = koAlpha))
                }
            }
            RetroEnemyArchetype.GOLEM_CONSTRUCT -> {
                val stone = if (hitFlash) Color.White else Color(0xFF607D8B)
                val core = if (hitFlash) Color.White else if (phaseTwo) Color(0xFFFF5252) else Color(0xFF4CC9F0)
                // Floating shoulders
                drawRoundRect(stone.copy(alpha = koAlpha), Offset(-42f * s, -20f * s), Size(18f * s, 32f * s), CornerRadius(5f * s, 5f * s))
                drawRoundRect(stone.copy(alpha = koAlpha), Offset(24f * s, -20f * s), Size(18f * s, 32f * s), CornerRadius(5f * s, 5f * s))
                // Chestplate
                drawRoundRect(stone.copy(alpha = koAlpha), Offset(-24f * s, -26f * s), Size(48f * s, 54f * s), CornerRadius(8f * s, 8f * s))
                // Glowing core rune
                drawCircle(core.copy(alpha = koAlpha), 11f * s, Offset(0f, 0f))
                drawCircle(Color.White.copy(alpha = 0.8f * koAlpha), 5f * s, Offset(0f, 0f))
                // Head visor
                drawRoundRect(stone.copy(alpha = koAlpha), Offset(-14f * s, -44f * s), Size(28f * s, 18f * s), CornerRadius(4f * s, 4f * s))
                drawRect(core.copy(alpha = koAlpha), Offset(-10f * s, -38f * s), Size(20f * s, 5f * s))
            }
            RetroEnemyArchetype.DRAKE_WYRM -> {
                val scales = if (hitFlash) Color.White else if (phaseTwo) Color(0xFFD50000) else Color(0xFFE65100)
                val belly = if (hitFlash) Color.White else Color(0xFFFFCC80)
                // Wings
                val lWing = Path().apply {
                    moveTo(-10f * s, -12f * s)
                    lineTo(-48f * s, -38f * s)
                    lineTo(-34f * s, 4f * s)
                    close()
                }
                val rWing = Path().apply {
                    moveTo(10f * s, -12f * s)
                    lineTo(48f * s, -38f * s)
                    lineTo(34f * s, 4f * s)
                    close()
                }
                drawPath(lWing, scales.copy(alpha = 0.9f * koAlpha))
                drawPath(rWing, scales.copy(alpha = 0.9f * koAlpha))
                // Body
                drawOval(scales.copy(alpha = koAlpha), Offset(-24f * s, -18f * s), Size(48f * s, 48f * s))
                drawOval(belly.copy(alpha = koAlpha), Offset(-14f * s, -6f * s), Size(28f * s, 32f * s))
                // Head & horns facing left
                drawCircle(scales.copy(alpha = koAlpha), 16f * s, Offset(-14f * s, -26f * s))
                drawPath(
                    Path().apply {
                        moveTo(-8f * s, -38f * s); lineTo(2f * s, -52f * s); lineTo(0f, -34f * s); close()
                    },
                    Color(0xFFFFE082).copy(alpha = koAlpha)
                )
                drawCircle(Color(0xFFFFEA00).copy(alpha = koAlpha), 4f * s, Offset(-20f * s, -28f * s))
                drawCircle(Color.Black.copy(alpha = koAlpha), 1.8f * s, Offset(-21f * s, -28f * s))
            }
            RetroEnemyArchetype.DUELIST_RIVAL -> {
                val cloak = if (hitFlash) Color.White else if (isArena) Color(0xFF5E35B1) else Color(0xFF37474F)
                val blade = if (hitFlash) Color.White else Color(0xFFECEFF1)
                // Cloak & torso
                drawPath(
                    Path().apply {
                        moveTo(-18f * s, -14f * s); lineTo(18f * s, -14f * s); lineTo(28f * s, 34f * s); lineTo(-28f * s, 34f * s); close()
                    },
                    cloak.copy(alpha = koAlpha)
                )
                // Head & crest
                drawCircle(Color(0xFF263238).copy(alpha = koAlpha), 13f * s, Offset(0f, -26f * s))
                drawCircle(Color(0xFFFF7043).copy(alpha = koAlpha), 2.8f * s, Offset(-6f * s, -26f * s))
                drawCircle(Color(0xFFFF7043).copy(alpha = koAlpha), 2.8f * s, Offset(2f * s, -26f * s))
                // Rival blade pointed left
                drawLine(blade.copy(alpha = koAlpha), Offset(-14f * s, 2f * s), Offset(-42f * s, -24f * s), 5f * s)
                drawLine(Color(0xFFFFD54F).copy(alpha = koAlpha), Offset(-10f * s, -4f * s), Offset(-20f * s, 8f * s), 4f * s)
            }
            RetroEnemyArchetype.ARCANE_BOSS -> {
                val robe = if (hitFlash) Color.White else Color(0xFF4A148C)
                val trim = if (hitFlash) Color.White else Color(0xFFFFD54F)
                // Orbiting sigils
                for (i in 0 until 3) {
                    val ang = timeSec * 2.2f + i * (2f * PI.toFloat() / 3f)
                    val ox = cos(ang) * 38f * s
                    val oy = sin(ang) * 20f * s - 8f * s
                    drawCircle(trim.copy(alpha = 0.85f * koAlpha), 5f * s, Offset(ox, oy))
                }
                // Towering robe
                drawPath(
                    Path().apply {
                        moveTo(0f, -44f * s); lineTo(30f * s, 34f * s); lineTo(-30f * s, 34f * s); close()
                    },
                    robe.copy(alpha = koAlpha)
                )
                drawLine(trim.copy(alpha = koAlpha), Offset(0f, -24f * s), Offset(0f, 34f * s), 4f * s)
                // Crowned void head
                drawCircle(Color(0xFF120024).copy(alpha = koAlpha), 15f * s, Offset(0f, -26f * s))
                drawCircle(Color(0xFF00E5FF).copy(alpha = koAlpha), 3.2f * s, Offset(-5f * s, -26f * s))
                drawCircle(Color(0xFF00E5FF).copy(alpha = koAlpha), 3.2f * s, Offset(5f * s, -26f * s))
                // Halo crown
                drawArc(
                    color = trim.copy(alpha = koAlpha),
                    startAngle = 190f,
                    sweepAngle = 160f,
                    useCenter = false,
                    topLeft = Offset(-20f * s, -52f * s),
                    size = Size(40f * s, 26f * s),
                    style = Stroke(width = 3.5f * s)
                )
            }
        }
    }
}
