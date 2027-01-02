package com.example.frontier.render

import com.example.model.survival.SectorScar

enum class MaterialMapSlot(val suffix: String) {
    ALBEDO("alb"),
    NORMAL("nrm"),
    ORM("orm"),
    EMISSIVE("emi")
}

data class FrontierMaterialBundle(
    val sectorId: String,
    val variant: String,
    val usedFallbackVariant: Boolean,
    val maps: Map<MaterialMapSlot, String>
)

/**
 * Resolves KTX2 PBR asset paths under [assetRoot] while respecting
 * [FrontierQualityTier] budgets and falling back safely to `base` when a
 * scar-specific texture set (or individual slot) is absent from the APK/asset manifest.
 *
 * Adapted directly to this repository's real [SectorScar] and [FrontierQualityTier] types.
 */
class FrontierMaterialResolver(
    private val assetExists: (String) -> Boolean,
    private val assetRoot: String = DEFAULT_ASSET_ROOT
) {
    fun resolveSectorBundle(
        sectorId: String,
        scar: SectorScar,
        tier: FrontierQualityTier
    ): FrontierMaterialBundle {
        val normalizedSector = sanitizeId(sectorId)
        val scarVariant = scarVariantTag(scar)
        val hasScarAlbedo = assetExists(pathFor(normalizedSector, scarVariant, MaterialMapSlot.ALBEDO))
        val chosenVariant = if (hasScarAlbedo) scarVariant else BASE_VARIANT
        val slots = allowedSlotsForTier(tier)
        val maps = buildMap {
            for (slot in slots) {
                val preferred = pathFor(normalizedSector, chosenVariant, slot)
                val resolved = when {
                    assetExists(preferred) -> preferred
                    chosenVariant != BASE_VARIANT -> {
                        val basePath = pathFor(normalizedSector, BASE_VARIANT, slot)
                        if (assetExists(basePath)) basePath else null
                    }
                    else -> null
                }
                if (resolved != null) {
                    put(slot, resolved)
                }
            }
        }
        return FrontierMaterialBundle(
            sectorId = normalizedSector,
            variant = chosenVariant,
            usedFallbackVariant = chosenVariant != scarVariant,
            maps = maps
        )
    }

    private fun allowedSlotsForTier(tier: FrontierQualityTier): List<MaterialMapSlot> = when (tier) {
        FrontierQualityTier.LITE -> listOf(MaterialMapSlot.ALBEDO, MaterialMapSlot.NORMAL)
        FrontierQualityTier.STANDARD -> listOf(
            MaterialMapSlot.ALBEDO,
            MaterialMapSlot.NORMAL,
            MaterialMapSlot.ORM
        )
        FrontierQualityTier.HIGH -> MaterialMapSlot.entries
    }

    private fun scarVariantTag(scar: SectorScar): String = when (scar) {
        SectorScar.CLEAR -> BASE_VARIANT
        SectorScar.RIFT_VEINS -> "rift"
        SectorScar.FLOODED -> "flood"
        SectorScar.ASHFALL -> "ash"
        SectorScar.SIEGED -> "siege"
    }

    private fun pathFor(sector: String, variant: String, slot: MaterialMapSlot): String =
        "$assetRoot/sec_${sector}_${variant}_${slot.suffix}.ktx2"

    private fun sanitizeId(raw: String): String =
        raw.trim().lowercase().replace(Regex("[^a-z0-9_]+"), "_").trim('_')

    companion object {
        const val DEFAULT_ASSET_ROOT = "frontier_3d/textures"
        private const val BASE_VARIANT = "base"
    }
}
