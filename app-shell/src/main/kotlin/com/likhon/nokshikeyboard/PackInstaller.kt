package com.likhon.nokshikeyboard

import android.content.Context
import com.likhon.nokshikeyboard.core.packs.DownloadablePacks
import com.likhon.nokshikeyboard.core.packs.SuggestionPacks
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.util.zip.ZipInputStream

/** Downloads, verifies and installs language packs from the packs-v4 release. */
object PackInstaller {
    private fun root(context: Context) = File(context.filesDir, "packs")
    fun dir(context: Context, id: String) = File(root(context), id)
    fun isInstalled(context: Context, id: String) = File(dir(context, id), "words.txt").isFile

    fun install(context: Context, manifest: DownloadablePacks.Manifest): Int {
        val tmp = File(context.cacheDir, manifest.id + ".zip")
        val conn = URL(manifest.url).openConnection() as HttpURLConnection
        conn.connectTimeout = 30000
        conn.readTimeout = 60000
        conn.instanceFollowRedirects = true
        conn.setRequestProperty("User-Agent", "Nokshi-Keyboard")
        conn.inputStream.use { input -> tmp.outputStream().use { input.copyTo(it) } }
        val digest = MessageDigest.getInstance("SHA-256")
        tmp.inputStream().use { input ->
            val buf = ByteArray(8192)
            while (true) { val n = input.read(buf); if (n < 0) break; digest.update(buf, 0, n) }
        }
        val sha = digest.digest().joinToString("") { "%02x".format(it) }
        require(sha == manifest.sha256) { "SHA-256 mismatch for " + manifest.id }
        val dest = dir(context, manifest.id)
        dest.deleteRecursively()
        dest.mkdirs()
        ZipInputStream(tmp.inputStream()).use { zip ->
            while (true) {
                val entry = zip.nextEntry ?: break
                val out = File(dest, entry.name)
                require(out.canonicalPath.startsWith(dest.canonicalPath)) { "Bad zip entry" }
                if (entry.isDirectory) out.mkdirs() else { out.parentFile?.mkdirs(); out.outputStream().use { zip.copyTo(it) } }
                zip.closeEntry()
            }
        }
        tmp.delete()
        val words = loadWords(context, manifest.id)
        register(words)
        return words.size
    }

    fun remove(context: Context, id: String) {
        val words = loadWords(context, id)
        dir(context, id).deleteRecursively()
        @Suppress("UNCHECKED_CAST")
        (SuggestionPacks.WORDS as? MutableList<String>)?.removeAll(words.toSet())
    }

    fun loadWords(context: Context, id: String): List<String> {
        val f = File(dir(context, id), "words.txt")
        if (!f.isFile) return emptyList()
        return f.readLines(Charsets.UTF_8).map { it.substringBefore('\t').trim() }.filter { it.isNotEmpty() }
    }

    fun loadInstalled(context: Context) {
        DownloadablePacks.ALL.forEach { if (isInstalled(context, it.id)) register(loadWords(context, it.id)) }
    }

    private fun register(words: List<String>) {
        if (words.isEmpty()) return
        @Suppress("UNCHECKED_CAST")
        val list = SuggestionPacks.WORDS as? MutableList<String> ?: return
        synchronized(list) { val have = list.toHashSet(); list.addAll(words.filter { it !in have }) }
    }
}
