package com.likhon.nokshikeyboard.ui

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import com.likhon.nokshikeyboard.core.fonts.FontFile
import com.likhon.nokshikeyboard.core.fonts.fontDisplayName
import java.io.File

/**
 * The user's own emoji font file (.ttf they supply themselves; none is bundled for this).
 * Copied into private storage, used in the emoji panel when it loads; otherwise the panel
 * falls back to the bundled/system emoji font. Never leaves the phone, not in backups.
 */
object CustomEmojiFont {
    fun file(context: Context): File = File(context.filesDir, "key-fonts/custom-emoji-font.ttf")

    data class Imported(val ok: Boolean, val name: String)

    fun import(context: Context, uri: Uri): Imported {
        val name = displayName(context, uri)
        val bytes = runCatching {
            context.contentResolver.openInputStream(uri)?.use { input ->
                val out = java.io.ByteArrayOutputStream()
                val buf = ByteArray(64 * 1024)
                var total = 0
                while (total <= FontFile.MAX_BYTES) {
                    val n = input.read(buf)
                    if (n < 0) break
                    out.write(buf, 0, n); total += n
                }
                out.toByteArray()
            }
        }.getOrNull() ?: return Imported(false, name)
        val parsed = FontFile.parse(bytes) ?: return Imported(false, name)
        if (!parsed.has(0x1F600) && !parsed.has(0x2764)) return Imported(false, name)
        val target = file(context)
        target.parentFile?.mkdirs()
        val temp = File(target.parentFile, "incoming-emoji")
        return runCatching {
            temp.writeBytes(bytes)
            KeyFonts.typefaceFrom(temp) ?: error("not loadable")
            if (!temp.renameTo(target)) { temp.copyTo(target, overwrite = true); temp.delete() }
            Imported(true, name)
        }.getOrElse { temp.delete(); Imported(false, name) }
    }

    fun remove(context: Context) { file(context).delete() }

    /** Compose font family from the user's file, or null to use the default emoji font. */
    fun fontFamily(context: Context): FontFamily? {
        val f = file(context)
        if (!f.isFile || f.length() == 0L) return null
        return runCatching { FontFamily(Font(f)) }.getOrNull()
    }

    private fun displayName(context: Context, uri: Uri): String {
        val raw = runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                if (c.moveToFirst()) c.getString(0) else null
            }
        }.getOrNull() ?: uri.lastPathSegment ?: "Emoji font"
        return fontDisplayName(raw)
    }
}
