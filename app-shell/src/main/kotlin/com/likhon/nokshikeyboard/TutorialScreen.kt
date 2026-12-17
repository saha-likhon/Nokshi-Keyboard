package com.likhon.nokshikeyboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

/**
 * "কীভাবে ব্যবহার করবেন" — the in-app how-to-use tutorial, in plain simple Bengali for a
 * brand-new user who has never used a keyboard app before. Five numbered steps on one red dashed
 * thread, each with a short title, one plain line, and a quiet "do it" link. The only red button is
 * the final "বুঝেছি". Shown once on first run after setup; also reachable from the home screen.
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
        Spacer(Modifier.height(16.dp))

        // One Column, so the 8 dp page spacing never breaks the thread between steps.
        Column(Modifier.fillMaxWidth()) {
            TutorialStep(
                number = 1,
                title = tr("Turn on the keyboard", "কিবোর্ড চালু করুন"),
                detail = tr(
                    "Settings → System → Languages → On-screen keyboard → turn on “Nokshi Keyboard”. Android shows a warning; your typing stays on your phone.",
                    "সেটিংস → সিস্টেম → ভাষা → অন-স্ক্রিন কিবোর্ড → “নকশী কিবোর্ড” চালু করুন। অ্যান্ড্রয়েড একটা সতর্কবার্তা দেখাবে; আপনার লেখা আপনার ফোনেই থাকবে।",
                ),
                done = setup.enabled,
                actionLabel = tr("Open keyboard list", "কিবোর্ডের তালিকা খুলুন"),
                onAction = onOpenKeyboardSettings,
            )
            TutorialStep(
                number = 2,
                title = tr("Choose Nokshi Keyboard", "নকশী কিবোর্ড বেছে নিন"),
                detail = tr(
                    "Pick “Nokshi Keyboard” as your default keyboard in the chooser that appears.",
                    "যে তালিকাটি আসবে, সেখানে “নকশী কিবোর্ড”-কে ডিফল্ট কিবোর্ড হিসেবে বেছে নিন।",
                ),
                done = setup.selected,
                actionLabel = tr("Choose keyboard", "কিবোর্ড বেছে নিন"),
                onAction = onPickKeyboard,
                enabled = setup.enabled,
            )
            TutorialStep(
                number = 3,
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
                title = tr("Emoji, GIFs and clipboard", "ইমোজি, GIF ও ক্লিপবোর্ড"),
                detail = tr(
                    "Tap the icons in the bar above the keys for emoji, GIFs, stickers and your copied text.",
                    "কী-গুলোর ওপরের বারের আইকনে চাপুন — ইমোজি, GIF, স্টিকার আর কপি করা লেখা সব ওখানেই পাবেন।",
                ),
                done = false,
                actionLabel = tr("See emoji", "ইমোজি দেখুন"),
                onAction = { onOpen(Destination.MEDIA) },
                last = true,
            )
        }

        // Where the rest lives, in one line.
        StitchDivider(Modifier.padding(top = 24.dp, bottom = 12.dp))
        Text(
            tr(
                "Themes, size, sounds and everything else live on the home page — tap a card to open it.",
                "থিম, সাইজ, শব্দ আর বাকি সবকিছু মূল পাতায় আছে — কার্ডে চাপলেই খুলবে।",
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 4.dp),
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
                .heightIn(min = NokshiSize.touch)
                .toggleable(
                    value = dontShowAgain,
                    role = Role.Checkbox,
                    onValueChange = { dontShowAgain = it; onToggleDontShow(it) },
                ),
        ) {
            Checkbox(checked = dontShowAgain, onCheckedChange = null, modifier = Modifier.padding(start = 4.dp))
            Spacer(Modifier.width(12.dp))
            Text(
                tr("Don't show again", "আর দেখাবেন না"),
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f),
            )
        }
        PrimaryActionButton(tr("Got it", "বুঝেছি"), { onClose(dontShowAgain) })
        Spacer(Modifier.height(8.dp))
    }
}

/**
 * One numbered tutorial step on the red dashed thread: a 32 dp marker (a leaf-green tick once the
 * step is done), the title, one plain line, and a quiet link that does the step.
 */
@Composable
private fun TutorialStep(
    number: Int,
    title: String,
    detail: String,
    done: Boolean,
    actionLabel: String,
    onAction: () -> Unit,
    enabled: Boolean = true,
    last: Boolean = false,
) {
    val n = MaterialTheme.nokshi
    Row(
        Modifier
            .fillMaxWidth()
            .then(if (last) Modifier else Modifier.threadDown(n.thread.copy(alpha = 0.6f)))
            .padding(bottom = if (last) 0.dp else 20.dp),
        verticalAlignment = Alignment.Top,
    ) {
        StepMarker(number, if (done) StepState.DONE else StepState.CURRENT)
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.heightIn(min = 32.dp).padding(top = 2.dp),
            )
            Text(detail, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            // TextButton keeps 12 dp of inner padding: pull it back so the link lines up with the text.
            QuietButton("$actionLabel ›", onAction, Modifier.offset(x = (-12).dp), enabled = enabled)
        }
    }
}
