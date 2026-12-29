package com.example.model

import android.content.Context
import androidx.compose.ui.graphics.Color
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.roundToInt

/**
 * FF7-inspired Aether Materia orbs. Players equip up to 3 orbs to reshape real-time combat!
 */
enum class AetherMateria(
    val id: String,
    val displayName: String,
    val shortCode: String,
    val colorHex: Long,
    val perkSummary: String
) {
    EMBER_ORB("m_ember", "Ember Materia", "FIR", 0xFFFF7043, "+14% Strike DMG & Fire spark"),
    GLACIER_ORB("m_glacier", "Glacier Materia", "ICE", 0xFF4CC4E8, "+0.22s wider Perfect Parry window"),
    TEMPEST_ORB("m_tempest", "Tempest Materia", "WND", 0xFF5EE2A0, "+20% faster ATB gauge fill"),
    TERRA_ORB("m_terra", "Terra Materia", "ERT", 0xFFE3B341, "+25% Stagger Break pressure"),
    ASTRAL_ORB("m_astral", "Astral Materia", "HOL", 0xFFA28CFF, "+22% Limit Break charge gain"),
    RESTORE_ORB("m_restore", "Restore Materia", "CUR", 0xFF69F0AE, "Heals 18% HP on Break & Limit!");

    val color: Color get() = Color(colorHex)

    companion object {
        const val MAX_EQUIPPED = 3
        fun fromId(id: String): AetherMateria? = entries.firstOrNull { it.id == id }
    }
}

/**
 * FF10-inspired Overdrive / Limit Charge Modes.
 */
enum class OverdriveStyle(
    val id: String,
    val displayName: String,
    val tagline: String,
    val accentHex: Long
) {
    WARRIOR("od_warrior", "Warrior", "+45% Limit from Strikes & Magic", 0xFFFF7043),
    STOIC("od_stoic", "Stoic", "+65% Limit from Parries & Damage Taken", 0xFF4CC4E8),
    TACTICIAN("od_tactician", "Tactician", "+70% Limit on Weakness & Stagger Break", 0xFFA28CFF),
    LONE_WOLF("od_lone_wolf", "Lone Wolf", "Passive +2.6/s Limit charge even while dodging", 0xFFE3B341);

    val accent: Color get() = Color(accentHex)

    companion object {
        fun fromId(id: String?): OverdriveStyle =
            entries.firstOrNull { it.id == id } ?: WARRIOR
    }
}

/**
 * FF15-inspired Campfire Cookout Meals crafted from gathered World Materials.
 */
enum class CampMealRecipe(
    val id: String,
    val title: String,
    val buffLabel: String,
    val flavorNote: String,
    val ingredients: Map<WorldMaterial, Int>,
    val accentHex: Long
) {
    HUNTERS_SKEWERS(
        id = "meal_skewers",
        title = "Hunter's Ember Skewers",
        buffLabel = "+22% ATK & Warp-Strike DMG",
        flavorNote = "Seared over forge coals with dew-petal glaze — classic campfire fuel!",
        ingredients = mapOf(WorldMaterial.EMBER_COAL to 1, WorldMaterial.DEW_PETAL to 1),
        accentHex = 0xFFFF7043
    ),
    STARLIGHT_STEW(
        id = "meal_stew",
        title = "Starlight Sanctuary Stew",
        buffLabel = "+25% Max HP & +30% Max MP",
        flavorNote = "Warm glowing broth that fortifies body & spirit before tough bosses.",
        ingredients = mapOf(WorldMaterial.STARLIGHT_MOSS to 1, WorldMaterial.SUN_SHARD to 1),
        accentHex = 0xFFA28CFF
    ),
    GALE_ROAST(
        id = "meal_roast",
        title = "Gale-Spiced Iron Roast",
        buffLabel = "+25% ATB Speed & +18% Stagger",
        flavorNote = "Crisp, feather-light trail rations keeping your reflexes razor sharp.",
        ingredients = mapOf(WorldMaterial.GALE_FEATHER to 1, WorldMaterial.IRONBARK_ORE to 1),
        accentHex = 0xFF5EE2A0
    );

    val accent: Color get() = Color(accentHex)

    companion object {
        fun fromId(id: String?): CampMealRecipe? =
            entries.firstOrNull { it.id == id }
    }
}

data class FfTrilogyLoadout(
    val equippedMateria: List<AetherMateria> = listOf(
        AetherMateria.EMBER_ORB,
        AetherMateria.TEMPEST_ORB,
        AetherMateria.RESTORE_ORB
    ),
    val overdriveStyle: OverdriveStyle = OverdriveStyle.WARRIOR,
    val activeCampMeal: CampMealRecipe? = null
) {
    fun hasMateria(orb: AetherMateria): Boolean = equippedMateria.contains(orb)

    fun atkMultiplier(): Float =
        (if (hasMateria(AetherMateria.EMBER_ORB)) 1.14f else 1.0f) *
            (if (activeCampMeal == CampMealRecipe.HUNTERS_SKEWERS) 1.22f else 1.0f)

    fun atbMultiplier(): Float =
        (if (hasMateria(AetherMateria.TEMPEST_ORB)) 1.20f else 1.0f) *
            (if (activeCampMeal == CampMealRecipe.GALE_ROAST) 1.25f else 1.0f)

    fun staggerMultiplier(): Float =
        (if (hasMateria(AetherMateria.TERRA_ORB)) 1.25f else 1.0f) *
            (if (activeCampMeal == CampMealRecipe.GALE_ROAST) 1.18f else 1.0f)

    fun maxHpMultiplier(): Float =
        if (activeCampMeal == CampMealRecipe.STARLIGHT_STEW) 1.25f else 1.0f

    fun maxMpMultiplier(): Float =
        if (activeCampMeal == CampMealRecipe.STARLIGHT_STEW) 1.30f else 1.0f

    fun bonusParryWindowSec(): Float =
        if (hasMateria(AetherMateria.GLACIER_ORB)) 0.22f else 0.0f

    fun limitGainForStrike(base: Float): Float {
        val materiaScale = if (hasMateria(AetherMateria.ASTRAL_ORB)) 1.22f else 1.0f
        val styleScale = if (overdriveStyle == OverdriveStyle.WARRIOR) 1.45f else 1.0f
        return base * materiaScale * styleScale
    }

    fun limitGainForParryOrDamage(base: Float): Float {
        val materiaScale = if (hasMateria(AetherMateria.ASTRAL_ORB)) 1.22f else 1.0f
        val styleScale = if (overdriveStyle == OverdriveStyle.STOIC) 1.65f else 1.0f
        return base * materiaScale * styleScale
    }

    fun limitGainForWeaknessOrBreak(base: Float): Float {
        val materiaScale = if (hasMateria(AetherMateria.ASTRAL_ORB)) 1.22f else 1.0f
        val styleScale = if (overdriveStyle == OverdriveStyle.TACTICIAN) 1.70f else 1.0f
        return base * materiaScale * styleScale
    }

    fun passiveLimitPerSec(): Float =
        if (overdriveStyle == OverdriveStyle.LONE_WOLF) 2.6f else 0f

    fun warpStrikeDamage(heroAtk: Int, foeDef: Int, isStaggered: Boolean): Int {
        val raw = ((heroAtk * 1.48f) * atkMultiplier() - foeDef * 0.28f).coerceAtLeast(16f)
        val breakScale = if (isStaggered) FfActionCombatEngine.STAGGER_DAMAGE_MULT else 1.0f
        return (raw * breakScale).roundToInt().coerceAtLeast(12)
    }

    fun toggleMateria(orb: AetherMateria): FfTrilogyLoadout {
        return if (equippedMateria.contains(orb)) {
            copy(equippedMateria = equippedMateria - orb)
        } else if (equippedMateria.size < AetherMateria.MAX_EQUIPPED) {
            copy(equippedMateria = equippedMateria + orb)
        } else {
            // Swap out oldest slot smoothly so players never get stuck
            copy(equippedMateria = equippedMateria.drop(1) + orb)
        }
    }
}

object FfTrilogyCatalog {
    const val WARP_STRIKE_MP_COST = 14
    const val WARP_STRIKE_COOLDOWN_SEC = 5.5f
    const val WARP_STRIKE_ATB_GAIN = 14f
    const val WARP_STRIKE_STAGGER_GAIN = 22f
    const val RESTORE_ORB_HEAL_FRACTION = 0.18f

    fun canCookMeal(inventory: Map<WorldMaterial, Int>, meal: CampMealRecipe): Boolean =
        meal.ingredients.all { (mat, qty) -> (inventory[mat] ?: 0) >= qty }
}

/**
 * Per-user offline-safe persistence for FF7 Materia slots, FF10 Overdrive style,
 * and active FF15 Camp Meal buff.
 */
class FfTrilogyStore(context: Context, userId: String) {
    private val prefs = context.applicationContext.getSharedPreferences(
        "ff_trilogy_${userId.take(24)}",
        Context.MODE_PRIVATE
    )

    fun load(): FfTrilogyLoadout {
        val raw = prefs.getString(KEY_LOADOUT, null) ?: return FfTrilogyLoadout()
        return runCatching {
            val obj = JSONObject(raw)
            val orbs = mutableListOf<AetherMateria>()
            obj.optJSONArray("materia")?.let { arr ->
                for (i in 0 until arr.length()) {
                    AetherMateria.fromId(arr.optString(i))?.let { orbs += it }
                }
            }
            val style = OverdriveStyle.fromId(obj.optString("overdrive"))
            val meal = CampMealRecipe.fromId(obj.optString("meal", null))
            FfTrilogyLoadout(
                equippedMateria = orbs.distinct().take(AetherMateria.MAX_EQUIPPED),
                overdriveStyle = style,
                activeCampMeal = meal
            )
        }.getOrDefault(FfTrilogyLoadout())
    }

    fun save(loadout: FfTrilogyLoadout) {
        val obj = JSONObject().apply {
            put("materia", JSONArray(loadout.equippedMateria.map { it.id }))
            put("overdrive", loadout.overdriveStyle.id)
            put("meal", loadout.activeCampMeal?.id ?: "")
        }
        prefs.edit().putString(KEY_LOADOUT, obj.toString()).apply()
    }

    companion object {
        private const val KEY_LOADOUT = "trilogy_loadout_json"
    }
}
