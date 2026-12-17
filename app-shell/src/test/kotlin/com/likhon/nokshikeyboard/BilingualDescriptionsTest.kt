package com.likhon.nokshikeyboard

import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Every feature title and description in the app shell is written with
 * tr(english, bangla). This test scans those calls so a description can
 * never ship in only one language: the Bangla side must contain Bangla
 * script (proper nouns excepted) and the English side must contain
 * English. It also rejects hardcoded English Text("...") labels.
 */
class BilingualDescriptionsTest {

    private val bangla = Regex("[\u0980-\u09FF]")
    private val latin = Regex("[A-Za-z]")

    // Proper nouns and names that stay in Latin script in both languages.
    private val allowBn = setOf(
        "Nokshi Keyboard", "Nokshi", "Avro", "QWERTY", "Ridmik", "Gboard",
        "OK", "GitHub", "Avro (English)", "QWERTY (English)",
        "Ridmik (English)", "Gboard (English)", "GIF", "name@example.com",
    )
    private val allowHardcoded = setOf("OK", "Aa", "Nokshi Keyboard", "Nokshi", "Nokshi theme", "VEXON")

    private fun sources(): List<File> {
        var dir: File? = File(".").absoluteFile
        while (dir != null) {
            for (candidate in listOf(File(dir, "app-shell/src/main"), File(dir, "src/main"))) {
                val marker = File(candidate, "kotlin/com/likhon/nokshikeyboard/SettingsScreens.kt")
                if (marker.isFile) {
                    return candidate.walkTopDown()
                        .filter { it.isFile && it.extension == "kt" }.toList()
                }
            }
            dir = dir.parentFile
        }
        error("app-shell sources not found from ${File(".").absolutePath}")
    }

    @Test fun `every tr pair has english and bangla`() {
        val pair = Regex(
            """tr\(\s*"((?:\\.|[^"\\])*)"\s*,\s*"((?:\\.|[^"\\])*)"""",
            RegexOption.DOT_MATCHES_ALL,
        )
        val problems = mutableListOf<String>()
        var count = 0
        for (file in sources()) {
            for (match in pair.findAll(file.readText())) {
                count++
                val en = match.groupValues[1]
                val bn = match.groupValues[2]
                when {
                    en.isBlank() || bn.isBlank() ->
                        problems += "${file.name}: blank side en='$en' bn='$bn'"
                    !bangla.containsMatchIn(bn) && latin.containsMatchIn(bn) && bn !in allowBn ->
                        problems += "${file.name}: Bangla side has no Bangla: '$en' -> '$bn'"
                    !latin.containsMatchIn(en) && bangla.containsMatchIn(en) ->
                        problems += "${file.name}: English side has no English: '$en' -> '$bn'"
                }
            }
        }
        assertTrue("only $count tr pairs found; scan is broken", count >= 200)
        assertTrue(problems.joinToString("\n"), problems.isEmpty())
    }

    @Test fun `no hardcoded english text labels`() {
        val textCall = Regex("""Text\(\s*"((?:\\.|[^"\\])*)"""")
        val problems = mutableListOf<String>()
        for (file in sources()) {
            for (match in textCall.findAll(file.readText())) {
                val label = match.groupValues[1]
                if (label.length > 1 && latin.containsMatchIn(label) && label !in allowHardcoded && '$' !in label && '@' !in label) {
                    problems += "${file.name}: hardcoded Text(\"$label\"); use tr(english, bangla)"
                }
            }
        }
        assertTrue(problems.joinToString("\n"), problems.isEmpty())
    }

    @Test fun `settings index entries are bilingual`() {
        for (entry in SettingsIndex.entries) {
            assertTrue("en blank for ${entry.screen}", entry.en.isNotBlank())
            assertTrue("bn has no Bangla for ${entry.screen}: ${entry.bn}", bangla.containsMatchIn(entry.bn))
            assertTrue(
                "section sides mismatch for ${entry.screen}",
                entry.sectionEn.isBlank() == entry.sectionBn.isBlank(),
            )
            if (entry.sectionBn.isNotBlank()) {
                assertTrue(
                    "sectionBn has no Bangla for ${entry.screen}: ${entry.sectionBn}",
                    bangla.containsMatchIn(entry.sectionBn),
                )
            }
        }
    }
}
