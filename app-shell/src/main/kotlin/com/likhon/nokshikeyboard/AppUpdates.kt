package com.likhon.nokshikeyboard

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
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

/** Nokshi Keyboard's developer contact and public repo. In-app update checks ask GitHub's
 *  releases API ([AppUpdates.lookupLatest]); a new version is announced with a notification
 *  and an update card, and installs inside the app ([AppUpdater]) — no uninstall. */
object NokshiLinks {
    const val DEVELOPER_NAME = "Rakesh Saha Likhon"
    const val DEVELOPER_EMAIL = "sahalikhon.official@gmail.com"
    const val REPO = "https://github.com/saha-likhon/Nokshi-Keyboard"
    const val RELEASES = "https://github.com/saha-likhon/Nokshi-Keyboard/releases"
    const val LATEST_RELEASE = "https://github.com/saha-likhon/Nokshi-Keyboard/releases/latest"
    const val NEW_ISSUE = "https://github.com/saha-likhon/Nokshi-Keyboard/issues/new"
    const val LATEST_RELEASE_API = "https://api.github.com/repos/saha-likhon/Nokshi-Keyboard/releases/latest"; const val FACEBOOK_PAGE = "https://www.facebook.com/profile.php?id=61597336420119"; const val FACEBOOK_GROUP = "https://www.facebook.com/groups/3657172294461142"; const val TELEGRAM = "https://t.me/nokshikeyboard"; const val WEBSITE = "https://getnokshi.asf.run/"
    /** Voluntary support page (bKash Send Money by QR only; no number is printed anywhere). */
    const val SUPPORT = "https://getyoink.asf.run/support"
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
            "4.0.5", "19 Dec 2026",
            listOf(
                "নতুন ১০টা collected থিম আলাদা Collected সেকশনে, creditসহ: Victory 71, Pocket Capsule, FontBD, Bidroho, Cyber Neon 3D, Retro 8bit, Avocado, Mocha Latte, Pastel Macaron (Collected from Borno Keyboard) আর Orbit (Orbit Theme collected from Orbit Board); মোট থিম ১৬০টাই থাকছে",
                "10 new collected themes in their own Collected section, with credits: Victory 71, Pocket Capsule, FontBD, Bidroho, Cyber Neon 3D, Retro 8bit, Avocado, Mocha Latte and Pastel Macaron (Collected from Borno Keyboard), and Orbit (Orbit Theme collected from Orbit Board); still 160 themes in total",
                "বিল্ট-ইন GIF ঠিক করা হয়েছে: অ্যাপের ভিতরেই চলবে, আলাদা key বা সেটআপ লাগবে না",
                "Built-in GIFs fixed: they work inside the app, with no key or setup needed",
                "পাসওয়ার্ড জেনারেটর: ক্লিপবোর্ডের কোণা থেকে শক্ত পাসওয়ার্ড বানিয়ে কপি করা যাবে (চালু করলে দেখা যাবে)",
                "Password generator: make and copy a strong password from the clipboard corner (shown when turned on)",
                "অতিরিক্ত স্পেস সরানো: লেখার বাড়তি স্পেস একবারে পরিষ্কার করা যাবে (ডিফল্টে বন্ধ)",
                "Remove extra spaces: clean up the extra spaces in your text at once (off by default)",
                "নম্বর ও বুলেট লিস্ট: লাইনগুলোকে নম্বর দেওয়া বা বুলেট লিস্ট বানানো যাবে (ডিফল্টে বন্ধ)",
                "Number and bullet lists: turn lines into a numbered or bulleted list (off by default)",
                "গণিত ও মুদ্রার চিহ্নের প্যাড: সেটিংস থেকে চালু করলে গণিতের চিহ্ন আর মুদ্রার চিহ্ন সহজে লেখা যাবে (ডিফল্টে বন্ধ)",
                "Math and currency symbol pads: turn them on in Settings to type math symbols and currency signs easily (off by default)",
                "ভগ্নাংশ সহায়ক: ভগ্নাংশ ঠিকভাবে লিখতে সাহায্য করবে (ডিফল্টে বন্ধ)",
                "Fraction helper: helps you write fractions properly (off by default)",
                "পাসওয়ার্ড শক্তি পরীক্ষক: পাসওয়ার্ড কতটা শক্ত, তা দেখে নেওয়া যাবে (ডিফল্টে বন্ধ)",
                "Password strength checker: see how strong a password is (off by default)",
                "নতুন অপশনগুলোর পাশে সেটিংসে বাংলায় কাজের বিবরণ দেওয়া আছে",
                "The new options have an explanation in Bangla beside them in Settings",
                "ভেরিফিকেশন কোডের ঘরে সংখ্যা এখন ঠিকমতো বসবে: WhatsApp, Gmail-এর মতো কোডের ঘরে সব লেআউটেই সংখ্যা সরাসরি ইংরেজি সংখ্যায় যাবে",
                "Digits now land properly in verification-code boxes: in code boxes like WhatsApp's and Gmail's, digits go in directly as English digits in every layout",
            ),
        ),
        ChangelogRelease(
            "4.0.4", "17 Dec 2026",
            listOf(
                "প্যাক পেজ গোছানো হয়েছে: প্যাকগুলো এখন পরিষ্কারভাবে ভাগ করে সাজানো",
                "Packs page tidied: packs are now neatly grouped",
                "টাইপ শুরুর আগে আর সাজেশন আসবে না: লেখা শুরু না করা পর্যন্ত সাজেশনের জায়গা খালি থাকবে",
                "No suggestions before you type: the suggestion strip stays empty until you start typing",
                "অ্যাপের ভিতরেই সাপোর্ট অপশন: চাইলে bKash Send Money-এর QR দিয়ে নকশী কিবোর্ডের পাশে থাকতে পারবেন (শুধু QR, কোনো নম্বর ছাপা নয়)",
                "Support option inside the app: if you wish, you can support Nokshi Keyboard with a bKash Send Money QR (QR only, no number printed)",
                "কী-এর কোণার ছোট চিহ্ন এখন ইচ্ছেমতো: ডিফল্টে বন্ধ, চাইলে চালু করা যাবে; চিহ্ন বন্ধ থাকলে C/X/V/A লং-প্রেস শর্টকাট চালু থাকে, আর চিহ্ন চালু করলে শর্টকাট বন্ধ হয়ে যায়",
                "Corner symbols on keys are now optional: off by default, turn them on if you like; with symbols off the C/X/V/A long-press shortcuts stay on, and turning symbols on turns the shortcuts off",
                "গ্লোব কী সিস্টেম কিবোর্ড বদলানোর কাজে রাখলেও Classic কী-লুকে স্পেস বারে সোয়াইপ করলে নকশী কিবোর্ডের ভিতরেই লেআউট বদলাবে; অন্য কিবোর্ডে যাওয়া যাবে শুধু গ্লোব বোতামে",
                "Even when the globe key is set to switch the system keyboard, swiping on the space bar in the Classic key look still switches layout inside Nokshi; only the globe button changes to another keyboard",
                "‘নতুন কী আছে’ হালনাগাদ: ৪.০.১ থেকে ৪.০.৪ পর্যন্ত প্রতিটি ভার্সনের পরিবর্তন এখন এখানেই দেখা যাবে",
                "\u201cWhat's new\u201d updated: the changes in every version from 4.0.1 to 4.0.4 are now listed here",
                "রিচার্জ বা ব্যাংকিংয়ের টাকার ঘরে সংখ্যা এখন ঠিকমতো লেখা যাবে: সংখ্যা, ফোন ও তারিখের ঘরে ডিজিট সরাসরি ইংরেজি সংখ্যায় বসবে",
                "Digits now type properly in recharge and banking amount fields: in number, phone and date fields digits go in directly as English digits",
            ),
        ),
        ChangelogRelease(
            "4.0.3", "15 Dec 2026",
            listOf(
                "কারসর প্যাডের অপশন, গ্লোব কী দিয়ে সিস্টেম কিবোর্ড বদলানোর অপশন, আর ভাষার সেটিংসে ভাষার ক্রম বদলানো",
                "Cursor pad option, a globe key option to switch the system keyboard, and language order reordering in Languages settings",
                "অ্যাপ আপডেটের নোটিফিকেশন আবার এলে আর নতুন করে শব্দ/সতর্কতা হবে না",
                "The app update notification no longer re-alerts when it is posted again",
                "ইমোজি ফন্ট আপডেটের কাজ ঠিক করা হয়েছে: ফন্ট না বদলালে অযথা ডুপ্লিকেট আপডেট হবে না",
                "Emoji font update workflow fixed: no duplicate update commits when the bundled emoji font is unchanged",
            ),
        ),
        ChangelogRelease(
            "4.0.2", "15 Dec 2026",
            listOf(
                "আসল ডাউনলোডযোগ্য ভাষা প্যাক: নেপালি, চাকমা, সিলেটি, জার্মান, স্প্যানিশ, পর্তুগিজ, চীনা ও জাপানি",
                "Real downloadable language packs: Nepali, Chakma, Sylheti, German, Spanish, Portuguese, Chinese and Japanese",
                "প্যাক পেজ থেকে প্যাক ডাউনলোড, যাচাই (SHA-256) ও মুছে ফেলা যাবে; ইনস্টল করা প্যাকের শব্দ সাজেশনে যোগ হবে",
                "The Packs screen downloads, verifies (SHA-256), unzips and removes packs; installed pack words join suggestions",
                "বিল্ট-ইন ইমোজি ফন্ট হালনাগাদ: Noto Color Emoji (Emoji 18)",
                "Bundled emoji font updated: Noto Color Emoji (Emoji 18)",
            ),
        ),
        ChangelogRelease(
            "4.0.1", "14 Dec 2026",
            listOf(
                "প্যাকের নতুন ডিজাইন: ভাষা, ডাউনলোডযোগ্য, ইমোজি, ফন্ট ও সাজেশন প্যাকের খোঁজা যায় এমন কার্ড",
                "Packs redesigned: searchable cards for language, downloadable, emoji, font and suggestion packs",
                "ল্যাগ ঠিক করা হয়েছে: সাজেশনের শব্দ ক্যাশে থাকে, প্রতি কী-চাপে অযথা কাজ কমেছে",
                "Lag fixed: suggestion words are cached and short prefix/spelling work is skipped per keystroke",
                "ক্লিপবোর্ড থেকে সাধারণ লেখা পেস্ট করলে আর সংখ্যায় ছোট হয়ে যাবে না; OTP পেস্ট শুধু যাচাইয়ের শব্দ থাকলেই হবে",
                "Normal clipboard paste is no longer shortened to a number; OTP paste only happens with verification keywords",
                "ওয়েবসাইটের SEO হালনাগাদ করা হয়েছে",
                "Website SEO updated",
            ),
        ),
    ) + listOf(ChangelogRelease("4.0.0", "14 Dec 2026", listOf("Twelve layouts: Bornokromik, Jatiya 2018, Arabic Harakat, Hindi, Urdu", "Packs in Settings: OTP, emoji, font, language and downloadable packs", "Community links in About: Facebook Page, Group, Telegram, website", "Update check, download and notification"))) + listOf(
        ChangelogRelease(
            "3.0.0", "13 Dec 2026",
            listOf(
                "নতুন ক-বোর্ড আইকন: ক্রিম বোর্ডে লাল ক",
                "New Ko Board icon: a red ক on a cream board",
                "বিল্ট-ইন GIF: ইমোজি প্যানেল থেকে সরাসরি GIF খুঁজুন ও পাঠান, কোনো সেটআপ ছাড়াই (Powered by KLIPY)",
                "Built-in GIFs: search and send GIFs from the emoji panel, no setup needed (Powered by KLIPY)",
                "বাছাই করা ১৬০টি থিম (আগে ২২৩টি): BLACK, নকশী কাঁথা, শীত, প্যালেস্টাইন ও উৎসবের থিম থাকছেই",
                "160 curated themes (was 223): BLACK, Nokshi Kantha, winter, Palestine and festival themes stay",
                "কিবোর্ড সাইজ এখন ১৮০% পর্যন্ত, পোর্ট্রেট ও ল্যান্ডস্কেপ দুটোতেই",
                "Keyboard size now up to 180%, portrait and landscape",
                "ইমোজি, ক্লিপবোর্ড আর এডিটিং প্যানেলে ব্যাক বোতাম",
                "Back button in the emoji, clipboard and editing panels",
                "দ্রুত টাইপিং, ওয়েব ও ইমেইল বাক্সে ভালো সাজেশন, ফোনের টাচ ফিডব্যাক বন্ধ থাকলেও ভাইব্রেশন চলবে",
                "Faster typing, better suggestions in web and email boxes, vibration works even when phone touch feedback is off",
                "নতুন শেয়ার মেসেজ, ইংরেজি ও বাংলায়",
                "New share message in English and Bengali",
            ),
        ),
        ChangelogRelease(
            "2.2.0", "12 Dec 2026",
            listOf(
                "প্যালেস্টাইন পতাকা থিম: কী-র পেছনে পতাকাটাই — কালো, সাদা, সবুজ ডোরা আর বাঁ দিক থেকে লাল ত্রিভুজ; কী হালকা সাদা, অক্ষর পরিষ্কার পড়া যায়",
                "Palestine flag theme: the flag itself behind the keys — black, white and green bands with the red triangle from the left; pale keys, letters stay clear",
                "নিজের ছবি ব্যাকগ্রাউন্ড: থিম পেজ থেকে গ্যালারির ছবি কিবোর্ডের পেছনে বসান, গাঢ় করা, কী-এর ঘনত্ব আর ঝাপসা কাচের কন্ট্রোলসহ",
                "Your photo background: put a gallery photo behind the keys from the Themes page, with darken, key opacity and frosted blur controls",
                "বাংলা ক্যালিগ্রাফি ফন্ট প্যাক: কী ফন্টে Anek Bangla ও Noto Sans Bengali যোগ হয়েছে (OFL ফন্ট)",
                "Bengali calligraphy font pack: Anek Bangla and Noto Sans Bengali added to key fonts (OFL fonts)",
                "নামাজের সময় নোটিফিকেশন (ডিফল্টে বন্ধ): সেটিংস থেকে চালু করলে ফজর, যোহর, আসর, মাগরিব ও এশার সময় নোটিফিকেশন আসবে; সময় ফোনেই হিসাব হয়, শহর বেছে নেওয়া যায়",
                "Prayer-time notifications (off by default): turn on in Settings for Fajr, Dhuhr, Asr, Maghrib and Isha notifications; times are calculated on the phone, city selectable",
                "রঙিন ব্লক থিম: কালো পটভূমিতে লাল, নীল, হলুদ আর ক্রিম ব্লকের কী — প্রতি কী-র নিজের রং, লাতিন অক্ষরে পিক্সেল ফন্ট",
                "Color Block theme: red, blue, mustard and cream block keys on black — every key its own colour, pixel font for Latin letters",
                "নিজের ইমোজি ফন্ট: সেটিংস থেকে নিজের .ttf ইমোজি ফন্ট ফাইল যোগ করুন, ইমোজি প্যানেলে সেটাই দেখাবে; সরালে ডিফল্ট ফিরে আসবে",
                "Your own emoji font: add your own .ttf emoji font file in Settings and the emoji panel uses it; remove it to go back to the default",
                "ইমোজি প্যানেল পরিষ্কার: শুধু Emoji, GIF, Stickers আর Kaomoji ট্যাব",
                "Cleaner emoji panel: just Emoji, GIFs, Stickers and Kaomoji tabs",
            ),
        ),
        ChangelogRelease(
            "2.1.0", "12 Dec 2026",
            listOf(
                "নতুন কাগজ-ধাঁচের অ্যাপ ডিজাইন: উষ্ণ কাগজের পটভূমি, কালির লেখা, কীক্যাপ-স্টাইল বোতাম, আর ভেক্সন এখন স্পিচ বাবলে পথ দেখায় — হোম, সেটিংস, টিউটোরিয়ালসহ সব স্ক্রিনে, লাইট ও ডার্ক দুটোতেই",
                "New paper-style app design: warm paper surfaces, ink text, keycap-style buttons, and VEXON guiding you in speech bubbles — across Home, Settings, Tutorial and more, in light and dark",
                "ইমোজি প্যানেল পুরোনো Android-এও ঠিকমতো দেখা যাবে: ফাঁকা বা কালো গ্রিডের বদলে ফোনের নিজের ইমোজি ফন্টে সব ইমোজি দেখাবে",
                "Emoji panel fixed on older Android too: every emoji now shows with your phone's own emoji font instead of a blank or black grid",
                "শীত এসেছে: ৪টি শীতের থিম (শীতের সকাল, কুয়াশা, শীতের রাত, পিঠা-পুলি), ইমোজি প্যানেলে নিজস্ব শীতের স্টিকার ট্যাব, কিবোর্ডে তুষারপাতের অপশন (থিম পেজে, ডিফল্টে বন্ধ), শীতের শুভেচ্ছার স্নিপেট প্যাক, আর ভেক্সনের মাফলার-টুপি",
                "Winter is here: 4 winter themes (winter morning, fog, winter night, pitha-puli), an own winter sticker tab in the emoji panel, optional snowfall over the keys (Themes page, off by default), a winter greetings snippet pack, and VEXON in a muffler and cap",
            ),
        ),
        ChangelogRelease(
            "2.0.1", "12 Dec 2026",
            listOf(
                "ইমোজি প্যানেল ঠিক করা হয়েছে পুরোনো Android-এর জন্য: Android 12 বা তার নিচের ফোনে ইমোজির গ্রিড ফাঁকা/কালো দেখাতো, এখন ফোনের নিজের ইমোজি ফন্টে সব ইমোজি দেখা যাবে",
                "Emoji panel fixed on older Android: on Android 12 and below the emoji grid showed blank/black; it now uses your phone's own emoji font so every emoji shows",
            ),
        ),
        ChangelogRelease(
            "2.0.0", "12 Dec 2026",
            listOf(
                "সম্পূর্ণ নতুন অ্যাপ ডিজাইন: নীল-খাদি-আলতা রঙ, নতুন ফন্ট (Anek Bangla + Tiro Bangla), হোম, থিম, স্নিপেট, সেটিংস — সব স্ক্রিন নতুন করে সাজানো, লাইট ও ডার্ক দুটোতেই",
                "A completely new app design: indigo, khadi and alta colours, new fonts (Anek Bangla + Tiro Bangla), and every screen rebuilt — Home, Themes, Snippets, Settings, About — in light and dark",
                "বাংলা (বাংলাদেশ) লেআউট এখন হুবহু Gboard-এর মতো: ৩য় সারিতে ডিলিট কী নেই, শিফট ৪র্থ সারিতে, ডিলিট শুধু ৫ম সারির শেষে; নিচের সারিতে কমা, ইমোজি, স্পেস, কারসর-মুভ কী, । আর এন্টার",
                "The বাংলা (বাংলাদেশ) layout now matches Gboard exactly: no delete on row 3, shift on row 4, delete only at the end of row 5, and a Gboard bottom row with comma, emoji, space, cursor-move, । and enter",
            ),
        ),
        ChangelogRelease(
            "1.0.4", "11 Dec 2026",
            listOf(
                "কী থেকে ছোট কোণার অক্ষর সরানো হয়েছে — কিবোর্ড এখন আরও পরিষ্কার; লং-প্রেস করলে লুকানো অক্ষর আগের মতোই পাওয়া যাবে",
                "কিবোর্ড এখন সব ফোনে মানানসই: কী-র মাপ আর অক্ষরের সাইজ ফোনের স্ক্রিন অনুযায়ী বদলায়, ছোট ফোনে আর বড় দেখাবে না",
                "বাংলা (বাংলাদেশ) লেআউট ঠিক করা হয়েছে: ৫ম সারির শেষ কীগুলো (্‌য, ক্ষ, ঁ) এখন ঠিকমতো দেখায় ও লেখে",
                "ইমোজি প্যানেল ঠিক করা হয়েছে: প্রথমবার খুললেই ইমোজি দেখা যাবে — ফাঁকা গ্রিড বা আটকে যাওয়া আর নেই",
                "ল্যাগ ঠিক করা হয়েছে: ব্যাকস্পেসে পুরো ফ্যামিলি ইমোজি একবারে মুছবে, আর স্লাইড করে সিলেক্ট করলে বাংলা অক্ষর কারসহ একসাথে যাবে",
                "অ্যাপ খুললে নতুন শুরুর স্ক্রিন: ভেক্সন আর “লিখুন নিজের মতো, বাংলার টানে”",
            ),
        ),
        ChangelogRelease(
            "1.0.3", "11 Dec 2026",
            listOf(
                "বাংলা (বাংলাদেশ) layout: Gboard's alphabetical Bangla rows — vowels, then ক খ গ ঘ ঙ … — with long-press vowel forms on every consonant",
                "সনাতনী snippets are now one pack of 36: greetings plus 19 mantras in Bengali script, including গায়ত্রী, মহামৃত্যুঞ্জয়, হরে কৃষ্ণ and more",
                "15 Orbit Board themes: Orbit, Nothing Dark and Light, AMOLED Nothing, AMOLED Dark Purple, Classic Material Dark and Light, Cotton Candy, Deep Sea, Emerald, Snowfall, Steel Grey, Sunflower, Dynamic System and Dynamic Nothing",
                "Automatic update check: when a new version is on GitHub, the app shows a notification and an update card, and updates inside the app — no uninstall, settings, snippets and themes stay",
            ),
        ),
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
 * here is plain Kotlin so it is unit-tested on the PC; only [AppUpdates.fetchLatestBody]
 * touches the network.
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
     * Nokshi publishes ONE universal APK (NokshiKeyboard-<version>.apk, no processor in the
     * name), so when no ABI-specific APK matches and the release holds exactly one .apk, that
     * one is picked. With several APKs and no ABI match, there is nothing safe to pick: null.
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
            ?: apks.singleOrNull()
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

    /**
     * The tag in the address GitHub's ".../releases/latest" page redirects to
     * (".../releases/tag/v0.10.0" → "v0.10.0"), or null (e.g. no release yet: ".../releases").
     */
    fun tagFromReleaseUrl(location: String?): String? =
        location?.let { Regex("/releases/tag/([^/?#]+)/?(?:[?#].*)?$").find(it)?.groupValues?.get(1) }
            ?.takeIf { it.isNotBlank() }

    /**
     * The release for [tag] built from the release's fixed file names, for when GitHub's
     * API can't be used. Nokshi publishes one universal APK, so the processor list does not
     * change the file name. The size is unknown (0): the download's own length is used.
     * The v1.0.3 GitHub release MUST also publish SHA256SUMS.txt: [AppUpdater.verify] refuses
     * to install any download it cannot check (NO_CHECKSUM) — verification is never skipped.
     */
    fun releaseFromTag(tag: String, abis: List<String>): LatestRelease {
        val version = tag.removePrefix("v")
        val base = "${NokshiLinks.REPO}/releases/download/$tag"
        val apkName = "NokshiKeyboard-$version.apk"
        return LatestRelease(
            version = version,
            pageUrl = "${NokshiLinks.REPO}/releases/tag/$tag",
            apkUrl = "$base/$apkName",
            apkName = apkName,
            apkSize = 0,
            sumsUrl = "$base/SHA256SUMS.txt",
        )
    }

    /**
     * Asks GitHub's releases API for the newest release. [installedVersion] is kept for the
     * caller's wording; whether it is newer is decided by the caller ([isNewer]).
     * [Offline] when the phone cannot reach GitHub at all; [Unavailable] when GitHub
     * answers but not with a release (busy, rate-limited, or no release published yet).
     * The phone's processor list is empty in unit tests — [parseLatest] then falls back to
     * the release's single universal APK.
     */
    suspend fun lookupLatest(installedVersion: String): LatestLookup = withContext(Dispatchers.IO) {
        val body = try {
            fetchLatestBody()
        } catch (e: IOException) {
            return@withContext LatestLookup.Offline
        } catch (e: Exception) {
            return@withContext LatestLookup.Unavailable
        }
        if (body == null) {
            // GitHub's API rate-limits unauthenticated calls per IP (60/hour), and
            // mobile carriers share IPs, so the API often refuses. Fall back to the
            // releases/latest redirect, which needs no API quota.
            val fallback = try { fetchLatestViaRedirect() } catch (e: Exception) { null }
            return@withContext fallback?.let { LatestLookup.Found(it) } ?: LatestLookup.Unavailable
        }
        val release = parseLatest(body, Build.SUPPORTED_ABIS?.toList().orEmpty())
            ?: return@withContext LatestLookup.Unavailable
        LatestLookup.Found(release)
    }

    /**
     * The "latest release" JSON from GitHub, or null when GitHub answered without one.
     * Throws [IOException] when the phone cannot reach GitHub at all.
     */
    private fun fetchLatestBody(): String? {
        val conn = URL(NokshiLinks.LATEST_RELEASE_API).openConnection() as HttpURLConnection
        try {
            conn.connectTimeout = 10_000
            conn.readTimeout = 10_000
            conn.setRequestProperty("User-Agent", "NokshiKeyboard")
            conn.setRequestProperty("Accept", "application/vnd.github+json")
            if (conn.responseCode !in 200..299) return null
            return conn.inputStream.use { it.readBytes().decodeToString() }
        } finally {
            conn.disconnect()
        }
    }
    /**
     * Latest release from the github.com/releases/latest redirect (no API quota):
     * the Location header carries the tag; asset URLs follow the release naming.
     */
    private fun fetchLatestViaRedirect(): LatestRelease? {
        val conn = URL(NokshiLinks.LATEST_RELEASE).openConnection() as HttpURLConnection
        try {
            conn.instanceFollowRedirects = false
            conn.connectTimeout = 10_000
            conn.readTimeout = 10_000
            conn.setRequestProperty("User-Agent", "NokshiKeyboard")
            val location = conn.getHeaderField("Location") ?: return null
            val tag = location.substringAfterLast("/tag/").substringBefore('?').trim()
            if (tag.isBlank() || !tag.startsWith("v")) return null
            val version = tag.removePrefix("v")
            val abi = Build.SUPPORTED_ABIS?.firstOrNull { it in listOf("arm64-v8a", "armeabi-v7a", "x86_64", "x86") }
            val apkName = if (abi != null) "NokshiKeyboard-$tag-$abi.apk" else "NokshiKeyboard-$tag-arm64-v8a.apk"
            val base = "https://github.com/saha-likhon/Nokshi-Keyboard/releases/download/$tag"
            return LatestRelease(version, location, "$base/$apkName", apkName, 0L, "$base/SHA256SUMS.txt")
        } finally {
            conn.disconnect()
        }
    }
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

/** The share text, in the app's language, with the website link (v3.0.0 wording, verbatim). */
fun shareText(): String = tr(
    "Hey! If you ever struggle typing Bangla on your phone, try Nokshi Keyboard. It’s free, has no ads, " +
        "needs no account and works without internet. A student developer in Bangladesh made it. " +
        "The keys are big and easy, the themes are lovely, and typing Bangla finally feels nice. Thought of you 🙂\n" +
        "https://getnokshi.asf.run/",
    "নিজের ভাষায় লিখতে পারাটাই তো আসল আনন্দ। 🇧🇩 বাংলাদেশে বানানো ফ্রি বাংলা কিবোর্ড " +
        "\"নকশী কিবোর্ড\" ব্যবহার করে দেখো। বিজ্ঞাপন নেই, অ্যাকাউন্ট লাগে না, নেট ছাড়াই চলে। " +
        "অভ্র, জাতীয়, প্রভাত, সব লেআউটই আছে, সঙ্গে সুন্দর থিম। আমাদের ভাষা, আমাদের কিবোর্ড।\n" +
        "https://getnokshi.asf.run/",
)

/** Android's share sheet with a short pitch, in the app's language, with the download link. */
fun shareNokshi(context: Context) {
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, tr("Nokshi Keyboard", "নকশী কিবোর্ড"))
        putExtra(Intent.EXTRA_TEXT, shareText())
    }
    runCatching {
        context.startActivity(
            Intent.createChooser(send, tr("Share Nokshi", "নকশী কিবোর্ড শেয়ার করুন")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
    }
}
