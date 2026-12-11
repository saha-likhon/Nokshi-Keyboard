package com.yeamin.jolpai

import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.Toast
import androidx.core.net.toUri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.net.HttpURLConnection
import java.net.URL

/** Nokshi Keyboard's developer contact. There is no public repo or release page yet, so
 *  in-app update checks are off: [AppUpdates.lookupLatest] reports "unavailable" and the
 *  About page offers no update download. Nothing here invents a repo URL. */
object NokshiLinks {
    const val DEVELOPER_NAME = "Rakesh Saha Likhon"
    const val DEVELOPER_EMAIL = "sahalikhon.official@gmail.com"
    const val REPO = ""
    const val RELEASES = ""
    const val LATEST_RELEASE = ""
    const val NEW_ISSUE = ""
    const val LATEST_RELEASE_API = ""
}

/**
 * One release in the in-app changelog ("What's new"). [date] is null for work that is built but
 * not released yet. When releasing: give it the version and date, and start a new null entry.
 */
data class ChangelogRelease(val version: String, val date: String?, val changes: List<String>) {
    val released: Boolean get() = date != null
}

object Changelog {
    /** Newest first. */
    val RELEASES: List<ChangelogRelease> = listOf(
        ChangelogRelease(
            "1.0.2", "11 Dec 2026",
            listOf(
                "Fully rebuilt, tidy home: a compact brand header, one theme preview, four quick cards — থিম, স্নিপেট and সেটিংস are now tabs at the bottom, with Settings last",
                "Bottom navigation in the VEXON MUSIC style: the active tab sits in a red pill",
                "App mode is Light by default — Dark is a choice in the সেটিংস tab",
                "Welcome page rebuilt: deep green, big নকশী কিবোর্ড, and VEXON the ghost guide, who also explains the how-to-use tutorial",
                "Sanskrit layout (সংস্কৃত) in Devanagari, beside বাংলা and English — with its own bundled font",
                "সনাতনী and সংস্কৃত snippets, ready to tap: নমস্কার, জয় শ্রী কৃষ্ণ, হরে কৃষ্ণ, জয় মা দুর্গা, ॐ নমঃ শিবায়, গায়ত্রী মন্ত্র and more",
                "Snippets screen rebuilt like Ridmik's: search, filter chips (সব / সনাতনী / সংস্কৃত / …), ready-made packs with counts",
                "Faster everywhere: the app opens at once, pages slide in quicker, and sounds get ready in the background",
            ),
        ),
        ChangelogRelease(
            "1.0.1", "11 Dec 2026",
            listOf(
                "New settings home: branded deep-green header, guided 3-step setup, big category cards and visual theme cards with a mini keyboard preview",
                "How-to-use tutorial inside the app, in simple Bangla — shown once after setup, and any time from the home page",
                "Key hints (the small letter above each key, like ঠ on ট) are now bigger, bolder and much easier to read",
                "Settings icons are now rounded-square tiles in the Nokshi style; Nokshi themes are featured first in the theme gallery",
            ),
        ),
        ChangelogRelease(
            "1.0.0", "11 Dec 2026",
            listOf(
                "Nokshi Keyboard, first release: Avro phonetic, জাতীয় and প্রভাত layouts, Banglish and English",
                "On-device AI suggestions, offline spelling check and offline English-Bangla translation",
                "Voice typing, emoji, GIFs, stickers and kaomoji, clipboard manager, gestures and number pad",
                "Default Black theme and a Nokshi Kantha theme; dark and light modes in settings",
                "Bangla first: the app opens in Bangla, written simply so anyone can use it",
                "Free, no ads, no account, no tracking — everything you type stays on your phone",
            ),
        ),
    )
}

/**
 * The newest release on GitHub. [apkUrl] / [apkName] / [apkSize] describe the APK for this
 * phone's processor, when found; [sumsUrl] is the release's SHA256SUMS.txt, used to check the
 * download before installing it.
 */
data class LatestRelease(
    val version: String,
    val pageUrl: String,
    val apkUrl: String?,
    val apkName: String? = null,
    val apkSize: Long = 0,
    val sumsUrl: String? = null,
)

/** Facts about this install, for bug reports. Never anything the user typed. */
data class DeviceInfo(
    val appVersion: String,
    val versionCode: Long,
    val androidRelease: String,
    val sdk: Int,
    val manufacturer: String,
    val model: String,
    val abi: String,
)

/**
 * Update checks against GitHub Releases and the text for bug reports. The parsing and comparing
 * here is plain Kotlin so it is unit-tested on the PC; only [fetchLatest] touches the network.
 */
object AppUpdates {
    private val json = Json { ignoreUnknownKeys = true }

    /**
     * Compares "0.7.0", "v0.10.1" or "1.0.0-beta" by their numbers: negative if [a] is older,
     * 0 if the same, positive if newer. Missing parts count as 0 ("1.0" == "1.0.0").
     */
    fun compareVersions(a: String, b: String): Int {
        fun parts(v: String) = v.trim().removePrefix("v").removePrefix("V")
            .substringBefore('-').substringBefore('+')
            .split('.').map { p -> p.takeWhile { it.isDigit() }.toIntOrNull() ?: 0 }
        val x = parts(a)
        val y = parts(b)
        for (i in 0 until maxOf(x.size, y.size)) {
            val d = x.getOrElse(i) { 0 }.compareTo(y.getOrElse(i) { 0 })
            if (d != 0) return d
        }
        return 0
    }

    fun isNewer(latest: String, installed: String): Boolean = compareVersions(latest, installed) > 0

    /**
     * Reads GitHub's "latest release" JSON. Picks the APK whose file name contains the first of
     * [abis] that matches (the phone's preferred processor type comes first), or null.
     */
    fun parseLatest(body: String, abis: List<String>): LatestRelease? = runCatching {
        val o = json.parseToJsonElement(body).jsonObject
        val tag = o["tag_name"]?.jsonPrimitive?.content ?: return null
        val page = o["html_url"]?.jsonPrimitive?.content ?: NokshiLinks.LATEST_RELEASE
        class Asset(val name: String, val url: String, val size: Long)
        val assets = o["assets"]?.jsonArray.orEmpty().mapNotNull { a ->
            val obj = a.jsonObject
            val name = obj["name"]?.jsonPrimitive?.content ?: return@mapNotNull null
            val url = obj["browser_download_url"]?.jsonPrimitive?.content ?: return@mapNotNull null
            Asset(name, url, obj["size"]?.jsonPrimitive?.content?.toLongOrNull() ?: 0L)
        }
        val apks = assets.filter { it.name.endsWith(".apk", ignoreCase = true) }
        val apk = abis.firstNotNullOfOrNull { abi -> apks.firstOrNull { it.name.contains("-$abi.") || it.name.contains("-$abi-") } }
        val sums = assets.firstOrNull { it.name.equals("SHA256SUMS.txt", ignoreCase = true) }
        LatestRelease(tag.removePrefix("v"), page, apk?.url, apk?.name, apk?.size ?: 0L, sums?.url)
    }.getOrNull()

    /** The SHA-256 (lower-case hex) listed for [fileName] in a SHA256SUMS.txt body, or null. */
    fun checksumFor(sums: String, fileName: String): String? = sums.lineSequence()
        .map { it.trim().split(Regex("\\s+"), limit = 2) }
        .firstOrNull { it.size == 2 && it[1].removePrefix("*") == fileName && it[0].length == 64 }
        ?.get(0)?.lowercase()

    /** A problem report as an email body, with this install's details filled in. */
    fun issueBody(info: DeviceInfo): String = """
        |**What happened?**
        |
        |
        |**Steps to reproduce**
        |1.
        |
        |**What did you expect?**
        |
        |
        |---
        |- App: Nokshi Keyboard ${info.appVersion} (${info.versionCode})
        |- Android: ${info.androidRelease} (API ${info.sdk})
        |- Phone: ${info.manufacturer} ${info.model}
        |- Processor: ${info.abi}
        |
        |_Please don't paste passwords or other private text._
    """.trimMargin()

    /** A mail link that opens an email to the developer, pre-filled with the problem report.
     *  There is no public issue tracker, so problems go by email. [encode] URL-encodes a value. */
    fun issueUrl(info: DeviceInfo, encode: (String) -> String): String =
        "mailto:${NokshiLinks.DEVELOPER_EMAIL}?subject=${encode("Nokshi Keyboard: সমস্যা")}&body=${encode(issueBody(info))}"

    /** Processor types the release workflow builds an APK for (file names end in -<abi>.apk). */
    val RELEASE_ABIS = listOf("arm64-v8a", "armeabi-v7a", "x86_64", "x86")

    /**
     * The tag in the address GitHub's ".../releases/latest" page redirects to
     * (".../releases/tag/v0.10.0" → "v0.10.0"), or null (e.g. no release yet: ".../releases").
     */
    fun tagFromReleaseUrl(location: String?): String? =
        location?.let { Regex("/releases/tag/([^/?#]+)/?(?:[?#].*)?$").find(it)?.groupValues?.get(1) }
            ?.takeIf { it.isNotBlank() }

    /**
     * The release for [tag] built from the release workflow's fixed file names, for when GitHub's
     * API can't be used. The size is unknown (0): the download's own length is used.
     */
    fun releaseFromTag(tag: String, abis: List<String>): LatestRelease {
        val version = tag.removePrefix("v")
        val abi = abis.firstOrNull { it in RELEASE_ABIS }
        val base = "${NokshiLinks.REPO}/releases/download/$tag"
        val apkName = abi?.let { "nokshi-keyboard-$version-$it.apk" }
        return LatestRelease(
            version = version,
            pageUrl = "${NokshiLinks.REPO}/releases/tag/$tag",
            apkUrl = apkName?.let { "$base/$it" },
            apkName = apkName,
            apkSize = 0,
            sumsUrl = "$base/SHA256SUMS.txt",
        )
    }

    /**
     * Update checks are OFF for Nokshi Keyboard: there is no public release page yet, so
     * this always reports "unavailable" without touching the network. The About page shows
     * no update row at all.
     */
    suspend fun lookupLatest(installedVersion: String): LatestLookup = LatestLookup.Unavailable
}

/** What [AppUpdates.lookupLatest] found. */
sealed interface LatestLookup {
    data class Found(val release: LatestRelease) : LatestLookup

    /** The phone couldn't connect to GitHub at all. */
    data object Offline : LatestLookup

    /** GitHub answered, but not with a release (busy, or no release published). */
    data object Unavailable : LatestLookup
}

/** This install's details for [AppUpdates.issueBody]. */
fun deviceInfo(context: Context): DeviceInfo {
    val pkg = runCatching { context.packageManager.getPackageInfo(context.packageName, 0) }.getOrNull()
    @Suppress("DEPRECATION")
    val code = when {
        pkg == null -> 0L
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.P -> pkg.longVersionCode
        else -> pkg.versionCode.toLong()
    }
    return DeviceInfo(
        appVersion = pkg?.versionName ?: "?",
        versionCode = code,
        androidRelease = Build.VERSION.RELEASE ?: "?",
        sdk = Build.VERSION.SDK_INT,
        manufacturer = Build.MANUFACTURER.replaceFirstChar { it.uppercase() },
        model = Build.MODEL,
        abi = Build.SUPPORTED_ABIS.firstOrNull() ?: "?",
    )
}

/** Opens [url] in the browser, or says so if the phone has no app for links. */
fun openLink(context: Context, url: String) {
    if (!context.startFirst(Intent(Intent.ACTION_VIEW, url.toUri()))) {
        Toast.makeText(context, tr("No app on this phone can open links", "এই ফোনে লিংক খোলার মতো কোনো অ্যাপ নেই"), Toast.LENGTH_SHORT).show()
    }
}

/**
 * Starts the first of [intents] the phone can open and returns whether one opened. Phone makers'
 * Android versions (vivo, Xiaomi, OPPO…) leave out or block some system screens, so every system
 * page Nokshi opens has fallbacks instead of a button that silently does nothing.
 */
fun Context.startFirst(vararg intents: Intent): Boolean = intents.any { intent ->
    runCatching { startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }.isSuccess
}

/** Android's share sheet with a short pitch, in the app's language (no download link yet). */
fun shareNokshi(context: Context) {
    val text = tr(
        "Nokshi Keyboard (নকশী কিবোর্ড) — a free, private Bangla & English keyboard for Android: " +
            "Avro phonetic, the National (জাতীয়) layout, offline translation and many themes. No ads.",
        "নকশী কিবোর্ড — Android-এর জন্য ফ্রি ও প্রাইভেট বাংলা-ইংরেজি কীবোর্ড: " +
            "অভ্র ফোনেটিক, জাতীয় লেআউট, অফলাইন অনুবাদ আর অনেক থিম। কোনো বিজ্ঞাপন নেই।",
    )
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, tr("Nokshi Keyboard", "নকশী কিবোর্ড"))
        putExtra(Intent.EXTRA_TEXT, text)
    }
    runCatching {
        context.startActivity(
            Intent.createChooser(send, tr("Share Nokshi", "নকশী কিবোর্ড শেয়ার করুন")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
    }
}
