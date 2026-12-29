package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Female
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.LocalDrink
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Male
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.CharacterAppearanceBus
import com.example.model.CharacterAppearanceDna
import com.example.model.CharacterAppearanceStore
import com.example.model.DistinguishingMark
import com.example.model.HeroClass
import com.example.model.HeroCloakStyle
import com.example.model.HeroGender
import com.example.model.HeroIdentityCatalog
import com.example.model.HeroProfile
import com.example.model.PortraitFrameStyle
import com.example.ui.theme.ObsidianBg
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Renders a customized character portrait combining the race painting, chosen cloak/armor trim,
 * gender silhouette/crest accents, color palette tinting, distinguishing marks, frame shape,
 * orbit constellation motes, and class badge. Reactively updates whenever the player saves
 * appearance changes in CharacterAppearanceStore.
 */
@Composable
fun HeroPortraitAvatar(
    hero: HeroProfile,
    size: Dp = 64.dp,
    lowGraphicsMode: Boolean = false,
    showBadges: Boolean = true,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val rev by CharacterAppearanceBus.revision.collectAsState()
    val store = remember(context, hero.userId) {
        CharacterAppearanceStore(context, hero.userId)
    }
    val custom = remember(store, rev) {
        store.load()
    }
    val dna = remember(
        hero.userId,
        hero.heroName,
        hero.heroClass,
        hero.unlockedNodeIds,
        custom
    ) {
        HeroIdentityCatalog.resolveDna(hero, custom)
    }
    HeroPortraitAvatarFromDna(
        dna = dna,
        size = size,
        lowGraphicsMode = lowGraphicsMode,
        showBadges = showBadges,
        modifier = modifier
    )
}

@Composable
fun HeroPortraitAvatarFromDna(
    dna: CharacterAppearanceDna,
    size: Dp = 64.dp,
    lowGraphicsMode: Boolean = false,
    showBadges: Boolean = true,
    modifier: Modifier = Modifier
) {
    val shape = when (dna.frameStyle) {
        PortraitFrameStyle.GUILD_CIRCLE -> CircleShape
        PortraitFrameStyle.CREST_SHIELD -> RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 28.dp, bottomEnd = 28.dp)
        PortraitFrameStyle.ARCANE_OCTAGON -> RoundedCornerShape(14.dp)
        PortraitFrameStyle.ROYAL_DIAMOND -> RoundedCornerShape(24.dp)
    }

    val colorFilter = remember(dna.seedCode, dna.gender, dna.hueShiftDegrees, dna.brightnessShift, dna.contrastFactor, lowGraphicsMode) {
        if (lowGraphicsMode) {
            null
        } else {
            val cm = buildCharacterColorMatrix(
                hueDegrees = dna.hueShiftDegrees,
                brightness = dna.brightnessShift,
                contrast = dna.contrastFactor,
                isFemale = dna.gender == HeroGender.FEMALE
            )
            ColorFilter.colorMatrix(cm)
        }
    }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            shape = shape,
            color = ObsidianBg,
            border = BorderStroke(
                width = if (size >= 80.dp) 2.5.dp else 1.5.dp,
                color = dna.primaryAccent
            )
        ) {
            Box(modifier = Modifier.fillMaxSize().clip(shape)) {
                Image(
                    painter = painterResource(id = dna.race.portraitResId),
                    contentDescription = "${dna.gender.displayName} ${dna.race.displayName} portrait",
                    contentScale = ContentScale.Crop,
                    colorFilter = colorFilter,
                    modifier = Modifier.fillMaxSize()
                )

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = this.size.width
                    val h = this.size.height

                    if (!lowGraphicsMode) {
                        drawRect(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    dna.secondaryAccent.copy(alpha = 0.24f),
                                    dna.primaryAccent.copy(alpha = 0.40f)
                                ),
                                center = Offset(w * 0.5f, h * 0.45f),
                                radius = w * 0.65f
                            )
                        )
                    }

                    // Gender-distinct crest / diadem motif
                    if (dna.gender == HeroGender.FEMALE) {
                        val crownY = h * 0.14f
                        drawArc(
                            color = dna.primaryAccent.copy(alpha = 0.88f),
                            startAngle = 210f,
                            sweepAngle = 120f,
                            useCenter = false,
                            topLeft = Offset(w * 0.26f, crownY - h * 0.06f),
                            size = Size(w * 0.48f, h * 0.18f),
                            style = Stroke(width = (w * 0.022f).coerceAtLeast(1.5f), cap = StrokeCap.Round)
                        )
                        drawCircle(
                            color = dna.secondaryAccent,
                            radius = (w * 0.028f).coerceAtLeast(1.8f),
                            center = Offset(w * 0.5f, crownY - h * 0.055f)
                        )
                    } else {
                        val browStroke = (w * 0.020f).coerceAtLeast(1.5f)
                        drawLine(
                            color = dna.primaryAccent.copy(alpha = 0.68f),
                            start = Offset(w * 0.36f, h * 0.12f),
                            end = Offset(w * 0.50f, h * 0.08f),
                            strokeWidth = browStroke,
                            cap = StrokeCap.Round
                        )
                        drawLine(
                            color = dna.primaryAccent.copy(alpha = 0.68f),
                            start = Offset(w * 0.64f, h * 0.12f),
                            end = Offset(w * 0.50f, h * 0.08f),
                            strokeWidth = browStroke,
                            cap = StrokeCap.Round
                        )
                    }

                    // Custom Cloak & Armor Trim rendered on lower shoulders
                    val trimStroke = (w * 0.032f).coerceAtLeast(2f)
                    when (dna.cloakStyle) {
                        HeroCloakStyle.NOMAD_CLOAK -> {
                            val scarf = Path().apply {
                                moveTo(w * 0.06f, h * 0.86f)
                                quadraticTo(w * 0.50f, h * 0.72f, w * 0.94f, h * 0.86f)
                            }
                            drawPath(scarf, color = dna.secondaryAccent.copy(alpha = 0.85f), style = Stroke(width = trimStroke * 1.15f, cap = StrokeCap.Round))
                            drawCircle(dna.primaryAccent, radius = (w * 0.034f).coerceAtLeast(2f), center = Offset(w * 0.50f, h * 0.80f))
                        }
                        HeroCloakStyle.VANGUARD_MANTLE -> {
                            val leftP = Path().apply {
                                moveTo(w * 0.06f, h * 0.90f)
                                lineTo(w * 0.24f, h * 0.70f)
                                lineTo(w * 0.38f, h * 0.84f)
                            }
                            val rightP = Path().apply {
                                moveTo(w * 0.94f, h * 0.90f)
                                lineTo(w * 0.76f, h * 0.70f)
                                lineTo(w * 0.62f, h * 0.84f)
                            }
                            drawPath(leftP, color = dna.primaryAccent.copy(alpha = 0.9f), style = Stroke(width = trimStroke, cap = StrokeCap.Round))
                            drawPath(rightP, color = dna.primaryAccent.copy(alpha = 0.9f), style = Stroke(width = trimStroke, cap = StrokeCap.Round))
                        }
                        HeroCloakStyle.ASTRAL_VESTMENT -> {
                            drawArc(
                                color = dna.secondaryAccent.copy(alpha = 0.88f),
                                startAngle = 195f,
                                sweepAngle = 150f,
                                useCenter = false,
                                topLeft = Offset(w * 0.14f, h * 0.70f),
                                size = Size(w * 0.72f, h * 0.34f),
                                style = Stroke(width = trimStroke * 0.8f, cap = StrokeCap.Round)
                            )
                            listOf(0.28f, 0.50f, 0.72f).forEach { bx ->
                                drawCircle(dna.primaryAccent, radius = (w * 0.025f).coerceAtLeast(1.6f), center = Offset(w * bx, h * (if (bx == 0.50f) 0.72f else 0.78f)))
                            }
                        }
                        HeroCloakStyle.EMBER_PLATE -> {
                            val gorget = Path().apply {
                                moveTo(w * 0.12f, h * 0.94f)
                                lineTo(w * 0.28f, h * 0.75f)
                                lineTo(w * 0.50f, h * 0.82f)
                                lineTo(w * 0.72f, h * 0.75f)
                                lineTo(w * 0.88f, h * 0.94f)
                            }
                            drawPath(gorget, color = dna.primaryAccent.copy(alpha = 0.92f), style = Stroke(width = trimStroke * 1.1f, cap = StrokeCap.Round))
                            drawLine(dna.secondaryAccent, Offset(w * 0.50f, h * 0.82f), Offset(w * 0.50f, h * 0.96f), strokeWidth = trimStroke * 0.7f)
                        }
                    }

                    // Distinguishing mark unique to player choice
                    if (w >= 48f) {
                        when (dna.distinguishingMark) {
                            DistinguishingMark.NONE -> {}
                            DistinguishingMark.CHEEK_RUNE -> {
                                drawCircle(dna.secondaryAccent.copy(alpha = 0.9f), radius = w * 0.022f, center = Offset(w * 0.39f, h * 0.50f))
                                drawCircle(dna.primaryAccent.copy(alpha = 0.85f), radius = w * 0.014f, center = Offset(w * 0.37f, h * 0.535f))
                            }
                            DistinguishingMark.BROW_STAR -> {
                                val cx = w * 0.50f
                                val cy = h * 0.33f
                                val r = w * 0.032f
                                drawLine(dna.primaryAccent, Offset(cx - r, cy), Offset(cx + r, cy), strokeWidth = 2f)
                                drawLine(dna.primaryAccent, Offset(cx, cy - r), Offset(cx, cy + r), strokeWidth = 2f)
                            }
                            DistinguishingMark.BATTLE_SCAR -> {
                                drawLine(
                                    color = dna.primaryAccent.copy(alpha = 0.85f),
                                    start = Offset(w * 0.59f, h * 0.36f),
                                    end = Offset(w * 0.64f, h * 0.49f),
                                    strokeWidth = (w * 0.018f).coerceAtLeast(1.5f),
                                    cap = StrokeCap.Round
                                )
                            }
                            DistinguishingMark.EMBER_FRECKLES -> {
                                listOf(0.38f to 0.48f, 0.41f to 0.50f, 0.60f to 0.48f, 0.63f to 0.50f).forEach { (fx, fy) ->
                                    drawCircle(dna.secondaryAccent.copy(alpha = 0.85f), radius = w * 0.012f, center = Offset(w * fx, h * fy))
                                }
                            }
                            DistinguishingMark.AURA_HALO -> {
                                drawCircle(
                                    color = dna.secondaryAccent.copy(alpha = 0.58f),
                                    radius = w * 0.41f,
                                    center = Offset(w * 0.5f, h * 0.48f),
                                    style = Stroke(width = (w * 0.016f).coerceAtLeast(1.2f))
                                )
                            }
                        }

                        if (!lowGraphicsMode && dna.constellationCount > 0) {
                            val baseAngle = (dna.seedCode.hashCode() % 360) * (PI / 180.0)
                            for (i in 0 until dna.constellationCount) {
                                val ang = baseAngle + i * (2.0 * PI / dna.constellationCount)
                                val dist = 0.39f + (i % 2) * 0.05f
                                val sx = (0.5f + cos(ang).toFloat() * dist) * w
                                val sy = (0.48f + sin(ang).toFloat() * dist) * h
                                drawCircle(
                                    color = if (i % 2 == 0) dna.primaryAccent else dna.secondaryAccent,
                                    radius = (w * 0.020f).coerceAtLeast(1.5f),
                                    center = Offset(sx, sy)
                                )
                            }
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0.68f to Color.Transparent,
                                1.0f to ObsidianBg.copy(alpha = 0.46f)
                            )
                        )
                )
            }
        }

        if (showBadges && size >= 54.dp) {
            val badgeSize = (size * 0.30f).coerceIn(18.dp, 28.dp)
            Surface(
                shape = CircleShape,
                color = ObsidianBg,
                border = BorderStroke(1.dp, dna.primaryAccent),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = 2.dp, y = 2.dp)
                    .size(badgeSize)
            ) {
                Icon(
                    imageVector = heroClassIcon(dna.heroClass),
                    contentDescription = dna.heroClass.displayName,
                    tint = dna.primaryAccent,
                    modifier = Modifier.padding(3.dp)
                )
            }

            Surface(
                shape = CircleShape,
                color = ObsidianBg,
                border = BorderStroke(1.dp, dna.secondaryAccent),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset(x = (-2).dp, y = (-2).dp)
                    .size(badgeSize)
            ) {
                Icon(
                    imageVector = if (dna.gender == HeroGender.FEMALE) Icons.Rounded.Female else Icons.Rounded.Male,
                    contentDescription = dna.gender.displayName,
                    tint = dna.secondaryAccent,
                    modifier = Modifier.padding(3.dp)
                )
            }
        }
    }
}

private fun buildCharacterColorMatrix(
    hueDegrees: Float,
    brightness: Float,
    contrast: Float,
    isFemale: Boolean
): ColorMatrix {
    val sat = if (isFemale) 1.08f else 0.98f
    val matrix = ColorMatrix()
    matrix.setToSaturation(sat)

    val rad = hueDegrees * (PI / 180.0).toFloat()
    val cosVal = cos(rad)
    val sinVal = sin(rad)
    val lumR = 0.213f
    val lumG = 0.715f
    val lumB = 0.072f
    val hueRot = ColorMatrix(
        floatArrayOf(
            lumR + cosVal * (1f - lumR) + sinVal * (-lumR),
            lumG + cosVal * (-lumG) + sinVal * (-lumG),
            lumB + cosVal * (-lumB) + sinVal * (1f - lumB),
            0f,
            brightness,

            lumR + cosVal * (-lumR) + sinVal * (0.143f),
            lumG + cosVal * (1f - lumG) + sinVal * (0.140f),
            lumB + cosVal * (-lumB) + sinVal * (-0.283f),
            0f,
            brightness,

            lumR + cosVal * (-lumR) + sinVal * (-(1f - lumR)),
            lumG + cosVal * (-lumG) + sinVal * (lumG),
            lumB + cosVal * (1f - lumB) + sinVal * (lumB),
            0f,
            brightness,

            0f, 0f, 0f, 1f, 0f
        )
    )
    matrix.timesAssign(hueRot)

    val t = (1f - contrast) * 128f
    val contrastMat = ColorMatrix(
        floatArrayOf(
            contrast, 0f, 0f, 0f, t,
            0f, contrast, 0f, 0f, t,
            0f, 0f, contrast, 0f, t,
            0f, 0f, 0f, 1f, 0f
        )
    )
    matrix.timesAssign(contrastMat)
    return matrix
}

fun heroClassIcon(heroClass: HeroClass): ImageVector = when (heroClass) {
    HeroClass.AETHERBLADE -> Icons.Rounded.FlashOn
    HeroClass.SHADOW_ASSASSIN -> Icons.Rounded.Bolt
    HeroClass.BERSERKER -> Icons.Rounded.Whatshot
    HeroClass.DRAGOON -> Icons.Rounded.AutoAwesome
    HeroClass.VERDANT_WARDEN -> Icons.Rounded.Eco
    HeroClass.SPELLGUNNER -> Icons.Rounded.CenterFocusStrong
    HeroClass.STARFALL_ARCHER -> Icons.Rounded.WbSunny
    HeroClass.AEGIS_PALADIN -> Icons.Rounded.Shield
    HeroClass.RUNESMITH -> Icons.Rounded.Build
    HeroClass.IRON_BASTION -> Icons.Rounded.Security
    HeroClass.CHRONOMANCER -> Icons.Rounded.AutoFixHigh
    HeroClass.PYROMANCER -> Icons.Rounded.LocalFireDepartment
    HeroClass.FROSTWEAVER -> Icons.Rounded.AcUnit
    HeroClass.SPELLBLADE -> Icons.Rounded.Diamond
    HeroClass.SOUL_REAVER -> Icons.Rounded.Bolt
    HeroClass.BEAST_CALLER -> Icons.Rounded.Pets
    HeroClass.ALCHEMIST_TACTICIAN -> Icons.Rounded.LocalDrink
}
