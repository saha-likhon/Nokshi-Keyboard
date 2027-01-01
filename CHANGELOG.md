# Changelog

## 4.3.1 — 1 Jan 2027
- Offline voice typing in Bangla and English — download the voice engine and model from Settings to use it fully offline. 
- 160 themes, including 4 new professional themes, with a theme store for browsing and applying themes. 
- Snippet packs with a Mine page for your own snippets. 
- Next-word prediction and accent letters. 
- A single "Nokshi Keyboard" input method entry. 
- Bug fixes and improvements.

## 4.3.0 — 1 Jan 2027

- Capitalization cycle: select English text and press Shift — Title Case, then UPPERCASE, then lowercase, then round again. The selection stays selected.
- Clipboard layout: recent copies on top, pinned items in their own section below (keyboard panel and the app's clipboard screen).
- Pinned items can be edited where they sit (long-press → Edit in the panel, edit button in the app); the edit is saved to the same pinned entry.
- Top bar cleaned: no language switch in the top bar. The bottom-row globe key is on by default now (a saved on/off choice is kept); space-bar swipe in the Ridmik look and gesture shortcuts still switch layouts.
- Modern emoji: a "New · নতুন" section in the emoji panel surfaces the Emoji 15–17 additions; the panel's draw check now also considers the downloaded colour-emoji pack font, so the newest emoji are no longer hidden on phones with an older system font. Android 10–12 now downloads the CBDT bitmap build of the same font in the background (SHA-256 verified, like the other packs), so the new faces show there too — in the panel and in emoji suggestions; until it lands, and below Android 10, the system font is used as before.
- Kaomoji readable on dark themes: panel text (kaomoji faces, tab labels) now picks a colour that contrasts with its chip, so on the Black theme it no longer sits black-on-black looking like empty space.
- Kar fix: ক, a mistaken space, delete the space, then a kar (া ি ী ু ূ ৃ ে ৈ ো ৌ) now joins properly (কা) — the consonant cluster and kar are committed together.
- Long-press punctuation bar never runs off the screen: choices wrap into two rows when one row is too wide, first choices (including ? !) in the bottom row nearest the finger. Rows now flow away from the key's side too, so on the full-stop key ? and ! sit above the finger instead of at the far end of the bar.
- Recent emoji stay put while the emoji panel is open: tapping one no longer moves it to the front under your finger, so the same emoji can be tapped again and again. The new order shows when the panel is reopened.
- Translate box cursor: tap or drag in the text to place the cursor in an earlier word and fix it there; typing, backspace and paste act at the cursor, not only at the end.
- Privacy fixes before release: the settings DataStore is now excluded from Android cloud backup and device transfer, like the typing-history database already was; downloadable font packs are verified against a pinned SHA-256 hash before they are installed; the dead next-word-prediction setting (it changed nothing) is removed.
- Docs: README now says globe key instead of the old language button; the website privacy policy covers pack downloads, ML Kit model downloads, prayer location and notification permissions; the website snippet count now includes the Winter pack (84 in all).
- Settings export/import: Backup & restore now also has Export settings / Import settings — a file with only your settings (now including winter snowfall, prayer notifications/city and the emoji font name), nothing else. A full backup can be used for Import settings too, and a settings file given to Restore says so instead of failing.
- What's new on the home screen, and the update card now shows the release notes: tap "Update available" to read what changed before tapping Update. The redirect fallback for update checks also pointed at a wrong APK file name (with the tag's "v"); fixed.
- Keyboard height reset: Size & layout can put both heights back to 100%. Settings pages tidied: smaller page titles and descriptions, bigger choice buttons, shorter explanations (Bangla and English).
- One emoji font everywhere: once the emoji pack has landed it draws every emoji in the panel and suggestion strip, old and new alike, so a custom emoji font no longer leaves the newest emoji in the system style.
- Kaomoji readable in Recent too: kaomoji faces in Recent, Favourites and search results now use a colour readable on dark themes (they drew black before), at a size that fits the cell.
- Full-stop bar customisation (Settings → Typing & gestures → Full-stop bar): choose which punctuation keys it holds and their order, the bar's size, 1/2/3 rows, and key borders like the main keyboard. Default unchanged (? ! nearest the finger, two rows); the choices travel with settings export/import.
- Suggestion-strip emoji now really use the pack font: a TextView typeface left emoji in the system style on Android 11, so strip emoji are drawn with the pack font (bitmap) like the panel.
- Emoji font on Android 8+: the CBDT pack now serves Android 8–12 (was 10–12); downloads resume where they stopped, fall back to a mirror host (same pinned SHA-256), and the panel shows a status line with a Retry button. Settings → Packs also shows the emoji font state with a manual Download/Retry.
- Your own emoji font wins: adding a .ttf now changes the panel, suggestion strip and stickers at once, even after the pack font has landed; removing it returns to the pack font.
- Emoji stickers draw with your font, then the pack font, then the system font — only a font that has the glyph — so a sticker no longer arrives as a blank box; if none can draw it yet, it says so instead of sending.
- Stickers can be deleted: long-press a sticker in the panel and confirm (in-panel bar, no dialog crash from the keyboard window).
- Editing panel split into two tabs — Edit (cursor, select, copy/cut/paste) and Insert & Style (date/time, text styles, tools) — tap or swipe between them, so buttons stay big at small keyboard heights.
- Full-stop bar keys are separate boxes with gaps, like the main keyboard's letter keys, and its shadow no longer falls inside the box below.
- Panel labels are English only: Edit, Insert & Style, Recent, Pinned, Search emoji and the other tab/button labels no longer carry Bangla beside them.
- Every emoji the same visible size: emoji are drawn measured by their ink box and scaled to match, so the newest ZWJ emoji (e.g. the head-shaking faces) no longer draw tiny beside full-size neighbours in the panel, suggestion strip or stickers. The head-shaking faces also really take that path now: their arrow parts (↔/↕) were missing from the emoji-only check, so the panel mistook them for kaomoji and drew them as small plain text — the same fix covers ©️ ®️ ™️ ℹ️ Ⓜ️, arrow/symbol emoji, keycaps and subdivision flags.
- Emoji panel layout: compact search/category/mode rows, the category row folds away while scrolling, and GIFs show whole (fit, smaller cells) instead of cropped — the top block no longer eats the panel.
- Emoji size by painted pixels: the head-shaking faces still drew tiny because the colour font reported a full-size box while painting small inside it; emoji are now measured from the painted pixels and scaled to match in the panel, strip and stickers.
- GIF topic bar (Trending/Recent/Haha…) folds away while scrolling and returns at the top, like the emoji category row.
- Settings → Logs: an on-phone debug log (emoji font/draw, cache, GIF panel) that can be viewed and copied when reporting a problem; no key or password is ever logged.
- versionName 4.3.0, versionCode 33. Icon and all 163 themes unchanged.

## 4.2.0 — 28 Dec 2026

- Glide typing for Bangla and Avro too (when glide is on): slide over জাতীয়, প্রভাত, বর্ণক্রমিক / বাংলা (বাংলাদেশ) or Avro letters to write Bangla words, with alternatives in the strip.
- New optional tools, all off by default with Bangla explanations in Settings: phrase suggestions; find & replace in the editing panel; actions for selected text (call, message, open link, email); smart paste (paste only the OTP/code, number, link, email or amount part of a clip); money amount in words (15000 tk → পনেরো হাজার টাকা); send an emoji as a sticker (long-press an emoji).
- Remember the last layout for each app (optional, off by default).
- Hold Enter can now open clipboard, voice typing or GIFs, not only emoji (choose in Settings).
- Corner-letter hold time slider now goes down to 40 ms.
- 3 new themes: Christmas Candy (Collected from zilluzion), Retro 95 (Collected from Majid Khan) and Pixel Grass (original). Total themes 160 → 163.
- Suggestions: everyday Bangla, English and Banglish daily-word lists added to ranking.
- versionName 4.2.0, versionCode 24.

## 4.1.0 — 22 Dec 2026

- Much lighter APK: about 37 MB → 22.8 MB. The colour-emoji font and the English/Banglish next-word models moved out of the APK into core packs (emoji-font-v410.zip, models-en-banglish-v410.zip) that the app downloads itself in the background with retry and fallback; the Bangla model stays in the APK, so the core Bangla keyboard works fully offline. Older phones (below Android 13) never download the emoji pack and keep using their system emoji font.
- Glide typing (beta) for English and Banglish: slide a finger over the letters to write a word. Off by default; turn it on in Settings.
- 6 new jewel glass themes (Ruby, Jade, Cobalt, Amethyst, Teal and Amber glass) in the Liquid glass group, replacing 6 weaker themes (Fjord, Vanilla, Matcha, Bubblegum, Periwinkle, Crystal lavender, which fall back to their closest remaining theme). Still 160 themes in total.
- Theme share codes: a theme can be turned into a share code and restored from someone else's code.
- Banglish suggestions polished: short shorthand (kmn, tmr and the like) and digit shorthand are understood properly, and emoji hints match better.
- Privacy wording corrected: what you type is never sent anywhere, and exactly what leaves the phone for GIFs, voice, updates and pack downloads is stated clearly.
- versionName 4.1.0, versionCode 23.

## 4.0.5 — 19 Dec 2026

- Ten collected themes in their own Collected section, with credits: Victory 71, Pocket Capsule, FontBD, Bidroho, Cyber Neon 3D, Retro 8bit, Avocado, Mocha Latte and Pastel Macaron (Collected from Borno Keyboard), and Orbit (Orbit Theme collected from Orbit Board). Still 160 themes in total; ten glass variants were removed and fall back to their base themes.
- Built-in GIFs fixed: they work inside the app with no key or setup, and results are cached for ten minutes.
- Eight optional tools, all off by default, each explained in Bangla in Settings: password generator and password strength checker (clipboard corner), remove extra spaces, number and bullet list makers, math and currency symbol pads, and a fraction helper.
- Bug fix: digits type properly in one-time-code / verification-code boxes (WhatsApp, Gmail and the like), in every layout.
- What's New: 4.0.4 carries its release date (17 Dec 2026); the 4.0.5 changes are listed in Bangla and English.
- versionName 4.0.5, versionCode 22.

## 4.0.4 — 17 Dec 2026

- Packs page neatly grouped; suggestion strip empty before typing; in-app Support.
- Optional corner symbols on English keys (off by default; enabling disables C/X/V/A long-press shortcuts).
- Space-bar swipe switches layout inside Nokshi; What's New lists 4.0.1–4.0.4.
- Digits type properly in number/PIN fields (MyGP, bKash, Nagad).
- versionName 4.0.4, versionCode 20.

## 4.0.3 — 15 Dec 2026

- Fix: emoji font update workflow no longer creates duplicate update commits when the bundled Noto Color Emoji font is unchanged.
- New: Ridmik-style cursor pad option, globe key system-switcher option, and language order reordering in Languages settings.
- Fix: app update notification no longer re-alerts when re-posted (setOnlyAlertOnce).
- versionName 4.0.3, versionCode 15.

## 4.0.2 — 15 Dec 2026

- Language packs: real downloadable Nepali, Chakma, Sylheti, German, Spanish, Portuguese, Chinese and Japanese packs (packs-v4), built from openly licensed sources; see docs/language-packs.md.
- Packs screen now downloads, SHA-256 verifies, unzips and removes packs; installed words join suggestions.
- Emoji font: updated bundled Noto Color Emoji from google/fonts (Emoji 18); see docs/emoji-font.md.
- versionName 4.0.2, versionCode 14.

## 4.0.1 — 14 Dec 2026

- Packs design: searchable cards for language, downloadable, emoji, font and suggestion packs.
- Lag fix: cached suggestion words; short prefix/spelling work skipped per keystroke.
- Bug fix: normal clipboard paste is no longer shortened to a number; OTP paste only with verification keywords.
- Website SEO: v4.0.1, twelve layouts and packs.
- versionName 4.0.1, versionCode 13.

## 4.0.0 — 14 Dec 2026

- New layouts and packs (see git history).
- versionName 4.0.0, versionCode 12.

## 3.0.0 — 13 Dec 2026

- Previous release (tag v3.0.0).
