# Nokshi Keyboard

[![Build Nokshi Keyboard](https://github.com/saha-likhon/Nokshi-Keyboard/actions/workflows/build.yml/badge.svg)](https://github.com/saha-likhon/Nokshi-Keyboard/actions/workflows/build.yml)
[![License: Apache-2.0](https://img.shields.io/badge/License-Apache--2.0-green.svg)](LICENSE)

**Nokshi Keyboard** — a free, beautiful and easy Bangla keyboard for Android, made for everyone in Bangladesh. Avro phonetic, Jatiya and Probhat layouts, Banglish, English, snippets and themes — everything in one app. No ads, no tracking, nothing you type ever leaves your phone.

## Features

- **Bangla layouts** — Avro phonetic, Jatiya (National), Probhat; big, clear keys
- **Banglish & English** — type in Roman Bangla and get Bangla suggestions
- **On-device suggestions** — Bangla, Banglish and English models; spell check
- **Snippets** — long texts with one tap; Sanatani pack (Namaskar, Jai Shri Krishna, Hare Krishna, Jai Maa Durga…) and Sanskrit pack preloaded
- **Sanskrit keyboard** — Devanagari layout
- **Themes** — Black (default), Nokshi Kantha, Light
- **Emoji** — Noto Color Emoji
- **Clipboard manager, voice typing, offline translation**
- **Bengali as the default language** — simple for experts and new users alike

## Download

GitHub Actions builds the debug APK — go to the Actions tab, open the latest run and download the `NokshiKeyboard-debug` artifact.

## Build from source

```bash
./gradlew :app-shell:assembleDebug
```

You will find the APK at `app-shell/build/outputs/apk/debug/app-shell-debug.apk`.

Requirements: JDK 17, Android SDK (compileSdk 36).

> Note: the 25 MB Noto Color Emoji font is not stored in this repo — GitHub Actions downloads it from google/fonts (OFL licence) during the build. For a local build, place the font at `keyboard-ui/src/main/res/font/noto_color_emoji.ttf`.

## License

Apache-2.0 — see [LICENSE](LICENSE).

## Contact

Rakesh Saha Likhon — sahalikhon.official@gmail.com
