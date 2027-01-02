package com.example.frontier

import com.example.frontier.render.FrontierMaterialResolver
import com.example.frontier.render.FrontierQualityTier
import com.example.frontier.render.MaterialMapSlot
import com.example.model.survival.SectorScar
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pure JVM unit tests for [FrontierMaterialResolver], adapted to this repository's
 * real [FrontierQualityTier] and [SectorScar] types (including `CLEAR` and `ASHFALL`).
 */
class FrontierMaterialResolverTest {

    private fun path(sector: String, variant: String, slot: String): String =
        "frontier_3d/textures/sec_${sector}_${variant}_${slot}.ktx2"

    @Test
    fun tierBudgets_enforceAllowedMapsOnCompleteHighTierBundle() {
        val assets = setOf(
            path("rift_basin", "rift", "alb"),
            path("rift_basin", "rift", "nrm"),
            path("rift_basin", "rift", "orm"),
            path("rift_basin", "rift", "emi")
        )
        val resolver = FrontierMaterialResolver(assetExists = { it in assets })

        val lite = resolver.resolveSectorBundle("rift_basin", SectorScar.RIFT_VEINS, FrontierQualityTier.LITE)
        assertEquals("rift", lite.variant)
        assertFalse(lite.usedFallbackVariant)
        assertEquals(
            setOf(MaterialMapSlot.ALBEDO, MaterialMapSlot.NORMAL),
            lite.maps.keys
        )

        val standard = resolver.resolveSectorBundle("rift_basin", SectorScar.RIFT_VEINS, FrontierQualityTier.STANDARD)
        assertEquals(
            setOf(MaterialMapSlot.ALBEDO, MaterialMapSlot.NORMAL, MaterialMapSlot.ORM),
            standard.maps.keys
        )

        val high = resolver.resolveSectorBundle("rift_basin", SectorScar.RIFT_VEINS, FrontierQualityTier.HIGH)
        assertEquals(MaterialMapSlot.entries.toSet(), high.maps.keys)
        assertEquals(path("rift_basin", "rift", "emi"), high.maps[MaterialMapSlot.EMISSIVE])
    }

    @Test
    fun scarVariantSelection_mapsAllScarsAndSanitizesSectorId() {
        val assets = setOf(
            path("ash_gate_01", "base", "alb"),
            path("ash_gate_01", "rift", "alb"),
            path("ash_gate_01", "flood", "alb"),
            path("ash_gate_01", "ash", "alb"),
            path("ash_gate_01", "siege", "alb")
        )
        val resolver = FrontierMaterialResolver(assetExists = { it in assets })

        val cases = mapOf(
            SectorScar.CLEAR to "base",
            SectorScar.RIFT_VEINS to "rift",
            SectorScar.FLOODED to "flood",
            SectorScar.ASHFALL to "ash",
            SectorScar.SIEGED to "siege"
        )
        cases.forEach { (scar, expectedVariant) ->
            val bundle = resolver.resolveSectorBundle(
                sectorId = " Ash-Gate 01 ",
                scar = scar,
                tier = FrontierQualityTier.LITE
            )
            assertEquals("ash_gate_01", bundle.sectorId)
            assertEquals(expectedVariant, bundle.variant)
            assertFalse(bundle.usedFallbackVariant)
            assertEquals(
                path("ash_gate_01", expectedVariant, "alb"),
                bundle.maps[MaterialMapSlot.ALBEDO]
            )
        }
    }

    @Test
    fun missingScarAlbedo_fallsBackToBaseVariant() {
        val assets = setOf(
            path("hearth_ridge", "base", "alb"),
            path("hearth_ridge", "base", "nrm"),
            path("hearth_ridge", "base", "orm")
        )
        val resolver = FrontierMaterialResolver(assetExists = { it in assets })

        val bundle = resolver.resolveSectorBundle(
            sectorId = "hearth_ridge",
            scar = SectorScar.SIEGED,
            tier = FrontierQualityTier.STANDARD
        )
        assertEquals("base", bundle.variant)
        assertTrue(bundle.usedFallbackVariant)
        assertEquals(path("hearth_ridge", "base", "alb"), bundle.maps[MaterialMapSlot.ALBEDO])
        assertEquals(path("hearth_ridge", "base", "nrm"), bundle.maps[MaterialMapSlot.NORMAL])
        assertEquals(path("hearth_ridge", "base", "orm"), bundle.maps[MaterialMapSlot.ORM])
    }

    @Test
    fun partialScarMaps_fallBackPerSlotToBaseWhenPresent() {
        val assets = setOf(
            path("flood_flats", "flood", "alb"),
            path("flood_flats", "base", "nrm"),
            path("flood_flats", "base", "orm"),
            path("flood_flats", "base", "emi")
        )
        val resolver = FrontierMaterialResolver(assetExists = { it in assets })

        val bundle = resolver.resolveSectorBundle(
            sectorId = "flood_flats",
            scar = SectorScar.FLOODED,
            tier = FrontierQualityTier.HIGH
        )
        assertEquals("flood", bundle.variant)
        assertFalse(bundle.usedFallbackVariant)
        assertEquals(path("flood_flats", "flood", "alb"), bundle.maps[MaterialMapSlot.ALBEDO])
        assertEquals(path("flood_flats", "base", "nrm"), bundle.maps[MaterialMapSlot.NORMAL])
        assertEquals(path("flood_flats", "base", "orm"), bundle.maps[MaterialMapSlot.ORM])
        assertEquals(path("flood_flats", "base", "emi"), bundle.maps[MaterialMapSlot.EMISSIVE])
    }
}
