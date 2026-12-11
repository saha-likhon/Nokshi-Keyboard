# নকশী কিবোর্ড (Nokshi Keyboard)

[![Build Nokshi Keyboard](https://github.com/saha-likhon/Nokshi-Keyboard/actions/workflows/build.yml/badge.svg)](https://github.com/saha-likhon/Nokshi-Keyboard/actions/workflows/build.yml)
[![License: Apache-2.0](https://img.shields.io/badge/License-Apache--2.0-green.svg)](LICENSE)

**নকশী কিবোর্ড** — বাংলাদেশের সবার জন্য সহজ, সুন্দর আর সম্পূর্ণ ফ্রি বাংলা কিবোর্ড (Android)।
অভ্র ফোনেটিক, জাতীয় আর প্রভাত লেআউট, বাংলিশ, ইংরেজি, স্নিপেট, থিম — সবকিছু এক অ্যাপে।
কোনো বিজ্ঞাপন নেই, কোনো ট্র্যাকিং নেই, তোমার টাইপ করা কিছুই ফোনের বাইরে যায় না।

> A free, ad-free Bangla keyboard for Android — Avro phonetic, Jatiya (National) and Probhat
> layouts, Banglish and English, on-device suggestions, snippets and themes. No ads, no tracking,
> nothing you type ever leaves your phone.

## যা যা আছে

- **বাংলা লেআউট** — অভ্র ফোনেটিক, জাতীয়, প্রভাত; বড় আর পরিষ্কার কি
- **বাংলিশ ও ইংরেজি** — রোমান বাংলায় লিখলেই বাংলা সাজেশন
- **অন-ডিভাইস সাজেশন** — বাংলা, বাংলিশ ও ইংরেজির নিজস্ব মডেল; বানান ঠিক করা
- **স্নিপেট** — এক ট্যাপে লম্বা লেখা; সনাতনী প্যাক (নমস্কার, জয় শ্রী কৃষ্ণ, হরে কৃষ্ণ,
  জয় মা দুর্গা…) ও সংস্কৃত প্যাক আগে থেকেই দেওয়া
- **সংস্কৃত কিবোর্ড** — দেবনাগরী লেআউট
- **থিম** — কালো (ডিফল্ট), নকশী কাঁথা, হালকা
- **ইমোজি** — Noto Color Emoji
- **ক্লিপবোর্ড ম্যানেজার, ভয়েস টাইপিং, অফলাইন অনুবাদ**
- **বাংলা ডিফল্ট ভাষা** — বিশেষজ্ঞ কিংবা নতুন ব্যবহারকারী, সবার জন্য সহজ

## ডাউনলোড

GitHub Actions থেকে ডিবাগ APK বানানো হয় — Actions ট্যাবে গিয়ে সবশেষ রানের
`NokshiKeyboard-debug` artifact ডাউনলোড করলেই হবে।

## নিজে বানানো (Build from source)

```bash
./gradlew :app-shell:assembleDebug
```

APK পাবে এখানে: `app-shell/build/outputs/apk/debug/app-shell-debug.apk`

দরকার: JDK 17, Android SDK (compileSdk 36)।

> নোট: ২৫ MB-এর Noto Color Emoji ফন্টটি রিপোতে রাখা হয়নি — GitHub Actions বিল্ডের
> সময় google/fonts থেকে (OFL লাইসেন্স) ডাউনলোড করে নেয়। নিজে বিল্ড করলে ফন্টটি
> `keyboard-ui/src/main/res/font/noto_color_emoji.ttf`-এ রাখতে হবে।

## লাইসেন্স ও কৃতজ্ঞতা

Apache-2.0 লাইসেন্স — [LICENSE](LICENSE) দেখুন।

নকশী কিবোর্ড তৈরি হয়েছে [Jolpai Keyboard](https://github.com/Yeamin-Talukder/jolpai-keyboard)
(© Yeamin Talukder, Apache-2.0)-এর উপর ভিত্তি করে — তার ফিচারগুলো রেখে নিজের ডিজাইন,
থিম, স্নিপেট আর আইকন দিয়ে নতুন করে সাজানো হয়েছে।

## যোগাযোগ

Rakesh Saha Likhon — sahalikhon.official@gmail.com
