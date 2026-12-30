package com.example.ui.auth

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.model.ArmorTextureFinish
import com.example.model.CharacterAppearanceDna
import com.example.model.DistinguishingMark
import com.example.model.HairStyleOption
import com.example.model.HeroAuraPreset
import com.example.model.HeroClass
import com.example.model.HeroCloakStyle
import com.example.model.HeroGender
import com.example.model.HeroOrnamentStyle
import com.example.model.HeroRace
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Full-body layered live hero renderer for Character Creation Studio.
 * Visually reflects every single customization option in real time:
 * gender-distinct anatomy (clearly masculine Human Male vs feminine Human Female),
 * race features, body build, stature scale, hair style & dye, eye glow,
 * ornaments, distinguishing marks, cloak, armor finish, primary/secondary trim,
 * class weapon, aura preset, orbit stars, and lighting brightness/contrast.
 */
@Composable
fun HeroLivePreviewCanvas(
    dna: CharacterAppearanceDna,
    lowGraphicsMode: Boolean,
    modifier: Modifier = Modifier
) {
    val breathPhase = if (lowGraphicsMode) {
        0f
    } else {
        val transition = rememberInfiniteTransition(label = "hero_idle_breath")
        val value by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "breath_offset"
        )
        value
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        if (w <= 1f || h <= 1f) return@Canvas
        val cx = w * 0.5f
        val groundY = h * 0.90f

        // Compute scale from stature slider & body build
        val stature = dna.statureScale.coerceIn(0.88f, 1.14f)
        val build = dna.bodyBuild.widthFactor.coerceIn(0.88f, 1.26f)
        val isMale = dna.gender == HeroGender.MALE
        val breathPx = (breathPhase - 0.5f) * h * 0.012f

        val heroHeight = (h * 0.78f * stature).coerceAtMost(h * 0.88f)
        val unit = heroHeight / 100f // 100 vertical units from crown (0) to boots (100)
        val topY = groundY - heroHeight + breathPx

        val skinBase = adjustTone(raceSkinColor(dna.race, isMale), dna.brightnessShift, dna.contrastFactor)
        val skinShadow = skinBase.copy(
            red = (skinBase.red * 0.74f).coerceIn(0f, 1f),
            green = (skinBase.green * 0.70f).coerceIn(0f, 1f),
            blue = (skinBase.blue * 0.72f).coerceIn(0f, 1f)
        )
        val armorBase = adjustTone(Color(dna.armorFinish.tintHex), dna.brightnessShift, dna.contrastFactor)
        val armorDark = armorBase.copy(
            red = (armorBase.red * 0.42f).coerceIn(0f, 1f),
            green = (armorBase.green * 0.42f).coerceIn(0f, 1f),
            blue = (armorBase.blue * 0.48f).coerceIn(0f, 1f)
        )
        val armorBright = Color(
            red = (armorBase.red * 0.65f + 0.35f).coerceIn(0f, 1f),
            green = (armorBase.green * 0.65f + 0.35f).coerceIn(0f, 1f),
            blue = (armorBase.blue * 0.65f + 0.35f).coerceIn(0f, 1f)
        )
        val hairColor = dna.hairColor
        val hairHighlight = Color(
            red = (hairColor.red * 0.72f + 0.28f).coerceIn(0f, 1f),
            green = (hairColor.green * 0.72f + 0.28f).coerceIn(0f, 1f),
            blue = (hairColor.blue * 0.72f + 0.28f).coerceIn(0f, 1f)
        )
        val primary = dna.primaryAccent
        val secondary = dna.secondaryAccent

        // 1. Pedestal glow & ground shadow
        drawHeroPedestal(cx, groundY, w * 0.34f * build, h * 0.055f, primary, secondary, lowGraphicsMode)

        // 2. Back Aura preset behind hero
        if (!lowGraphicsMode) {
            drawHeroAura(dna.auraPreset, cx, topY + heroHeight * 0.45f, heroHeight * 0.48f, primary, secondary, breathPhase)
        }

        // 3. Back Cloak / Cape flowing behind shoulders
        drawBackCloak(dna.cloakStyle, cx, topY, unit, build, isMale, primary, secondary, armorDark)

        // 4. Back Hair layer (for longer styles)
        drawBackHair(dna.hairStyle, cx, topY + 13.5f * unit, unit, isMale, hairColor, hairHighlight)

        // 5. Legs, Greaves & Boots
        val hipW = (if (isMale) 10.5f else 11.2f) * unit * build
        val waistW = (if (isMale) 11.4f else 8.8f) * unit * build
        val shoulderW = (if (isMale) 18.2f else 13.4f) * unit * build
        val neckW = (if (isMale) 5.1f else 3.8f) * unit

        val bootTopY = topY + 78f * unit
        val legW = (if (isMale) 5.8f else 4.9f) * unit * build
        listOf(-1f, 1f).forEach { side ->
            val lx = cx + side * (hipW * 0.56f)
            // Thigh / trousers
            drawRoundRect(
                color = armorDark,
                topLeft = Offset(lx - legW * 0.5f, topY + 54f * unit),
                size = Size(legW, 26f * unit),
                cornerRadius = CornerRadius(legW * 0.35f)
            )
            // Knee pad
            drawCircle(
                color = primary,
                radius = legW * 0.34f,
                center = Offset(lx, topY + 71f * unit)
            )
            // Armored greave / boot
            val bootPath = Path().apply {
                moveTo(lx - legW * 0.46f, bootTopY)
                lineTo(lx + legW * 0.46f, bootTopY)
                lineTo(lx + legW * 0.56f + side * 2f * unit, groundY)
                lineTo(lx - legW * 0.52f, groundY)
                close()
            }
            drawPath(bootPath, color = armorBase)
            drawPath(bootPath, color = primary.copy(alpha = 0.7f), style = Stroke(width = 1.4f))
        }

        // 6. Torso & Armored Breastplate (gender-distinct V-taper vs hourglass!)
        val torsoTopY = topY + 25.5f * unit
        val torsoMidY = topY + 46f * unit
        val torsoBotY = topY + 58f * unit
        val torsoPath = Path().apply {
            moveTo(cx - shoulderW, torsoTopY + 3f * unit)
            quadraticTo(cx, torsoTopY - 2f * unit, cx + shoulderW, torsoTopY + 3f * unit)
            lineTo(cx + waistW, torsoMidY)
            lineTo(cx + hipW, torsoBotY)
            lineTo(cx - hipW, torsoBotY)
            lineTo(cx - waistW, torsoMidY)
            close()
        }
        drawPath(
            path = torsoPath,
            brush = Brush.verticalGradient(
                colors = listOf(armorBright, armorBase, armorDark),
                startY = torsoTopY,
                endY = torsoBotY
            )
        )
        // Armor sheen / seam line matching ArmorTextureFinish
        drawArmorFinishDetail(dna.armorFinish, cx, torsoTopY, torsoBotY, shoulderW, primary, secondary, unit)
        drawPath(torsoPath, color = primary.copy(alpha = 0.85f), style = Stroke(width = (1.5f * unit).coerceAtLeast(1.2f)))

        // Belt & waist crest
        drawRoundRect(
            color = primary.copy(alpha = 0.9f),
            topLeft = Offset(cx - waistW * 1.04f, torsoMidY - 1.2f * unit),
            size = Size(waistW * 2.08f, 3.8f * unit),
            cornerRadius = CornerRadius(2f * unit)
        )
        drawCircle(secondary, radius = 2.6f * unit, center = Offset(cx, torsoMidY + 0.7f * unit))

        // 7. Arms & Gauntlets
        val armW = (if (isMale) 4.9f else 3.7f) * unit * build
        listOf(-1f, 1f).forEach { side ->
            val ax = cx + side * (shoulderW + armW * 0.25f)
            drawRoundRect(
                color = armorDark,
                topLeft = Offset(ax - armW * 0.5f, torsoTopY + 4f * unit),
                size = Size(armW, 25f * unit),
                cornerRadius = CornerRadius(armW * 0.4f)
            )
            // Bracer / Gauntlet
            drawRoundRect(
                color = armorBase,
                topLeft = Offset(ax - armW * 0.52f, torsoTopY + 19f * unit),
                size = Size(armW * 1.04f, 10f * unit),
                cornerRadius = CornerRadius(armW * 0.35f)
            )
            // Hand
            drawCircle(skinBase, radius = armW * 0.45f, center = Offset(ax, torsoTopY + 30.5f * unit))
        }

        // 8. Class Weapon held in right hand!
        drawClassWeapon(
            heroClass = dna.heroClass,
            handX = cx + shoulderW + armW * 0.25f,
            handY = torsoTopY + 30.5f * unit,
            unit = unit,
            primary = primary,
            secondary = secondary
        )

        // 9. Front Cloak Trim / Scarf / Pauldrons / Gorget
        drawFrontCloakAndPauldrons(dna.cloakStyle, cx, torsoTopY, shoulderW, unit, isMale, primary, secondary, armorBright)

        // 10. Neck (thicker on male, slender on female)
        drawRect(
            color = skinShadow,
            topLeft = Offset(cx - neckW * 0.5f, topY + 20.5f * unit),
            size = Size(neckW, 7f * unit)
        )

        // 11. Race Ears & Drakkin Horns behind head
        val headCy = topY + 13.5f * unit
        val headRx = (if (isMale) 7.7f else 6.8f) * unit
        val headRy = (if (isMale) 9.4f else 8.8f) * unit
        drawRaceHeadFeaturesBack(dna.race, cx, headCy, headRx, headRy, unit, skinBase, primary, secondary)

        // 12. Head Shape — DISTINCT masculine square jaw vs feminine soft oval!
        val headPath = if (isMale) {
            Path().apply {
                moveTo(cx - headRx, headCy - headRy * 0.55f)
                quadraticTo(cx, headCy - headRy * 1.15f, cx + headRx, headCy - headRy * 0.55f)
                lineTo(cx + headRx * 0.96f, headCy + headRy * 0.38f)
                lineTo(cx + headRx * 0.56f, headCy + headRy * 0.96f) // strong squared chin corner
                lineTo(cx - headRx * 0.56f, headCy + headRy * 0.96f)
                lineTo(cx - headRx * 0.96f, headCy + headRy * 0.38f)
                close()
            }
        } else {
            Path().apply {
                moveTo(cx - headRx, headCy - headRy * 0.45f)
                quadraticTo(cx, headCy - headRy * 1.12f, cx + headRx, headCy - headRy * 0.45f)
                quadraticTo(cx + headRx * 0.92f, headCy + headRy * 0.55f, cx, headCy + headRy * 0.96f) // tapered oval chin
                quadraticTo(cx - headRx * 0.92f, headCy + headRy * 0.55f, cx - headRx, headCy - headRy * 0.45f)
                close()
            }
        }
        drawPath(
            path = headPath,
            brush = Brush.verticalGradient(
                colors = listOf(skinBase, skinBase, skinShadow),
                startY = headCy - headRy,
                endY = headCy + headRy
            )
        )

        // Subtle masculine jawline shadow / trimmed stubble vs feminine soft cheek blush
        if (isMale) {
            val stubble = Path().apply {
                moveTo(cx - headRx * 0.80f, headCy + headRy * 0.36f)
                lineTo(cx - headRx * 0.46f, headCy + headRy * 0.90f)
                lineTo(cx + headRx * 0.46f, headCy + headRy * 0.90f)
                lineTo(cx + headRx * 0.80f, headCy + headRy * 0.36f)
                quadraticTo(cx, headCy + headRy * 0.52f, cx - headRx * 0.80f, headCy + headRy * 0.36f)
                close()
            }
            drawPath(stubble, color = Color(0x281B1410))
            // Dwarf male braided beard!
            if (dna.race == HeroRace.IRONHEART_DWARF) {
                val beard = Path().apply {
                    moveTo(cx - headRx * 0.82f, headCy + headRy * 0.32f)
                    lineTo(cx + headRx * 0.82f, headCy + headRy * 0.32f)
                    lineTo(cx + headRx * 0.45f, headCy + headRy * 1.65f)
                    lineTo(cx, headCy + headRy * 1.92f)
                    lineTo(cx - headRx * 0.45f, headCy + headRy * 1.65f)
                    close()
                }
                drawPath(beard, color = hairColor)
                drawLine(primary, Offset(cx - 2f * unit, headCy + headRy * 1.4f), Offset(cx + 2f * unit, headCy + headRy * 1.4f), strokeWidth = 2f * unit)
            }
        } else {
            drawCircle(Color(0x26FF8A80), radius = 1.9f * unit, center = Offset(cx - headRx * 0.52f, headCy + headRy * 0.24f))
            drawCircle(Color(0x26FF8A80), radius = 1.9f * unit, center = Offset(cx + headRx * 0.52f, headCy + headRy * 0.24f))
        }

        // 13. Expressive Brows, Eyes with Live Eye Glow Resonance, Nose & Mouth
        val eyeY = headCy - headRy * 0.04f
        val eyeOffset = headRx * 0.40f
        val eyeR = (if (isMale) 1.35f else 1.55f) * unit
        listOf(-1f, 1f).forEach { side ->
            val ex = cx + side * eyeOffset
            // Sclera
            drawOval(
                color = Color(0xFFF5F7FB),
                topLeft = Offset(ex - eyeR * 1.15f, eyeY - eyeR * 0.7f),
                size = Size(eyeR * 2.3f, eyeR * 1.4f)
            )
            // Glowing iris in chosen Eye Glow color
            if (!lowGraphicsMode) {
                drawCircle(dna.eyeGlowColor.copy(alpha = 0.40f), radius = eyeR * 1.4f, center = Offset(ex, eyeY))
            }
            drawCircle(dna.eyeGlowColor, radius = eyeR * 0.68f, center = Offset(ex, eyeY))
            drawCircle(Color(0xFF0E1320), radius = eyeR * 0.30f, center = Offset(ex, eyeY))
            // Eyebrow (heavier & straighter on male, arched & graceful on female)
            if (isMale) {
                drawLine(
                    color = hairColor,
                    start = Offset(ex - side * eyeR * 1.2f, eyeY - eyeR * 1.15f),
                    end = Offset(ex + side * eyeR * 1.1f, eyeY - eyeR * 1.50f),
                    strokeWidth = (1.35f * unit).coerceAtLeast(1.6f),
                    cap = StrokeCap.Round
                )
            } else {
                val brow = Path().apply {
                    moveTo(ex - side * eyeR * 1.1f, eyeY - eyeR * 1.25f)
                    quadraticTo(ex, eyeY - eyeR * 1.9f, ex + side * eyeR * 1.25f, eyeY - eyeR * 1.3f)
                }
                drawPath(brow, color = hairColor, style = Stroke(width = (0.85f * unit).coerceAtLeast(1.2f), cap = StrokeCap.Round))
            }
        }
        // Subtle nose bridge & mouth
        drawLine(
            color = skinShadow,
            start = Offset(cx, headCy + 0.5f * unit),
            end = Offset(cx - 0.5f * unit, headCy + headRy * 0.34f),
            strokeWidth = (0.75f * unit).coerceAtLeast(1f),
            cap = StrokeCap.Round
        )
        drawLine(
            color = if (isMale) Color(0xFF7B4E42) else Color(0xFFC96A6E),
            start = Offset(cx - 2.1f * unit, headCy + headRy * 0.56f),
            end = Offset(cx + 2.1f * unit, headCy + headRy * 0.56f),
            strokeWidth = (if (isMale) 0.9f else 1.25f) * unit,
            cap = StrokeCap.Round
        )

        // 14. Distinguishing Mark on Face
        drawFaceMark(dna.distinguishingMark, cx, headCy, headRx, headRy, unit, primary, secondary)

        // 15. Front Hair Layer (all 6 styles in exact Hair Dye color!)
        drawFrontHair(dna.hairStyle, cx, headCy, headRx, headRy, unit, isMale, hairColor, hairHighlight)

        // 16. Head Ornament & Regalia
        drawHeadOrnament(dna.ornamentStyle, cx, headCy, headRx, headRy, unit, primary, secondary)

        // 17. Orbit Stars / Constellation Motes
        if (!lowGraphicsMode && dna.constellationCount > 0) {
            val baseAngle = (dna.seedCode.hashCode() % 360) * (PI / 180.0)
            for (i in 0 until dna.constellationCount) {
                val ang = baseAngle + i * (2.0 * PI / dna.constellationCount) + breathPhase * 0.45
                val rx = w * 0.36f
                val ry = heroHeight * 0.36f
                val sx = cx + cos(ang).toFloat() * rx
                val sy = (topY + heroHeight * 0.40f) + sin(ang).toFloat() * ry
                val c = if (i % 2 == 0) primary else secondary
                drawCircle(c.copy(alpha = 0.4f), radius = 3.2f * unit, center = Offset(sx, sy))
                drawCircle(Color.White, radius = 1.15f * unit, center = Offset(sx, sy))
            }
        }
    }
}

private fun raceSkinColor(race: HeroRace, isMale: Boolean): Color = when (race) {
    HeroRace.HUMAN -> if (isMale) Color(0xFFD6A481) else Color(0xFFE5BCA0)
    HeroRace.SYLVAN_ELF -> if (isMale) Color(0xFFE4D1BE) else Color(0xFFEDDCD0)
    HeroRace.IRONHEART_DWARF -> if (isMale) Color(0xFFC99374) else Color(0xFFD8A889)
    HeroRace.DRAKKIN -> if (isMale) Color(0xFFB57A60) else Color(0xFFC78D71)
    HeroRace.STARBOUND_ASTRALI -> if (isMale) Color(0xFFB9BCE8) else Color(0xFFCBD0F5)
}

private fun adjustTone(base: Color, brightnessShift: Float, contrast: Float): Color {
    val b = brightnessShift / 100f
    fun ch(c: Float): Float = (((c - 0.5f) * contrast + 0.5f) + b).coerceIn(0f, 1f)
    return Color(ch(base.red), ch(base.green), ch(base.blue), base.alpha)
}

private fun DrawScope.drawHeroPedestal(
    cx: Float,
    groundY: Float,
    rx: Float,
    ry: Float,
    primary: Color,
    secondary: Color,
    lowGfx: Boolean
) {
    if (!lowGfx) {
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(primary.copy(alpha = 0.34f), secondary.copy(alpha = 0.14f), Color.Transparent),
                center = Offset(cx, groundY),
                radius = rx * 1.4f
            ),
            topLeft = Offset(cx - rx * 1.25f, groundY - ry * 1.6f),
            size = Size(rx * 2.5f, ry * 3.2f)
        )
    }
    drawOval(
        color = Color(0x99080B18),
        topLeft = Offset(cx - rx, groundY - ry * 0.7f),
        size = Size(rx * 2f, ry * 1.5f)
    )
    drawOval(
        color = primary.copy(alpha = 0.75f),
        topLeft = Offset(cx - rx, groundY - ry * 0.7f),
        size = Size(rx * 2f, ry * 1.5f),
        style = Stroke(width = 2f)
    )
}

private fun DrawScope.drawHeroAura(
    preset: HeroAuraPreset,
    cx: Float,
    cy: Float,
    r: Float,
    primary: Color,
    secondary: Color,
    phase: Float
) {
    when (preset) {
        HeroAuraPreset.SOFT_GLEAM -> {
            drawCircle(
                brush = Brush.radialGradient(listOf(primary.copy(alpha = 0.24f), Color.Transparent), center = Offset(cx, cy), radius = r),
                radius = r,
                center = Offset(cx, cy)
            )
        }
        HeroAuraPreset.GOLDEN_EMBERS -> {
            for (i in 0 until 8) {
                val xOff = ((i * 37) % 100 - 50) / 50f * r * 0.65f
                val yOff = ((i * 23 + (phase * 40).toInt()) % 100 - 50) / 50f * r * 0.7f
                drawCircle(Color(0xFFFFB74D).copy(alpha = 0.7f), radius = 3.5f, center = Offset(cx + xOff, cy + yOff))
            }
        }
        HeroAuraPreset.AETHER_RING -> {
            drawCircle(
                color = secondary.copy(alpha = 0.55f),
                radius = r * (0.86f + phase * 0.08f),
                center = Offset(cx, cy),
                style = Stroke(width = 2.5f)
            )
        }
        HeroAuraPreset.VOID_WISPS -> {
            for (i in 0 until 4) {
                val a = i * (PI / 2.0) + phase * 0.6
                drawCircle(
                    color = Color(0xFFB388FF).copy(alpha = 0.36f),
                    radius = r * 0.24f,
                    center = Offset(cx + cos(a).toFloat() * r * 0.65f, cy + sin(a).toFloat() * r * 0.45f)
                )
            }
        }
        HeroAuraPreset.EMERALD_PETALS -> {
            for (i in 0 until 7) {
                val a = i * (2.0 * PI / 7.0) + phase * 0.5
                drawOval(
                    color = Color(0xFF69F0AE).copy(alpha = 0.65f),
                    topLeft = Offset(cx + cos(a).toFloat() * r * 0.7f - 5f, cy + sin(a).toFloat() * r * 0.5f - 3f),
                    size = Size(10f, 6f)
                )
            }
        }
    }
}

private fun DrawScope.drawBackCloak(
    style: HeroCloakStyle,
    cx: Float,
    topY: Float,
    unit: Float,
    build: Float,
    isMale: Boolean,
    primary: Color,
    secondary: Color,
    dark: Color
) {
    val spread = when (style) {
        HeroCloakStyle.NOMAD_CLOAK -> 22f
        HeroCloakStyle.VANGUARD_MANTLE -> 26f
        HeroCloakStyle.ASTRAL_VESTMENT -> 28f
        HeroCloakStyle.EMBER_PLATE -> 20f
    } * unit * build
    val base = if (style == HeroCloakStyle.ASTRAL_VESTMENT) secondary.copy(alpha = 0.55f) else dark.copy(alpha = 0.90f)
    val cape = Path().apply {
        moveTo(cx - (if (isMale) 15f else 12f) * unit * build, topY + 27f * unit)
        lineTo(cx + (if (isMale) 15f else 12f) * unit * build, topY + 27f * unit)
        lineTo(cx + spread, topY + 86f * unit)
        quadraticTo(cx, topY + 91f * unit, cx - spread, topY + 86f * unit)
        close()
    }
    drawPath(cape, color = base)
    drawPath(cape, color = primary.copy(alpha = 0.60f), style = Stroke(width = 1.4f))
}

private fun DrawScope.drawFrontCloakAndPauldrons(
    style: HeroCloakStyle,
    cx: Float,
    torsoTopY: Float,
    shoulderW: Float,
    unit: Float,
    isMale: Boolean,
    primary: Color,
    secondary: Color,
    armorBright: Color
) {
    val pSize = (if (isMale) 6.6f else 4.9f) * unit
    listOf(-1f, 1f).forEach { side ->
        drawOval(
            color = armorBright,
            topLeft = Offset(cx + side * shoulderW - pSize * 0.6f, torsoTopY + 0.5f * unit),
            size = Size(pSize * 1.25f, pSize * 0.95f)
        )
        drawOval(
            color = primary,
            topLeft = Offset(cx + side * shoulderW - pSize * 0.6f, torsoTopY + 0.5f * unit),
            size = Size(pSize * 1.25f, pSize * 0.95f),
            style = Stroke(width = (1.1f * unit).coerceAtLeast(1.2f))
        )
    }
    when (style) {
        HeroCloakStyle.NOMAD_CLOAK -> {
            val scarf = Path().apply {
                moveTo(cx - shoulderW * 0.72f, torsoTopY + 2f * unit)
                quadraticTo(cx, torsoTopY + 10f * unit, cx + shoulderW * 0.72f, torsoTopY + 2f * unit)
            }
            drawPath(scarf, color = secondary, style = Stroke(width = 4.2f * unit, cap = StrokeCap.Round))
            drawCircle(primary, radius = 2.4f * unit, center = Offset(cx, torsoTopY + 6.5f * unit))
        }
        HeroCloakStyle.VANGUARD_MANTLE -> {
            val trim = Path().apply {
                moveTo(cx - shoulderW * 0.9f, torsoTopY + 2f * unit)
                lineTo(cx, torsoTopY + 11f * unit)
                lineTo(cx + shoulderW * 0.9f, torsoTopY + 2f * unit)
            }
            drawPath(trim, color = primary, style = Stroke(width = 3.2f * unit, cap = StrokeCap.Round))
        }
        HeroCloakStyle.ASTRAL_VESTMENT -> {
            drawArc(
                color = secondary,
                startAngle = 15f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(cx - shoulderW * 0.6f, torsoTopY - 2f * unit),
                size = Size(shoulderW * 1.2f, 13f * unit),
                style = Stroke(width = 2.5f * unit, cap = StrokeCap.Round)
            )
        }
        HeroCloakStyle.EMBER_PLATE -> {
            val gorget = Path().apply {
                moveTo(cx - shoulderW * 0.58f, torsoTopY + 1f * unit)
                lineTo(cx, torsoTopY + 8f * unit)
                lineTo(cx + shoulderW * 0.58f, torsoTopY + 1f * unit)
                close()
            }
            drawPath(gorget, color = Color(0xFFFF7043).copy(alpha = 0.75f))
            drawPath(gorget, color = primary, style = Stroke(width = 1.6f * unit))
        }
    }
}

private fun DrawScope.drawArmorFinishDetail(
    finish: ArmorTextureFinish,
    cx: Float,
    topY: Float,
    botY: Float,
    shoulderW: Float,
    primary: Color,
    secondary: Color,
    unit: Float
) {
    when (finish) {
        ArmorTextureFinish.MATTE_LEATHER -> {
            drawLine(primary.copy(alpha = 0.55f), Offset(cx - shoulderW * 0.4f, topY + 2f * unit), Offset(cx + shoulderW * 0.35f, botY - 2f * unit), strokeWidth = 2f * unit)
        }
        ArmorTextureFinish.BRUSHED_STEEL -> {
            drawLine(Color.White.copy(alpha = 0.32f), Offset(cx - shoulderW * 0.45f, topY + 4f * unit), Offset(cx - shoulderW * 0.15f, botY - 4f * unit), strokeWidth = 2.4f * unit)
        }
        ArmorTextureFinish.MOLTEN_BRASS -> {
            drawLine(Color(0xFFFFD54F).copy(alpha = 0.65f), Offset(cx, topY + 3f * unit), Offset(cx, botY - 2f * unit), strokeWidth = 2.2f * unit)
        }
        ArmorTextureFinish.STARLIT_SILK -> {
            drawCircle(secondary.copy(alpha = 0.65f), radius = 3.2f * unit, center = Offset(cx, (topY + botY) * 0.46f))
        }
        ArmorTextureFinish.OBSIDIAN_SCALE -> {
            for (r in 0..2) {
                val ry = topY + (8f + r * 6f) * unit
                drawLine(primary.copy(alpha = 0.45f), Offset(cx - shoulderW * 0.45f, ry), Offset(cx, ry + 3f * unit), strokeWidth = 1.4f * unit)
                drawLine(primary.copy(alpha = 0.45f), Offset(cx + shoulderW * 0.45f, ry), Offset(cx, ry + 3f * unit), strokeWidth = 1.4f * unit)
            }
        }
    }
}

private fun DrawScope.drawRaceHeadFeaturesBack(
    race: HeroRace,
    cx: Float,
    headCy: Float,
    rx: Float,
    ry: Float,
    unit: Float,
    skin: Color,
    primary: Color,
    secondary: Color
) {
    when (race) {
        HeroRace.SYLVAN_ELF -> {
            listOf(-1f, 1f).forEach { s ->
                val ear = Path().apply {
                    moveTo(cx + s * rx * 0.85f, headCy - ry * 0.08f)
                    lineTo(cx + s * rx * 1.65f, headCy - ry * 0.42f)
                    lineTo(cx + s * rx * 0.82f, headCy + ry * 0.25f)
                    close()
                }
                drawPath(ear, color = skin)
            }
        }
        HeroRace.DRAKKIN -> {
            listOf(-1f, 1f).forEach { s ->
                val horn = Path().apply {
                    moveTo(cx + s * rx * 0.55f, headCy - ry * 0.65f)
                    quadraticTo(cx + s * rx * 1.45f, headCy - ry * 1.35f, cx + s * rx * 1.25f, headCy - ry * 1.95f)
                    lineTo(cx + s * rx * 0.85f, headCy - ry * 1.1f)
                    close()
                }
                drawPath(horn, color = primary.copy(alpha = 0.92f))
            }
        }
        HeroRace.STARBOUND_ASTRALI -> {
            drawCircle(
                color = secondary.copy(alpha = 0.6f),
                radius = rx * 1.45f,
                center = Offset(cx, headCy),
                style = Stroke(width = 1.6f * unit)
            )
        }
        else -> Unit
    }
}

private fun DrawScope.drawBackHair(
    style: HairStyleOption,
    cx: Float,
    headCy: Float,
    unit: Float,
    isMale: Boolean,
    color: Color,
    highlight: Color
) {
    val drop = when (style) {
        HairStyleOption.WILD_MANE -> if (isMale) 16f else 24f
        HairStyleOption.NOBLE_WAVE -> if (isMale) 13f else 25f
        HairStyleOption.CROWN_BRAID -> if (isMale) 11f else 21f
        HairStyleOption.RONIN_KNOT -> 8f
        HairStyleOption.SWEPT_VANGUARD -> if (isMale) 9f else 17f
        HairStyleOption.SHORT_TACTICAL -> 5f
    } * unit
    val halfW = when (style) {
        HairStyleOption.WILD_MANE -> 11.5f
        HairStyleOption.NOBLE_WAVE -> 10.2f
        else -> 8.8f
    } * unit

    if (style == HairStyleOption.RONIN_KNOT) {
        drawCircle(color, radius = 4.2f * unit, center = Offset(cx, headCy - 10.5f * unit))
    }
    if (drop > 6f * unit) {
        val back = Path().apply {
            moveTo(cx - halfW, headCy - 5f * unit)
            lineTo(cx + halfW, headCy - 5f * unit)
            lineTo(cx + halfW * 1.1f, headCy + drop)
            quadraticTo(cx, headCy + drop + 4f * unit, cx - halfW * 1.1f, headCy + drop)
            close()
        }
        drawPath(back, color = color)
        drawLine(highlight.copy(alpha = 0.25f), Offset(cx - halfW * 0.3f, headCy), Offset(cx - halfW * 0.4f, headCy + drop * 0.8f), strokeWidth = 1.6f * unit)
    }
}

private fun DrawScope.drawFrontHair(
    style: HairStyleOption,
    cx: Float,
    headCy: Float,
    rx: Float,
    ry: Float,
    unit: Float,
    isMale: Boolean,
    color: Color,
    highlight: Color
) {
    val crown = Path().apply {
        moveTo(cx - rx * 1.08f, headCy - ry * 0.10f)
        quadraticTo(cx - rx * 1.05f, headCy - ry * 1.32f, cx, headCy - ry * 1.24f)
        quadraticTo(cx + rx * 1.05f, headCy - ry * 1.32f, cx + rx * 1.08f, headCy - ry * 0.10f)
        when (style) {
            HairStyleOption.SWEPT_VANGUARD -> {
                lineTo(cx + rx * 0.55f, headCy - ry * 0.48f)
                lineTo(cx - rx * 0.15f, headCy - ry * 0.22f)
                lineTo(cx - rx * 0.72f, headCy - ry * 0.55f)
            }
            HairStyleOption.WILD_MANE -> {
                lineTo(cx + rx * 0.70f, headCy - ry * 0.32f)
                lineTo(cx + rx * 0.22f, headCy - ry * 0.18f)
                lineTo(cx - rx * 0.25f, headCy - ry * 0.36f)
                lineTo(cx - rx * 0.70f, headCy - ry * 0.20f)
            }
            HairStyleOption.CROWN_BRAID -> {
                quadraticTo(cx, headCy - ry * 0.55f, cx - rx * 1.08f, headCy - ry * 0.10f)
            }
            HairStyleOption.SHORT_TACTICAL -> {
                lineTo(cx + rx * 0.42f, headCy - ry * 0.65f)
                lineTo(cx, headCy - ry * 0.48f)
                lineTo(cx - rx * 0.42f, headCy - ry * 0.65f)
            }
            HairStyleOption.RONIN_KNOT,
            HairStyleOption.NOBLE_WAVE -> {
                quadraticTo(cx + rx * 0.2f, headCy - ry * 0.38f, cx - rx * 1.08f, headCy - ry * 0.10f)
            }
        }
        close()
    }
    drawPath(crown, color = color)
    drawArc(
        color = highlight.copy(alpha = 0.42f),
        startAngle = 205f,
        sweepAngle = 110f,
        useCenter = false,
        topLeft = Offset(cx - rx * 0.8f, headCy - ry * 1.08f),
        size = Size(rx * 1.6f, ry * 0.8f),
        style = Stroke(width = (1.5f * unit).coerceAtLeast(1.2f), cap = StrokeCap.Round)
    )
    if (!isMale && (style == HairStyleOption.NOBLE_WAVE || style == HairStyleOption.SWEPT_VANGUARD)) {
        drawLine(color, Offset(cx - rx * 0.94f, headCy - ry * 0.2f), Offset(cx - rx * 0.98f, headCy + ry * 1.0f), strokeWidth = 2.6f * unit, cap = StrokeCap.Round)
        drawLine(color, Offset(cx + rx * 0.94f, headCy - ry * 0.2f), Offset(cx + rx * 0.98f, headCy + ry * 1.0f), strokeWidth = 2.6f * unit, cap = StrokeCap.Round)
    }
}

private fun DrawScope.drawFaceMark(
    mark: DistinguishingMark,
    cx: Float,
    headCy: Float,
    rx: Float,
    ry: Float,
    unit: Float,
    primary: Color,
    secondary: Color
) {
    when (mark) {
        DistinguishingMark.NONE -> Unit
        DistinguishingMark.CHEEK_RUNE -> {
            drawCircle(secondary, radius = 1.0f * unit, center = Offset(cx - rx * 0.48f, headCy + ry * 0.28f))
            drawCircle(primary, radius = 0.7f * unit, center = Offset(cx - rx * 0.42f, headCy + ry * 0.44f))
        }
        DistinguishingMark.BROW_STAR -> {
            val sy = headCy - ry * 0.46f
            drawLine(primary, Offset(cx - 1.7f * unit, sy), Offset(cx + 1.7f * unit, sy), strokeWidth = 1.4f * unit)
            drawLine(primary, Offset(cx, sy - 1.7f * unit), Offset(cx, sy + 1.7f * unit), strokeWidth = 1.4f * unit)
        }
        DistinguishingMark.BATTLE_SCAR -> {
            drawLine(Color(0xFFC85D5D), Offset(cx + rx * 0.28f, headCy - ry * 0.36f), Offset(cx + rx * 0.56f, headCy + ry * 0.36f), strokeWidth = 1.4f * unit, cap = StrokeCap.Round)
        }
        DistinguishingMark.EMBER_FRECKLES -> {
            listOf(-0.52f to 0.25f, -0.35f to 0.29f, 0.35f to 0.29f, 0.52f to 0.25f).forEach { (fx, fy) ->
                drawCircle(secondary, radius = 0.65f * unit, center = Offset(cx + rx * fx, headCy + ry * fy))
            }
        }
        DistinguishingMark.AURA_HALO -> {
            drawCircle(secondary.copy(alpha = 0.65f), radius = rx * 1.55f, center = Offset(cx, headCy), style = Stroke(width = 1.5f * unit))
        }
    }
}

private fun DrawScope.drawHeadOrnament(
    ornament: HeroOrnamentStyle,
    cx: Float,
    headCy: Float,
    rx: Float,
    ry: Float,
    unit: Float,
    primary: Color,
    secondary: Color
) {
    when (ornament) {
        HeroOrnamentStyle.NONE -> Unit
        HeroOrnamentStyle.BROW_CIRCLET -> {
            drawLine(primary, Offset(cx - rx * 0.96f, headCy - ry * 0.52f), Offset(cx + rx * 0.96f, headCy - ry * 0.52f), strokeWidth = 1.8f * unit, cap = StrokeCap.Round)
            drawCircle(secondary, radius = 1.6f * unit, center = Offset(cx, headCy - ry * 0.56f))
        }
        HeroOrnamentStyle.EAR_RUNES -> {
            drawCircle(secondary, radius = 1.15f * unit, center = Offset(cx - rx * 1.05f, headCy + ry * 0.28f))
            drawCircle(secondary, radius = 1.15f * unit, center = Offset(cx + rx * 1.05f, headCy + ry * 0.28f))
        }
        HeroOrnamentStyle.EMBER_HORNS -> {
            listOf(-1f, 1f).forEach { s ->
                val hPath = Path().apply {
                    moveTo(cx + s * rx * 0.45f, headCy - ry * 0.85f)
                    lineTo(cx + s * rx * 0.92f, headCy - ry * 1.75f)
                    lineTo(cx + s * rx * 0.68f, headCy - ry * 0.78f)
                    close()
                }
                drawPath(hPath, color = Color(0xFFFF7043))
            }
        }
        HeroOrnamentStyle.STAR_HALO -> {
            drawOval(
                color = primary.copy(alpha = 0.88f),
                topLeft = Offset(cx - rx * 1.1f, headCy - ry * 1.55f),
                size = Size(rx * 2.2f, ry * 0.42f),
                style = Stroke(width = 1.8f * unit)
            )
        }
        HeroOrnamentStyle.BATTLE_VISOR -> {
            drawRoundRect(
                color = secondary.copy(alpha = 0.68f),
                topLeft = Offset(cx - rx * 0.92f, headCy - ry * 0.24f),
                size = Size(rx * 1.84f, ry * 0.42f),
                cornerRadius = CornerRadius(2f * unit)
            )
            drawRoundRect(
                color = primary,
                topLeft = Offset(cx - rx * 0.92f, headCy - ry * 0.24f),
                size = Size(rx * 1.84f, ry * 0.42f),
                cornerRadius = CornerRadius(2f * unit),
                style = Stroke(width = 1.2f * unit)
            )
        }
    }
}

private fun DrawScope.drawClassWeapon(
    heroClass: HeroClass,
    handX: Float,
    handY: Float,
    unit: Float,
    primary: Color,
    secondary: Color
) {
    val tipX = handX + 7f * unit
    when (heroClass) {
        HeroClass.STARFALL_ARCHER,
        HeroClass.VERDANT_WARDEN -> {
            drawArc(
                color = primary,
                startAngle = -65f,
                sweepAngle = 130f,
                useCenter = false,
                topLeft = Offset(handX - 4f * unit, handY - 22f * unit),
                size = Size(16f * unit, 44f * unit),
                style = Stroke(width = 2.6f * unit, cap = StrokeCap.Round)
            )
            drawLine(Color.White.copy(alpha = 0.7f), Offset(handX + 2f * unit, handY - 20f * unit), Offset(handX + 2f * unit, handY + 20f * unit), strokeWidth = 1f * unit)
        }
        HeroClass.SPELLGUNNER -> {
            drawLine(Color(0xFF90A4AE), Offset(handX - 1f * unit, handY), Offset(handX + 14f * unit, handY - 4f * unit), strokeWidth = 3.8f * unit, cap = StrokeCap.Round)
            drawCircle(secondary, radius = 2.2f * unit, center = Offset(handX + 14f * unit, handY - 4f * unit))
        }
        HeroClass.CHRONOMANCER,
        HeroClass.PYROMANCER,
        HeroClass.FROSTWEAVER,
        HeroClass.BEAST_CALLER,
        HeroClass.ALCHEMIST_TACTICIAN -> {
            drawLine(Color(0xFFB08968), Offset(handX + 1f * unit, handY + 22f * unit), Offset(tipX, handY - 28f * unit), strokeWidth = 2.5f * unit, cap = StrokeCap.Round)
            drawCircle(secondary, radius = 4.2f * unit, center = Offset(tipX, handY - 30f * unit))
            drawCircle(Color.White, radius = 1.6f * unit, center = Offset(tipX, handY - 30f * unit))
        }
        HeroClass.DRAGOON,
        HeroClass.SOUL_REAVER -> {
            drawLine(Color(0xFF90A4AE), Offset(handX - 2f * unit, handY + 24f * unit), Offset(tipX + 2f * unit, handY - 32f * unit), strokeWidth = 2.6f * unit, cap = StrokeCap.Round)
            drawLine(primary, Offset(tipX, handY - 26f * unit), Offset(tipX + 6f * unit, handY - 36f * unit), strokeWidth = 4.2f * unit, cap = StrokeCap.Round)
        }
        HeroClass.RUNESMITH,
        HeroClass.IRON_BASTION,
        HeroClass.AEGIS_PALADIN -> {
            drawLine(Color(0xFF8D6E63), Offset(handX, handY + 14f * unit), Offset(tipX - 2f * unit, handY - 24f * unit), strokeWidth = 2.8f * unit, cap = StrokeCap.Round)
            drawRoundRect(primary, topLeft = Offset(tipX - 9f * unit, handY - 29f * unit), size = Size(14f * unit, 9f * unit), cornerRadius = CornerRadius(2f * unit))
        }
        HeroClass.BERSERKER,
        HeroClass.AETHERBLADE,
        HeroClass.SHADOW_ASSASSIN,
        HeroClass.SPELLBLADE -> {
            drawLine(primary, Offset(handX - 2f * unit, handY + 3f * unit), Offset(handX + 10f * unit, handY - 32f * unit), strokeWidth = 3.2f * unit, cap = StrokeCap.Round)
            drawLine(secondary, Offset(handX - 5f * unit, handY + 1f * unit), Offset(handX + 5f * unit, handY + 3f * unit), strokeWidth = 2.8f * unit, cap = StrokeCap.Round)
        }
    }
}
