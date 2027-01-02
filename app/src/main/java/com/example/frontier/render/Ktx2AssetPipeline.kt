package com.example.frontier.render

import android.content.res.AssetManager
import android.util.Log
import com.example.model.survival.SectorScar
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * Deterministic asset domain prefixes for KTX2 bundles under `assets/frontier_3d/`.
 */
enum class AssetDomain(val code: String) {
    SECTOR("sec"),
    CHARACTER("chr"),
    ENEMY("enm"),
    HEARTH("hrth"),
    VFX("vfx");

    companion object {
        fun fromCode(code: String): AssetDomain? = entries.firstOrNull { it.code == code }
    }
}

/**
 * Sector scar / prop variant codes mapped directly from [SectorScar].
 */
enum class AssetVariant(val code: String) {
    BASE("base"),
    RIFT("rift"),
    FLOOD("flood"),
    ASH("ash"),
    SIEGE("siege");

    companion object {
        fun fromCode(code: String): AssetVariant? = entries.firstOrNull { it.code == code }

        fun fromScar(scar: SectorScar): AssetVariant = when (scar) {
            SectorScar.CLEAR -> BASE
            SectorScar.RIFT_VEINS -> RIFT
            SectorScar.FLOODED -> FLOOD
            SectorScar.ASHFALL -> ASH
            SectorScar.SIEGED -> SIEGE
        }
    }
}

enum class Ktx2ColorSpace(val label: String) {
    SRGB("sRGB"),
    LINEAR("Linear")
}

enum class Ktx2EncodingTarget(val schemeCode: Int, val label: String) {
    ETC1S(schemeCode = 1, label = "BasisLZ / ETC1S"),
    UASTC(schemeCode = 2, label = "UASTC + Zstd")
}

/**
 * PBR map roles enforcing strict sRGB vs Linear color-space discipline.
 */
enum class PbrMapRole(
    val code: String,
    val colorSpace: Ktx2ColorSpace,
    val description: String
) {
    ALB("alb", Ktx2ColorSpace.SRGB, "sRGB Albedo / base color"),
    NRM("nrm", Ktx2ColorSpace.LINEAR, "Linear tangent-space normal (OpenGL +Y)"),
    ORM("orm", Ktx2ColorSpace.LINEAR, "Linear packed Occlusion (R), Roughness (G), Metallic (B)"),
    EMI("emi", Ktx2ColorSpace.SRGB, "sRGB Emissive (RIFT_VEINS, braziers, telegraphs)"),
    MSK("msk", Ktx2ColorSpace.LINEAR, "Linear mask / height / splat weights");

    companion object {
        fun fromCode(code: String): PbrMapRole? = entries.firstOrNull { it.code == code }
    }
}

/**
 * Parsed descriptor for `<domain>_<asset>_<variant>_<map>.ktx2`.
 */
data class Ktx2AssetDescriptor(
    val domain: AssetDomain,
    val assetName: String,
    val variant: AssetVariant,
    val mapRole: PbrMapRole,
    val minMipSize: Int = Ktx2Naming.DEFAULT_MIN_MIP_SIZE
) {
    val fileName: String
        get() = Ktx2Naming.buildFileName(domain, assetName, variant, mapRole)

    val assetPath: String
        get() = "${Ktx2Naming.ASSET_DIR}/$fileName"

    val recommendedEncoding: Ktx2EncodingTarget
        get() = Ktx2Naming.recommendedEncoding(domain, mapRole)

    val colorSpace: Ktx2ColorSpace
        get() = mapRole.colorSpace
}

/**
 * Deterministic snake_case KTX2 naming, compression rules, and hot-path format guard.
 */
object Ktx2Naming {
    const val ASSET_DIR = "frontier_3d"
    const val EXTENSION = ".ktx2"
    const val DEFAULT_MIN_MIP_SIZE = 4
    private val SNAKE_CASE_REGEX = Regex("^[a-z0-9]+(?:_[a-z0-9]+)*$")
    private val FORBIDDEN_RUNTIME_EXTS = setOf(".png", ".jpg", ".jpeg", ".tga", ".bmp")

    fun buildFileName(
        domain: AssetDomain,
        assetName: String,
        variant: AssetVariant,
        mapRole: PbrMapRole
    ): String {
        val cleanAsset = assetName.trim().lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_')
        require(cleanAsset.isNotEmpty()) { "Asset name must not be empty" }
        return "${domain.code}_${cleanAsset}_${variant.code}_${mapRole.code}$EXTENSION"
    }

    fun parseFileName(fileName: String): Ktx2AssetDescriptor? {
        val base = fileName.substringAfterLast('/')
        if (!base.endsWith(EXTENSION)) return null
        val stem = base.removeSuffix(EXTENSION)
        val tokens = stem.split('_')
        if (tokens.size < 4) return null
        val domain = AssetDomain.fromCode(tokens.first()) ?: return null
        val mapRole = PbrMapRole.fromCode(tokens.last()) ?: return null
        val variant = AssetVariant.fromCode(tokens[tokens.size - 2]) ?: return null
        val assetName = tokens.subList(1, tokens.size - 2).joinToString("_")
        if (!SNAKE_CASE_REGEX.matches(assetName)) return null
        return Ktx2AssetDescriptor(domain, assetName, variant, mapRole)
    }

    /**
     * UASTC for hero/normal/ORM/emissive edge fidelity; ETC1S for low-frequency splat masks.
     */
    fun recommendedEncoding(
        domain: AssetDomain,
        mapRole: PbrMapRole,
        isDistantBackdrop: Boolean = false
    ): Ktx2EncodingTarget = when {
        mapRole == PbrMapRole.MSK -> Ktx2EncodingTarget.ETC1S
        isDistantBackdrop && mapRole == PbrMapRole.ALB -> Ktx2EncodingTarget.ETC1S
        domain == AssetDomain.CHARACTER || domain == AssetDomain.ENEMY -> Ktx2EncodingTarget.UASTC
        mapRole == PbrMapRole.NRM || mapRole == PbrMapRole.ORM || mapRole == PbrMapRole.EMI -> Ktx2EncodingTarget.UASTC
        else -> Ktx2EncodingTarget.UASTC
    }

    fun isForbiddenRuntimeFormat(path: String): Boolean {
        val lower = path.lowercase()
        return FORBIDDEN_RUNTIME_EXTS.any { lower.endsWith(it) }
    }

    /**
     * Computes expected mipmap count down to [minMipSize] (4 or 8 px).
     */
    fun expectedMipLevels(width: Int, height: Int, minMipSize: Int = DEFAULT_MIN_MIP_SIZE): Int {
        require(width > 0 && height > 0) { "Texture dimensions must be positive" }
        val floor = minMipSize.coerceAtLeast(1)
        var w = width
        var h = height
        var levels = 1
        while (maxOf(w, h) > floor && (w > 1 || h > 1)) {
            w = (w / 2).coerceAtLeast(1)
            h = (h / 2).coerceAtLeast(1)
            levels++
        }
        return levels
    }

    /**
     * Rough GPU-resident byte estimate for a mipmapped compressed texture set.
     * UASTC averages ~1 byte/texel; ETC1S averages ~0.18 bytes/texel; mip chain adds ~33%.
     */
    fun estimateCompressedBytes(
        resolutionPx: Int,
        encoding: Ktx2EncodingTarget
    ): Long {
        val texels = resolutionPx.toLong() * resolutionPx.toLong()
        val baseBytes = when (encoding) {
            Ktx2EncodingTarget.UASTC -> texels // ~8 bpp
            Ktx2EncodingTarget.ETC1S -> (texels * 18L) / 100L // ~1.4 bpp
        }
        return (baseBytes * 4L) / 3L
    }
}

/**
 * Validated metadata extracted from a KTX2 binary header (first 80 bytes).
 */
data class Ktx2HeaderInfo(
    val vkFormat: Int,
    val typeSize: Int,
    val pixelWidth: Int,
    val pixelHeight: Int,
    val pixelDepth: Int,
    val layerCount: Int,
    val faceCount: Int,
    val levelCount: Int,
    val supercompressionScheme: Int
) {
    val hasValidMipChain: Boolean
        get() = levelCount > 1

    val encodingLabel: String
        get() = when (supercompressionScheme) {
            1 -> Ktx2EncodingTarget.ETC1S.label
            2 -> Ktx2EncodingTarget.UASTC.label
            0 -> "Uncompressed KTX2"
            else -> "Scheme #$supercompressionScheme"
        }
}

/**
 * Strict KTX2 container header validator (rejects raw PNG/JPEG or truncated files).
 */
object Ktx2HeaderParser {
    const val HEADER_BYTES = 80
    val KTX2_IDENTIFIER = byteArrayOf(
        0xAB.toByte(), 0x4B, 0x54, 0x58,
        0x20, 0x32, 0x30, 0xBB.toByte(),
        0x0D, 0x0A, 0x1A, 0x0A
    )

    fun parse(bytes: ByteArray): Ktx2HeaderInfo? {
        if (bytes.size < HEADER_BYTES) return null
        for (i in KTX2_IDENTIFIER.indices) {
            if (bytes[i] != KTX2_IDENTIFIER[i]) return null
        }
        val buf = ByteBuffer.wrap(bytes, KTX2_IDENTIFIER.size, HEADER_BYTES - KTX2_IDENTIFIER.size)
            .order(ByteOrder.LITTLE_ENDIAN)
        val vkFormat = buf.int
        val typeSize = buf.int
        val pixelWidth = buf.int
        val pixelHeight = buf.int
        val pixelDepth = buf.int
        val layerCount = buf.int
        val faceCount = buf.int
        val levelCount = buf.int
        val supercompression = buf.int
        if (pixelWidth <= 0 || pixelHeight <= 0 || levelCount <= 0) return null
        return Ktx2HeaderInfo(
            vkFormat = vkFormat,
            typeSize = typeSize,
            pixelWidth = pixelWidth,
            pixelHeight = pixelHeight,
            pixelDepth = pixelDepth,
            layerCount = layerCount,
            faceCount = faceCount,
            levelCount = levelCount,
            supercompressionScheme = supercompression
        )
    }
}

/**
 * Resolved PBR material texture slots for one sector/variant under an active [FrontierQualityTier].
 */
data class PbrMaterialSet(
    val sectorId: String,
    val requestedVariant: AssetVariant,
    val resolvedVariant: AssetVariant,
    val tier: FrontierQualityTier,
    val resolvedResolutionPx: Int,
    val slots: Map<PbrMapRole, String>,
    val estimatedMemoryBytes: Long,
    val usedBaseFallback: Boolean,
    val warningMessage: String? = null
) {
    val withinTierMemoryBudget: Boolean
        get() = estimatedMemoryBytes <= tier.targetSceneTextureMemoryBytes
}

fun interface AssetExistenceProbe {
    fun exists(assetPath: String): Boolean
}

/**
 * Resolves `.ktx2` PBR sets under `assets/frontier_3d/` with:
 * - Strict hot-path rejection of PNG/JPEG/TGA
 * - Quality-tier map and resolution capping (`LITE` / `STANDARD` / `HIGH`)
 * - Fail-safe fallback from missing scar variant -> `base` + non-fatal warning
 */
class PbrAssetResolver(
    private val existenceProbe: AssetExistenceProbe,
    private val onWarning: (String) -> Unit = { msg -> Log.w(TAG, msg) }
) {
    fun resolveSectorMaterial(
        sectorId: String,
        scar: SectorScar,
        tier: FrontierQualityTier,
        domain: AssetDomain = AssetDomain.SECTOR,
        assetName: String = sectorId,
        isHeroAsset: Boolean = false
    ): PbrMaterialSet {
        val requestedVariant = AssetVariant.fromScar(scar)
        val maxRes = if (isHeroAsset) tier.maxHeroResolutionPx else tier.maxTerrainPropResolutionPx
        val desiredMaps = desiredMapsFor(scar, tier)

        val scarSlots = resolveExistingSlots(domain, assetName, requestedVariant, desiredMaps)
        if (scarSlots.isNotEmpty() || requestedVariant == AssetVariant.BASE) {
            val missing = desiredMaps.filterNot { it in scarSlots.keys }
            val fallbackWarning = if (missing.isNotEmpty()) {
                "KTX2 dev fallback for $sectorId (${requestedVariant.code}): missing ${missing.joinToString { it.code }} map(s)"
            } else null
            fallbackWarning?.let(onWarning)

            val slotsToUse = if (scarSlots.isNotEmpty()) {
                scarSlots
            } else {
                // Dev build without packed KTX2 payload yet: keep symbolic base paths safely
                desiredMaps.associateWith { map ->
                    Ktx2Naming.buildFileName(domain, assetName, AssetVariant.BASE, map).let {
                        "${Ktx2Naming.ASSET_DIR}/$it"
                    }
                }
            }
            val memBytes = estimateSetMemory(domain, slotsToUse.keys, maxRes)
            return PbrMaterialSet(
                sectorId = sectorId,
                requestedVariant = requestedVariant,
                resolvedVariant = if (scarSlots.isNotEmpty()) requestedVariant else AssetVariant.BASE,
                tier = tier,
                resolvedResolutionPx = maxRes,
                slots = slotsToUse,
                estimatedMemoryBytes = memBytes,
                usedBaseFallback = scarSlots.isEmpty(),
                warningMessage = fallbackWarning
            )
        }

        // Scar-specific KTX2 variant missing: fall back to sector's base set without crashing
        val baseSlots = resolveExistingSlots(domain, assetName, AssetVariant.BASE, desiredMaps)
        val warning = "Missing ${requestedVariant.code} KTX2 variant for $sectorId; falling back to base set."
        onWarning(warning)
        val safeSlots = if (baseSlots.isNotEmpty()) {
            baseSlots
        } else {
            desiredMaps.associateWith { map ->
                "${Ktx2Naming.ASSET_DIR}/${Ktx2Naming.buildFileName(domain, assetName, AssetVariant.BASE, map)}"
            }
        }
        return PbrMaterialSet(
            sectorId = sectorId,
            requestedVariant = requestedVariant,
            resolvedVariant = AssetVariant.BASE,
            tier = tier,
            resolvedResolutionPx = maxRes,
            slots = safeSlots,
            estimatedMemoryBytes = estimateSetMemory(domain, safeSlots.keys, maxRes),
            usedBaseFallback = true,
            warningMessage = warning
        )
    }

    /**
     * Validates a raw texture request path, rejecting PNG/JPEG/TGA on runtime hot paths.
     */
    fun validateRuntimeTexturePath(assetPath: String): Boolean {
        if (Ktx2Naming.isForbiddenRuntimeFormat(assetPath)) {
            onWarning("Rejected raw image format on runtime hot path: $assetPath (ship .ktx2 instead)")
            return false
        }
        return assetPath.endsWith(Ktx2Naming.EXTENSION)
    }

    private fun desiredMapsFor(scar: SectorScar, tier: FrontierQualityTier): List<PbrMapRole> {
        val baseOrder = listOf(PbrMapRole.ALB, PbrMapRole.NRM, PbrMapRole.ORM, PbrMapRole.EMI, PbrMapRole.MSK)
        return baseOrder.filter { role ->
            if (role !in tier.allowedMaps) return@filter false
            when (role) {
                PbrMapRole.EMI -> scar == SectorScar.RIFT_VEINS || scar == SectorScar.SIEGED || scar == SectorScar.ASHFALL
                PbrMapRole.MSK -> tier == FrontierQualityTier.HIGH && scar != SectorScar.CLEAR
                else -> true
            }
        }
    }

    private fun resolveExistingSlots(
        domain: AssetDomain,
        assetName: String,
        variant: AssetVariant,
        maps: List<PbrMapRole>
    ): Map<PbrMapRole, String> {
        val found = linkedMapOf<PbrMapRole, String>()
        for (map in maps) {
            val path = "${Ktx2Naming.ASSET_DIR}/${Ktx2Naming.buildFileName(domain, assetName, variant, map)}"
            if (!Ktx2Naming.isForbiddenRuntimeFormat(path) && existenceProbe.exists(path)) {
                found[map] = path
            }
        }
        return found
    }

    private fun estimateSetMemory(
        domain: AssetDomain,
        maps: Set<PbrMapRole>,
        resolutionPx: Int
    ): Long = maps.sumOf { role ->
        val encoding = Ktx2Naming.recommendedEncoding(domain, role)
        Ktx2Naming.estimateCompressedBytes(resolutionPx, encoding)
    }

    companion object {
        private const val TAG = "FrontierKtx2Pipeline"

        fun fromAssetManager(
            assetManager: AssetManager,
            onWarning: (String) -> Unit = { msg -> Log.w(TAG, msg) }
        ): PbrAssetResolver {
            val cachedAssets = runCatching {
                assetManager.list(Ktx2Naming.ASSET_DIR)?.toSet().orEmpty()
            }.getOrDefault(emptySet())
            return PbrAssetResolver(
                existenceProbe = AssetExistenceProbe { path ->
                    val fileName = path.substringAfterLast('/')
                    fileName in cachedAssets
                },
                onWarning = onWarning
            )
        }
    }
}
