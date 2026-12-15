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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun PacksScreen(vm: MainViewModel) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("nokshi_packs", Context.MODE_PRIVATE) }
    var emojiSize by remember { mutableStateOf(prefs.getString("emoji_size", "medium") ?: "medium") }
    var fontPack by remember { mutableStateOf(prefs.getString("font_pack", "font-system") ?: "font-system") }
    var smart by remember { mutableStateOf(prefs.getBoolean("smart_suggestions", true)) }
    var query by remember { mutableStateOf("") }
    var installed by remember { mutableStateOf(DownloadablePacks.ALL.filter { PackInstaller.isInstalled(context, it.id) }.map { it.id }.toSet()) }
    var busy by remember { mutableStateOf<String?>(null) }
    var status by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) { withContext(Dispatchers.IO) { PackInstaller.loadInstalled(context) } }
    fun matches(text: String) = query.isBlank() || text.contains(query, ignoreCase = true)
    Column(Modifier.padding(16.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Packs", style = MaterialTheme.typography.headlineSmall)
        OutlinedTextField(query, { query = it }, label = { Text("Search packs") }, modifier = Modifier.fillMaxWidth())
        if (status.isNotEmpty()) Text(status)
        Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp)) {
            Text("Emoji size", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { EmojiSize.entries.forEach { size ->
                if (emojiSize == size.name.lowercase()) Button(onClick = {}) { Text(size.name) }
                else OutlinedButton(onClick = { emojiSize = size.name.lowercase(); prefs.edit().putString("emoji_size", emojiSize).apply() }) { Text(size.name) }
            } }
        } }
        Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Smart suggestions")
                Switch(smart, { smart = it; prefs.edit().putBoolean("smart_suggestions", it).apply() })
            }
        } }
        Text("Downloadable language packs", style = MaterialTheme.typography.titleMedium)
        DownloadablePacks.ALL.filter { matches(it.id) }.forEach { pack ->
            Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp)) {
                Text(pack.id.removePrefix("lang-").replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.titleMedium)
                Text("Version " + pack.version + " packs-v4 SHA-256 verified")
                Spacer(Modifier.height(8.dp))
                if (pack.id in installed) OutlinedButton(enabled = busy == null, onClick = {
                    busy = pack.id
                    scope.launch(Dispatchers.IO) {
                        PackInstaller.remove(context, pack.id)
                        withContext(Dispatchers.Main) { installed = installed - pack.id; busy = null; status = pack.id + " removed" }
                    }
                }) { Text(if (busy == pack.id) "Working" else "Remove") }
                else Button(enabled = busy == null, onClick = {
                    busy = pack.id; status = "Downloading " + pack.id
                    scope.launch(Dispatchers.IO) {
                        try {
                            val count = PackInstaller.install(context, pack)
                            withContext(Dispatchers.Main) { installed = installed + pack.id; busy = null; status = pack.id + " installed: " + count + " words" }
                        } catch (e: Exception) {
                            withContext(Dispatchers.Main) { busy = null; status = "Failed: " + (e.message ?: e.javaClass.simpleName) }
                        }
                    }
                }) { Text(if (busy == pack.id) "Downloading" else "Download") }
            } }
        }
        Text("Bundled packs", style = MaterialTheme.typography.titleMedium)
        (EmojiPacks.ALL + SuggestionPacks.ALL).filter { matches(it.title + it.titleBn) }.forEach { pack ->
            Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp)) {
                Text(pack.title, style = MaterialTheme.typography.titleMedium)
                Text(pack.items.joinToString(" "))
            } }
        }
        Text("Font packs", style = MaterialTheme.typography.titleMedium)
        FontPacks.ALL.filter { matches(it.title) }.forEach { pack ->
            Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp)) {
                Text(pack.title, style = MaterialTheme.typography.titleMedium)
                Text(pack.family)
                if (fontPack == pack.id) Button(onClick = {}) { Text("Active") }
                else OutlinedButton(enabled = busy == null, onClick = { busy = pack.id; status = "Downloading " + pack.title; scope.launch { val ok = FontPackInstaller.downloadAndApply(context, pack.id, pack.title); if (ok) { vm.applyFontPack(pack.title); fontPack = pack.id; prefs.edit().putString("font_pack", pack.id).apply(); status = pack.title + " applied" } else status = "Font download failed"; busy = null } }) { Text(if (busy == pack.id) "Downloading" else "Download & use") }
            } }
        }
        Text("Language packs", style = MaterialTheme.typography.titleMedium)
        LanguagePacks.ALL.filter { matches(it.title + it.titleBn) }.forEach { pack ->
            Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp)) {
                Text(pack.title, style = MaterialTheme.typography.titleMedium)
                Text(pack.layouts.joinToString())
            } }
        }
    }
}
