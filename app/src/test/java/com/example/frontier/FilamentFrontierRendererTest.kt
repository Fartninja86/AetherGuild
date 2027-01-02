package com.example.frontier

import com.example.data.GraphicsApiBackend
import com.example.frontier.render.FilamentFeedbackController
import com.example.frontier.render.FilamentFrontierRenderer
import com.example.frontier.render.FilamentLightingProfile
import com.example.frontier.render.FrontierMaterialResolver
import com.example.frontier.render.FrontierQualityTier
import com.example.frontier.render.FrontierSceneFrame
import com.example.frontier.render.KtxTextureLoader
import com.example.frontier.render.MaterialMapSlot
import com.example.frontier.render.clampFeedback
import com.example.model.survival.OutpostStatus
import com.example.model.survival.SectorScar
import com.example.ui.frontier.FrontierJuiceEvent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pure JVM tests for [FilamentLightingProfile], [FilamentFeedbackController],
 * and headless [FilamentFrontierRenderer] sync/feedback logic.
 */
class FilamentFrontierRendererTest {

    @Test
    fun lightingProfile_mapsAllScarsUnrestTierAndFallback() {
        val frameRift = FrontierSceneFrame("rift_bastion", SectorScar.RIFT_VEINS, OutpostStatus.INTACT, unrest = 0, heroApFraction = 1f)
        val highClear = FilamentLightingProfile.fromFrame(frameRift.copy(scar = SectorScar.CLEAR), FrontierQualityTier.HIGH)
        val liteRift = FilamentLightingProfile.fromFrame(frameRift, FrontierQualityTier.LITE)
        val highRift = FilamentLightingProfile.fromFrame(frameRift, FrontierQualityTier.HIGH)
        val highRiftUnrest = FilamentLightingProfile.fromFrame(frameRift.copy(unrest = 100), FrontierQualityTier.HIGH)
        val highRiftFallback = FilamentLightingProfile.fromFrame(frameRift, FrontierQualityTier.HIGH, usedFallback = true)

        assertTrue(highRift.sunLux > liteRift.sunLux)
        assertTrue(highRift.sunLux > highRiftUnrest.sunLux)
        assertTrue(highRift.sunLux > highRiftFallback.sunLux)
        assertTrue(highRiftUnrest.fogDensity > highRift.fogDensity)
        assertTrue(highClear.fogDensity < highRift.fogDensity)
        assertEquals(0.68f, highRift.sunR, 0.001f)
        assertEquals(1.0f, highRift.sunB, 0.001f)

        // All 5 SectorScar variants produce valid positive lux and fog density
        SectorScar.entries.forEach { scar ->
            val p = FilamentLightingProfile.fromFrame(frameRift.copy(scar = scar), FrontierQualityTier.STANDARD)
            assertTrue(p.sunLux > 0f)
            assertTrue(p.fogDensity > 0f)
        }
    }

    @Test
    fun feedbackController_decaysShakeEvenDuringHitstop() {
        val controller = FilamentFeedbackController()
        val nowNs = 1_000_000_000L
        val clamped = FrontierQualityTier.HIGH.clampFeedback(
            FrontierJuiceEvent.CombatHit(isFinisherOrBreak = true, intensity = 14f)
        )
        controller.enqueue(clamped, nowNs)
        val ampBefore = controller.shakeAmplitude
        assertEquals(1.0f, ampBefore, 0.001f)

        val (_, _, inHitstop) = controller.step(nowNs + 10_000_000L, dtSec = 0.05f)
        assertTrue("Still inside 75ms hitstop", inHitstop)
        assertTrue("Shake decays smoothly during hitstop", controller.shakeAmplitude < ampBefore)

        val (_, _, afterHitstop) = controller.step(nowNs + 90_000_000L, dtSec = 0.05f)
        assertFalse("Hitstop elapsed after 90ms", afterHitstop)
    }

    @Test
    fun headlessRenderer_deduplicatesSyncResolvesFallbackAndClampsFeedback() {
        val assets = setOf(
            "frontier_3d/textures/sec_hearth_ridge_base_alb.ktx2",
            "frontier_3d/textures/sec_hearth_ridge_base_nrm.ktx2"
        )
        val resolver = FrontierMaterialResolver(assetExists = { it in assets })
        val renderer = FilamentFrontierRenderer(
            materialResolver = resolver,
            preferredBackend = GraphicsApiBackend.OPENGLES_3_0_FALLBACK,
            initialTier = FrontierQualityTier.LITE
        )

        val frame = FrontierSceneFrame("hearth_ridge", SectorScar.SIEGED, OutpostStatus.BESIEGED, unrest = 70, heroApFraction = 0.5f)
        renderer.syncFrame(frame)
        renderer.syncFrame(frame) // duplicate skipped
        assertEquals(1, renderer.renderState.value.syncCount)
        assertEquals(1, renderer.renderState.value.skippedDuplicateSyncCount)
        assertTrue(renderer.lastResolvedBundle!!.usedFallbackVariant)
        assertEquals("base", renderer.lastResolvedBundle!!.variant)

        renderer.applyFeedback(FrontierJuiceEvent.CombatHit(isFinisherOrBreak = true, intensity = 14f))
        assertEquals(FrontierQualityTier.LITE.maxShakePx, renderer.renderState.value.lastFeedback!!.shakeStrength, 0.001f)
        assertEquals(0L, renderer.renderState.value.lastFeedback!!.hitstopMs)
        renderer.release()
        assertTrue(renderer.renderState.value.released)
    }

    @Test
    fun ktxTextureLoader_enforcesSrgbSlotsAndRuntimeFormats() {
        assertTrue(KtxTextureLoader.isSrgbSlot(MaterialMapSlot.ALBEDO))
        assertTrue(KtxTextureLoader.isSrgbSlot(MaterialMapSlot.EMISSIVE))
        assertFalse(KtxTextureLoader.isSrgbSlot(MaterialMapSlot.NORMAL))
        assertFalse(KtxTextureLoader.isSrgbSlot(MaterialMapSlot.ORM))

        assertTrue(KtxTextureLoader.isAllowedRuntimePath("frontier_3d/textures/sec_rift_bastion_rift_alb.ktx2"))
        assertTrue(KtxTextureLoader.isAllowedRuntimePath("frontier_3d/textures/sec_rift_bastion_rift_alb.ktx"))
        assertFalse(KtxTextureLoader.isAllowedRuntimePath("frontier_3d/textures/sec_rift_bastion_rift_alb.png"))
        assertFalse(KtxTextureLoader.isAllowedRuntimePath("frontier_3d/textures/sec_rift_bastion_rift_alb.jpg"))
    }
}
