package com.example.model

import androidx.compose.ui.graphics.Color
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * Core elemental affinities matching Riftborn Exile's five elements, mapped directly
 * to Final Fantasy-style Weakness / Resistance / Stagger Break mechanics.
 */
enum class FfElement(
    val displayName: String,
    val shortCode: String,
    val colorHex: Long
) {
    PHYSICAL("Strike", "PHY", 0xFFF3E5AB),
    EMBER("Fire", "FIR", 0xFFFF7043),
    TIDE("Ice", "ICE", 0xFF4CC4E8),
    GALE("Wind", "WND", 0xFF5EE2A0),
    STONE("Earth", "ERT", 0xFFE3B341),
    ASTRAL("Astral", "HOL", 0xFFA28CFF);

    val color: Color get() = Color(colorHex)

    companion object {
        fun fromCreatureElement(raw: String?): FfElement = when (raw?.uppercase()) {
            "EMBER", "FIRE" -> EMBER
            "TIDE", "WATER", "FROST", "ICE" -> TIDE
            "GALE", "WIND" -> GALE
            "STONE", "EARTH" -> STONE
            "ASTRAL", "STAR", "LIGHT" -> ASTRAL
            else -> PHYSICAL
        }

        fun fromAnimationStyle(style: BattleAnimationStyle, usesMagic: Boolean): FfElement = when (style) {
            BattleAnimationStyle.HEAVY_SUNDER -> STONE
            BattleAnimationStyle.CHRONO_BOLT -> ASTRAL
            BattleAnimationStyle.ASTRAL_NOVA -> ASTRAL
            BattleAnimationStyle.VERDANT_GALE -> GALE
            BattleAnimationStyle.RUNE_METEOR -> EMBER
            BattleAnimationStyle.SLASH_ARC -> if (usesMagic) TIDE else PHYSICAL
            else -> if (usesMagic) ASTRAL else PHYSICAL
        }
    }
}

/**
 * Per-class Limit Break / Overdrive signature attack (Final Fantasy VII / X style).
 */
data class LimitBreakSpec(
    val name: String,
    val subtitle: String,
    val element: FfElement,
    val hitCount: Int,
    val perHitMultiplier: Float,
    val staggerGain: Float,
    val healFraction: Float,
    val animationStyle: BattleAnimationStyle
)

/**
 * Enemy tactical profile used by the Action RPG loop AND the Scan / Insight command.
 * Arena rivals include rich malicious intent reads & dirty-trick attack telegraphs.
 */
data class FfFoeTactics(
    val weakness: FfElement,
    val resistance: FfElement,
    val signatureAttackName: String,
    val isMaliciousArenaWarrior: Boolean,
    val maliciousTitle: String,
    val insightSummary: String,
    val parryTip: String
)

/**
 * Pure JVM math & rules engine for Riftborn Exile's Final Fantasy-style Action RPG combat:
 * - Real-time ATB (2 segments, 50 units each = 100 max)
 * - 14% Tactical Slow-Mo when opening Command / Magic menus
 * - 3-Hit real-time Combo Chain building ATB, Limit, and Stagger
 * - Active Dodge / Perfect Parry windows against telegraphed enemy attacks
 * - Stagger Break (100% -> 5.5s stun + 1.75x damage)
 * - Elemental Weaknesses (1.5x DMG + 2.1x Stagger) & Libra / Scan Insight
 * - Class Limit Breaks (multi-hit cinematic finishers at 100% Limit)
 */
object FfActionCombatEngine {
    const val ATB_MAX = 100f
    const val ATB_BAR_COST = 50f // 1 of 2 ATB bars per Skill / Magic / Item
    const val STAGGER_MAX = 100f
    const val LIMIT_MAX = 100f

    const val TACTICAL_TIME_SCALE = 0.14f // FF7 Remake tactical slow-mo when browsing commands
    const val STAGGER_DURATION_SEC = 5.5f
    const val STAGGER_DAMAGE_MULT = 1.75f
    const val WEAKNESS_DAMAGE_MULT = 1.50f
    const val RESIST_DAMAGE_MULT = 0.72f
    const val WEAKNESS_STAGGER_MULT = 2.10f
    const val SCANNED_STAGGER_BONUS = 1.22f

    const val TELEGRAPH_DURATION_SEC = 1.50f
    const val PARRY_ACTIVE_SEC = 0.55f
    const val PARRY_COOLDOWN_SEC = 1.20f
    const val PARRY_ATB_GAIN = 28f
    const val PARRY_STAGGER_GAIN = 24f
    const val PARRY_LIMIT_GAIN = 18f
    const val PARRY_DAMAGE_SCALE = 0.08f // 92% negated on Perfect Parry
    const val DODGE_DAMAGE_SCALE = 0.42f // 58% negated on regular sidestep / Guard

    const val COMBO_RESET_SEC = 2.8f
    const val STRIKE_COOLDOWN_SEC = 0.42f

    fun atbFillPerSec(heroSpd: Int): Float =
        (11.5f + heroSpd * 0.34f).coerceIn(12f, 26f)

    fun enemyAtbFillPerSec(foeSpeed: Float, isBoss: Boolean, phaseTwo: Boolean): Float {
        val base = (12.0f + (foeSpeed - 120f) * 0.08f).coerceIn(11f, 22f)
        val bossScale = if (isBoss) 1.08f else 1.0f
        val p2Scale = if (phaseTwo) 1.22f else 1.0f
        return base * bossScale * p2Scale
    }

    fun availableAtbBars(atb: Float): Int =
        (atb / ATB_BAR_COST).toInt().coerceIn(0, 2)

    fun limitBreakFor(heroClass: HeroClass): LimitBreakSpec = when (heroClass) {
        // Melee
        HeroClass.AETHERBLADE -> LimitBreakSpec(
            name = "Omnislash Horizon",
            subtitle = "4-Hit Sovereign Blade Flurry",
            element = FfElement.ASTRAL,
            hitCount = 4,
            perHitMultiplier = 1.15f,
            staggerGain = 36f,
            healFraction = 0.0f,
            animationStyle = BattleAnimationStyle.SLASH_ARC
        )
        HeroClass.SHADOW_ASSASSIN -> LimitBreakSpec(
            name = "Phantom Eclipse",
            subtitle = "5-Hit Shadow Step Execution",
            element = FfElement.PHYSICAL,
            hitCount = 5,
            perHitMultiplier = 0.98f,
            staggerGain = 32f,
            healFraction = 0.0f,
            animationStyle = BattleAnimationStyle.ASTRAL_NOVA
        )
        HeroClass.BERSERKER -> LimitBreakSpec(
            name = "Cataclysmic Execution",
            subtitle = "2-Hit Crimson Greataxe Crush",
            element = FfElement.EMBER,
            hitCount = 2,
            perHitMultiplier = 2.25f,
            staggerGain = 50f,
            healFraction = 0.06f,
            animationStyle = BattleAnimationStyle.HEAVY_SUNDER
        )
        HeroClass.DRAGOON -> LimitBreakSpec(
            name = "Heavenfall Wyrmdive",
            subtitle = "3-Hit Dragonfire Lance Descent",
            element = FfElement.EMBER,
            hitCount = 3,
            perHitMultiplier = 1.46f,
            staggerGain = 42f,
            healFraction = 0.0f,
            animationStyle = BattleAnimationStyle.RUNE_METEOR
        )
        // Ranged
        HeroClass.VERDANT_WARDEN -> LimitBreakSpec(
            name = "Primal Gale Tempest",
            subtitle = "3-Hit Cyclone + Sanctuary Mend",
            element = FfElement.GALE,
            hitCount = 3,
            perHitMultiplier = 1.32f,
            staggerGain = 30f,
            healFraction = 0.28f,
            animationStyle = BattleAnimationStyle.VERDANT_GALE
        )
        HeroClass.SPELLGUNNER -> LimitBreakSpec(
            name = "Hellfire Trigger",
            subtitle = "6-Shot Overcharged Revolver Salvo",
            element = FfElement.EMBER,
            hitCount = 6,
            perHitMultiplier = 0.80f,
            staggerGain = 38f,
            healFraction = 0.0f,
            animationStyle = BattleAnimationStyle.ASTRAL_NOVA
        )
        HeroClass.STARFALL_ARCHER -> LimitBreakSpec(
            name = "Celestial Meteor Arrow",
            subtitle = "2-Hit Armor-Piercing Star Volley",
            element = FfElement.ASTRAL,
            hitCount = 2,
            perHitMultiplier = 2.15f,
            staggerGain = 44f,
            healFraction = 0.05f,
            animationStyle = BattleAnimationStyle.ASTRAL_NOVA
        )
        // Shield
        HeroClass.AEGIS_PALADIN -> LimitBreakSpec(
            name = "Radiant Bastion",
            subtitle = "Consecrated Shield Surge + Party Heal",
            element = FfElement.ASTRAL,
            hitCount = 2,
            perHitMultiplier = 1.75f,
            staggerGain = 45f,
            healFraction = 0.32f,
            animationStyle = BattleAnimationStyle.ASTRAL_NOVA
        )
        HeroClass.RUNESMITH -> LimitBreakSpec(
            name = "Celestial Anvil Zero",
            subtitle = "2-Hit Seismic Break Overdrive",
            element = FfElement.STONE,
            hitCount = 2,
            perHitMultiplier = 2.05f,
            staggerGain = 52f,
            healFraction = 0.08f,
            animationStyle = BattleAnimationStyle.HEAVY_SUNDER
        )
        HeroClass.IRON_BASTION -> LimitBreakSpec(
            name = "Unbreakable Citadel",
            subtitle = "Colossal Fortress Counter-Slam",
            element = FfElement.STONE,
            hitCount = 2,
            perHitMultiplier = 1.92f,
            staggerGain = 56f,
            healFraction = 0.22f,
            animationStyle = BattleAnimationStyle.HEAVY_SUNDER
        )
        // Magic
        HeroClass.CHRONOMANCER -> LimitBreakSpec(
            name = "Stardust Cataclysm",
            subtitle = "3-Hit Shattered Time Supernova",
            element = FfElement.ASTRAL,
            hitCount = 3,
            perHitMultiplier = 1.48f,
            staggerGain = 34f,
            healFraction = 0.12f,
            animationStyle = BattleAnimationStyle.ASTRAL_NOVA
        )
        HeroClass.PYROMANCER -> LimitBreakSpec(
            name = "Supernova Corona",
            subtitle = "3-Hit Solar Detonation",
            element = FfElement.EMBER,
            hitCount = 3,
            perHitMultiplier = 1.56f,
            staggerGain = 36f,
            healFraction = 0.0f,
            animationStyle = BattleAnimationStyle.RUNE_METEOR
        )
        HeroClass.FROSTWEAVER -> LimitBreakSpec(
            name = "Absolute Zero Nova",
            subtitle = "3-Hit Glacial Starlight Shatter",
            element = FfElement.TIDE,
            hitCount = 3,
            perHitMultiplier = 1.38f,
            staggerGain = 38f,
            healFraction = 0.20f,
            animationStyle = BattleAnimationStyle.ASTRAL_NOVA
        )
        // Hybrid
        HeroClass.SPELLBLADE -> LimitBreakSpec(
            name = "Prismatic Blade Waltz",
            subtitle = "4-Hit Enchanted Scimitar Finisher",
            element = FfElement.ASTRAL,
            hitCount = 4,
            perHitMultiplier = 1.18f,
            staggerGain = 36f,
            healFraction = 0.10f,
            animationStyle = BattleAnimationStyle.ASTRAL_NOVA
        )
        HeroClass.SOUL_REAVER -> LimitBreakSpec(
            name = "Abyssal Crescent",
            subtitle = "3-Hit Void Scythe Life Drain",
            element = FfElement.ASTRAL,
            hitCount = 3,
            perHitMultiplier = 1.40f,
            staggerGain = 34f,
            healFraction = 0.26f,
            animationStyle = BattleAnimationStyle.ASTRAL_NOVA
        )
        // Support
        HeroClass.BEAST_CALLER -> LimitBreakSpec(
            name = "Astral Pack Awakening",
            subtitle = "Twin Hero & Esper Convergence",
            element = FfElement.ASTRAL,
            hitCount = 3,
            perHitMultiplier = 1.35f,
            staggerGain = 36f,
            healFraction = 0.24f,
            animationStyle = BattleAnimationStyle.BEAST_ASSIST
        )
        HeroClass.ALCHEMIST_TACTICIAN -> LimitBreakSpec(
            name = "Philosopher's Magnum",
            subtitle = "Volatile Elixir Blast + Full Revival Tonic",
            element = FfElement.TIDE,
            hitCount = 3,
            perHitMultiplier = 1.30f,
            staggerGain = 32f,
            healFraction = 0.36f,
            animationStyle = BattleAnimationStyle.ASTRAL_NOVA
        )
    }

    fun resolveFoeTactics(
        foeName: String,
        isArena: Boolean,
        isBoss: Boolean,
        tacticsHintOverride: String = ""
    ): FfFoeTactics {
        val lower = foeName.lowercase()
        val base = when {
            lower.contains("vance") || lower.contains("spark") -> FfFoeTactics(
                weakness = FfElement.TIDE,
                resistance = FfElement.EMBER,
                signatureAttackName = "Cinder Cheap-Shot",
                isMaliciousArenaWarrior = true,
                maliciousTitle = "Arson-Happy Arena Punk",
                insightSummary = "Hides illegal fire-oil on his pommel and gloats after every lunge. Ice/Tide extinguishes his blaze and shatters his poise fast!",
                parryTip = "Parry the glowing Cinder flash right before impact for a huge Stagger spike."
            )
            lower.contains("seraphina") || lower.contains("vale") || lower.contains("prism") -> FfFoeTactics(
                weakness = FfElement.STONE,
                resistance = FfElement.ASTRAL,
                signatureAttackName = "Prism Guillotine",
                isMaliciousArenaWarrior = true,
                maliciousTitle = "Cruel Arcane Elitist",
                insightSummary = "Mocks newcomers while rigging blind-spot light shards. Heavy Earth/Stone strikes crack her glassy prism barrier in seconds.",
                parryTip = "Time Parry against her bright Prism flash to reflect her ego straight into Break."
            )
            lower.contains("torin") || lower.contains("ironclad") || lower.contains("bastion") -> FfFoeTactics(
                weakness = FfElement.GALE,
                resistance = FfElement.PHYSICAL,
                signatureAttackName = "Spinebreaker Cleave",
                isMaliciousArenaWarrior = true,
                maliciousTitle = "Merciless Ring-Breaker",
                insightSummary = "Intentionally aims at ankles and knees to retire challengers early. Fast Gale/Wind magic bypasses his brutal iron bulk.",
                parryTip = "His cleave winds up wide — parry during the red telegraph to drop him flat."
            )
            lower.contains("kassandra") || lower.contains("sovereign") -> FfFoeTactics(
                weakness = FfElement.EMBER,
                resistance = FfElement.TIDE,
                signatureAttackName = "Sovereign Eclipse",
                isMaliciousArenaWarrior = true,
                maliciousTitle = "Apex Arena Predator",
                insightSummary = "Smiles politely while crushing opponents with ruthless blink-strikes. Sustained Ember pressure forces her royal mask to slip.",
                parryTip = "Parrying Sovereign Eclipse floods your Limit gauge — save Limit Break for her Break window!"
            )
            lower.contains("corvus") || lower.contains("thorn") -> FfFoeTactics(
                weakness = FfElement.STONE,
                resistance = FfElement.PHYSICAL,
                signatureAttackName = "Charter Execution",
                isMaliciousArenaWarrior = true,
                maliciousTitle = "Ruthless Border Taxlord",
                insightSummary = "Squeezes Oakhaven with rigged foreclosure debt and fights dirty with iron-shod halberd sweeps. Heavy Stone/Earth attacks shatter his charter guard!",
                parryTip = "Watch for the glowing Charter Execution flash — Perfect Parry drops his arrogance straight into Stagger."
            )
            lower.contains("maren") || lower.contains("voss") -> FfFoeTactics(
                weakness = FfElement.GALE,
                resistance = FfElement.TIDE,
                signatureAttackName = "Iron Tide Broadside",
                isMaliciousArenaWarrior = true,
                maliciousTitle = "Black-Market Harbor Warlord",
                insightSummary = "Smuggles brittle weapons to crush honest crafters while dominating Cinderwatch's docks. Gale/Wind magic slices clean past her water-soaked plate!",
                parryTip = "Iron Tide Broadside hits hard — time Parry on the red telegraph for a huge +28 ATB counter window."
            )
            lower.contains("julian") || lower.contains("vire") -> FfFoeTactics(
                weakness = FfElement.ASTRAL,
                resistance = FfElement.EMBER,
                signatureAttackName = "Gilded Exile Decree",
                isMaliciousArenaWarrior = true,
                maliciousTitle = "Imperial Shadow Chancellor",
                insightSummary = "The charming architect behind your Nomad exile and Oakhaven's ruin. Astral/Holy magic cracks his gilded court wards fast!",
                parryTip = "Save 2 ATB bars and your class Limit Break for Stagger Break after parrying Gilded Exile Decree!"
            )
            lower.contains("dummy") -> FfFoeTactics(
                weakness = FfElement.EMBER,
                resistance = FfElement.STONE,
                signatureAttackName = "Spring-Loaded Bonk",
                isMaliciousArenaWarrior = false,
                maliciousTitle = "Smug Straw Target",
                insightSummary = "Professor-rigged dummy that slaps back when insulted. Practice 3-hit combos, Parry timing, and filling ATB to unleash Skills!",
                parryTip = "Wait for the red telegraph banner, then tap PARRY to trigger a golden Perfect Parry."
            )
            lower.contains("frost") || lower.contains("ice") || lower.contains("tide") || lower.contains("wyrm") -> FfFoeTactics(
                weakness = FfElement.EMBER,
                resistance = FfElement.TIDE,
                signatureAttackName = "Glacial Maw",
                isMaliciousArenaWarrior = isArena,
                maliciousTitle = "Cold-Hearted Predator",
                insightSummary = "Freezing carapace resists Tide magic. Scorch it with Ember skills or combo finishers to force a rapid Stagger Break.",
                parryTip = "Parry Glacial Maw during the warning flash to gain +28 ATB."
            )
            lower.contains("ember") || lower.contains("flame") || lower.contains("cinder") || lower.contains("pyro") -> FfFoeTactics(
                weakness = FfElement.TIDE,
                resistance = FfElement.EMBER,
                signatureAttackName = "Ashbrand Flare",
                isMaliciousArenaWarrior = isArena,
                maliciousTitle = "Scorchfang Striker",
                insightSummary = "Feeds on fire. Douse its stance with Tide/Frost strikes and chain Parry counters to open Break.",
                parryTip = "Ashbrand Flare has a clear red windup — Parry to turn its heat into Limit charge."
            )
            lower.contains("gale") || lower.contains("storm") || lower.contains("wind") || lower.contains("tempest") -> FfFoeTactics(
                weakness = FfElement.STONE,
                resistance = FfElement.GALE,
                signatureAttackName = "Cyclone Rend",
                isMaliciousArenaWarrior = isArena,
                maliciousTitle = "Vicious Squall Hunter",
                insightSummary = "Dodges light jabs effortlessly; ground it with heavy Stone attacks to rapidly fill its Stagger bar.",
                parryTip = "Hold Parry until Cyclone Rend sparks bright coral before tapping."
            )
            isBoss -> FfFoeTactics(
                weakness = FfElement.ASTRAL,
                resistance = FfElement.PHYSICAL,
                signatureAttackName = "Sanctum Cataclysm",
                isMaliciousArenaWarrior = false,
                maliciousTitle = "Floor Sovereign",
                insightSummary = "Ancient guardian armored against basic swings. Exploit Astral magic, Beast Synergy, and Perfect Parries to trigger Break!",
                parryTip = "Save your 2nd ATB bar and Limit Break until the Stagger bar hits 100%!"
            )
            else -> FfFoeTactics(
                weakness = FfElement.GALE,
                resistance = FfElement.PHYSICAL,
                signatureAttackName = "Savage Lunge",
                isMaliciousArenaWarrior = isArena,
                maliciousTitle = if (isArena) "Ruthless Duelist" else "Sanctum Stalker",
                insightSummary = "Telegraphs its heavy lunge before charging. Exploit Gale skills and 3-hit combos to pressure and break its poise.",
                parryTip = "Tap Parry as soon as the red lunge warning lights up for zero chip damage."
            )
        }
        val hintLower = tacticsHintOverride.lowercase()
        val explicitWeakness = when {
            hintLower.contains("weak to stone") || hintLower.contains("weak to earth") -> FfElement.STONE
            hintLower.contains("weak to gale") || hintLower.contains("weak to wind") -> FfElement.GALE
            hintLower.contains("weak to ember") || hintLower.contains("weak to fire") -> FfElement.EMBER
            hintLower.contains("weak to ice") || hintLower.contains("weak to tide") -> FfElement.TIDE
            hintLower.contains("weak to astral") || hintLower.contains("weak to holy") -> FfElement.ASTRAL
            else -> null
        }
        return if (explicitWeakness != null && explicitWeakness != base.weakness) {
            val safeResist = if (base.resistance == explicitWeakness) FfElement.PHYSICAL else base.resistance
            base.copy(
                weakness = explicitWeakness,
                resistance = safeResist,
                insightSummary = "Weak to ${explicitWeakness.displayName}! $tacticsHintOverride"
            )
        } else {
            base
        }
    }

    data class HitCalc(
        val damage: Int,
        val isCrit: Boolean,
        val isWeakness: Boolean,
        val isResisted: Boolean,
        val staggerGain: Float,
        val limitGain: Float,
        val atbGain: Float
    )

    fun computeComboHit(
        comboStep: Int, // 1, 2, or 3 (3 = Finisher)
        heroAtk: Int,
        heroSpd: Int,
        foeDef: Int,
        tactics: FfFoeTactics,
        isStaggered: Boolean,
        isScanned: Boolean,
        heroClass: HeroClass,
        rng: Random = Random.Default
    ): HitCalc {
        val isFinisher = comboStep >= 3
        val stepScale = when (comboStep) {
            1 -> 0.72f
            2 -> 0.88f
            else -> 1.38f
        }
        val hitElement = if (!isFinisher) FfElement.PHYSICAL else when (heroClass) {
            HeroClass.CHRONOMANCER, HeroClass.SPELLBLADE, HeroClass.STARFALL_ARCHER,
            HeroClass.AEGIS_PALADIN, HeroClass.SOUL_REAVER, HeroClass.BEAST_CALLER -> FfElement.ASTRAL
            HeroClass.PYROMANCER, HeroClass.SPELLGUNNER, HeroClass.DRAGOON -> FfElement.EMBER
            HeroClass.FROSTWEAVER, HeroClass.ALCHEMIST_TACTICIAN -> FfElement.TIDE
            HeroClass.VERDANT_WARDEN -> FfElement.GALE
            HeroClass.RUNESMITH, HeroClass.IRON_BASTION -> FfElement.STONE
            else -> FfElement.PHYSICAL
        }
        val isWeak = hitElement == tactics.weakness
        val isResist = hitElement == tactics.resistance
        val critChance = (if (isFinisher) 28 else 12) + (heroSpd / 8).coerceAtMost(18)
        val isCrit = rng.nextInt(100) < critChance

        val base = (heroAtk * stepScale - foeDef * 0.30f + rng.nextInt(-2, 4)).coerceAtLeast(6f)
        val mult = (if (isCrit) 1.50f else 1f) *
            (if (isWeak) WEAKNESS_DAMAGE_MULT else if (isResist) RESIST_DAMAGE_MULT else 1f) *
            (if (isStaggered) STAGGER_DAMAGE_MULT else 1f)

        val baseStagger = when (comboStep) {
            1 -> 8f
            2 -> 10f
            else -> 20f
        }
        val staggerGain = if (isStaggered) 0f else {
            baseStagger *
                (if (isWeak) WEAKNESS_STAGGER_MULT else 1f) *
                (if (isScanned) SCANNED_STAGGER_BONUS else 1f)
        }

        return HitCalc(
            damage = (base * mult).roundToInt().coerceAtLeast(4),
            isCrit = isCrit,
            isWeakness = isWeak,
            isResisted = isResist,
            staggerGain = staggerGain,
            limitGain = if (isFinisher) 9f else 4.5f,
            atbGain = if (isFinisher) 15f else 9.5f
        )
    }

    fun computeSkillHit(
        offensiveStat: Int,
        powerMultiplier: Float,
        skillElement: FfElement,
        isAtMaxCap: Boolean,
        foeDef: Int,
        tactics: FfFoeTactics,
        isStaggered: Boolean,
        isScanned: Boolean,
        isBeast: Boolean = false,
        rng: Random = Random.Default
    ): HitCalc {
        val isWeak = skillElement == tactics.weakness
        val isResist = skillElement == tactics.resistance
        val isCrit = rng.nextInt(100) < (if (isStaggered) 35 else 18)
        val capMult = if (isAtMaxCap) 1.08f else 1.0f
        val base = (offensiveStat * powerMultiplier * capMult - foeDef * 0.24f + rng.nextInt(0, 7)).coerceAtLeast(12f)
        val mult = (if (isCrit) 1.45f else 1f) *
            (if (isWeak) WEAKNESS_DAMAGE_MULT else if (isResist) RESIST_DAMAGE_MULT else 1f) *
            (if (isStaggered) STAGGER_DAMAGE_MULT else 1f)

        val baseStagger = if (isBeast) 24f else 20f
        val staggerGain = if (isStaggered) 0f else {
            baseStagger *
                (if (isWeak) WEAKNESS_STAGGER_MULT else 1f) *
                (if (isScanned) SCANNED_STAGGER_BONUS else 1f)
        }

        return HitCalc(
            damage = (base * mult).roundToInt().coerceAtLeast(8),
            isCrit = isCrit,
            isWeakness = isWeak,
            isResisted = isResist,
            staggerGain = staggerGain,
            limitGain = if (isWeak) 15f else 10f,
            atbGain = if (isBeast) 16f else 0f
        )
    }

    fun computeLimitHitDamages(
        spec: LimitBreakSpec,
        heroAtk: Int,
        heroMag: Int,
        foeDef: Int,
        tactics: FfFoeTactics,
        isStaggered: Boolean,
        rng: Random = Random.Default
    ): List<Int> {
        val powerStat = maxOf(heroAtk, heroMag)
        val isWeak = spec.element == tactics.weakness
        val mult = 1.55f * // Guaranteed cinematic Limit crit feel
            (if (isWeak) WEAKNESS_DAMAGE_MULT else 1f) *
            (if (isStaggered) STAGGER_DAMAGE_MULT else 1f)

        return List(spec.hitCount) { idx ->
            val variance = rng.nextInt(0, 9)
            val finaleBoost = if (idx == spec.hitCount - 1) 1.28f else 1.0f
            val base = (powerStat * spec.perHitMultiplier * finaleBoost - foeDef * 0.18f + variance).coerceAtLeast(18f)
            (base * mult).roundToInt()
        }
    }

    fun computeIncomingEnemyDamage(
        foeAtk: Int,
        heroDef: Int,
        phaseTwo: Boolean,
        isTrainingDummy: Boolean,
        perfectParry: Boolean,
        dodging: Boolean,
        rng: Random = Random.Default
    ): Int {
        val scaledAtk = foeAtk * if (phaseTwo) 1.24f else 1.0f
        val variance = rng.nextInt(-2, 5)
        val raw = (scaledAtk - heroDef * 0.42f + variance).coerceAtLeast(if (isTrainingDummy) 5f else 8f)
        return when {
            perfectParry -> (raw * PARRY_DAMAGE_SCALE).roundToInt().coerceAtLeast(0)
            dodging -> (raw * DODGE_DAMAGE_SCALE).roundToInt().coerceAtLeast(1)
            else -> raw.roundToInt().coerceAtLeast(1)
        }
    }

    data class StaggerUpdate(
        val newValue: Float,
        val triggeredBreak: Boolean
    )

    fun advanceStagger(current: Float, delta: Float, alreadyStaggered: Boolean): StaggerUpdate {
        if (alreadyStaggered || delta <= 0f) return StaggerUpdate(current, false)
        val next = (current + delta).coerceAtMost(STAGGER_MAX)
        return StaggerUpdate(next, next >= STAGGER_MAX)
    }

    fun battleRankFor(maxCombo: Int, perfectParries: Int, breaksTriggered: Int): String {
        val score = maxCombo.coerceAtMost(12) + perfectParries * 6 + breaksTriggered * 8
        return when {
            score >= 22 -> "S — LEGENDARY"
            score >= 14 -> "A — MASTER"
            score >= 8 -> "B — SKILLED"
            else -> "C — STEADY"
        }
    }
}
