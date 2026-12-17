package com.likhon.nokshikeyboard.clipboard

import com.likhon.nokshikeyboard.data.SnippetCategory

/** One ready-made snippet in a [SnippetPack]. */
data class PackSnippet(val title: String, val text: String, val shortcut: String, val category: SnippetCategory)

/**
 * Ready-made snippets people use every day: Islamic greetings, Sanatani greetings and mantras
 * (one merged সনাতনী pack since v1.0.3), and everyday messages, in Bangla and English. The
 * packs are added once on their own (see [ClipboardRepository.addPacksOnce]); the Snippets
 * screen can add them again. Type a shortcut, then space, to insert the text.
 */
enum class SnippetPack(val label: String, val items: List<PackSnippet>) {
    ISLAMIC(
        "Islamic greetings",
        listOf(
            PackSnippet("আসসালামু আলাইকুম", "আসসালামু আলাইকুম", "@salam", SnippetCategory.ISLAMIC),
            PackSnippet("সালাম (পূর্ণ)", "আসসালামু আলাইকুম ওয়া রাহমাতুল্লাহি ওয়া বারাকাতুহু", "@salamf", SnippetCategory.ISLAMIC),
            PackSnippet("সালামের উত্তর", "ওয়ালাইকুম আসসালাম", "@walaikum", SnippetCategory.ISLAMIC),
            PackSnippet("সালামের উত্তর (পূর্ণ)", "ওয়ালাইকুম আসসালাম ওয়া রাহমাতুল্লাহি ওয়া বারাকাতুহু", "@walaikumf", SnippetCategory.ISLAMIC),
            PackSnippet("Assalamu Alaikum", "Assalamu Alaikum", "@as", SnippetCategory.ISLAMIC),
            PackSnippet("Wa Alaikum Assalam", "Wa Alaikum Assalam", "@ws", SnippetCategory.ISLAMIC),
            PackSnippet("বিসমিল্লাহ", "বিসমিল্লাহির রাহমানির রাহিম", "@bismillah", SnippetCategory.ISLAMIC),
            PackSnippet("আলহামদুলিল্লাহ", "আলহামদুলিল্লাহ", "@alhamd", SnippetCategory.ISLAMIC),
            PackSnippet("ইনশাআল্লাহ", "ইনশাআল্লাহ", "@insha", SnippetCategory.ISLAMIC),
            PackSnippet("মাশাআল্লাহ", "মাশাআল্লাহ", "@masha", SnippetCategory.ISLAMIC),
            PackSnippet("সুবহানাল্লাহ", "সুবহানাল্লাহ", "@subhan", SnippetCategory.ISLAMIC),
            PackSnippet("আস্তাগফিরুল্লাহ", "আস্তাগফিরুল্লাহ", "@astag", SnippetCategory.ISLAMIC),
            PackSnippet("জাযাকাল্লাহু খাইরান", "জাযাকাল্লাহু খাইরান", "@jazak", SnippetCategory.ISLAMIC),
            PackSnippet("আমিন", "আমিন", "@amin", SnippetCategory.ISLAMIC),
            PackSnippet("ইন্না লিল্লাহ", "ইন্না লিল্লাহি ওয়া ইন্না ইলাইহি রাজিউন", "@inna", SnippetCategory.ISLAMIC),
            PackSnippet("ঈদ মোবারক", "ঈদ মোবারক! আপনাকে ও আপনার পরিবারকে ঈদের শুভেচ্ছা।", "@eid", SnippetCategory.ISLAMIC),
            PackSnippet("রমজান মোবারক", "রমজান মোবারক!", "@ramadan", SnippetCategory.ISLAMIC),
            PackSnippet("জুমা মোবারক", "জুমা মোবারক!", "@jumma", SnippetCategory.ISLAMIC),
        ),
    ),
    SANATANI(
        "সনাতনী",
        listOf(
            PackSnippet("নমস্কার", "নমস্কার", "@nomoskar", SnippetCategory.SANATANI),
            PackSnippet("জয় শ্রী কৃষ্ণ", "জয় শ্রী কৃষ্ণ", "@joykrishna", SnippetCategory.SANATANI),
            PackSnippet("হরে কৃষ্ণ হরে রাম", "হরে কৃষ্ণ হরে রাম", "@harekrishna", SnippetCategory.SANATANI),
            PackSnippet("জয় মা দুর্গা", "জয় মা দুর্গা", "@joydurga", SnippetCategory.SANATANI),
            PackSnippet("জয় শ্রী রাম", "জয় শ্রী রাম", "@joyram", SnippetCategory.SANATANI),
            PackSnippet("শুভ সকাল", "শুভ সকাল, জয় শ্রী কৃষ্ণ", "@shuvosokal", SnippetCategory.SANATANI),
            PackSnippet("শুভ সন্ধ্যা", "শুভ সন্ধ্যা", "@shuvosondha", SnippetCategory.SANATANI),
            PackSnippet("শুভ রাত্রি", "শুভ রাত্রি, জয় শ্রী কৃষ্ণ", "@shuvoratri", SnippetCategory.SANATANI),
            PackSnippet("ঈশ্বর আপনার মঙ্গল করুন", "ঈশ্বর আপনার মঙ্গল করুন", "@mongol", SnippetCategory.SANATANI),
            PackSnippet("জয় গীতা", "জয় গীতা", "@joygita", SnippetCategory.SANATANI),
            PackSnippet("জয় জগন্নাথ", "জয় জগন্নাথ", "@joyjagannath", SnippetCategory.SANATANI),
            PackSnippet("জয় মা কালী", "জয় মা কালী", "@joykali", SnippetCategory.SANATANI),
            PackSnippet("রাধে রাধে", "রাধে রাধে", "@radhe", SnippetCategory.SANATANI),
            PackSnippet("হর হর মহাদেব", "হর হর মহাদেব", "@mahadev", SnippetCategory.SANATANI),
            // Mantras (v1.0.3, update list #2): Likhon's own Bengali-script versions. The six
            // Devanagari twins they replace (@om, @shanti, @gayatri, @mrityunjay, @ganesh,
            // @lokah) are dropped; see ClipboardRepository's v3 merge for existing installs.
            PackSnippet("বিষ্ণু মন্ত্র", "ওঁ বিষ্ণু, ওঁ বিষ্ণু, ওঁ বিষ্ণু।", "@bishnu", SnippetCategory.SANATANI),
            PackSnippet("নারায়ণ মন্ত্র", "ওঁ নমো নারায়ণায়।", "@narayan", SnippetCategory.SANATANI),
            PackSnippet("শিব মন্ত্র", "ওঁ নমঃ শিবায়।", "@shiv", SnippetCategory.SANATANI),
            PackSnippet("কালী মন্ত্র", "ওঁ ক্রীং কালিকায়ৈ নমঃ।", "@kali", SnippetCategory.SANATANI),
            PackSnippet("দুর্গা মন্ত্র", "ওঁ দুং দুর্গায়ৈ নমঃ।", "@durga", SnippetCategory.SANATANI),
            PackSnippet("গণেশ মন্ত্র", "ওঁ গং গণপতয়ে নমঃ।", "@ganesh", SnippetCategory.SANATANI),
            PackSnippet("হরে কৃষ্ণ", "হরে কৃষ্ণ হরে কৃষ্ণ, কৃষ্ণ কৃষ্ণ হরে হরে।", "@krishna", SnippetCategory.SANATANI),
            PackSnippet("শ্রী রাম", "শ্রী রাম জয় রাম জয় জয় রাম।", "@ram", SnippetCategory.SANATANI),
            PackSnippet(
                "গায়ত্রী মন্ত্র",
                "ওঁ ভূর্ভুবঃ স্বঃ। তৎ সবিতুর্বরেণ্যং ভর্গো দেবস্য ধীমহি। ধিয়ো যো নঃ প্রচোদয়াৎ॥",
                "@gayatri",
                SnippetCategory.SANATANI,
            ),
            PackSnippet(
                "মহামৃত্যুঞ্জয় মন্ত্র",
                "ওঁ ত্র্যম্বকং যজামহে সুগন্ধিং পুষ্টিবর্ধনম্। উর্বারুকমিব বন্ধনান্ মৃত্যোর্মুক্ষীয় মামৃতাৎ॥",
                "@maha",
                SnippetCategory.SANATANI,
            ),
            PackSnippet("সরস্বতী মন্ত্র", "ওঁ ঐং সরস্বত্যৈ নমঃ।", "@saraswati", SnippetCategory.SANATANI),
            PackSnippet("লক্ষ্মী মন্ত্র", "ওঁ শ্রীং মহালক্ষ্ম্যৈ নমঃ।", "@lokkhi", SnippetCategory.SANATANI),
            PackSnippet("বাসুদেব মন্ত্র", "ওঁ নমো ভগবতে বাসুদেবায়।", "@vasudev", SnippetCategory.SANATANI),
            PackSnippet("চণ্ডী মন্ত্র", "ওঁ ঐং হ্রীং ক্লীং চামুণ্ডায়ৈ বিচ্চে।", "@chandi", SnippetCategory.SANATANI),
            PackSnippet(
                "যাত্রা মন্ত্র",
                "বক্রতুণ্ড মহাকায় সূর্যকোটিসমপ্রভ। নির্বিঘ্নং কুরু মে দেব সর্বকার্যেষু সর্বদা॥",
                "@jatra",
                SnippetCategory.SANATANI,
            ),
            PackSnippet("সর্বে ভবন্তু সুখিনঃ", "সর্বে ভবন্তু সুখিনঃ।", "@sukhi", SnippetCategory.SANATANI),
            PackSnippet("লোকাঃ সমস্তাঃ", "লোকাঃ সমস্তাঃ সুখিনো ভবন্তু।", "@lokah", SnippetCategory.SANATANI),
            PackSnippet("শান্তি মন্ত্র", "ওঁ শান্তিঃ শান্তিঃ শান্তিঃ।", "@shanti", SnippetCategory.SANATANI),
            PackSnippet(
                "সর্বমঙ্গল মন্ত্র",
                "সর্বমঙ্গলমাঙ্গল্যে শিবে সর্বার্থসাধিকে। শরণ্যে ত্র্যম্বকে গৌরী নারায়ণী নমোস্তুতে॥",
                "@mangal",
                SnippetCategory.SANATANI,
            ),
            // Moved from the old সংস্কৃত pack (v1.0.3 merge): no Bengali-script twin exists
            // for these three, so the Devanagari text stays, under সনাতনী like the rest.
            PackSnippet(
                "সর্বে ভবন্তু সুখিনঃ (পূর্ণ)",
                "सर्वे भवन्तु सुखिनः सर्वे सन्तु निरामयाः। सर्वे भद्राणि पश्यन्तु मा कश्चिद् दुःखभाग् भवेत्॥",
                "@sarve",
                SnippetCategory.SANATANI,
            ),
            PackSnippet(
                "তমসো মা জ্যোতির্গময়",
                "असतो मा सद्गमय। तमसो मा ज्योतिर्गमय। मृत्योर्मा अमृतं गमय॥",
                "@tamaso",
                SnippetCategory.SANATANI,
            ),
            PackSnippet(
                "গুরু মন্ত্র",
                "गुरुर्ब्रह्मा गुरुर्विष्णुः गुरुर्देवो महेश्वरः। गुरुः साक्षात् परब्रह्म तस्मै श्रीगुरवे नमः॥",
                "@guru",
                SnippetCategory.SANATANI,
            ),
        ),
    ),
    EVERYDAY(
        "Everyday messages",
        listOf(
            PackSnippet("কেমন আছেন?", "কেমন আছেন?", "@kemon", SnippetCategory.REPLY),
            PackSnippet("ধন্যবাদ", "অনেক ধন্যবাদ!", "@dhonno", SnippetCategory.REPLY),
            PackSnippet("শুভ সকাল", "শুভ সকাল!", "@shokal", SnippetCategory.MESSAGE),
            PackSnippet("শুভ রাত্রি", "শুভ রাত্রি!", "@ratri", SnippetCategory.MESSAGE),
            PackSnippet("ব্যস্ত আছি", "এখন একটু ব্যস্ত আছি, পরে কথা বলছি।", "@bbusy", SnippetCategory.REPLY),
            PackSnippet("আসছি", "আমি আসছি, একটু অপেক্ষা করো।", "@aschi", SnippetCategory.REPLY),
            PackSnippet("পরে ফোন দিচ্ছি", "একটু পরে ফোন দিচ্ছি।", "@phone", SnippetCategory.REPLY),
            PackSnippet("শুভ জন্মদিন", "শুভ জন্মদিন! তোমার জীবন আনন্দে ভরে উঠুক। 🎂", "@jonmo", SnippetCategory.MESSAGE),
            PackSnippet("অভিনন্দন", "অভিনন্দন! 🎉", "@ovi", SnippetCategory.MESSAGE),
            PackSnippet("Thank you", "Thank you so much!", "@ty", SnippetCategory.REPLY),
            PackSnippet("Good morning", "Good morning! Have a great day.", "@gm", SnippetCategory.MESSAGE),
            PackSnippet("Good night", "Good night, sleep well.", "@gn", SnippetCategory.MESSAGE),
            PackSnippet("On my way", "I'm on my way.", "@otw", SnippetCategory.REPLY),
            PackSnippet("Busy", "I'm busy right now, I'll call you back soon.", "@busy", SnippetCategory.REPLY),
            PackSnippet("Missed call", "Sorry, I missed your call. I'll call you back soon.", "@missed", SnippetCategory.REPLY),
            PackSnippet("Happy birthday", "Happy birthday! Wishing you a wonderful year ahead. 🎂", "@hbd", SnippetCategory.MESSAGE),
            PackSnippet("Congratulations", "Congratulations! 🎉", "@congrats", SnippetCategory.MESSAGE),
            PackSnippet("Get well soon", "Get well soon! Take care.", "@gws", SnippetCategory.MESSAGE),
        ),
    ),
    WINTER(
        "শীতের শুভেচ্ছা",
        listOf(
            PackSnippet("শীতের শুভেচ্ছা", "শীতের শুভেচ্ছা! কুয়াশা-ঢাকা সকালটা ভালো কাটুক। ❄️", "@shit", SnippetCategory.WINTER),
            PackSnippet("শুভ শীতের সকাল", "শুভ শীতের সকাল! গরম চা আর রোদে দিনটা শুরু হোক। ☀️", "@shitsokal", SnippetCategory.WINTER),
            PackSnippet("পিঠা খেতে এসো", "বাড়িতে পিঠা-পুলি বানানো হচ্ছে, খেতে এসো কিন্তু! 🍮", "@pitha", SnippetCategory.WINTER),
            PackSnippet("খেজুরের রস", "খেজুরের রস এসেছে, গ্লাস নিয়ে চলে এসো! 🌴", "@ros", SnippetCategory.WINTER),
            PackSnippet("গুড়ের পায়েস", "নতুন গুড়ের পায়েস রান্না হয়েছে, এক বাটি খেয়ে যাও।", "@payesh", SnippetCategory.WINTER),
            PackSnippet("কুয়াশা", "আজ খুব কুয়াশা, সাবধানে যেও। 🌫️", "@kuasha", SnippetCategory.WINTER),
            PackSnippet("গরম কাপড়", "বাইরে ঠান্ডা, গরম কাপড় পরে বের হয়ো। 🧣", "@thanda", SnippetCategory.WINTER),
            PackSnippet("শীতের রাত", "শীতের রাতে কম্বলের ভেতর গল্প জমুক, শুভ রাত্রি! 🌙", "@shitratri", SnippetCategory.WINTER),
            PackSnippet("ভাপা পিঠা", "ভাপা পিঠা গরম গরম, দেরি করলে শেষ! 😋", "@vapa", SnippetCategory.WINTER),
            PackSnippet("চিতই পিঠা", "চিতই পিঠা আর গরুর মাংস — শীতের সেরা জুটি!", "@chitoi", SnippetCategory.WINTER),
            PackSnippet("সরষে ফুল", "সরষে ফুলে মাঠ হলুদ, শীত এসে গেছে! 🌼", "@shorshe", SnippetCategory.WINTER),
            PackSnippet("নতুন বছর", "নতুন বছরের শুভেচ্ছা! শীতের মতোই সতেজ হোক বছরটা। 🎉", "@notunbochor", SnippetCategory.WINTER),
        ),
    ),
}
