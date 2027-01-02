package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.data.AnimationResolutionPreference
import com.example.data.DeviceHardwareSnapshot
import com.example.data.GraphicsApiBackend
import com.example.data.GraphicsModePreference
import com.example.data.GraphicsPerformanceState
import com.example.frontier.render.AssetDomain
import com.example.frontier.render.AssetExistenceProbe
import com.example.frontier.render.AssetVariant
import com.example.frontier.render.FrontierGles30Backend
import com.example.frontier.render.FrontierMaterialResolver
import com.example.frontier.render.FrontierQualityTier
import com.example.frontier.render.FrontierRenderBridge
import com.example.frontier.render.FrontierSceneFrame
import com.example.frontier.render.FrontierVulkanPrimaryBackend
import com.example.frontier.render.Ktx2ColorSpace
import com.example.frontier.render.Ktx2EncodingTarget
import com.example.frontier.render.Ktx2HeaderParser
import com.example.frontier.render.Ktx2Naming
import com.example.frontier.render.MaterialMapSlot
import com.example.frontier.render.PbrAssetResolver
import com.example.frontier.render.PbrMapRole
import com.example.model.survival.OutpostStatus
import com.example.model.survival.SectorScar
import com.example.ui.frontier.FrontierJuiceBus
import com.example.ui.frontier.FrontierJuiceEvent
import com.example.ui.frontier.FrontierVerticalSliceScreen
import com.example.ui.theme.AetherguildTheme
import java.nio.ByteBuffer
import java.nio.ByteOrder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class FrontierRenderPipelineTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val litePerf = GraphicsPerformanceState(
        preference = GraphicsModePreference.LITE,
        animationResolution = AnimationResolutionPreference.P480,
        animationsEnabled = false,
        lowGraphicsMode = true,
        hardware = DeviceHardwareSnapshot(
            totalRamMb = 1536L,
            availableRamMb = 600L,
            isLowRamFlag = true,
            cpuCores = 4,
            sdkInt = 31,
            systemAnimatorScale = 0f,
            modelLabel = "Lite Device",
            supportsVulkan = false,
            supportsGles30 = true,
            graphicsApi = GraphicsApiBackend.OPENGLES_3_0_FALLBACK
        )
    )

    private val standardPerf = GraphicsPerformanceState(
        preference = GraphicsModePreference.AUTO,
        animationResolution = AnimationResolutionPreference.P720,
        animationsEnabled = true,
        lowGraphicsMode = false,
        hardware = DeviceHardwareSnapshot(
            totalRamMb = 4096L,
            availableRamMb = 2048L,
            isLowRamFlag = false,
            cpuCores = 8,
            sdkInt = 34,
            systemAnimatorScale = 1f,
            modelLabel = "Midrange Device",
            supportsVulkan = true,
            supportsGles30 = true,
            graphicsApi = GraphicsApiBackend.VULKAN_PRIMARY
        )
    )

    private val highPerf = GraphicsPerformanceState(
        preference = GraphicsModePreference.HIGH,
        animationResolution = AnimationResolutionPreference.P720,
        animationsEnabled = true,
        lowGraphicsMode = false,
        hardware = DeviceHardwareSnapshot(
            totalRamMb = 8192L,
            availableRamMb = 4800L,
            isLowRamFlag = false,
            cpuCores = 8,
            sdkInt = 35,
            systemAnimatorScale = 1f,
            modelLabel = "Flagship Device",
            supportsVulkan = true,
            supportsGles30 = true,
            graphicsApi = GraphicsApiBackend.VULKAN_PRIMARY
        )
    )

    @Test
    fun qualityTiersAndBackendsMapFromDevicePerformanceState() {
        assertEquals(FrontierQualityTier.LITE, FrontierQualityTier.fromPerformanceState(litePerf))
        assertEquals(FrontierQualityTier.STANDARD, FrontierQualityTier.fromPerformanceState(standardPerf))
        assertEquals(FrontierQualityTier.HIGH, FrontierQualityTier.fromPerformanceState(highPerf))

        assertEquals(96, FrontierQualityTier.LITE.targetSceneTextureMemoryMb)
        assertEquals(192, FrontierQualityTier.STANDARD.targetSceneTextureMemoryMb)
        assertEquals(320, FrontierQualityTier.HIGH.targetSceneTextureMemoryMb)
        assertEquals(1024, FrontierQualityTier.LITE.maxTerrainPropResolutionPx)
        assertEquals(2048, FrontierQualityTier.STANDARD.maxTerrainPropResolutionPx)
        assertEquals(4096, FrontierQualityTier.HIGH.maxHeroResolutionPx)

        val liteBackend = FrontierRenderBridge.createDefaultBackend(litePerf)
        val highBackend = FrontierRenderBridge.createDefaultBackend(highPerf)
        assertTrue(liteBackend is FrontierGles30Backend)
        assertTrue(highBackend is FrontierVulkanPrimaryBackend)
        assertTrue(FrontierGles30Backend.FRAGMENT_SHADER_ES30.contains("uEmiSrgb"))
    }

    @Test
    fun ktx2NamingColorSpaceEncodingAndHeaderParserEnforceSpec() {
        val riftAlb = Ktx2Naming.buildFileName(AssetDomain.SECTOR, "rift_basin", AssetVariant.RIFT, PbrMapRole.ALB)
        val brazierOrm = Ktx2Naming.buildFileName(AssetDomain.HEARTH, "brazier", AssetVariant.SIEGE, PbrMapRole.ORM)
        assertEquals("sec_rift_basin_rift_alb.ktx2", riftAlb)
        assertEquals("hrth_brazier_siege_orm.ktx2", brazierOrm)

        val parsed = Ktx2Naming.parseFileName(riftAlb)
        assertNotNull(parsed)
        assertEquals(AssetDomain.SECTOR, parsed!!.domain)
        assertEquals("rift_basin", parsed.assetName)
        assertEquals(AssetVariant.RIFT, parsed.variant)
        assertEquals(PbrMapRole.ALB, parsed.mapRole)
        assertEquals(Ktx2ColorSpace.SRGB, PbrMapRole.ALB.colorSpace)
        assertEquals(Ktx2ColorSpace.SRGB, PbrMapRole.EMI.colorSpace)
        assertEquals(Ktx2ColorSpace.LINEAR, PbrMapRole.NRM.colorSpace)
        assertEquals(Ktx2ColorSpace.LINEAR, PbrMapRole.ORM.colorSpace)
        assertEquals(Ktx2ColorSpace.LINEAR, PbrMapRole.MSK.colorSpace)

        assertEquals(Ktx2EncodingTarget.UASTC, Ktx2Naming.recommendedEncoding(AssetDomain.CHARACTER, PbrMapRole.NRM))
        assertEquals(Ktx2EncodingTarget.ETC1S, Ktx2Naming.recommendedEncoding(AssetDomain.SECTOR, PbrMapRole.MSK))
        assertEquals(
            Ktx2EncodingTarget.ETC1S,
            Ktx2Naming.recommendedEncoding(AssetDomain.SECTOR, PbrMapRole.ALB, isDistantBackdrop = true)
        )
        assertEquals(9, Ktx2Naming.expectedMipLevels(1024, 1024, minMipSize = 4))
        assertTrue(Ktx2Naming.isForbiddenRuntimeFormat("frontier_3d/sec_rift_basin_rift_alb.png"))
        assertFalse(Ktx2Naming.isForbiddenRuntimeFormat("frontier_3d/sec_rift_basin_rift_alb.ktx2"))

        // Valid 80-byte KTX2 header with UASTC supercompression (scheme = 2)
        val header = ByteBuffer.allocate(Ktx2HeaderParser.HEADER_BYTES).order(ByteOrder.LITTLE_ENDIAN)
        header.put(Ktx2HeaderParser.KTX2_IDENTIFIER)
        header.putInt(0) // vkFormat (Basis universal transcode)
        header.putInt(1) // typeSize
        header.putInt(2048) // pixelWidth
        header.putInt(2048) // pixelHeight
        header.putInt(0) // pixelDepth
        header.putInt(0) // layerCount
        header.putInt(1) // faceCount
        header.putInt(10) // levelCount
        header.putInt(2) // supercompressionScheme = UASTC/Zstd
        val info = Ktx2HeaderParser.parse(header.array())
        assertNotNull(info)
        assertEquals(2048, info!!.pixelWidth)
        assertTrue(info.hasValidMipChain)
        assertEquals(Ktx2EncodingTarget.UASTC.label, info.encodingLabel)

        // Reject PNG signature bytes
        val pngBytes = ByteArray(Ktx2HeaderParser.HEADER_BYTES)
        pngBytes[0] = 0x89.toByte()
        pngBytes[1] = 0x50
        pngBytes[2] = 0x4E
        pngBytes[3] = 0x47
        assertNull(Ktx2HeaderParser.parse(pngBytes))
    }

    @Test
    fun resolverFallsBackToBaseSetAndEnforcesMemoryAndFormatGuards() {
        val warnings = mutableListOf<String>()
        val onlyBaseExists = AssetExistenceProbe { path ->
            path.contains("_base_")
        }
        val resolver = PbrAssetResolver(onlyBaseExists, onWarning = { warnings += it })

        // Reject hot-path PNG
        assertFalse(resolver.validateRuntimeTexturePath("frontier_3d/sec_hearth_ridge_base_alb.png"))
        assertTrue(resolver.validateRuntimeTexturePath("frontier_3d/sec_hearth_ridge_base_alb.ktx2"))

        // Missing rift variant falls back to base set without crashing
        val riftHigh = resolver.resolveSectorMaterial("rift_bastion", SectorScar.RIFT_VEINS, FrontierQualityTier.HIGH)
        assertTrue(riftHigh.usedBaseFallback)
        assertEquals(AssetVariant.BASE, riftHigh.resolvedVariant)
        assertTrue(riftHigh.withinTierMemoryBudget)
        assertTrue(warnings.any { it.contains("falling back to base set") })

        // Lite tier allows only alb+nrm and stays well below 96 MB ceiling
        val liteSet = resolver.resolveSectorMaterial("sunken_causeway", SectorScar.FLOODED, FrontierQualityTier.LITE)
        assertEquals(setOf(PbrMapRole.ALB, PbrMapRole.NRM), liteSet.slots.keys)
        assertTrue(liteSet.withinTierMemoryBudget)
    }

    @Test
    fun renderBridgeDeduplicatesFramesClampsFeedbackAndWiresIntoScreen() {
        val warnings = mutableListOf<String>()
        val resolver = PbrAssetResolver(AssetExistenceProbe { false }, onWarning = { warnings += it })

        val liteBridge = FrontierRenderBridge(litePerf, resolver)
        val frameA = FrontierSceneFrame("hearth_ridge", SectorScar.CLEAR, OutpostStatus.INTACT, unrest = 20, heroApFraction = 1.0f)
        liteBridge.syncFrame(frameA)
        liteBridge.syncFrame(frameA) // duplicate -> skipped
        assertEquals(1, liteBridge.renderState.value.syncCount)
        assertEquals(1, liteBridge.renderState.value.skippedDuplicateSyncCount)

        // Mutating scar triggers real sync
        liteBridge.syncFrame(frameA.copy(scar = SectorScar.RIFT_VEINS))
        assertEquals(2, liteBridge.renderState.value.syncCount)
        assertTrue(liteBridge.renderState.value.atmosphere!!.emissiveIntensity > 0f)

        // LITE clamps shake & suppresses hitstop stacking
        liteBridge.applyFeedback(FrontierJuiceEvent.CombatHit(isFinisherOrBreak = true, intensity = 14f))
        liteBridge.applyFeedback(FrontierJuiceEvent.CombatHit(isFinisherOrBreak = true, intensity = 14f))
        assertEquals(FrontierQualityTier.LITE.maxShakePx, liteBridge.renderState.value.lastFeedback!!.shakeStrength, 0.001f)
        assertEquals(0L, liteBridge.renderState.value.lastFeedback!!.hitstopMs)
        assertEquals(0f, liteBridge.renderState.value.lastFeedback!!.bloomPulse, 0.001f)

        // HIGH permits full shake, stacked hitstop, and bloom pulse
        val highBridge = FrontierRenderBridge(highPerf, resolver)
        highBridge.applyFeedback(FrontierJuiceEvent.CombatHit(isFinisherOrBreak = true, intensity = 12f))
        highBridge.applyFeedback(FrontierJuiceEvent.TimedParryRefund(16))
        assertTrue(highBridge.renderState.value.lastFeedback!!.hitstopMs > 85L)
        assertTrue(highBridge.renderState.value.lastFeedback!!.bloomPulse > 0f)

        // Verify live wiring inside FrontierVerticalSliceScreen
        val bus = FrontierJuiceBus(animationsEnabledProvider = { true })
        composeRule.setContent {
            AetherguildTheme {
                FrontierVerticalSliceScreen(
                    perfState = highPerf,
                    juiceBus = bus,
                    rendererOverride = highBridge,
                    onBack = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("frontier_render_budget_footer").performScrollTo().assertIsDisplayed()
        assertTrue(highBridge.renderState.value.syncCount >= 1)
    }

    @Test
    fun materialResolverEnforcesTierCapsAndPerSlotBaseFallback() {
        val available = setOf(
            "frontier_3d/textures/sec_rift_bastion_rift_alb.ktx2",
            "frontier_3d/textures/sec_rift_bastion_rift_emi.ktx2",
            "frontier_3d/textures/sec_rift_bastion_base_alb.ktx2",
            "frontier_3d/textures/sec_rift_bastion_base_nrm.ktx2",
            "frontier_3d/textures/sec_rift_bastion_base_orm.ktx2",
            "frontier_3d/textures/sec_cinder_quarry_base_alb.ktx2",
            "frontier_3d/textures/sec_cinder_quarry_base_nrm.ktx2"
        )
        val resolver = FrontierMaterialResolver(assetExists = { it in available })

        // HIGH uses rift alb/emi and falls back per-slot to base for missing nrm/orm
        val highRift = resolver.resolveSectorBundle("  Rift Bastion! ", SectorScar.RIFT_VEINS, FrontierQualityTier.HIGH)
        assertEquals("rift_bastion", highRift.sectorId)
        assertEquals("rift", highRift.variant)
        assertFalse(highRift.usedFallbackVariant)
        assertEquals("frontier_3d/textures/sec_rift_bastion_rift_alb.ktx2", highRift.maps[MaterialMapSlot.ALBEDO])
        assertEquals("frontier_3d/textures/sec_rift_bastion_base_nrm.ktx2", highRift.maps[MaterialMapSlot.NORMAL])
        assertEquals("frontier_3d/textures/sec_rift_bastion_base_orm.ktx2", highRift.maps[MaterialMapSlot.ORM])
        assertEquals("frontier_3d/textures/sec_rift_bastion_rift_emi.ktx2", highRift.maps[MaterialMapSlot.EMISSIVE])

        // LITE restricts to ALBEDO + NORMAL even when orm/emi exist
        val liteRift = resolver.resolveSectorBundle("rift_bastion", SectorScar.RIFT_VEINS, FrontierQualityTier.LITE)
        assertEquals(setOf(MaterialMapSlot.ALBEDO, MaterialMapSlot.NORMAL), liteRift.maps.keys)

        // Missing ash albedo falls back whole bundle to base
        val ashFallback = resolver.resolveSectorBundle("cinder_quarry", SectorScar.ASHFALL, FrontierQualityTier.STANDARD)
        assertEquals("base", ashFallback.variant)
        assertTrue(ashFallback.usedFallbackVariant)
        assertEquals(setOf(MaterialMapSlot.ALBEDO, MaterialMapSlot.NORMAL), ashFallback.maps.keys)

        // CLEAR maps directly to base without flagging fallback
        val clearBase = resolver.resolveSectorBundle("cinder_quarry", SectorScar.CLEAR, FrontierQualityTier.LITE)
        assertEquals("base", clearBase.variant)
        assertFalse(clearBase.usedFallbackVariant)
    }

    @Test
    fun stageToggle_switches3DAndFlatFallbackWithoutDroppingFeedback() {
        val resolver = PbrAssetResolver(AssetExistenceProbe { false })
        val bridge = FrontierRenderBridge(highPerf, resolver)
        val bus = FrontierJuiceBus(animationsEnabledProvider = { true })

        composeRule.setContent {
            AetherguildTheme {
                FrontierVerticalSliceScreen(
                    perfState = highPerf,
                    juiceBus = bus,
                    rendererOverride = bridge,
                    allowDebug3DToggle = true,
                    initial3DStageEnabled = true,
                    onBack = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("frontier_stage_mode_chip").assertIsDisplayed()
        composeRule.onNodeWithTag("frontier_3d_stage_layer").assertIsDisplayed()

        // Toggle off -> flat fallback layer appears, feedback still fires identically
        composeRule.onNodeWithTag("frontier_stage_mode_chip").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("frontier_flat_fallback_layer").assertIsDisplayed()

        bus.emit(FrontierJuiceEvent.TimedParryRefund(16))
        composeRule.waitForIdle()
        assertTrue(bridge.renderState.value.feedbackEventCount >= 1)

        // Toggle back on -> 3D stage layer remounts cleanly
        composeRule.onNodeWithTag("frontier_stage_mode_chip").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("frontier_3d_stage_layer").assertIsDisplayed()
    }
}
