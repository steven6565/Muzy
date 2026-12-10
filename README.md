<p align="center">
  <img src="assets/muzy_banner.png" alt="MUZY — Music Without Limits" width="100%" />
</p>

<h1 align="center">MUZY v1.0.0</h1>
<p align="center">
  <strong>Music Without Limits • Feel every beat.</strong><br/>
  Next-generation native Android music player built with Kotlin, Jetpack Compose, Material 3 &amp; AndroidX Media3.<br/>
  Developed by <strong>Suhail Butt</strong> • Package ID: <code>com.suhailbutt.muzy</code>
</p>

---

## ✨ Features

- **Original MUZY Obsidian Identity**: Custom futuristic M-waveform branding (`#0B0B10` Obsidian, `#15151F` Surface, `#8B5CF6` Electric Violet, `#2DE2CE` Aqua), adaptive & monochrome launcher icons, and animated splash screen.
- **8 Curated Themes**:
  - MUZY Signature • Pure AMOLED • Midnight Violet • Ocean Aqua • Light Mode • Material You • Dynamic Album Artwork Mode • Follow System
  - Accessibility options: Reduced Motion, High Contrast Mode, Density/Font scaling, and Adaptive Tablet/Landscape layouts.
- **Personalized Home & Discovery**:
  - Time-of-day greeting, quick visualizer & provider access, and one-tap language/mood discovery chips (Hindi, English, Punjabi, Urdu, Bollywood, Lo-Fi & Focus, Workout, Romantic, Regional).
  - Recently Played, Quick Picks, Daily Discover, Keep Listening, Forgotten Favorites, and Community Playlists.
- **Multi-Source Music Engine**:
  - **YouTube & YouTube Music** (native streaming via InnerTube + Media3 ExoPlayer)
  - **Spotify** (library, playlists, liked songs & mapped playback)
  - **Local Device Music** (MediaStore scanner for MP3, FLAC, WAV, AAC, OGG, M4A — works completely offline)
  - **Jamendo Open Catalog** (Creative Commons open-licensed tracks when Client ID is configured)
  - Transparent capability & health status for JioSaavn / Gaana (external handoff only; zero unauthorized DRM/extraction bypasses).
- **Hyper-Advanced Live Lyrics Engine**:
  - Word-by-word & line-by-line synchronized LRC / Enhanced LRC / TTML from LRCLIB, Better Lyrics, KuGou, LyricsPlus, Musixmatch, and YouTube.
  - Tap-to-seek, manual timing offset correction, romanization, AI lyrics translation, and local `.lrc` / `.txt` file import.
- **Beat-Synchronized Audio Visualizer**:
  - Real-time FFT frequency analysis (Bass, Mid, Treble) and spectral-flux onset detection with 6 GPU-efficient modes:
    *Spectrum Bars*, *Circular Waveform*, *Neon Pulse*, *Smooth Frequency Waves*, *Minimal Ambient Glow*, and *Aurora Particles*.
  - Configurable FPS / battery-saver quality presets (`LOW_POWER`, `BALANCED`, `HIGH_FPS`).
- **Audiophile Playback & Offline Library**:
  - Equalizer + EQ Wizard, Audio Normalization, Skip Silence, Crossfade, Sleep Timer, Playback Speed/Pitch, MediaSessionService, Android Auto, and Home Widgets.
  - Full playlist management, M3U/JSON/ZIP backup & restore, and Diagnostics dashboard (`Settings → Diagnostics & health`).
- **Verified GitHub Auto-Updater**:
  - Checks `steven6565/Muzy` releases (Stable & Beta channels + WorkManager 12-hour background checks).
  - Verifies `SHA256SUMS.txt` checksum, `com.suhailbutt.muzy` package ID, and signing certificate before launching Android's package installer.

---

## 📱 Installation

1. Download the signed APK from [**GitHub Releases**](https://github.com/steven6565/Muzy/releases):
   - `MUZY-1.0.0-universal.apk` (recommended for all devices)
   - `MUZY-1.0.0-arm64-v8a.apk` (smaller build for modern 64-bit ARM phones)
2. Open the downloaded `.apk` on Android 8.0+ (API 26+) and allow installation from your browser/files app if prompted.
3. Verify checksums with `sha256sum -c SHA256SUMS.txt`.

---

## 🛠️ Building from Source

### Prerequisites
- JDK 21 (Temurin / OpenJDK 21)
- Android SDK (Compile SDK 37 / Target SDK 36 / Build Tools 35.0.0)

### Commands
```bash
./gradlew clean
./gradlew :app:lintFossDebug
./gradlew :app:testFossDebugUnitTest
./gradlew :app:assembleFossDebug
./gradlew :app:assembleFossRelease
./gradlew :app:assembleFossRelease -PabiSplit=arm64-v8a
```

### Release Signing & Keystore Backup
Release builds read signing credentials from environment variables (`STORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`) and `app/keystore/release.keystore` (or CI encrypted secrets `KEYSTORE`, `KEY_ALIAS`, `KEYSTORE_PASSWORD`, `KEY_PASSWORD`). Never commit `.keystore`, `.jks`, `.p12`, or `local.properties` files. Always keep an encrypted offline backup of your release keystore so future updates (`v1.0.1`, `v1.1.0`, `v2.0.0`) preserve the exact signing certificate.

---

## 📜 License & Upstream Credits

MUZY is free software licensed under the **GNU General Public License v3.0 (GPL-3.0)**. See [LICENSE](LICENSE) and [NOTICE](NOTICE).

MUZY is built upon and gratefully credits:
- **[Meld](https://github.com/FrancescoGrazioso/Meld)** by Francesco Grazioso (base release `v0.9.2.2`, commit `ea56a13e4b687870886b8eefc28a6a8cd1491ab6`)
- **[Metrolist](https://github.com/MetrolistGroup/Metrolist)** by Mo Agamy and contributors
