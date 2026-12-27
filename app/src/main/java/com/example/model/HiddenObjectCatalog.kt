package com.example.model

import kotlin.math.hypot
import kotlin.random.Random

enum class HiddenSceneTheme(val displayTitle: String) {
    HARBOR("Oakhaven Lantern Harbor"),
    MARKET_PLAZA("Oakhaven Market Plaza"),
    ARCHIVE("Scriptorium & Starlight Archive")
}

enum class RelicShape(val displayType: String) {
    KEY("Ornate Key"),
    SCROLL("Sealed Scroll"),
    LANTERN("Storm Lantern"),
    FLASK("Alchemist Vial"),
    COMPASS("Brass Compass"),
    DAGGER("Silver Dagger"),
    GOBLET("Gilded Goblet"),
    PRISM("Astral Prism"),
    SPYGLASS("Brass Spyglass"),
    RING("Signet Ring"),
    QUILL("Ink Quill"),
    ANCHOR("Iron Anchor"),
    BOOK("Cipher Ledger"),
    POUCH("Coin Satchel"),
    SHIELD("Guild Crest"),
    HOURGLASS("Sandglass")
}

data class HiddenObjectCandidate(
    val id: String,
    val label: String,
    val clueText: String,
    val zoneLabel: String,
    val shape: RelicShape,
    val xFraction: Float,
    val yFraction: Float,
    val rotationDeg: Float,
    val scale: Float,
    val camoColorHex: Long
)

data class HiddenSceneObject(
    val id: String,
    val label: String,
    val clueText: String,
    val zoneLabel: String,
    val shape: RelicShape,
    val xFraction: Float,
    val yFraction: Float,
    val rotationDeg: Float,
    val scale: Float,
    val camoColorHex: Long,
    val isTarget: Boolean
)

data class HiddenObjectBoard(
    val theme: HiddenSceneTheme,
    val sceneTitle: String,
    val targets: List<HiddenSceneObject>,
    val decoys: List<HiddenSceneObject>,
    val maxFocus: Int,
    val eagleEyeBonusGold: Long,
    val eagleEyeBonusAp: Long
)

object HiddenObjectCatalog {

    fun themeFor(sceneTheme: String, questId: String): HiddenSceneTheme {
        val normalized = sceneTheme.lowercase()
        return when {
            normalized.contains("harbor") || normalized.contains("dock") || normalized.contains("pier") ->
                HiddenSceneTheme.HARBOR
            normalized.contains("archive") || normalized.contains("observatory") ||
                normalized.contains("scriptorium") || normalized.contains("vault") ||
                normalized.contains("sanctum") || normalized.contains("guildhall") ->
                HiddenSceneTheme.ARCHIVE
            normalized.contains("plaza") || normalized.contains("market") || normalized.contains("square") ->
                HiddenSceneTheme.MARKET_PLAZA
            else -> {
                val entries = HiddenSceneTheme.entries
                entries[kotlin.math.abs(questId.hashCode()) % entries.size]
            }
        }
    }

    fun targetCountForLevel(heroLevel: Int): Int = when {
        heroLevel >= 12 -> 8
        heroLevel >= 5 -> 7
        else -> 6
    }

    fun focusLimitForLevel(heroLevel: Int): Int = if (heroLevel >= 12) 4 else 5

    fun buildBoard(
        questId: String,
        sceneTheme: String,
        heroLevel: Int,
        seedOffset: Int = 0
    ): HiddenObjectBoard {
        val theme = themeFor(sceneTheme, questId)
        val pool = candidatesFor(theme)
        val targetCount = targetCountForLevel(heroLevel).coerceAtMost(pool.size)
        val maxFocus = focusLimitForLevel(heroLevel)
        val seed = questId.hashCode().toLong() * 131L + heroLevel * 37L + seedOffset * 977L
        val rng = Random(seed)

        val shuffled = pool.shuffled(rng)
        val selectedTargets = mutableListOf<HiddenSceneObject>()
        val usedShapes = mutableSetOf<RelicShape>()

        // Pass 1: pick well-spaced targets with distinct shapes
        for (cand in shuffled) {
            if (selectedTargets.size >= targetCount) break
            if (cand.shape in usedShapes) continue
            val farEnough = selectedTargets.all {
                hypot((it.xFraction - cand.xFraction).toDouble(), (it.yFraction - cand.yFraction).toDouble()) >= 0.145
            }
            if (farEnough) {
                usedShapes += cand.shape
                selectedTargets += cand.toSceneObject(isTarget = true)
            }
        }
        // Fallback pass if spacing was tight
        if (selectedTargets.size < targetCount) {
            for (cand in shuffled) {
                if (selectedTargets.size >= targetCount) break
                if (selectedTargets.any { it.id == cand.id } || cand.shape in usedShapes) continue
                usedShapes += cand.shape
                selectedTargets += cand.toSceneObject(isTarget = true)
            }
        }

        // Select decoy props from remaining candidates + extra filler decoys that don't collide with targets
        val selectedDecoys = mutableListOf<HiddenSceneObject>()
        val decoyPool = (pool.filter { cand -> selectedTargets.none { it.id == cand.id } } +
            extraDecoyProps(theme)).shuffled(rng)

        for (cand in decoyPool) {
            if (selectedDecoys.size >= 14) break
            val clearOfTargets = selectedTargets.all {
                hypot((it.xFraction - cand.xFraction).toDouble(), (it.yFraction - cand.yFraction).toDouble()) >= 0.105
            }
            val clearOfDecoys = selectedDecoys.all {
                hypot((it.xFraction - cand.xFraction).toDouble(), (it.yFraction - cand.yFraction).toDouble()) >= 0.085
            }
            if (clearOfTargets && clearOfDecoys) {
                selectedDecoys += cand.toSceneObject(isTarget = false)
            }
        }

        val bonusGold = 25L + (targetCount - 6).coerceAtLeast(0) * 10L
        val bonusAp = 10L + (targetCount - 6).coerceAtLeast(0) * 4L

        return HiddenObjectBoard(
            theme = theme,
            sceneTitle = sceneTheme.ifBlank { theme.displayTitle },
            targets = selectedTargets,
            decoys = selectedDecoys,
            maxFocus = maxFocus,
            eagleEyeBonusGold = bonusGold,
            eagleEyeBonusAp = bonusAp
        )
    }

    private fun HiddenObjectCandidate.toSceneObject(isTarget: Boolean) = HiddenSceneObject(
        id = id,
        label = label,
        clueText = clueText,
        zoneLabel = zoneLabel,
        shape = shape,
        xFraction = xFraction,
        yFraction = yFraction,
        rotationDeg = rotationDeg,
        scale = scale,
        camoColorHex = camoColorHex,
        isTarget = isTarget
    )

    private fun candidatesFor(theme: HiddenSceneTheme): List<HiddenObjectCandidate> = when (theme) {
        HiddenSceneTheme.HARBOR -> listOf(
            HiddenObjectCandidate("h_map", "Smuggler Chart", "Tucked along warehouse eaves", "Upper Left", RelicShape.SCROLL, 0.14f, 0.34f, -18f, 0.92f, 0xFFB89E72),
            HiddenObjectCandidate("h_key", "Dockmaster Key", "Wedged beside lower pier pilings", "Bottom Center", RelicShape.KEY, 0.44f, 0.87f, 24f, 0.86f, 0xFFB59B5E),
            HiddenObjectCandidate("h_lantern", "Tide Lantern", "Swinging near the ship rigging", "Upper Right", RelicShape.LANTERN, 0.82f, 0.25f, 8f, 0.92f, 0xFF6AB8C9),
            HiddenObjectCandidate("h_pouch", "Contraband Pouch", "Hidden behind stacked barrels", "Right Dock", RelicShape.POUCH, 0.72f, 0.73f, -12f, 0.95f, 0xFF9E775A),
            HiddenObjectCandidate("h_crest", "Cipher Seal", "Pinned onto warehouse timber", "Left Timber", RelicShape.SHIELD, 0.22f, 0.48f, -10f, 0.90f, 0xFF8C7DB5),
            HiddenObjectCandidate("h_spyglass", "Lookout Spyglass", "Resting on the galleon gunwale", "Center Mast", RelicShape.SPYGLASS, 0.61f, 0.46f, -28f, 0.95f, 0xFFC2A15C),
            HiddenObjectCandidate("h_compass", "Mariner Compass", "Dropped on the wet boardwalk", "Bottom Left", RelicShape.COMPASS, 0.18f, 0.84f, 15f, 0.88f, 0xFFA89460),
            HiddenObjectCandidate("h_vial", "Saltwater Elixir", "Nesting inside a cargo crate", "Center Dock", RelicShape.FLASK, 0.52f, 0.68f, -14f, 0.88f, 0xFF5FA69E),
            HiddenObjectCandidate("h_dagger", "Corsair Dirk", "Stuck into a mooring post", "Bottom Right", RelicShape.DAGGER, 0.88f, 0.83f, 34f, 0.90f, 0xFF9DA7B8),
            HiddenObjectCandidate("h_anchor", "Miniature Anchor", "Draped beside harbor ropes", "Mid Right", RelicShape.ANCHOR, 0.86f, 0.60f, -16f, 0.92f, 0xFF7D8B99),
            HiddenObjectCandidate("h_ring", "Harbor Signet", "Glinting near moonlit water", "Upper Center", RelicShape.RING, 0.48f, 0.31f, 18f, 0.84f, 0xFFC7A85E),
            HiddenObjectCandidate("h_ledger", "Manifest Ledger", "Slipped beneath dock crates", "Mid Left", RelicShape.BOOK, 0.33f, 0.69f, 9f, 0.94f, 0xFF9D725C)
        )

        HiddenSceneTheme.MARKET_PLAZA -> listOf(
            HiddenObjectCandidate("p_key", "Vault Key", "Between cobblestones near carts", "Bottom Left", RelicShape.KEY, 0.17f, 0.83f, -24f, 0.86f, 0xFFBCA263),
            HiddenObjectCandidate("p_vial", "Dew Apothecary Vial", "Perched on the fountain ledge", "Center Fountain", RelicShape.FLASK, 0.49f, 0.57f, 11f, 0.90f, 0xFF66B3A8),
            HiddenObjectCandidate("p_seal", "Guild Wax Seal", "Affixed to the Guildhall beam", "Upper Right", RelicShape.SHIELD, 0.83f, 0.35f, -8f, 0.90f, 0xFFC49256),
            HiddenObjectCandidate("p_shard", "Starlight Prism", "Caught beneath roof gables", "Upper Left", RelicShape.PRISM, 0.25f, 0.24f, 22f, 0.88f, 0xFF7BBFD1),
            HiddenObjectCandidate("p_ledger", "Merchant Ledger", "Stacked by striped awning crates", "Bottom Right", RelicShape.BOOK, 0.78f, 0.80f, -14f, 0.94f, 0xFFA67960),
            HiddenObjectCandidate("p_goblet", "Silver Chalice", "Tucked behind market barrels", "Mid Left", RelicShape.GOBLET, 0.14f, 0.58f, 6f, 0.90f, 0xFFAD9B6D),
            HiddenObjectCandidate("p_compass", "Surveyor Compass", "Left near the herald lamp", "Upper Center", RelicShape.COMPASS, 0.58f, 0.32f, -19f, 0.86f, 0xFFB8995C),
            HiddenObjectCandidate("p_scroll", "Town Proclamation", "Rolled beside timber pillars", "Mid Right", RelicShape.SCROLL, 0.86f, 0.58f, 16f, 0.92f, 0xFFC7B289),
            HiddenObjectCandidate("p_ring", "Alderman Signet", "In the fountain basin shadow", "Center Lower", RelicShape.RING, 0.44f, 0.74f, -12f, 0.84f, 0xFFCBB068),
            HiddenObjectCandidate("p_quill", "Chronicler Quill", "Beside the apothecary windowsill", "Left Roof", RelicShape.QUILL, 0.34f, 0.41f, -26f, 0.92f, 0xFFB5A9D4),
            HiddenObjectCandidate("p_pouch", "Guild Tithe Pouch", "Beneath the spice cart wheel", "Right Cobbles", RelicShape.POUCH, 0.64f, 0.86f, 10f, 0.92f, 0xFF9E7654),
            HiddenObjectCandidate("p_hourglass", "Bazaar Sandglass", "Balanced on a stall corner", "Mid Center", RelicShape.HOURGLASS, 0.31f, 0.64f, 7f, 0.88f, 0xFFC4A060)
        )

        HiddenSceneTheme.ARCHIVE -> listOf(
            HiddenObjectCandidate("a_book", "Sealed Grimoire", "Wedged on the upper oak shelf", "Upper Left", RelicShape.BOOK, 0.16f, 0.31f, -12f, 0.92f, 0xFF9B6F5E),
            HiddenObjectCandidate("a_prism", "Refraction Prism", "Below the starlight stained glass", "Upper Center", RelicShape.PRISM, 0.51f, 0.25f, 19f, 0.88f, 0xFF7BBFD6),
            HiddenObjectCandidate("a_hourglass", "Chrono Sandglass", "On the brass orrery pedestal", "Mid Right", RelicShape.HOURGLASS, 0.76f, 0.55f, -7f, 0.90f, 0xFFC8A55F),
            HiddenObjectCandidate("a_quill", "Star-Ink Quill", "Beside rolled parchment racks", "Mid Left", RelicShape.QUILL, 0.26f, 0.54f, -28f, 0.92f, 0xFFAFA1D4),
            HiddenObjectCandidate("a_key", "Scriptorium Key", "Under the woven runner carpet", "Bottom Center", RelicShape.KEY, 0.47f, 0.86f, 22f, 0.86f, 0xFFBFA362),
            HiddenObjectCandidate("a_spyglass", "Astral Spyglass", "Near the observatory gallery sill", "Upper Right", RelicShape.SPYGLASS, 0.83f, 0.29f, -20f, 0.92f, 0xFFBD9B58),
            HiddenObjectCandidate("a_vial", "Luminous Ink Vial", "Crowded on the alchemist bench", "Bottom Left", RelicShape.FLASK, 0.17f, 0.79f, 9f, 0.88f, 0xFF5FA89F),
            HiddenObjectCandidate("a_goblet", "Ceremonial Goblet", "Resting by a carved stone pillar", "Right Floor", RelicShape.GOBLET, 0.85f, 0.81f, -9f, 0.90f, 0xFFB89E65),
            HiddenObjectCandidate("a_scroll", "Vesper's Cipher", "Tucked between lower folio stacks", "Center Shelf", RelicShape.SCROLL, 0.62f, 0.68f, 14f, 0.90f, 0xFFCBB68B),
            HiddenObjectCandidate("a_ring", "Archivist Signet", "Glinting beside floor flagstones", "Lower Left", RelicShape.RING, 0.34f, 0.76f, 26f, 0.82f, 0xFFCBB266),
            HiddenObjectCandidate("a_lantern", "Reading Lantern", "Hung from an iron wall bracket", "Left Gallery", RelicShape.LANTERN, 0.12f, 0.52f, 5f, 0.88f, 0xFF7BC4D4),
            HiddenObjectCandidate("a_compass", "Planar Astrolabe", "Centered on the study desk", "Mid Center", RelicShape.COMPASS, 0.44f, 0.62f, -15f, 0.88f, 0xFFC2A35C)
        )
    }

    private fun extraDecoyProps(theme: HiddenSceneTheme): List<HiddenObjectCandidate> = listOf(
        HiddenObjectCandidate("dec_1_${theme.name}", "Old Wooden Barrel", "Ordinary prop", "Scene", RelicShape.POUCH, 0.39f, 0.52f, 14f, 0.78f, 0xFF6B5A4D),
        HiddenObjectCandidate("dec_2_${theme.name}", "Chipped Stone Mug", "Ordinary prop", "Scene", RelicShape.GOBLET, 0.72f, 0.41f, -18f, 0.78f, 0xFF6A707D),
        HiddenObjectCandidate("dec_3_${theme.name}", "Rusty Iron Hinge", "Ordinary prop", "Scene", RelicShape.KEY, 0.66f, 0.24f, 35f, 0.74f, 0xFF666C78),
        HiddenObjectCandidate("dec_4_${theme.name}", "Tattered Rag Scroll", "Ordinary prop", "Scene", RelicShape.SCROLL, 0.12f, 0.69f, -22f, 0.80f, 0xFF73695D),
        HiddenObjectCandidate("dec_5_${theme.name}", "Cracked Glass Bottle", "Ordinary prop", "Scene", RelicShape.FLASK, 0.90f, 0.46f, 12f, 0.76f, 0xFF567375),
        HiddenObjectCandidate("dec_6_${theme.name}", "Dented Brass Ring", "Ordinary prop", "Scene", RelicShape.RING, 0.55f, 0.82f, -9f, 0.74f, 0xFF786B53),
        HiddenObjectCandidate("dec_7_${theme.name}", "Bent Iron Spike", "Ordinary prop", "Scene", RelicShape.DAGGER, 0.28f, 0.87f, 40f, 0.76f, 0xFF646C78),
        HiddenObjectCandidate("dec_8_${theme.name}", "Dusty Almanac", "Ordinary prop", "Scene", RelicShape.BOOK, 0.74f, 0.63f, 11f, 0.78f, 0xFF6D5852),
        HiddenObjectCandidate("dec_9_${theme.name}", "Broken Sun-Dial", "Ordinary prop", "Scene", RelicShape.COMPASS, 0.36f, 0.21f, -14f, 0.76f, 0xFF756C59),
        HiddenObjectCandidate("dec_10_${theme.name}", "Pigeon Feather", "Ordinary prop", "Scene", RelicShape.QUILL, 0.69f, 0.87f, 22f, 0.78f, 0xFF75798A),
        HiddenObjectCandidate("dec_11_${theme.name}", "Dull Window Pane", "Ordinary prop", "Scene", RelicShape.PRISM, 0.11f, 0.22f, -16f, 0.74f, 0xFF5A6D7D),
        HiddenObjectCandidate("dec_12_${theme.name}", "Weathered Dock Shield", "Ordinary prop", "Scene", RelicShape.SHIELD, 0.52f, 0.42f, 8f, 0.76f, 0xFF5E6375)
    )
}
