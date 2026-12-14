package com.yeamin.jolpai

import android.content.Context
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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

/** v4 packs UI with persisted emoji size, font pack, smart toggles and pack install state. */
@Composable
fun PacksScreen() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("nokshi_packs", Context.MODE_PRIVATE) }
    var emojiSize by remember { mutableStateOf(prefs.getString("emoji_size", "medium") ?: "medium") }
    var fontPack by remember { mutableStateOf(prefs.getString("font_pack", "font-system") ?: "font-system") }
    var smart by remember { mutableStateOf(prefs.getBoolean("smart_typing", true)) }
    var installed by remember { mutableStateOf(prefs.getStringSet("installed_packs", emptySet()) ?: emptySet()) }
    Column(Modifier.verticalScroll(rememberScrollState()).padding(16.dp)) {
        Text("Packs", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(8.dp))
        Text("OTP: verification codes from messages and clipboard are suggested above the keyboard.")
        Spacer(Modifier.height(16.dp))
        Text("Language packs", style = MaterialTheme.typography.titleMedium)
        LanguagePacks.ALL.forEach { pack -> Text(pack.title + " · " + pack.titleBn + " · " + pack.layouts.joinToString(", ")) }
        Spacer(Modifier.height(16.dp))
        Text("Downloadable language packs", style = MaterialTheme.typography.titleMedium)
        DownloadablePacks.ALL.forEach { pack ->
            Row {
                Text(pack.packId.removePrefix("lang-").replaceFirstChar { it.uppercase() } + " v" + pack.version)
                if (pack.packId in installed) {
                    OutlinedButton(onClick = { installed = installed - pack.packId; prefs.edit().putStringSet("installed_packs", installed).apply() }) { Text("Remove") }
                } else {
                    Button(onClick = { installed = installed + pack.packId; prefs.edit().putStringSet("installed_packs", installed).apply() }) { Text("Install") }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        Text("Emoji size", style = MaterialTheme.typography.titleMedium)
        Row {
            EmojiSize.entries.forEach { size ->
                if (size.id == emojiSize) Button(onClick = {}) { Text(size.id) }
                else OutlinedButton(onClick = { emojiSize = size.id; prefs.edit().putString("emoji_size", size.id).apply() }) { Text(size.id) }
            }
        }
        EmojiPacks.ALL.forEach { pack -> Text(pack.title + " · " + pack.titleBn); Text(pack.items.joinToString(" ")) }
        Spacer(Modifier.height(16.dp))
        Text("Font packs", style = MaterialTheme.typography.titleMedium)
        Text("Custom font: ttf, otf and ttc files are supported.")
        FontPacks.ALL.forEach { pack ->
            Row {
                Text(pack.title + " (" + pack.scripts.joinToString(", ") + ")")
                if (pack.id == fontPack) Button(onClick = {}) { Text("Selected") }
                else OutlinedButton(onClick = { fontPack = pack.id; prefs.edit().putString("font_pack", pack.id).apply() }) { Text("Select") }
            }
        }
        Spacer(Modifier.height(16.dp))
        Text("Suggestion packs", style = MaterialTheme.typography.titleMedium)
        SuggestionPacks.ALL.forEach { pack -> Text(pack.title + " · " + pack.titleBn); Text(pack.items.joinToString(" · ")) }
        Spacer(Modifier.height(16.dp))
        Text("Smart typing", style = MaterialTheme.typography.titleMedium)
        Row {
            Text("Spelling, prefix matching, smart ranking and punctuation")
            Switch(checked = smart, onCheckedChange = { smart = it; prefs.edit().putBoolean("smart_typing", it).apply() })
        }
    }
}
