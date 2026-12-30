package com.example.data

import android.util.Base64
import androidx.annotation.DrawableRes
import com.example.R
import java.io.ByteArrayOutputStream
import java.security.MessageDigest

enum class HdTextureCategory {
    TITLE,
    STUDIO,
    SCENE,
    PORTRAIT,
    WORLD,
    ARMOR
}

data class HdTextureAssetEntry(
    val textureId: String,
    val displayName: String,
    val category: HdTextureCategory,
    @DrawableRes val drawableResId: Int,
    val version: Int = 1
)

/**
 * Authoritative catalog of high-resolution texture assets synced via Cloud Firestore
 * and assembled onto external / SD-card storage (500 MB HD budget) for capable devices.
 */
object HdTextureCatalog {

    // 180 KB raw bytes per chunk keeps base64 payloads ~240 KB (< 360 KB rules cap, << 1 MiB doc limit)
    const val DEFAULT_CHUNK_SIZE_BYTES = 184_320

    val entries: List<HdTextureAssetEntry> = listOf(
        HdTextureAssetEntry(
            textureId = "img_title_hero_vista_1798523166764",
            displayName = "Title Hero Vista HD",
            category = HdTextureCategory.TITLE,
            drawableResId = R.drawable.img_title_hero_vista_1798523166764
        ),
        HdTextureAssetEntry(
            textureId = "img_riftborn_logo_1798523166982",
            displayName = "Riftborn Exile Emblem HD",
            category = HdTextureCategory.TITLE,
            drawableResId = R.drawable.img_riftborn_logo_1798523166982
        ),
        HdTextureAssetEntry(
            textureId = "img_armor_hd_texture_1798541079706",
            displayName = "Brushed Aethersteel Armor Texture",
            category = HdTextureCategory.ARMOR,
            drawableResId = R.drawable.img_armor_hd_texture_1798541079706
        ),
        HdTextureAssetEntry(
            textureId = "img_studio_dawn_hearth_1798541077298",
            displayName = "Dawn Hearth Studio Backdrop HD",
            category = HdTextureCategory.STUDIO,
            drawableResId = R.drawable.img_studio_dawn_hearth_1798541077298
        ),
        HdTextureAssetEntry(
            textureId = "img_studio_ember_forge_1798541079023",
            displayName = "Ember Forge Studio Backdrop HD",
            category = HdTextureCategory.STUDIO,
            drawableResId = R.drawable.img_studio_ember_forge_1798541079023
        ),
        HdTextureAssetEntry(
            textureId = "img_studio_moonlit_sanctum_1798541080068",
            displayName = "Moonlit Sanctum Studio Backdrop HD",
            category = HdTextureCategory.STUDIO,
            drawableResId = R.drawable.img_studio_moonlit_sanctum_1798541080068
        ),
        HdTextureAssetEntry(
            textureId = "img_scene_cosmic_rift_1798522414188",
            displayName = "Cosmic Rift Cutscene Backdrop HD",
            category = HdTextureCategory.SCENE,
            drawableResId = R.drawable.img_scene_cosmic_rift_1798522414188
        ),
        HdTextureAssetEntry(
            textureId = "img_scene_found_family_1798522415170",
            displayName = "Found Family Lantern Cutscene HD",
            category = HdTextureCategory.SCENE,
            drawableResId = R.drawable.img_scene_found_family_1798522415170
        ),
        HdTextureAssetEntry(
            textureId = "img_scene_rain_refuge_1798522413705",
            displayName = "Rain Refuge Cutscene Backdrop HD",
            category = HdTextureCategory.SCENE,
            drawableResId = R.drawable.img_scene_rain_refuge_1798522413705
        ),
        HdTextureAssetEntry(
            textureId = "img_academy_teacher_1798383593183",
            displayName = "Academy Mentor Portrait HD",
            category = HdTextureCategory.PORTRAIT,
            drawableResId = R.drawable.img_academy_teacher_1798383593183
        ),
        HdTextureAssetEntry(
            textureId = "img_guild_master_1798384340916",
            displayName = "Guild Master Portrait HD",
            category = HdTextureCategory.PORTRAIT,
            drawableResId = R.drawable.img_guild_master_1798384340916
        ),
        HdTextureAssetEntry(
            textureId = "img_guild_secretary_1798384340594",
            displayName = "Guild Secretary Portrait HD",
            category = HdTextureCategory.PORTRAIT,
            drawableResId = R.drawable.img_guild_secretary_1798384340594
        ),
        HdTextureAssetEntry(
            textureId = "img_guild_trainer_1798384341878",
            displayName = "Guild Trainer Portrait HD",
            category = HdTextureCategory.PORTRAIT,
            drawableResId = R.drawable.img_guild_trainer_1798384341878
        ),
        HdTextureAssetEntry(
            textureId = "img_arena_colosseum_1797824846098",
            displayName = "Rival Arena Colosseum HD",
            category = HdTextureCategory.WORLD,
            drawableResId = R.drawable.img_arena_colosseum_1797824846098
        ),
        HdTextureAssetEntry(
            textureId = "img_dungeon_sanctum_1797824845367",
            displayName = "Shifting Sanctum Dungeon HD",
            category = HdTextureCategory.WORLD,
            drawableResId = R.drawable.img_dungeon_sanctum_1797824845367
        ),
        HdTextureAssetEntry(
            textureId = "img_sanctuary_grove_1797824845029",
            displayName = "Aetherkin Sanctuary Grove HD",
            category = HdTextureCategory.WORLD,
            drawableResId = R.drawable.img_sanctuary_grove_1797824845029
        ),
        HdTextureAssetEntry(
            textureId = "img_sphere_grid_nexus_1797831323906",
            displayName = "Sphere Grid Nexus HD",
            category = HdTextureCategory.WORLD,
            drawableResId = R.drawable.img_sphere_grid_nexus_1797831323906
        ),
        HdTextureAssetEntry(
            textureId = "img_town_evolving_1797824842905",
            displayName = "Oakhaven Bastion Town HD",
            category = HdTextureCategory.WORLD,
            drawableResId = R.drawable.img_town_evolving_1797824842905
        )
    )

    val byDrawableResId: Map<Int, HdTextureAssetEntry> = entries.associateBy { it.drawableResId }
    val byTextureId: Map<String, HdTextureAssetEntry> = entries.associateBy { it.textureId }

    fun chunkDocId(index: Int): String = "chunk_${index.toString().padStart(3, '0')}"

    fun sha256Hex(bytes: ByteArray): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
        val hexChars = "0123456789abcdef"
        val out = StringBuilder(digest.size * 2)
        for (b in digest) {
            val v = b.toInt() and 0xFF
            out.append(hexChars[v ushr 4])
            out.append(hexChars[v and 0x0F])
        }
        return out.toString()
    }

    fun chunkBytes(bytes: ByteArray, chunkSizeBytes: Int = DEFAULT_CHUNK_SIZE_BYTES): List<ByteArray> {
        if (bytes.isEmpty()) return emptyList()
        val safeChunkSize = chunkSizeBytes.coerceIn(1024, 262_144)
        val chunks = mutableListOf<ByteArray>()
        var offset = 0
        while (offset < bytes.size) {
            val end = minOf(bytes.size, offset + safeChunkSize)
            chunks.add(bytes.copyOfRange(offset, end))
            offset = end
        }
        return chunks
    }

    fun encodeChunkBase64(bytes: ByteArray): String =
        Base64.encodeToString(bytes, Base64.NO_WRAP)

    fun decodeChunkBase64(base64Data: String): ByteArray =
        Base64.decode(base64Data, Base64.DEFAULT)

    fun reassembleAndVerify(
        indexedBase64Chunks: List<Pair<Int, String>>,
        expectedSha256: String,
        expectedTotalBytes: Int
    ): ByteArray? {
        if (indexedBase64Chunks.isEmpty()) return null
        val sorted = indexedBase64Chunks.sortedBy { it.first }
        for (expectedIdx in sorted.indices) {
            if (sorted[expectedIdx].first != expectedIdx) return null
        }
        val out = ByteArrayOutputStream(expectedTotalBytes.coerceAtLeast(1))
        for ((_, encoded) in sorted) {
            val decoded = runCatching { decodeChunkBase64(encoded) }.getOrNull() ?: return null
            out.write(decoded)
        }
        val merged = out.toByteArray()
        if (merged.size != expectedTotalBytes) return null
        if (!sha256Hex(merged).equals(expectedSha256, ignoreCase = true)) return null
        return merged
    }
}
