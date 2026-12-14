package com.yeamin.jolpai

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.yeamin.jolpai.core.packs.DownloadablePacks
import com.yeamin.jolpai.core.packs.EmojiPacks
import com.yeamin.jolpai.core.packs.FontPacks
import com.yeamin.jolpai.core.packs.LanguagePacks
import com.yeamin.jolpai.core.packs.SuggestionPacks
import com.yeamin.jolpai.core.smart.EmojiSize

/** v4 packs: searchable cards, persisted emoji size, font pack, smart toggle and install state. */
@Composable
fun PacksScreen() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("nokshi_packs", Context.MODE_PRIVATE) }
    var emojiSize by remember { mutableStateOf(prefs.getString("emoji_size", "medium") ?: "medium") }
    var fontPack by remember { mutableStateOf(prefs.getString("font_pack", "font-system") ?: "font-system") }
    var smart by remember { mutableStateOf(prefs.getBoolean("smart_typing", true)) }
    var installed by remember { mutableStateOf(prefs.getStringSet("installed_packs", emptySet()) ?: emptySet()) }
    var query by remember { mutableStateOf("") }
    val q = query.trim().lowercase()
    fun match(vararg values: String) = q.isEmpty() || values.any { it.lowercase().contains(q) }
    Column(Modifier.verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Packs", style = MaterialTheme.typography.headlineSmall)
        Text("Language, emoji, font and suggestion packs. Free, offline, no ads.", style = MaterialTheme.typography.bodyMedium)
        OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth(), label = { Text("Search packs") }, singleLine = true)
        Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp)) {
            Text("OTP", style = MaterialTheme.typography.titleMedium)
            Text("Verification codes from messages and clipboard are suggested above the keyboard. Normal pasted text is never shortened to a number.")
        } }
        Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Language packs", style = MaterialTheme.typography.titleMedium)
            LanguagePacks.ALL.filter { match(it.title, it.titleBn) }.forEach { pack ->
                Text(pack.title + " · " + pack.titleBn + " · " + pack.layouts.joinToString(", "))
            }
        } }
        Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Downloadable language packs", style = MaterialTheme.typography.titleMedium)
            DownloadablePacks.ALL.filter { match(it.packId) }.forEach { pack ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(pack.packId.removePrefix("lang-").replaceFirstChar { it.uppercase() } + " v" + pack.version)
                    if (pack.packId in installed) {
                        OutlinedButton(onClick = { installed = installed - pack.packId; prefs.edit().putStringSet("installed_packs", installed).apply() }) { Text("Remove") }
                    } else {
                        Button(onClick = { installed = installed + pack.packId; prefs.edit().putStringSet("installed_packs", installed).apply() }) { Text("Install") }
                    }
                }
            }
        } }
        Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Emoji packs", style = MaterialTheme.typography.titleMedium)
            EmojiPacks.ALL.filter { match(it.title, it.titleBn) }.forEach { pack -> Text(pack.title + " · " + pack.titleBn + "  " + pack.items.joinToString(" ")) }
            Spacer(Modifier.height(4.dp))
            Text("Emoji size", style = MaterialTheme.typography.titleSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                EmojiSize.entries.forEach { size ->
                    if (emojiSize == size.id) Button(onClick = {}) { Text(size.id) }
                    else OutlinedButton(onClick = { emojiSize = size.id; prefs.edit().putString("emoji_size", size.id).apply() }) { Text(size.id) }
                }
            }
        } }
        Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Font packs", style = MaterialTheme.typography.titleMedium)
            FontPacks.ALL.filter { match(it.title, it.titleBn) }.forEach { pack ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(pack.title + " · " + pack.titleBn)
                    if (fontPack == pack.id) Button(onClick = {}) { Text("Selected") }
                    else OutlinedButton(onClick = { fontPack = pack.id; prefs.edit().putString("font_pack", pack.id).apply() }) { Text("Select") }
                }
            }
            Text("Custom font: add a .ttf, .otf or .ttc file from font settings.")
        } }
        Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Suggestion packs", style = MaterialTheme.typography.titleMedium)
            SuggestionPacks.ALL.filter { match(it.title, it.titleBn) }.forEach { pack -> Text(pack.title + " · " + pack.titleBn + " · " + pack.items.take(8).joinToString(", ")) }
        } }
        Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Smart typing", style = MaterialTheme.typography.titleMedium)
                Switch(smart, { smart = it; prefs.edit().putBoolean("smart_typing", it).apply() })
            }
            Text("Spelling, prefix matching, smart ranking and smart punctuation.")
        } }
    }
}
