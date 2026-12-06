# FOKKNOX Browser

> **A fast, private Android browser that blocks ads, plays media in the background, and fact-checks what you read.**

<p align="center">
  <img width="800" alt="FOKKNOX Browser" src="https://github.com/user-attachments/assets/70e9a0ca-0f16-46ad-ae70-c9cf176e186e" />
</p>

<p align="center">
  <a href="https://github.com/fokk-labs/fokknox/releases"><img src="https://img.shields.io/github/v/release/fokk-labs/fokknox?label=Latest%20Release&color=00c853&style=flat-square" alt="Release"></a>
  <img src="https://img.shields.io/badge/Platform-Android-blue?style=flat-square" alt="Platform">
  <img src="https://img.shields.io/badge/Adblock-On--Device-crimson?style=flat-square" alt="Adblock">
  <img src="https://img.shields.io/badge/Tracking-Zero-darkgreen?style=flat-square" alt="Privacy">
  <img src="https://img.shields.io/badge/License-Apache%202.0%20%2F%20MIT-blueviolet?style=flat-square" alt="License">
</p>

Most browsers today track what you open, slow down pages with heavy scripts, and bury you in ads and pop-ups. **FOKKNOX** is built to stay out of your way: no analytics, no background tracking, and no account required. Filtering and privacy protections run right on your phone.

> **Note:** Android is our main release. Desktop versions (Windows, Linux, and macOS) are still in **early development / Alpha** and aren't ready for everyday use yet.

---

## What It Does

- **Clean Ad & Tracker Blocking (AdShield):** Uses Brave's `adblock-rust` engine plus smart cosmetic cleanup to block ads, trackers, and annoying banners before they load—while keeping video players smooth at normal `1.0x` playback.
- **Background Audio & Media Hub:** Keep audio and video playing when you switch apps or lock your screen, with lockscreen/notification controls and built-in WebTorrent streaming for magnet links.
- **Smart-Cloak (Free Anti-DPI):** Bypass ISP DNS blocks and throttling using encrypted DNS-over-HTTPS (DoH) and local TLS SNI splitting—no proxy slowdown.
- **Fokk Mesh (Optional Pro):** Multi-hop oblivious gateways across the Americas, Europe, and Asia-Pacific, plus **Home-Base** (pair your desktop as a personal relay).
- **Fokk AI Fact-Checker & Summarizer:** Quickly summarize long articles or check claims on news and social feeds without your queries being logged or used for ads.
- **Isolated Private Tabs:** Private mode runs in its own sandboxed profile (`fokk_private`) and wipes cookies, cache, and history when you close it.

---

## Download

Grab the latest Android APK from the [Releases page](https://github.com/fokk-labs/fokknox/releases):

- **Latest Android Release:** [Download FOKKNOX v3.2.8](https://github.com/fokk-labs/fokknox/releases/tag/v3.2.8)

---

## Project Layout

```text
fokknox/
├── app/        # Android browser (Kotlin, WebView, AdShield, Media Hub, Smart-Cloak)
├── desktop/    # Desktop app (in early Alpha / development)
├── edge/       # Oblivious HTTP edge relay
├── scripts/    # Node scanner and helper scripts
└── docs/       # Documentation
```

---

## Build From Source (Android)

You'll need **JDK 17**, **Android SDK 34**, and **Gradle 8+**.

```bash
git clone https://github.com/fokk-labs/fokknox.git
cd fokknox
./gradlew assembleDebug
```

The APK will be in `app/build/outputs/apk/debug/app-debug.apk`.

---

## Support the Project

FOKKNOX is built independently without ads or investor tracking. All core browsing, ad-blocking, background playback, and Smart-Cloak features are free.

- **GitHub Sponsors:** [Sponsor @Kimmojiraja](https://github.com/sponsors/Kimmojiraja)
- **Crypto:**
  - **BTC:** `bc1qwxnv6uphj0ke8q50gdx6ew8j3lgvwhk6k2kaet`
  - **ETH / BNB:** `0x54BB111a33Cae41F63Bad6E9D1Eb65341f561525`
  - **SOL:** `DqgAgDj4PjvR4K1wtYfpaZuYNeNZgj2fQoKnXApWKuTj`

---

## License

Licensed under **Apache 2.0** (Android) and **MIT** (Desktop). See [LICENSE](LICENSE) for details.
