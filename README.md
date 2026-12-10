<p align="center">
  <img src="assets/muzy_banner.svg" alt="MUZY AURA — Feel Every Beat." width="100%" />
</p>

<h1 align="center">MUZY AURA v2.0.0</h1>
<p align="center">
  <strong>Feel Every Beat. • Next-generation native Android music player</strong><br/>
  Complete original Jetpack Compose UI &amp; **MUZY AURA** design system built with Kotlin, Material 3 &amp; AndroidX Media3.<br/>
  Developed by <strong>Suhail Butt</strong> • Package ID: <code>com.suhailbutt.muzy</code>
</p>

---

## ✨ What's New in MUZY AURA v2.0.0

- **Original MUZY AURA Identity & Typography**:
  - Custom lowercase `muzy` wordmark & curved M-shaped frequency emblem across icons, splash screen, onboarding, and `Theme Studio`.
  - Centralized `AuraDesignSystem` powered by **Plus Jakarta Sans** & **Manrope** fonts and adaptive **AuraMotion** animation modes (`Battery Saver`, `Balanced`, `Ultra Fluid`, `Reduced Motion`).
- **6-Style Aura Now-Playing Experience**:
  - Instant live switching between **Aura Immersive**, **Vinyl Studio**, **Pure Minimal**, **Neon Pulse**, **Lyrics First**, and **Compact Classic**.
  - Interactive progress seeking, sleep timer, queue sheet, favorites, casting, and dynamic artwork ambiance.
- **Next-Gen Aura Mini-Player & Navigation Dock**:
  - Floating & docked compact mini-player styles with horizontal track-change swipe gestures and ambient artwork pulse.
  - Sleek **Aura Navigation Dock** (Home, Explore, Library, Settings) & tablet Navigation Rail with left/right/balanced handedness ergonomics.
- **15 Theme Presets + Full Custom Theme Studio**:
  - 15 curated themes (Obsidian Violet, Velvet Midnight, Cosmic Aurora, Pure AMOLED, Crimson Beat, Aqua Wave, Golden Dusk, Emerald Synth, Warm Ivory, Dynamic Artwork, and more).
  - Full **Theme Studio** (`Settings → Theme Studio`) with HEX/RGB sliders, corner radius/opacity/blur customization, WCAG contrast check, save, duplicate, export, and import.
- **Rebuilt Home, Explore & 4-Mode Library**:
  - Personalized time-of-day header, **Daily Aura Hero**, diverse asymmetric sections, 10 mood collections, and user-customizable Home section ordering & visibility.
  - Redesigned **Explore** hub with regional language chips (`Hindi`, `Punjabi`, `Urdu`, `Bollywood`, `English`, `Regional`) & mood cards.
  - **Library** with 4 instant view modes (`Compact List`, `Comfortable List`, `Artwork Grid`, `Collection View`), instant search filter, and Local MediaStore scanner.
- **MUZY Studio, AuraLyrics & AuraPulse Visualizer**:
  - **MUZY Studio** audio dashboard with 5-band interactive EQ frequency curve, 10 presets, Bass Boost, Virtualizer, playback speed/pitch, normalization, skip silence, and crossfade.
  - **AuraLyrics** (6 styles: Karaoke, Minimal, Cinematic, Gradient, Classic, Focus) + `.lrc` / `.txt` file import & multi-provider synced lyrics.
  - **AuraPulse** real-time FFT visualizer with 9 GPU-efficient reactive styles + sensitivity, bass response, and intensity tuning.
- **Multi-Source Engine & Verified GitHub OTA**:
  - Native **YouTube & YouTube Music**, **Spotify**, **Local Audio**, **Jamendo**, plus external handoff for JioSaavn & Gaana.
  - In-app **"MUZY JUST GOT BETTER"** OTA updater targeting `steven6565/Muzy` releases with SHA-256 verification and signing certificate validation.

---

## 📱 Installation

1. Download the signed APK from [**GitHub Releases**](https://github.com/steven6565/Muzy/releases):
   - `MUZY-v2.0.0-universal.apk` (recommended for all Android 8.0+ devices)
   - `MUZY-v2.0.0-arm64.apk` (smaller build optimized for 64-bit ARM phones)
2. Open the `.apk` on Android 8.0+ (API 26+) and allow installation from your browser/files app if prompted.
3. Verify checksums:
   ```bash
   sha256sum -c SHA256SUMS.txt
   ```

---

## 🛠️ Building from Source

### Prerequisites
- JDK 21 (Temurin / OpenJDK 21)
- Android SDK (`compileSdk = 37`, `targetSdk = 36`, `minSdk = 26`)

### Commands
```bash
./gradlew clean
./gradlew :app:lintFossDebug
./gradlew :app:testFossDebugUnitTest
./gradlew :app:assembleFossDebug
./gradlew :app:assembleFossRelease
./gradlew :app:assembleFossRelease -PabiSplit=arm64-v8a
```

### Release Signing
Release builds read signing credentials from environment variables (`STORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`) and `app/keystore/release.keystore` (or GitHub Actions secrets `KEYSTORE`, `KEY_ALIAS`, `KEYSTORE_PASSWORD`, `KEY_PASSWORD`). Never commit `.keystore`, `.jks`, `.p12`, or `local.properties` files. Keep the same signing key across releases (`v1.0.0` → `v2.0.0`) for seamless Android in-place upgrades.

---

## 📜 License & Upstream Credits

MUZY is free software licensed under the **GNU General Public License v3.0 (GPL-3.0)**. See [LICENSE](LICENSE) and [NOTICE](NOTICE).

MUZY is built upon and gratefully credits:
- **[Meld](https://github.com/FrancescoGrazioso/Meld)** by Francesco Grazioso (base release `v0.9.2.2`, commit `ea56a13e4b687870886b8eefc28a6a8cd1491ab6`)
- **[Metrolist](https://github.com/MetrolistGroup/Metrolist)** by Mo Agamy and contributors
