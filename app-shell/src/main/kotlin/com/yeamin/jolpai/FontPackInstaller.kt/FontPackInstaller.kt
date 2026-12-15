package com.yeamin.jolpai

import android.content.Context
import com.yeamin.jolpai.core.settings.KeyboardSettingsRepository
import com.yeamin.jolpai.ui.CustomKeyFont
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object FontPackInstaller {
    private val urls = mapOf(
        "font-noto-bangla" to "https://github.com/google/fonts/raw/main/ofl/notosansbengali/NotoSansBengali%5Bwdth%2Cwght%5D.ttf",
        "font-noto-arabic" to "https://github.com/google/fonts/raw/main/ofl/notonaskharabic/NotoNaskhArabic%5Bwght%5D.ttf",
        "font-noto-devanagari" to "https://github.com/google/fonts/raw/main/ofl/notosansdevanagari/NotoSansDevanagari%5Bwdth%2Cwght%5D.ttf",
        "font-hind-siliguri" to "https://github.com/google/fonts/raw/main/ofl/hindsiliguri/HindSiliguri-Regular.ttf",
        "font-noto-syloti" to "https://github.com/google/fonts/raw/main/ofl/notosanssylotinagri/NotoSansSylotiNagri-Regular.ttf",
    )

    fun isDownloadable(packId: String): Boolean = packId in urls

    suspend fun downloadAndApply(context: Context, packId: String, title: String): Boolean {
        val url = urls[packId] ?: return false
        return withContext(Dispatchers.IO) {
            runCatching {
                val connection = URL(url).openConnection() as HttpURLConnection
                connection.instanceFollowRedirects = true
                connection.connectTimeout = 15000
                connection.readTimeout = 30000
                connection.inputStream.use { input ->
                    val target = CustomKeyFont.file(context)
                    val tmp = File(target.parentFile, target.name + ".part")
                    tmp.outputStream().use { output -> input.copyTo(output) }
                    check(tmp.length() > 10000) { "Font download too small" }
                    if (target.exists()) target.delete()
                    check(tmp.renameTo(target)) { "Could not save font" }
                }
                KeyboardSettingsRepository(context).setCustomKeyFont(title)
                true
            }.getOrDefault(false)
        }
    }
}
