package com.yeamin.jolpai

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.yeamin.jolpai.ui.R as UiR

/**
 * "কীভাবে ব্যবহার করবেন" — the in-app how-to-use tutorial, in plain simple Bengali for a
 * brand-new user who has never used a keyboard app before. Five numbered steps, each with
 * an icon, a big readable title, one short line, and a button that does that step.
 * Shown once on first run after setup; also reachable from the home screen any time.
 * Nothing here leaves the app — no external link.
 */
@Composable
fun TutorialScreen(
    setup: SetupStatus,
    onOpenKeyboardSettings: () -> Unit,
    onPickKeyboard: () -> Unit,
    onOpen: (Destination) -> Unit,
    onToggleDontShow: (Boolean) -> Unit,
    onClose: (dontShowAgain: Boolean) -> Unit,
) {
    // Ticked by default: closing the tutorial means "don't show it again" unless unticked.
    var dontShowAgain by rememberSaveable { mutableStateOf(true) }
    // Any way out (button or back arrow) closes with the checkbox's current value.
    SettingsScaffold(tr("How to use", "কীভাবে ব্যবহার করবেন"), { onClose(dontShowAgain) }) {
        Text(
            tr(
                "New here? Follow these five steps — it takes a minute.",
                "নতুন ব্যবহারকারী? এই পাঁচটি ধাপ দেখুন — এক মিনিটেই হয়ে যাবে।",
            ),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 8.dp),
        )
        Spacer(Modifier.height(8.dp))
        // VEXON, the ghost guide, introduces the tutorial.
        VexonGuide(
            tr(
                "Hi, I'm VEXON! Five quick steps, and your keyboard will be ready.",
                "আমি ভেক্সন! পাঁচটা ছোট ধাপ দেখে নিন — কিবোর্ড এক মিনিটেই তৈরি হয়ে যাবে।",
            ),
        )
        Spacer(Modifier.height(8.dp))

        TutorialStep(
            number = 1,
            icon = UiR.drawable.ms_keyboard,
            title = tr("Turn on the keyboard", "কিবোর্ড চালু করুন"),
            detail = tr(
                "Settings → System → Languages → On-screen keyboard → turn on “Nokshi Keyboard”. Android shows a warning; your typing stays on your phone.",
                "সেটিংস → সিস্টেম → ভাষা → অন-স্ক্রিন কিবোর্ড → “নকশী কিবোর্ড” চালু করুন। অ্যান্ড্রয়েড একটা সতর্কবার্তা দেখাবে; আপনার লেখা আপনার ফোনেই থাকবে।",
            ),
            done = setup.enabled,
            actionLabel = tr("Open keyboard list", "কীবোর্ডের তালিকা খুলুন"),
            onAction = onOpenKeyboardSettings,
        )
        TutorialStep(
            number = 2,
            icon = UiR.drawable.ms_check_circle_fill,
            title = tr("Choose Nokshi Keyboard", "নকশী কিবোর্ড বেছে নিন"),
            detail = tr(
                "Pick “Nokshi Keyboard” as your default keyboard in the chooser that appears.",
                "যে তালিকাটি আসবে, সেখানে “নকশী কিবোর্ড”-কে ডিফল্ট কিবোর্ড হিসেবে বেছে নিন।",
            ),
            done = setup.selected,
            actionLabel = tr("Choose keyboard", "কীবোর্ড বেছে নিন"),
            onAction = onPickKeyboard,
            enabled = setup.enabled,
        )
        TutorialStep(
            number = 3,
            icon = UiR.drawable.ms_language,
            title = tr("Pick a language and layout", "ভাষা ও লেআউট বেছে নিন"),
            detail = tr(
                "জাতীয়, Avro, প্রভাত, বাংলা (বাংলাদেশ), সংস্কৃত or English. While typing, tap the arrow or globe key beside the space bar to switch.",
                "জাতীয়, Avro, প্রভাত, বাংলা (বাংলাদেশ), সংস্কৃত বা English — যেটা দিয়ে লিখতে ভালো লাগে। লেখার সময় স্পেসবারের পাশের তীর বা গ্লোব চিহ্ন চেপে বদলানো যায়।",
            ),
            done = false,
            actionLabel = tr("Choose layout", "লেআউট বেছে নিন"),
            onAction = { onOpen(Destination.LANGUAGES) },
        )
        TutorialStep(
            number = 4,
            icon = UiR.drawable.ms_text_fields,
            title = tr("Try writing Bangla", "বাংলা লিখে দেখুন"),
            detail = tr(
                "Avro: type in English letters — ami becomes আমি. জাতীয়: the Bangla letters are on the keys; hold a key for the small letter in its corner.",
                "Avro: ইংরেজি অক্ষরে লিখুন — ami লিখলেই আমি আসে। জাতীয়: কী-তে বাংলা অক্ষর আছে; উপরের ছোট অক্ষরটির জন্য কী চেপে ধরুন।",
            ),
            done = false,
            actionLabel = tr("Try typing", "লিখে দেখুন"),
            onAction = { onOpen(Destination.TEST_FIELDS) },
        )
        TutorialStep(
            number = 5,
            icon = UiR.drawable.ms_add_reaction,
            title = tr("Emoji, GIFs and clipboard", "ইমোজি, GIF ও ক্লিপবোর্ড"),
            detail = tr(
                "Tap the icons in the bar above the keys for emoji, GIFs, stickers and your copied text.",
                "কী-গুলোর ওপরের বারের আইকনে চাপুন — ইমোজি, GIF, স্টিকার আর কপি করা লেখা সব ওখানেই পাবেন।",
            ),
            done = false,
            actionLabel = tr("See emoji", "ইমোজি দেখুন"),
            onAction = { onOpen(Destination.MEDIA) },
        )

        // Where the rest lives, in one line.
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.tertiaryContainer,
            contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                tr(
                    "Themes, size, sounds and everything else live on the home page — tap a card to open it.",
                    "থিম, সাইজ, শব্দ আর বাকি সবকিছু মূল পাতায় আছে — কার্ডে চাপলেই খুলবে।",
                ),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(16.dp),
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
        ) {
            Checkbox(
                checked = dontShowAgain,
                onCheckedChange = { dontShowAgain = it; onToggleDontShow(it) },
            )
            Text(
                tr("Don't show again", "আর দেখাবেন না"),
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f),
            )
        }
        Button(
            onClick = { onClose(dontShowAgain) },
            modifier = Modifier.fillMaxWidth().height(56.dp),
        ) {
            Text(tr("Got it", "বুঝেছি"), style = MaterialTheme.typography.titleMedium)
        }
        Spacer(Modifier.height(8.dp))
    }
}

/** One numbered tutorial step: big number in a deep-green circle, icon, title, detail, button. */
@Composable
private fun TutorialStep(
    number: Int,
    @DrawableRes icon: Int,
    title: String,
    detail: String,
    done: Boolean,
    actionLabel: String,
    onAction: () -> Unit,
    enabled: Boolean = true,
) {
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(40.dp),
                ) {
                    Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                        if (done) {
                            MsIcon(
                                UiR.drawable.ms_check,
                                tr("Done", "হয়ে গেছে"),
                                Modifier.size(22.dp),
                                MaterialTheme.colorScheme.onPrimary,
                            )
                        } else {
                            Text(
                                num(number),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                    }
                }
                Spacer(Modifier.width(14.dp))
                Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                IconBadge(icon, size = 44)
            }
            Text(detail, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            OutlinedButton(onClick = onAction, enabled = enabled) { Text(actionLabel) }
        }
    }
}
