package com.likhon.nokshikeyboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.likhon.nokshikeyboard.ui.R as UiR

/**
 * The search entry at the top of Home. Kagoj: not a pill but a ruled field: an icon cell, a
 * hairline, then the hint. Small radius, no shadow.
 */
@Composable
fun SearchPill(onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
        shape = RoundedCornerShape(8.dp),
        color = cs.surfaceContainer,
        border = BorderStroke(1.dp, cs.outlineVariant),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(52.dp), contentAlignment = Alignment.Center) {
                MsIcon(UiR.drawable.ms_search, null, tint = cs.primary)
            }
            Box(Modifier.width(1.dp).height(28.dp).background(cs.outlineVariant))
            Text(
                tr("Search settings", "সেটিংস খুঁজুন"),
                style = MaterialTheme.typography.bodyLarge,
                color = cs.onSurfaceVariant,
                modifier = Modifier.padding(start = 14.dp),
            )
        }
    }
}

/** Words people try first. Tapping one fills the field, so a first-time user never faces a blank box. */
private fun searchIdeas(): List<String> = listOf(
    tr("vibrate", "ভাইব্রেশন"),
    tr("theme", "থিম"),
    tr("spelling", "বানান"),
    tr("language", "ভাষা"),
    tr("clipboard", "ক্লিপবোর্ড"),
    tr("privacy", "গোপনীয়তা"),
)

/** The title with the part you typed highlighted, so you see why a row matched. */
@Composable
private fun highlighted(title: String, query: String): androidx.compose.ui.text.AnnotatedString {
    val q = query.trim()
    val at = if (q.isEmpty()) -1 else title.indexOf(q, ignoreCase = true)
    val mark = MaterialTheme.colorScheme.primaryContainer
    val markText = MaterialTheme.colorScheme.onPrimaryContainer
    return buildAnnotatedString {
        if (at < 0) {
            append(title)
        } else {
            append(title.substring(0, at))
            withStyle(SpanStyle(background = mark, color = markText, fontWeight = FontWeight.SemiBold)) {
                append(title.substring(at, at + q.length))
            }
            append(title.substring(at + q.length))
        }
    }
}

/**
 * Type a word (or a similar one, a typo, Bangla or Banglish) and open the screen that has the
 * setting: "vibrate" → Sound & vibration.
 *
 * Kagoj layout: a large ruled field; before typing, VEXON and a few words to try; after typing,
 * a count and a ruled list (section above, setting below, the matched letters marked).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsSearchScreen(onOpen: (Destination) -> Unit, onBack: () -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    val focus = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    LaunchedEffect(Unit) { focus.requestFocus() }
    val results = remember(query) { SettingsIndex.search(query) }
    val cs = MaterialTheme.colorScheme
    val source = remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()

    SettingsScaffold(tr("Search settings", "সেটিংস খুঁজুন"), onBack) {
        // The field: icon, text, clear. The border thickens and turns green while you type.
        Row(
            Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(cs.surfaceContainer)
                .border(
                    width = if (focused) 2.dp else 1.dp,
                    color = if (focused) cs.primary else cs.outlineVariant,
                    shape = RoundedCornerShape(8.dp),
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.size(52.dp), contentAlignment = Alignment.Center) {
                MsIcon(UiR.drawable.ms_search, null, tint = cs.primary)
            }
            Box(Modifier.weight(1f).padding(vertical = 8.dp)) {
                BasicTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth().focusRequester(focus),
                    singleLine = true,
                    interactionSource = source,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = cs.onSurface),
                    cursorBrush = SolidColor(cs.primary),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { keyboard?.hide() }),
                    decorationBox = { inner ->
                        if (query.isEmpty()) {
                            Text(
                                tr("e.g. vibrate, dark, spelling, ভাষা", "যেমন: ভাইব্রেশন, থিম, বানান, vibrate"),
                                style = MaterialTheme.typography.bodyLarge,
                                color = cs.onSurfaceVariant,
                            )
                        }
                        inner()
                    },
                )
            }
            if (query.isNotEmpty()) {
                IconButton(onClick = { query = "" }) { MsIcon(UiR.drawable.ms_close, tr("Clear", "মুছুন")) }
            }
        }

        Spacer(Modifier.height(16.dp))

        when {
            query.isBlank() -> {
                KgVexonSays(
                    tr(
                        "Type what you are looking for. A similar word, a typo or Bangla in English letters works too.",
                        "যা খুঁজছেন তা লিখুন। কাছাকাছি শব্দ, বানান ভুল বা ইংরেজি হরফে বাংলাও চলবে।",
                    ),
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    tr("Try one of these", "এগুলোর একটা চেষ্টা করুন"),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = cs.primary,
                    modifier = Modifier.padding(start = 4.dp, bottom = 8.dp),
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    searchIdeas().forEach { idea ->
                        Surface(
                            onClick = { query = idea },
                            modifier = Modifier.heightIn(min = 44.dp),
                            shape = RoundedCornerShape(8.dp),
                            color = cs.surfaceContainer,
                            border = BorderStroke(1.dp, cs.outlineVariant),
                        ) {
                            Box(Modifier.padding(horizontal = 16.dp), contentAlignment = Alignment.Center) {
                                Text(idea, style = MaterialTheme.typography.labelLarge, color = cs.onSurface)
                            }
                        }
                    }
                }
            }

            results.isEmpty() -> KgVexonSays(
                tr("Nothing found for “${query.trim()}”. Try another word.", "“${query.trim()}” পাওয়া যায়নি। অন্য শব্দ লিখে দেখুন।"),
            )

            else -> {
                Text(
                    tr("${results.size} found", "${num(results.size)}টি পাওয়া গেছে"),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = cs.primary,
                    modifier = Modifier.padding(start = 4.dp, bottom = 4.dp),
                )
                KgRule()
                Column {
                    results.forEach { e ->
                        val title = if (AppLanguage.bangla) e.bn else e.en
                        val where = if (e.isScreen) tr("Settings page", "সেটিংসের পাতা")
                        else (if (AppLanguage.bangla) e.sectionBn else e.sectionEn)
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clickable(role = Role.Button) {
                                    keyboard?.hide()
                                    onOpen(e.screen)
                                }
                                .heightIn(min = 64.dp)
                                .padding(horizontal = 4.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    where,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = cs.onSurfaceVariant,
                                    maxLines = 1,
                                )
                                Text(
                                    highlighted(title, query),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Normal),
                                    color = cs.onSurface,
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Text("›", style = MaterialTheme.typography.titleLarge, color = cs.primary)
                        }
                        KgRule()
                    }
                }
            }
        }
    }
}
