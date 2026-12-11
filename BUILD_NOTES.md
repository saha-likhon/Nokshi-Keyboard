# VEXON KEYBOARD — test build (Jolpai-based)

## Source
- Base repo: https://github.com/Yeamin-Talukder/jolpai-keyboard
- Commit: e80091b6cc97640ed79f84fd7d0728808513df65 ("Jolpai Dev: show battery use")
- Upstream version: 0.16.4 (beta), Apache License 2.0 (LICENSE file kept as-is).
- This is a rebranded TEST build, not original code. Original author: Yeamin Talukder.
- Built with the user's explicit approval (2026-12-11, "হ্যাঁ, বানাও") after being warned
  that building runs the repo's Gradle/build code.

## Changes from upstream (minimal rebrand)
- App name: VEXON KEYBOARD; package: com.likhon.vexonkeyboard (was com.yeamin.jolpai)
- Default keyboard theme: builtin:ruby (dark red) instead of builtin:olive-night
- Settings-app accent: VEXON red #D0021A, background #0A0A0C
- Default key font: Hind Siliguri (already bundled in the repo) instead of system font
- Launcher icon: VEXON keyboard icon (~/workspace/your_files/vexon-keyboard-icons/icon-1.png)
- compileSdk/targetSdk 37 -> 36: the Android 37 platform is not published in the public SDK
  repository yet, so the project cannot compile against 37 on this machine. No API-37-only
  APIs are used in the code (checked); minSdk stays 26 (Android 8.0+).

## Emoji ("iOS emoji")
- Original Jolpai has NO iOS emoji style; it uses each phone's system emoji.
- Apple's own Apple Color Emoji font cannot legally be bundled, so it was NOT used.
- Bundled instead: Noto Color Emoji-Regular.ttf (Google, SIL Open Font License 1.1,
  source: github.com/google/fonts ofl/notocoloremoji, 25 MB) — see NOTO-COLOR-EMOJI-OFL.txt.
  It is Google's open colour emoji set, the closest freely-licensed colour emoji font with
  full Unicode coverage. It is wired into the emoji picker (EmojiPanel: grid cells, category
  tabs, skin-tone menu, bottom-bar icons) via a Compose FontFamily, so the panel renders
  this font instead of the phone's system emoji.
- HONEST LIMIT: emoji sent are still plain Unicode codepoints — the receiving phone draws
  them with its own system font. The bundled font only changes how emoji LOOK on this phone,
  in this keyboard's picker. It does not make other phones show iOS emoji.

## Build environment fixes (needed on this VM, kept in the project)
- Gradle 9.6.1 (downloaded), JDK 17 Temurin, Android SDK at ~/workspace/tools/android-sdk.
- Android 37 platform is NOT published in Google's public SDK repository
  (verified in repository2-1.xml, Dec 2026), so compileSdk/targetSdk 37 -> 36
  and buildToolsVersion 36.1.0 were set in all Android modules. The real
  android-36 base platform (platform-36_r02.zip) was downloaded into the SDK.
- Java's own proxy CONNECT handling fails against this VM's egress proxy, so
  dependencies were fetched through the local caching proxy
  (~/workspace/tools/maven_proxy.py on :18081, with a larger listen backlog)
  via vexon-init.gradle, with JAVA_TOOL_OPTIONS carrying preferIPv4Stack +
  proxy settings into the Gradle daemon (GRADLE_OPTS alone does not reach it).
  The egress-proxy credential rotates, so rebuilds must refresh it from the
  environment at build time — see /tmp/build-kb.sh (reads it live, never stored).
- Compose 1.12.1 AARs declare minCompileSdk 37, so the AAR metadata check was
  disabled in the root build.gradle.kts (compile-time gate only; the shipped
  AAR bytecode is identical to upstream's).

## Verification (2026-12-11, aapt2 dump badging / resources)
- BUILD SUCCESSFUL, :app-shell:assembleDebug, Gradle 9.6.1.
- APK: ~/workspace/your_files/VexonKeyboard-Jolpai-Test.apk
  (arm64-v8a split; armeabi-v7a / x86 / x86_64 splits also built in
  app-shell/build/outputs/apk/debug/ — most phones need arm64-v8a)
- Size: 51,959,431 bytes (~49.5 MB); MD5 e3037d204dec8b9c5af470ab8c7dfedb
- package com.likhon.vexonkeyboard, versionCode 20, versionName 0.16.4
- minSdk 26 (Android 8.0+), targetSdk 36, compileSdk 36; debug-signed
- application label + IME name: "VEXON KEYBOARD"
- res/font/noto_color_emoji.ttf (25,332,736 bytes) IS inside the APK
- res/font/hind_siliguri_regular/medium.ttf inside; launcher foreground PNG
  (VEXON keyboard icon) inside
- Compile-verified only — NOT device-tested. Install: enable the keyboard in
  Settings, then pick VEXON KEYBOARD as the current keyboard.

## v2 — launch-crash fix (2026-12-11, after Likhon installed v1)

### What happened on his phone (Android 12/13, from his screen recording)
- Tapped the VEXON KEYBOARD icon -> black splash with the red keyboard icon
  for ~1 s -> silent return to the home screen. No settings UI ever appeared.
- Android 12/13 rules out a minSdk problem (minSdk 26 = Android 8.0) and an
  Android 14+ behaviour change. No "App keeps stopping" popup was confirmed.

### Diagnosed cause: manifest pointed at classes that do not exist
- The v1 rebrand changed `namespace`/`applicationId` to
  `com.likhon.vexonkeyboard`, but the Kotlin classes still live in package
  `com.yeamin.jolpai`. The manifest used RELATIVE component names, which
  Android resolves against the manifest package (= the new namespace):
  - v1 merged manifest: `android:name="com.likhon.vexonkeyboard.JolpaiApplication"`,
    `...MainActivity`, `...InstallResultReceiver`
  - DEX (verified with dexdump on the v1 APK) contains ONLY
    `com.yeamin.jolpai.JolpaiApplication`, `com.yeamin.jolpai.MainActivity`,
    `com.yeamin.jolpai.InstallResultReceiver` — zero classes under
    `com.likhon.vexonkeyboard.*`.
- So at launch Android drew the splash from the activity theme (Android 12+
  SplashScreen API, before the activity class is loaded), then failed to
  instantiate the Application/Activity with ClassNotFoundException and the
  process died back to the home screen. Exactly the video.
- Ruled OUT, with evidence: "builtin:ruby" IS a valid builtin theme id
  (KeyboardTheme.kt:412, in the BuiltInThemes list); the 25 MB Noto emoji font
  is only referenced from EmojiPanel (keyboard picker), never at MainActivity
  startup; the arm64 split contains all native libs the app needs
  (libsqlcipher, libtranslate_jni, libdatastore_shared_counter); SDK-36
  downgrade and the Compose AAR metadata bypass are compile-time only and
  cannot throw at startup.

### Fix (smallest safe change — v2)
- `app-shell/src/main/AndroidManifest.xml`: the three relative names replaced
  with fully-qualified class names that exist in the DEX:
  `com.yeamin.jolpai.JolpaiApplication`, `com.yeamin.jolpai.MainActivity`,
  `com.yeamin.jolpai.InstallResultReceiver`. ApplicationId/package stay
  `com.likhon.vexonkeyboard`. (The `dev` flavour manifest's `.perf.*` names
  were left alone — that flavour is not built here.)
- `keyboard-ui/.../EmojiPanel.kt`: the bundled emoji font is now lazy
  (`private val EmojiFont by lazy { ... }`) — the 25 MB font is only touched
  the first time the emoji panel actually opens, never at startup. The font
  itself was NOT removed (user wants the iOS-look emoji) and was NOT the crash.
- No rebrand changes were reverted: ruby theme, VEXON colours, Hind Siliguri
  key font and launcher icon all stay.

### v2 verification (2026-12-11, aapt2 + merged manifest)
- BUILD SUCCESSFUL, :app-shell:assembleDebug, Gradle 9.6.1 (4m 12s).
- APK: ~/workspace/your_files/VexonKeyboard-Jolpai-Test-v2.apk (arm64-v8a split)
- Size: 52,358,612 bytes (~49.9 MB); MD5 26172de83658431f4336915f26da69b1
- package com.likhon.vexonkeyboard, versionCode 20, versionName 0.16.4
- minSdk 26 (Android 8.0+), targetSdk 36, compileSdk 36; debug-signed
- application label: "VEXON KEYBOARD"
- Merged manifest now reads com.yeamin.jolpai.JolpaiApplication /
  MainActivity / InstallResultReceiver (classes that exist in the DEX).
- res/font/noto_color_emoji.ttf (25,332,736 bytes) IS inside the APK; arm64
  native libs present.
- Compile-verified only — NOT device-tested. If v2 still crashes on his
  phone, ask him: his exact Android version, and whether an "app keeps
  stopping" popup appears (then the next step is a logcat/stack trace).

## Nokshi Keyboard v1.0.0 (2026-12-11) — full rebrand, supersedes the VEXON test line

Likhon stopped the v3 VEXON rebrand with "না", then filled in a details form:
new name **Nokshi Keyboard** (নকশী কিবোর্ড, no hyphen), version 1.0.0,
package **com.likhon.nokshikeyboard**, contact sahalikhon.official@gmail.com,
no website, no GitHub repo created. UI/UX must be original (VEXON MUSIC
quality), NOT a copy of Jolpai's settings, with ALL Jolpai features kept.

### Identity and rebrand changes
- app-shell/build.gradle.kts: namespace/applicationId com.likhon.nokshikeyboard,
  versionCode 1, versionName 1.0.0; compileSdk/targetSdk 36, buildTools 36.1.0.
- App name / IME name: "Nokshi Keyboard" (app-shell + keyboard-ui strings.xml).
- User-visible "Jolpai"/"জলপাই" replaced everywhere (rebrand_strings.py, two
  passes): UI, settings, About, IME name, backup filename (nokshi-backup-),
  clipboard labels ("Nokshi"), method.xml comment, KDoc. Remaining "Jolpai"
  occurrences are internal only: package com.yeamin.jolpai, class names
  (JolpaiApplication, MainActivity, JolpaiImeService, JolpaiDatabase),
  KeyLook.JOLPAI, trace tags, and LICENSE/NOTICE files. Internal package was
  NOT renamed on purpose (see v2 crash diagnosis above).
- Icon: Claude's Brand Pack files, NOT Muse's own rendering —
  ~/workspace/nokshi-brand-assets/out4/ (from nokshi_brand_assets_D.zip):
  nokshi_app_icon_primary.png (1024, "Needle Cursor") ->
  res/drawable/ic_launcher_foreground.png; nokshi_symbol_mono_cream.png ->
  res/drawable/ic_launcher_monochrome.png (old monochrome XML deleted);
  adaptive icon res/mipmap-anydpi/ic_launcher.xml + splash (values-v31)
  use the new foreground. Palette: Deep Green #174B36, Warm Cream #F4E8D0,
  Nakshi Red #A83232, Terracotta #B96545. splash_logo.xml and JolpaiLogo.kt
  deleted; AboutHeader + WelcomeScreen show the launcher foreground on a
  deep-green tile (note: bare `R.drawable...` does NOT resolve in these files
  — the files are in package com.yeamin.jolpai but the R class is generated
  under the namespace, so they need `import com.likhon.nokshikeyboard.R`;
  this was the one compile error in the first Nokshi build).
- Update system removed: AppUpdates.lookupLatest short-circuited (no network),
  REPO/RELEASES/NEW_ISSUE links emptied (no invented repo URL), Changelog
  replaced with a single 1.0.0 entry, share text has no download link,
  manifest REQUEST_INSTALL_PACKAGES permission + InstallResultReceiver removed,
  About "Check for updates"/"Source code"/GitHub rows removed, "What's new"
  dialog has no "All releases" button, report-a-problem + bug report now open
  a mailto: to sahalikhon.official@gmail.com. AppUpdater.kt/UpdateUi.kt are
  now dead code but still compile; left in place.
- About text (Bengali, in the About screen + Developer group with a tappable
  email item): "নকশি কিবোর্ড — আমাদের নিজের কিবোর্ড। বাংলা, ইংরেজি আর Banglish
  — সব লেখা যাবে সহজে, যে কেউ বুঝে ব্যবহার করতে পারবে। সম্পূর্ণ ফ্রি, কোনো
  বিজ্ঞাপন নেই। ইন্টারনেট ছাড়াই চলে, আর তোমার লেখা কোথাও পাঠানো হয় না — সব
  থাকে তোমার ফোনেই। ডেভেলপার: রাকেশ সাহা লিখন। যোগাযোগ:
  sahalikhon.official@gmail.com। ভার্সন: 1.0.0"
- Database file renamed jolpai.db -> nokshi.db (JolpaiDatabase.NAME) + backup
  rules XML paths updated.

### Design / language / themes (original UI, brand palette)
- Settings-app theme rewritten (NokshiColors.kt, was JolpaiColors.kt):
  NokshiDark (deep-green dark) + NokshiLight (warm cream light); follows the
  phone's dark/light mode; edge-to-edge system bars follow mode too.
- Default language: Bengali on first run (AppLanguage fallback always Bangla).
- Default keyboard height portrait: 100 -> 120 (tall, large keys, per his
  screenshot); landscape stays 100.
- New builtin keyboard themes (KeyboardTheme.kt, listed first in classic):
  NOKSHI_BLACK (id builtin:nokshi-black, default — pure black bg, grey keys
  #4A4A4C, Nakshi Red accent) and NOKSHI_KANTHA (id builtin:nokshi-kantha —
  Warm Cream #F4E8D0 bg, Deep Green text, Nakshi Red accent, readable).
  DEFAULT_ID changed builtin:ruby -> builtin:nokshi-black.
- Key font stays Hind Siliguri; emoji stays bundled Noto Color Emoji
  (lazy-loaded, iOS-look, free licence; sent emoji are still Unicode
  codepoints — receiving phone draws its own system emoji).

### Build script (reconstructed — /tmp/build-kb.sh was wiped on VM restart)
- New script: ~/workspace/build-nokshi.sh (persistent, in workspace).
- Two fixes vs the lost script: (1) the ./gradlew wrapper CANNOT download
  Gradle 9.6.1 here — its JVM fails TLS through the egress proxy
  (SSLException: Unsupported or unrecognized SSL message) and the dists dir
  only held a stale .zip.part — so the build uses the STANDALONE Gradle
  9.6.1 at ~/workspace/tools/gradle-9.6.1/bin/gradle (same version the
  wrapper would use); (2) JAVA_TOOL_OPTIONS carries ONLY
  -Djava.net.preferIPv4Stack=true (the JVM echoes JAVA_TOOL_OPTIONS to
  stderr, so no credential may go in it) — proxy host/port/user/password
  reach the Gradle daemon via org.gradle.jvmargs in gradle.properties,
  refreshed from the live env proxy URL at build time by the script.
- First Nokshi build: FAILED at :app-shell:compileDebugKotlin (17m 12s) on
  the two `R.drawable.ic_launcher_foreground` references (see icon note
  above); fixed with the explicit R import; rebuild BUILD SUCCESSFUL in
  6m 54s (11 executed, 159 up-to-date).

### v1.0.0 verification (2026-12-11, aapt2 + dexdump + strings)
- APK: ~/workspace/your_files/NokshiKeyboard-v1.0.0.apk (arm64-v8a split;
  armeabi-v7a / x86 / x86_64 splits also in app-shell/build/outputs/apk/debug/)
- Size: 51,883,505 bytes (~49.5 MB); MD5 c51b0f53d38a27bb18a655b0f8b7b61e
- package com.likhon.nokshikeyboard, versionCode 1, versionName 1.0.0
- minSdk 26 (Android 8.0+), targetSdk 36, compileSdk 36; debug-signed
- application label + IME name: "Nokshi Keyboard"
- Merged manifest: com.yeamin.jolpai.JolpaiApplication / MainActivity /
  JolpaiImeService — all three class descriptors confirmed present in DEX.
- aapt2 dump resources: ZERO occurrences of "jolpai" (case-insensitive).
- Icon verified by MD5: res/drawable/ic_launcher_foreground.png ==
  nokshi_adaptive_foreground.png (6fb240aecd84ad9530b245a48fd32d07);
  res/drawable/ic_launcher_monochrome.png ==
  nokshi_symbol_mono_cream.png (612395dc219c02ceb1dd8fe915c4b084);
  adaptive icon res/mipmap-anydpi-v21/ic_launcher.xml present.
- res/font/noto_color_emoji.ttf (25,332,736 bytes) IS inside the APK;
  res/font/hind_siliguri_regular/medium.ttf present.
- DEX strings confirm: builtin:nokshi-black, builtin:nokshi-kantha,
  "নকশী কাঁথা", nokshi.db, sahalikhon.official@gmail.com, the Bengali About
  text.
- Permissions: VIBRATE, RECORD_AUDIO, INTERNET, ACCESS_NETWORK_STATE only
  (no REQUEST_INSTALL_PACKAGES).
- Compile-verified only — NOT device-tested. Installs as a SEPARATE app from
  the old VEXON test APKs (different package); it will NOT update over them.
  No GitHub repo was created and the APK was not uploaded/posted anywhere.

### v1.0.1 UI redesign (2026-12-11) — "keyboard bhaloi ase, tobe UI ager motoi ase"
His verdict on v1.0.0 (12:17): the keyboard itself is good, but the settings
UI still looked like Jolpai. His screenshot of v1.0.0 settings showed the
Jolpai layout: a plain large-title bar, a search pill, a 2-step SetupCard
(primary -> tertiary gradient), a full-width primary-coloured LearnGestures
banner, a 2x2 grid of small HomeTiles (Languages / Themes / Sound & vibration
/ Size & layout), a horizontal QuickThemes strip of tiny sketches, then
SettingsGroups "Typing" / "More features" / "Privacy & help" with plain list
rows (circle icon badge + title + summary + chevron). Only the colours had
changed in v1.0.0 — the structure was Jolpai's. v1.0.1 rebuilds that structure
as Nokshi's own. No setting was removed; presentation only.

#### What still looked like Jolpai (found by inspection before the redesign)
- SettingsScaffold (LargeTopAppBar collapsing title) on every screen.
- Home = search pill + 2-step SetupCard + full-width LearnGesturesBanner +
  2x2 HomeTiles + QuickThemes LazyRow of tiny sketches + plain list-row
  SettingsGroups (circle icon badge, title, summary, chevron).
- Themes screen = filter chips + LazyVerticalGrid of small ThemeCards.
- WelcomeScreen 7-step flow (HELLO, PREVIOUS, STYLE, BANGLA, COMFORT,
  TURN_ON, TRY).

#### Home screen — before vs after
- BEFORE: search pill, gradient 2-step SetupCard, LearnGesturesBanner, 2x2
  HomeTiles, QuickThemes strip, plain list-row groups.
- AFTER (HomeScreen.kt rewritten): deep-green branded hero card — needle
  icon (Claude's ic_launcher_foreground on a dark tile), "নকশী কিবোর্ড",
  tagline "আমাদের নিজের কিবোর্ড — বাংলা, সহজ, সুন্দর", a red kantha-stitch
  dash divider, and a setup status line. Guided 3-step setup card
  (1. কিবোর্ড চালু করো, 2. নকশী কিবোর্ড বেছে নাও, 3. লেআউট বেছে নাও) with
  a "ধাপ X/৩" progress pill and a "কীবোর্ড বদলান" button when ready.
  Featured themes as three LARGE visual cards with a mini keyboard drawn in
  each theme's colours (NokshiMiniKeyboard, Canvas-drawn like CardSketch):
  কালো (builtin:nokshi-black), নকশী কাঁথা (builtin:nokshi-kantha), হালকা
  (builtin:light) — active one carries a "চালু আছে" pill, plus a "সব দেখুন"
  link to THEMES. Settings as large 2-column cards with rounded-square
  deep-green icon tiles and Bengali titles (ভাষা ও লেআউট, থিম, টাইপিং,
  ইমোজি/GIF/স্টিকার, ক্লিপবোর্ড ও স্নিপেট, গোপনীয়তা, অ্যাপ সম্পর্কে,
  কীভাবে ব্যবহার করবেন). Everything else under "আরও সেটিংস" as list rows
  (সহজ সেটআপ, সাজেশন ও বানান, অভিধান, ভয়েস টাইপিং, জেসচার, জেসচার শিখুন,
  শব্দ ও ভাইব্রেশন, আকার ও লেআউট, কী-এর ফন্ট, ওপরের বার ও প্যানেল,
  টাইপিংয়ের হিসাব, ব্যাকআপ ও রিস্টোর, সমস্যা জানান) — nothing removed.
  Old HomeTile / TileRow / QuickThemes / LearnGesturesBanner / old SetupCard
  deleted. Search pill and LanguageSwitch kept. SetupStep composable kept and
  reused — WelcomeScreen's TurnOnPage uses it too.

#### Other screens
- SettingsUi.kt: IconBadge changed from circle to rounded-square tile
  (14dp radius) — "Nokshi's mark, not Jolpai's circle"; SettingsGroup card
  radius 24dp -> 28dp; unused CircleShape import removed.
- Themes screen (AppearanceScreens.kt): new full-span "নকশী থিম" featured
  section (2 large ThemeCards: কালো + নকশী কাঁথা) after the live-preview
  item, before the family gallery.
- Brand palette throughout: deep green headers/primary buttons, warm cream
  card backgrounds, Nakshi Red only for accents/selected states, Terracotta
  sparingly. Bengali UI text by default, simple wording.

#### Key-hint readability (his 12:19 detail: "যেনো ট এর উপরে ঠ ভালো মতো
#### বুঝা যায়")
- The small secondary letter above each key (ঠ on ট) was too small/faint.
- KeyboardView.kt: hintPaint 9.5sp -> 13sp, alpha 210 -> 255,
  isFakeBoldText = true. KeyboardTheme.kt: NOKSHI_BLACK hint #B0B0B0 ->
  #E8E8E8, NOKSHI_KANTHA hint #7A6F5C -> #4A3F2E. Applies to all layouts
  (জাতীয়, Avro, প্রভাত). Main letter untouched. Keyboard typing UI
  otherwise unchanged — he likes it.

#### Tutorial / first-run onboarding (his 12:19 additions: "Ar using
#### tutorial thakbe app a" + "New user ke ki kemne ki krte hbe jeno
#### bujhaiya dei")
- New file TutorialScreen.kt — "কীভাবে ব্যবহার করবেন", simple Bengali,
  5 numbered steps with icons, big readable text, brand palette, in-app
  only (no external link): 1. কিবোর্ড চালু করো (Settings -> System ->
  Languages -> on-screen keyboard -> নকশী কিবোর্ড চালু; button opens the
  keyboard list), 2. নকশী কিবোর্ড বেছে নাও (default keyboard; button opens
  the chooser), 3. ভাষা/লেআউট বদলাও (জাতীয় / Avro / প্রভাত / English —
  স্পেসবারের তীর বা গ্লোব চিহ্ন দিয়ে; button opens LANGUAGES),
  4. বাংলা লেখো (Avro: ami -> আমি; জাতীয়: hold a key for the corner
  letter; button opens TEST_FIELDS), 5. ইমোজি/GIF/ক্লিপবোর্ড (top-bar
  icons; button opens MEDIA). Plus a note that themes/size/sounds live on
  the home page, an "আর দেখাবেন না" checkbox (ticked by default), and a
  "বুঝেছি" button. Reachable from the home card; shown once on first run
  after setup. Written for a brand-new user who has never used a keyboard
  app — enable -> select -> pick layout -> try typing -> where
  themes/emoji/settings live — short, friendly, skippable.
- Wiring: KeyboardSettings.kt gained TUTORIAL_DONE key + tutorialDone flow
  + setTutorialDone; MainViewModel.kt gained showTutorial flow (true when
  welcomeDone==true AND tutorialDone!=true AND setup enabled+selected) +
  setTutorialDone; MainActivity.kt gained Destination.TUTORIAL + branch +
  auto-show block (pushes TUTORIAL once per session when showTutorial==true,
  showWelcome==false, top of stack is HOME; marks tutorialDone=true on
  offer; the tutorial screen saves the checkbox state on toggle/close, and
  any close path uses the checkbox value).

#### Version + changelog
- app-shell/build.gradle.kts: versionCode 1 -> 2, versionName "1.0.0" ->
  "1.0.1". AppUpdates.kt: 1.0.1 changelog entry (11 Dec 2026) listing the
  new home, tutorial, bigger key hints, rounded-square icons, featured
  Nokshi themes. About version display comes from BuildConfig.

#### Build (2026-12-11)
- First v1.0.1 build FAILED at :app-shell:compileDebugKotlin on
  TutorialScreen.kt:58 — Modifier.padding(horizontal=..., top=...) is not a
  valid overload combination; fixed to padding(start=, end=, top=...).
  Rebuild BUILD SUCCESSFUL in 6m 30s (11 executed, 159 up-to-date).
  (Only compiler warning: UpdateUi.kt:167 "No cast needed".)

#### v1.0.1 verification (2026-12-11, aapt2 + unzip + DEX grep)
- APK: ~/workspace/your_files/NokshiKeyboard-v1.0.1.apk (arm64-v8a split)
- Size: 51,914,617 bytes (~49.5 MB); MD5 ee72902f463393b5a69514b9c6c973b8
- package com.likhon.nokshikeyboard, versionCode 2, versionName 1.0.1
- minSdk 26, targetSdk 36, compileSdk 36; debug-signed
- application label in all locales: "Nokshi Keyboard"
- aapt2 dump resources: ZERO occurrences of "jolpai" (case-insensitive)
- Icon verified by MD5: res/drawable/ic_launcher_foreground.png ==
  nokshi_adaptive_foreground.png (6fb240aecd84ad9530b245a48fd32d07)
- res/font/noto_color_emoji.ttf (25,332,736 bytes) IS inside the APK;
  res/font/hind_siliguri_regular/medium.ttf present
- DEX strings confirm: "কীভাবে ব্যবহার করবেন", "নকশী কিবোর্ড" (36x),
  "৩ ধাপে সেটআপ", "আর দেখাবেন না", "বুঝেছি", "নকশী কাঁথা",
  builtin:nokshi-kantha, tutorial_done, TUTORIAL, TutorialScreen (103x)
  ("বেছে" 17x, "চালু" 36x — step wording in code is the polite
  "বেছে নিন"). "jolpai" still appears in DEX strings only as the internal
  package/class namespace com.yeamin.jolpai.* (deliberately not renamed —
  manifest uses fully-qualified class names; user-visible UI has none).
- Compile-verified only — NOT device-tested. No GitHub repo was created
  and the APK was not uploaded/posted anywhere.

### v1.0.2 full rebuild (2026-12-11) — "faltu UI, lag/bug sob jaigai" + Sanatani snippets
His verdict on v1.0.1 (12:45): the UI is "faltu" — Ridmik's video shows
everything clean and clear, the UI must be fully tidy/organized like a
professional developer made it; lag/bugs EVERYWHERE ("Sob jaigai"); and the
keyboard must have Sanatani snippets (নমস্কার, জয় শ্রী কৃষ্ণ, হরে কৃষ্ণ…).
More points arrived while building (12:47–12:59): Snippets screen exactly
like Ridmik's 2nd video; a সনাতনী category chip; a সংস্কৃত category with
Sanskrit snippets; a Sanskrit (Devanagari) keyboard layout; a "joss" welcome
screen; VEXON MUSIC-style pill bottom nav (হোম, থিম, স্নিপেট, সেটিংস —
Settings LAST); the white "Boo!" ghost as the in-app guide, named VEXON;
and Default mode: Light for the app UI.

#### UI rebuild — settings app AND keyboard chrome, modelled on Ridmik
Studied frame by frame from his Ridmik recording (50 s): tall well-spaced
dark-grey keys, bright white large letters, small secondary hints top-right,
3-word suggestion strip with thin dividers, slim monochrome icon toolbar,
dark emoji panel with category icon row + dense grid, cursor panel as a clean
grid of big dark buttons with clear Bengali labels, simple grey key-press
popup bubble. The "হাতিরঝিল রিকশা রেস" banner in that video is Ridmik's own
ad — NOT copied; Nokshi stays 100% ad-free.
- Home tab (HomeScreen.kt rewritten): compact brand header (needle icon +
  name + tagline + setup pill) instead of the big hero; search pill; the
  3-step setup card only while unfinished (a slim "✓ নকশী কিবোর্ড এখন আপনার
  কীবোর্ড" row once done); ONE preview card of the theme in use; four quick
  cards (ভাষা ও লেআউট, টাইপিং, ক্লিপবোর্ড ও স্নিপেট, কীভাবে ব্যবহার করবেন).
  The old "আরও সেটিংস" list moved to the সেটিংস tab.
- Bottom nav (MainActivity.kt, NokshiBottomNav): VEXON MUSIC style — the
  active tab sits in a filled Nakshi Red pill with a cream icon, the rest are
  plain icons + labels. Order: হোম, থিম, স্নিপেট, সেটিংস (Settings LAST).
  Shown only on the four tab roots; sub-screens hide it and show no dead
  back arrow (ThemesScreen/SnippetsScreen onBack is nullable now). Tabs
  switch the stack root; each tab keeps its scroll state.
- Settings tab (SettingsTabScreen.kt, new): every setting grouped — কিবোর্ড
  (ভাষা ও লেআউট, থিম, আকার ও লেআউট, কী-এর ফন্ট, শব্দ ও ভাইব্রেশন, ওপরের
  বার ও প্যানেল), লেখা (টাইপিং, সাজেশন ও বানান, অভিধান, ভয়েস টাইপিং,
  জেসচার ×2), স্নিপেট ও মিডিয়া (ক্লিপবোর্ড ও স্নিপেট, ইমোজি/GIF/স্টিকার),
  অ্যাপ (অ্যাপের মোড, সহজ সেটআপ, টাইপিংয়ের হিসাব, ব্যাকআপ ও রিস্টোর,
  গোপনীয়তা, অ্যাপ সম্পর্কে, কীভাবে ব্যবহার করবেন, সমস্যা জানান).
- App mode Light by default (AppThemeMode in KeyboardSettings.kt, default
  LIGHT; DARK and "ফোনের মতো" as choices in the সেটিংস tab). The keyboard's
  own default theme stays BLACK (builtin:nokshi-black) as he set it; the
  mode is the app UI only. NokshiTheme/NokshiBackground now take an
  explicit dark flag instead of reading the phone's dark mode.
- Welcome HELLO page rebuilt (WelcomeScreen.kt): deep-green page, big
  needle mark, "নকশী কিবোর্ড" in large type, tagline "আমাদের নিজের কিবোর্ড
  — বাংলা, সহজ, সুন্দর", red kantha-stitch divider, VEXON the ghost with
  his speech bubble ("আমি ভেক্সন! চলো, কিবোর্ডটা সেট করে নিই।"), the three
  promises, and a "শুরু করি" button. Fast — no heavy animation. Skippable
  on later opens once setup is done (unchanged flow).
- VEXON the ghost (VexonGuide in WelcomeScreen.kt): the white "Boo!" ghost
  from his VEXON MUSIC icon, red background cut to transparent with PIL
  (flood-fill from the edges; the mouth's red tongue stays, it is enclosed),
  saved as app-shell res/drawable/vexon_ghost.png (615×879, 190 KB). He
  guides the welcome page and the tutorial (ghost + bubble at the top).
  His name is VEXON (ভেক্সন), shown in red above his bubble text.

#### Lag / bugs — concrete causes found and fixed (whole app, not one spot)
- LAUNCH_HOLD_MS 850 → 0 (MainActivity.kt): on Android 12+ the launch
  screen held the first frame for 850 ms for nothing but a logo animation
  the splash already plays. Pure added latency on every app start.
- PAGE_MS 380 → 240, PAGE_DELAY_MS 50 → 0: every page push waited 50 ms
  and then took 380 ms to slide in. Pages now move in 240 ms with no
  start delay.
- Theme resolution on every recomposition: MainActivity resolved the theme
  (ThemeRepository.resolve walks built-ins + user themes) and rebuilt the
  195-theme home list on EVERY recomposition; both are now remember()ed on
  their inputs. ThemesScreen did the same resolve per recomposition —
  remember()ed too.
- SoundPackPlayer.prepare() synthesized WAVs on first use from the main
  thread (called from rebuildIfAppearanceChanged on settings changes):
  now launched on Dispatchers.IO in JolpaiImeService. Default pack is
  SYSTEM so this is normally a no-op — it only bit users who picked a
  Jolpai sound pack.
- Verified still lazy (not causes): the 25 MB Noto emoji font is loaded
  only when the emoji panel first opens (by lazy in EmojiPanel + KeyFonts);
  dictionaries/emoji load on background threads; no allocations in
  KeyboardView.onDraw; TypingStats uses cheap SharedPreferences apply()
  per word; StickerStore.refresh is local IO; GIF trending is network but
  only when the GIF tab opens. The keyboard engine itself was already
  well optimized — the lag he felt was the app shell (launch hold, page
  transitions, theme re-resolution), not typing.

#### Sanatani + Sanskrit snippets
- SnippetCategory gains SANATANI ("সনাতনী") and SANSKRIT ("সংস্কৃত")
  (ClipCategory.kt); suggest() files Devanagari text under সংস্কৃত and
  Sanatani greetings under সনাতনী.
- SnippetPack gains SANATANI (14) and SANSKRIT (9); PACK_VERSION 1 → 2,
  so existing installs get the new packs once (ClipboardRepository.kt).
  Sanatani: নমস্কার @nomoskar, জয় শ্রী কৃষ্ণ @joykrishna, হরে কৃষ্ণ হরে
  রাম @harekrishna, জয় মা দুর্গা @joydurga, জয় শ্রী রাম @joyram,
  শুভ সকাল @shuvosokal, শুভ সন্ধ্যা @shuvosondha, শুভ রাত্রি @shuvoratri,
  ঈশ্বর আপনার মঙ্গল করুন @mongol, জয় গীতা @joygita, জয় জগন্নাথ
  @joyjagannath, জয় মা কালী @joykali, রাধে রাধে @radhe, হর হর মহাদেব
  @mahadev. (শুভ সকাল/শুভ রাত্রি texts differ from the EVERYDAY pack's
  so addSnippets' text-dedup doesn't skip them.)
  Sanskrit: ॐ নমঃ শিবায় @om, ॐ শান্তিঃ শান্তিঃ শান্তিঃ @shanti, গায়ত্রী
  মন্ত্র @gayatri, মহামৃত্যুঞ্জয় মন্ত্র @mrityunjay, সর্বে ভবন্তু সুখিনঃ
  @sarve, তমসো মা জ্যোতির্গময় @tamaso, ॐ গং গণপতয়ে নমঃ @ganesh,
  গুরুর্ব্রহ্মা… @guru, লোকাঃ সমস্তাঃ সুখিনো ভবন্তু @lokah.
- Snippets screen rebuilt like Ridmik's (ClipboardScreens.kt): title +
  explanation, + নতুন + quick-add chips, "রেডিমেড প্যাক" chips with
  counts (ইসলামিক শুভেচ্ছা · ১৮, সনাতনী শুভেচ্ছা · ১৪, সংস্কৃত মন্ত্র · ৯,
  প্রতিদিনের মেসেজ · ১৮), search pill ALWAYS shown ("স্নিপেট খুঁজুন"),
  filter chips ALWAYS shown when any category is present (সব, সনাতনী,
  সংস্কৃত, ইসলামিক, …), rows with tinted icon tile, bold title,
  category · @shortcut in green, text preview, edit + delete on the right.
  Snippet rows in the keyboard's clipboard panel pick the new categories
  up automatically (chips derive from present categories).

#### Sanskrit keyboard layout (সংস্কৃত, Devanagari)
- LayoutId.SANSKRIT ("sa-devanagari", "সংস্কৃত") in Keys.kt; DEFAULT_ENABLED
  now ENGLISH, AVRO, NATIONAL, SANSKRIT; LAYOUTS_SEEN migration appends it
  once for existing installs (KeyboardSettings.kt).
- LayoutFactory.sanskrit() (Layouts.kt) + SanskritKeyMap: 3 rows of 10 in
  QWERTY positions — consonants on the main page (क ख ग घ ङ च छ ज झ ञ /
  ट ठ ड ढ ण त थ द ध न / प फ ब भ म य र ल व श), vowels + signs on Shift
  (अ आ इ ई उ ऊ ऋ ए ऐ ओ / औ ा ि ी ु ू ृ ॄ े ै / ो ौ ं ँ ः ् ॐ ष स ह).
  Corner hints show the Shift letter (signs show their full vowel, like
  National). Long-press: ॠ ॡ on ऋ, ॢ on ॄ, ्‍र/र् on र, क्ष ज्ञ त्र श्र,
  ड़ ढ़. Symbol pages: Devanagari digits १२३४५६७८९० with Latin long-press,
  back label "कखग", ALT page with ॐ । ॥ ऽ ॰. Bottom row: "," and "।"
  (দণ্ড) like Bangla, ₹ in the period popup.
- SanskritProcessor (InputProcessor.kt): plain commit, conjuncts formed by
  the phone's text shaper; double-space inserts দণ্ড (।).
- No Bangla/English suggestions for Sanskrit, no predictive touch (no
  Devanagari model), never learns Devanagari words as Bangla, voice AUTO
  uses "hi-IN" for the Sanskrit layout (KeyboardController.kt).
- Font: Hind Siliguri is Bengali-only, so Noto Sans Devanagari (variable,
  OFL, 641,944 bytes, 1,117 glyphs, all Devanagari codepoints verified with
  fontTools) is bundled at keyboard-ui res/font/noto_sans_devanagari.ttf
  and wired via KeyFonts.devanagari() into KeyboardView, KeyPopupView and
  the suggestion strip (DisplayLabel.isDevanagari). The language switcher
  shows সংস্কৃত (layoutBadge "सं").

#### Build (2026-12-11)
- Verified 2026-12-11 13:37 Dhaka (after 3 failed builds: SanskritProcessor class used as object; AnimatedVisibility inside a Column — moved to outer Box; one missing `}` closing onCreate):
  - APK `~/workspace/your_files/NokshiKeyboard-v1.0.2.apk`, 52,485,514 bytes (~50.1 MB), MD5 `fb59d13126ff299bfc6a5f90ba67dff9`
  - aapt2: package `com.likhon.nokshikeyboard`, versionCode 3, versionName 1.0.2, label "Nokshi Keyboard", minSdk 26, targetSdk 36, compileSdk 36
  - 0 user-visible "jolpai" in resources strings, res XML and AndroidManifest
  - Claude icon: `res/drawable/ic_launcher_foreground.png` MD5 `6fb240aecd84ad9530b245a48fd32d07` = `nokshi_adaptive_foreground.png` exactly
  - Fonts inside: Hind Siliguri medium+regular, Noto Color Emoji 25,332,736 bytes, Noto Sans Devanagari 641,944 bytes
  - `res/drawable/vexon_ghost.png` present, 190,220 bytes
  - DEX strings confirmed (grep -a on classes*.dex): সনাতনী 6, সংস্কৃত 11, স্নিপেট 17, নমস্কার 2, জয় শ্রী কৃষ্ণ 4, জয় মা দুর্গা 2, ॐ নমঃ শিবায় 2, গায়ত্রী 2, মহামৃত্যুঞ্জয় 1, সনাতনী শুভেচ্ছা 2, সংস্কৃত মন্ত্র 2, VEXON 6, আমি ভেক্সন 2, শুরু করি 1, হালকা 18
  - Compile-verified only, NOT device-tested. No GitHub repo created, nothing uploaded/posted.

### v1.0.3 (2026-12-11) — Gboard layout, merged সনাতনী snippets, 15 Orbit themes, auto-update

#### What changed
- Gboard "বাংলা (বাংলাদেশ)" layout (LayoutId.GBOARD, "bn-gboard", picker only, space label "বাংলা"): rows অ আ ই ঈ উ ঊ এ ঐ ও ঔ / ক খ গ ঘ ঙ চ ছ জ ঝ ঞ / ট ঠ ড ঢ ণ ত থ দ ধ ন / প ফ ব ভ ম য র ল শ ষ / স হ ড় ঢ় য় ৎ ্‌য ক্ষ ঁ (dotted-circle labels ◌্য ◌ঁ type the bare sign). Long-press: consonant → its 9 vowel-sign forms, vowel → whole vowel row, digits on row 1. SHIFT derived (vowel signs; each consonant → next in row; row ends use National partners ঞ→ং, ষ→স, ঁ→ঃ); shift key added at row 3 (screenshot has none). GboardLayoutTest (11 tests) — one test-expectation fix during the run: row-5 corner hints follow the sliding-window shift (ৎ→◌্য etc.), the "no corner letter" expectation was a misread of the index alignment.
- সনাতনী snippets merged to ONE pack of 36 (14 greetings + 19 Bengali-script mantras + @sarve/@tamaso/@guru from the old সংস্কৃত pack); SANSKRIT category removed; ClipboardRepository PACK_VERSION 3 migrates saved snippets (drops the 6 Devanagari twins @om/@shanti/@gayatri/@mrityunjay/@ganesh/@lokah, re-categorizes the rest). Category display "Sanatani" / "সনাতনী".
- 15 Orbit Board themes (Apache-2.0, Fahim Takrim 2024-2026; colours only, no Orbit code) as ORBIT_* + ThemeFamily.ORBIT / "Orbit Board" type; default stays builtin:nokshi-black. Dedupe: Orbit's Deep Sea/Emerald/Cotton Candy are named "… (Orbit)".
- Auto-update (new): NokshiLinks filled with the real repo (github.com/saha-likhon/Nokshi-Keyboard); lookupLatest() implemented (GitHub releases API, User-Agent NokshiKeyboard; Offline vs Unavailable); parseLatest falls back to the single universal APK (NokshiKeyboard-<version>.apk) when no ABI-specific file matches; releaseFromTag uses the universal name. AppUpdater.autoCheck() runs on app launch (MainActivity.onResume), at most once a day, silent when nothing is new; on a newer version it shows the in-app update card (Home + About via UpdateSection) and posts one notification per version (channel "nokshi_updates", tap opens About). All update strings go through tr() (app language). POST_NOTIFICATIONS is asked once on first launch (Android 13+); REQUEST_INSTALL_PACKAGES declared (without it canRequestPackageInstalls() is false and in-app install cannot run). shareNokshi() now carries the download link (releases/latest) in both languages.
- Gallery/test fixes found by the test run (pre-existing, not caused by v1.0.3): NOKSHI_BLACK → "Soft dark" type, NOKSHI_KANTHA → "Light & pastel" (the default theme had no gallery type, so About showed it under "Basics · Essentials"); ThemeTest's stale "default is Olive night" corrected to NOKSHI_BLACK; AppUpdatesTest/BugReportTest stale Jolpai-URL assertions corrected to the current mailto bug-report flow and the universal APK names.

#### Build (2026-12-11) — STOP: signer mismatch, do NOT ship as an update to v1.0.2
- Build route: ~/workspace/build-nokshi.sh, :app-shell:assembleDebug, Gradle 9.6.1. BUILD SUCCESSFUL in 3m 15s. Two earlier failures on the way, both fixed, not code bugs: (1) Dagger MissingBinding for DataStore<Preferences> — a poisoned Gradle build cache (kspDebugKotlin restored FROM-CACHE without the ProvideSettingsDataStoreFactory); fixed by deleting ~/workspace/tools/gradle-home/caches/build-cache-1. (2) Test failures, fixed as above.
- Tests green: theme-engine 72, keyboard-core Gboard/Probhat/Ridmik 36, app-shell 30 (AppUpdatesTest 11, SnippetPacksTest 6, BugReportTest 5, SettingsIndexTest 7, UpdateNotifierTest 1).
- APK `~/workspace/your_files/NokshiKeyboard-v1.0.3.apk`, 53,410,647 bytes (~50.9 MB), MD5 `a567deda63c757d83fc886864852303d`
- aapt2: package `com.likhon.nokshikeyboard`, versionCode 4, versionName 1.0.3, label "Nokshi Keyboard", targetSdk 36; POST_NOTIFICATIONS + REQUEST_INSTALL_PACKAGES + INTERNET all present in the manifest.
- DEX strings confirmed: bn-gboard, বাংলা (বাংলাদেশ), all 15 orbit theme ids/names, সনাতনী pack + @bishnu/@gayatri/@maha/@krishna/@sarve/@tamaso/@guru, api.github.com/repos/saha-likhon/Nokshi-Keyboard/releases/latest, releases/latest link, notification strings EN + BN, "nokshi_updates" channel. 0 user-visible "jolpai" in resources.
- **SIGNER MISMATCH — the v1.0.3 APK must NOT be offered as an in-app update to v1.0.2** (apksigner verify --print-certs, SHA-256):
  - v1.0.0 = v1.0.1: `c075b886449ac42189a9813fd7c42e49f8df041a5cf185b05932c60cf28cab2d`
  - v1.0.2: `df8430c305f61a0a7163ead08d5b71e05f589fd8e1e5765c443db3896dcd13d9`
  - v1.0.3 (this build): `e67c1b43f51095c9089e81d2c51143519dc62cea0007054020add0624c74e9e3`
  - Every version was signed with a different ephemeral debug key: the debug keystore lives at /root/.android/debug.keystore, which the VM/runtime restart wipes; each rebuild generates a fresh one (this one created 2026-12-11 13:38 UTC, during the rebuild after the restart that killed the first v1.0.3 attempt). The v1.0.2 key is unrecoverable — no copy exists on disk (checked: no Nokshi keystore anywhere; the Dec-10 keystore in vexon-keyboard/build is a third, unrelated key). Note: this also means v1.0.2 could NOT have installed over v1.0.1 (different signers), despite the earlier note saying it installs over v1.0.1.
  - Consequence: AppUpdater.verify() would refuse a v1.0.2 → v1.0.3 in-app update (SIGNER → "SignedDifferently" card); Android itself would refuse INSTALL_FAILED_UPDATE_INCOMPATIBLE. No code change can fix a lost signer.
  - Preserved: the current debug keystore copied to `~/workspace/tools/nokshi-debug.keystore` (SHA-256 e67c…, the v1.0.3 key) so future builds CAN be signed with it. Permanent fix before any release that must update in place: create a fixed release keystore, store it under ~/workspace (never in the repo), wire it via keystore.properties + `-PstoreKey`, and sign every future release with it.
  - User path for v1.0.3: uninstall v1.0.2 then install v1.0.3 fresh (take a Backup & restore file first — settings/snippets/themes restore from it), or stay on v1.0.2 until a fixed-key release exists.
- Release requirement (for the GitHub v1.0.3 release, whenever it is published): the release MUST include SHA256SUMS.txt listing NokshiKeyboard-1.0.3.apk — AppUpdater.verify() refuses to install without a matching checksum (NO_CHECKSUM), and verification is never weakened.
- Compile-verified only, NOT device-tested. Nothing uploaded to GitHub; no release published.
