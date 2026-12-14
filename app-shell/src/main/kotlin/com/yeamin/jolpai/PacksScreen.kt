package com.yeamin.jolpai

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.yeamin.jolpai.core.packs.DownloadablePacks
import com.yeamin.jolpai.core.packs.EmojiPacks
import com.yeamin.jolpai.core.packs.FontPacks
import com.yeamin.jolpai.core.packs.LanguagePacks
import com.yeamin.jolpai.core.packs.SuggestionPacks
import com.yeamin.jolpai.core.smart.EmojiSize

/** v4 packs UI: OTP, language, downloadable, emoji, font, suggestion and smart features. */
@Composable
fun PacksScreen() {
    Column(Modifier.verticalScroll(rememberScrollState()).padding(16.dp)) {
        Text("Packs", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(8.dp))
        Text("OTP: verification codes from messages and clipboard are suggested above the keyboard.")
        Spacer(Modifier.height(16.dp))
        Text("Language packs", style = MaterialTheme.typography.titleMedium)
        LanguagePacks.ALL.forEach { pack ->
            Text(pack.title + " · " + pack.titleBn + " · " + pack.layouts.joinToString(", "))
        }
        Spacer(Modifier.height(16.dp))
        Text("Downloadable language packs", style = MaterialTheme.typography.titleMedium)
        DownloadablePacks.ALL.forEach { pack ->
            Text(pack.packId.removePrefix("lang-").replaceFirstChar { it.uppercase() } + " v" + pack.version)
        }
        Spacer(Modifier.height(16.dp))
        Text("Emoji packs", style = MaterialTheme.typography.titleMedium)
        Text("Emoji size: " + EmojiSize.entries.joinToString(", ") { it.id })
        EmojiPacks.ALL.forEach { pack ->
            Text(pack.title + " · " + pack.titleBn)
            Text(pack.items.joinToString(" "))
        }
        Spacer(Modifier.height(16.dp))
        Text("Font packs", style = MaterialTheme.typography.titleMedium)
        Text("Custom font: ttf, otf and ttc files are supported.")
        FontPacks.ALL.forEach { pack ->
            Text(pack.title + " (" + pack.scripts.joinToString(", ") + ")")
        }
        Spacer(Modifier.height(16.dp))
        Text("Suggestion packs", style = MaterialTheme.typography.titleMedium)
        SuggestionPacks.ALL.forEach { pack ->
            Text(pack.title + " · " + pack.titleBn)
            Text(pack.items.joinToString(" · "))
        }
        Spacer(Modifier.height(16.dp))
        Text("Smart typing", style = MaterialTheme.typography.titleMedium)
        Text("Spelling suggestions, prefix matching, smart ranking and smart punctuation.")
    }
}
