---v1.0.0
- Initial release of MUZY v1.0.0 (com.suhailbutt.muzy) by Suhail Butt, built upon Meld and Metrolist under GPL-3.0
- New Obsidian, Electric Violet & Aqua brand identity with adaptive & monochrome launcher icons and animated splash screen
- Added 8 curated themes (MUZY Signature, Pure AMOLED, Midnight Violet, Ocean Aqua, Light Mode, Material You, Dynamic Artwork, Follow System)
- Added personalized Home greeting header with language & mood quick-discovery chips (Hindi, English, Punjabi, Urdu, Bollywood, Lo-Fi, Workout, Romantic, Regional)
- Added Beat-Synchronized Audio Visualizer with 6 GPU-efficient modes (Spectrum Bars, Circular Waveform, Neon Pulse, Frequency Waves, Ambient Glow, Aurora Particles)
- Added Multi-Source Music Providers Hub & Jamendo Open Catalog client alongside YouTube Music, Spotify, and Local Device Music
- Added .lrc / .txt lyrics file import in the lyrics menu
- Added Diagnostics & Health screen and Accessibility toggles (Reduced Motion, High Contrast)
- Upgraded GitHub automatic updater with Stable/Beta channels, WorkManager periodic checks, SHA-256 & signing certificate verification

# Changelog

All notable changes to **MUZY** are documented in this file.

## [1.0.0] - 2026-12-10

### Added
- **MUZY Brand Identity**: Original futuristic M-waveform SVG logo, adaptive & monochrome launcher icons, TV banner, notification icon, and animated splash screen.
- **8 Theme Presets**: MUZY Signature (Obsidian `#0B0B10` / Electric Violet `#8B5CF6` / Aqua `#2DE2CE`), Pure AMOLED, Midnight Violet, Ocean Aqua, Light Mode, Material You, Dynamic Artwork Mode, and Follow System.
- **Personalized Home Header**: Time-of-day greeting, quick access to Visualizer & Providers, and language/mood discovery chips (Hindi, English, Punjabi, Urdu, Bollywood, Lo-Fi & Focus, Workout, Romantic, Regional).
- **Beat-Synchronized Audio Visualizer**: Real-time FFT frequency analysis (Bass, Mid, Treble) and spectral-flux onset detection with 6 GPU-efficient modes (Spectrum Bars, Circular Waveform, Neon Pulse, Smooth Frequency Waves, Minimal Ambient Glow, Aurora Particles) and battery-saver FPS presets.
- **Multi-Source Music Engine**: Modular `MusicSourceProvider` architecture with runtime health & capability checks for YouTube & YouTube Music, Spotify, Local Device Music (MP3/FLAC/WAV/AAC/OGG/M4A), Jamendo Open Catalog, and external handoff labeling for JioSaavn & Gaana.
- **Live Lyrics Enhancements**: Support for importing user `.lrc` / `.txt` lyric files directly from storage alongside LRCLIB, Better Lyrics, KuGou, LyricsPlus, Musixmatch, and AI translation.
- **Diagnostics & Accessibility**: Added Diagnostics & Health dashboard (`settings/diagnostics`), Reduced Motion mode, and High Contrast accessibility mode.
- **Production GitHub Updater**: Targets `steven6565/Muzy` with Stable/Beta update channels, WorkManager 12-hour background checks, SHA-256 checksum verification, package ID & signing certificate validation, and native PackageInstaller handoff.

### Upstream Lineage
- Built upon **Meld** (`v0.9.2.2`, commit `ea56a13e4b687870886b8eefc28a6a8cd1491ab6`) by Francesco Grazioso and **Metrolist** by Mo Agamy & contributors, licensed under GPL-3.0.
