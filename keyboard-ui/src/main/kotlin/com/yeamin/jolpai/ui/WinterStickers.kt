package com.yeamin.jolpai.ui

import android.content.Context
import com.yeamin.jolpai.media.Sticker
import java.io.File

/** Nokshi's own winter stickers, drawn for the app and shipped in assets. Copied once into
 *  private storage so they can be sent like any sticker (commitContent + FileProvider). */
object WinterStickers {
    private val NAMES = listOf(
        "vexon-winter", "snowman", "pitha", "date-juice",
        "fog-sun", "tea", "snowflake", "winter-hut",
    )

    fun ensure(context: Context): List<Sticker> {
        val dir = File(context.filesDir, "stickers").apply { mkdirs() }
        return NAMES.mapNotNull { name ->
            val out = File(dir, "winter-$name.png")
            if (!out.exists() || out.length() == 0L) {
                runCatching {
                    context.assets.open("winter-stickers/$name.png").use { input ->
                        out.outputStream().use { input.copyTo(it) }
                    }
                }.getOrNull() ?: return@mapNotNull null
            }
            Sticker(out, "image/png")
        }
    }
}
