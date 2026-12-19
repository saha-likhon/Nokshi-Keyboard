package com.likhon.nokshikeyboard

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.URLDecoder
import java.net.URLEncoder

class AppUpdatesTest {
    @Test fun `versions compare by their numbers`() {
        assertEquals(0, AppUpdates.compareVersions("0.7.0", "v0.7.0"))
        assertEquals(0, AppUpdates.compareVersions("1.0", "1.0.0"))
        assertEquals(0, AppUpdates.compareVersions("0.8.0-beta", "0.8.0"))
        assertTrue(AppUpdates.compareVersions("0.10.0", "0.9.9") > 0) // not string order
        assertTrue(AppUpdates.compareVersions("0.7.0", "0.7.1") < 0)
        assertTrue(AppUpdates.isNewer("v0.8.0", "0.7.0"))
        assertFalse(AppUpdates.isNewer("v0.7.0", "0.7.0"))
        assertFalse(AppUpdates.isNewer("0.6.9", "0.7.0"))
    }

    private val release = """
        {"tag_name":"v0.8.0","html_url":"https://github.com/saha-likhon/Nokshi-Keyboard/releases/tag/v0.8.0",
         "assets":[
           {"name":"NokshiKeyboard-0.8.0-x86_64.apk","browser_download_url":"https://x/x86_64.apk"},
           {"name":"NokshiKeyboard-0.8.0-x86.apk","browser_download_url":"https://x/x86.apk"},
           {"name":"NokshiKeyboard-0.8.0-arm64-v8a.apk","browser_download_url":"https://x/arm64.apk","size":23716000},
           {"name":"NokshiKeyboard-0.8.0-armeabi-v7a.apk","browser_download_url":"https://x/v7a.apk"},
           {"name":"SHA256SUMS.txt","browser_download_url":"https://x/sums"}
         ]}
    """.trimIndent()

    @Test fun `latest release picks the APK for the phone's processor`() {
        val arm = AppUpdates.parseLatest(release, listOf("arm64-v8a", "armeabi-v7a", "armeabi"))!!
        assertEquals("0.8.0", arm.version)
        assertEquals("https://x/arm64.apk", arm.apkUrl)
        assertTrue(arm.pageUrl.endsWith("/v0.8.0"))
        // "x86" must not match the x86_64 file.
        assertEquals("https://x/x86.apk", AppUpdates.parseLatest(release, listOf("x86"))!!.apkUrl)
        assertEquals("https://x/v7a.apk", AppUpdates.parseLatest(release, listOf("armeabi-v7a"))!!.apkUrl)
        assertNull(AppUpdates.parseLatest(release, listOf("mips"))!!.apkUrl)
    }

    private val universalRelease = """
        {"tag_name":"v1.0.3","html_url":"https://github.com/saha-likhon/Nokshi-Keyboard/releases/tag/v1.0.3",
         "assets":[
           {"name":"NokshiKeyboard-1.0.3.apk","browser_download_url":"https://x/nokshi.apk","size":52495358},
           {"name":"SHA256SUMS.txt","browser_download_url":"https://x/sums"}
         ]}
    """.trimIndent()

    @Test fun `one universal APK is picked when no ABI-specific file matches`() {
        val r = AppUpdates.parseLatest(universalRelease, listOf("arm64-v8a", "armeabi-v7a"))!!
        assertEquals("1.0.3", r.version)
        assertEquals("NokshiKeyboard-1.0.3.apk", r.apkName)
        assertEquals("https://x/nokshi.apk", r.apkUrl)
        assertEquals(52495358L, r.apkSize)
        assertEquals("https://x/sums", r.sumsUrl)
        // The same with an empty processor list (as in unit tests): still the one APK.
        assertEquals("https://x/nokshi.apk", AppUpdates.parseLatest(universalRelease, emptyList())!!.apkUrl)
    }

    @Test fun `share text carries the website link`() {
        assertTrue(shareText().contains("https://getnokshi.asf.run/"))
    }
    @Test fun `in-app update gets the APK's name, size and the checksum file`() {
        val r = AppUpdates.parseLatest(release, listOf("arm64-v8a"))!!
        assertEquals("NokshiKeyboard-0.8.0-arm64-v8a.apk", r.apkName)
        assertEquals(23716000L, r.apkSize)
        assertEquals("https://x/sums", r.sumsUrl)
        // No size in the reply: 0 (the download's own length is used).
        assertEquals(0L, AppUpdates.parseLatest(release, listOf("x86"))!!.apkSize)
    }

    @Test fun `checksums are read from SHA256SUMS in both sha256sum formats`() {
        val a = "d7c2841e4090612e13ebc8914b236b1bb49a9b1e64439ab6d461e87d7c5d5349"
        val b = "22558dfa298a42abbc7151cf9dc82b25ac0d5f1b101726f2de6d292c8496d13f"
        // 0.7.0 (binary mode, "*name") and 0.8.0 (text mode, two spaces) as published.
        val sums = "$a *NokshiKeyboard-0.7.0-arm64-v8a.apk\n${b.uppercase()}  NokshiKeyboard-0.8.0-arm64-v8a.apk\n"
        assertEquals(a, AppUpdates.checksumFor(sums, "NokshiKeyboard-0.7.0-arm64-v8a.apk"))
        assertEquals(b, AppUpdates.checksumFor(sums, "NokshiKeyboard-0.8.0-arm64-v8a.apk"))
        assertNull(AppUpdates.checksumFor(sums, "NokshiKeyboard-0.8.0-x86.apk"))
        assertNull(AppUpdates.checksumFor("not a sums file", "NokshiKeyboard-0.8.0-arm64-v8a.apk"))
    }

    @Test fun `without the API the latest tag comes from the release page redirect`() {
        val repo = "https://github.com/saha-likhon/Nokshi-Keyboard"
        assertEquals("v0.10.0", AppUpdates.tagFromReleaseUrl("$repo/releases/tag/v0.10.0"))
        assertEquals("v1.2.3", AppUpdates.tagFromReleaseUrl("$repo/releases/tag/v1.2.3/"))
        assertEquals("v1.2.3", AppUpdates.tagFromReleaseUrl("$repo/releases/tag/v1.2.3?x=1"))
        assertNull(AppUpdates.tagFromReleaseUrl("$repo/releases")) // no release published
        assertNull(AppUpdates.tagFromReleaseUrl(null))
    }

    @Test fun `links built from a tag match the release's fixed file names`() {
        // As published (one universal APK: NokshiKeyboard-<version>.apk, SHA256SUMS.txt).
        val r = AppUpdates.releaseFromTag("v0.10.0", listOf("arm64-v8a", "armeabi-v7a", "armeabi"))
        assertEquals("0.10.0", r.version)
        assertEquals("NokshiKeyboard-0.10.0.apk", r.apkName)
        assertEquals("https://github.com/saha-likhon/Nokshi-Keyboard/releases/download/v0.10.0/NokshiKeyboard-0.10.0.apk", r.apkUrl)
        assertEquals("https://github.com/saha-likhon/Nokshi-Keyboard/releases/download/v0.10.0/SHA256SUMS.txt", r.sumsUrl)
        assertEquals("https://github.com/saha-likhon/Nokshi-Keyboard/releases/tag/v0.10.0", r.pageUrl)
        assertEquals(0L, r.apkSize)
        // One APK for every processor: a 32-bit phone and an unknown one get the same file.
        assertEquals("NokshiKeyboard-0.10.0.apk", AppUpdates.releaseFromTag("v0.10.0", listOf("armeabi-v7a", "armeabi")).apkName)
        assertEquals("NokshiKeyboard-0.10.0.apk", AppUpdates.releaseFromTag("v0.10.0", listOf("mips")).apkName)
    }

    @Test fun `bad or empty replies give no release`() {
        assertNull(AppUpdates.parseLatest("not json", listOf("arm64-v8a")))
        assertNull(AppUpdates.parseLatest("""{"message":"Not Found"}""", listOf("arm64-v8a")))
    }

    @Test fun `bug report link carries device details but nothing typed`() {
        val info = DeviceInfo("0.7.0", 2, "17", 37, "Google", "Pixel 7 Pro", "arm64-v8a")
        val url = AppUpdates.issueUrl(info) { URLEncoder.encode(it, "UTF-8") }
        assertTrue(url.startsWith("mailto:sahalikhon.official@gmail.com?subject="))
        val body = URLDecoder.decode(url.substringAfter("&body="), "UTF-8")
        assertTrue(body.contains("Nokshi Keyboard 0.7.0 (2)"))
        assertTrue(body.contains("Android: 17 (API 37)"))
        assertTrue(body.contains("Phone: Google Pixel 7 Pro"))
        assertTrue(body.contains("Processor: arm64-v8a"))
        assertFalse(url.contains(" ")) // fully encoded
    }

    @Test fun `whats new starts with 4_0_5 down to 4_0_1 and support link is the live page`() {
        assertEquals(
            listOf("4.0.5", "4.0.4", "4.0.3", "4.0.2", "4.0.1", "4.0.0"),
            Changelog.RELEASES.take(6).map { it.version },
        )
        // 4.0.5 was released on 19 Dec 2026; its changes are written in Bangla
        // and English pairs. 4.0.4 was released on 17 Dec 2026.
        assertTrue(Changelog.RELEASES.first().released)
        assertEquals("19 Dec 2026", Changelog.RELEASES.first().date)
        assertEquals(20, Changelog.RELEASES.first().changes.size)
        assertEquals("17 Dec 2026", Changelog.RELEASES[1].date)
        assertEquals(14, Changelog.RELEASES[1].changes.size)
        assertTrue(Changelog.RELEASES.drop(1).take(4).all { it.released && it.changes.size % 2 == 0 })
        assertEquals("https://getyoink.asf.run/support", NokshiLinks.SUPPORT)
    }

    @Test fun `changelog is newest first and only the newest entry may be unreleased`() {
        val rs = Changelog.RELEASES
        assertTrue(rs.isNotEmpty())
        assertTrue(rs.drop(1).all { it.released })
        val released = rs.filter { it.released }.map { it.version }
        assertEquals(released.sortedWith { a, b -> AppUpdates.compareVersions(b, a) }, released)
        assertTrue(released.contains("1.0.0"))
    }
}
