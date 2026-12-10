# MUZY Privacy Policy

**Effective Date:** December 10, 2026  
**Developer:** Suhail Butt  
**Package ID:** `com.suhailbutt.muzy`

## 1. Overview
MUZY is a free, open-source Android music player licensed under GPL-3.0. MUZY does not sell user data, display intrusive ads, or run hidden analytics trackers.

## 2. Data Stored Locally on Your Device
- Listening history, liked songs, playlists, queue state, and cached lyrics are stored locally in an on-device Room database and DataStore preferences.
- Local music files scanned via Android MediaStore remain on your device and are never uploaded.

## 3. Optional Third-Party Integrations
If you explicitly choose to connect an external service (such as YouTube Music, Spotify, Last.fm, Discord Rich Presence, or an AI lyrics translation provider), MUZY communicates directly with that service's endpoints using the session or API credentials you authorize.

## 4. Automatic Updates & Crash Reporting
- **Update Checker**: When enabled, MUZY queries the public GitHub Releases API for `https://github.com/steven6565/Muzy/releases` to check for newer signed releases.
- **Crash Reporting**: Opt-in crash reports sanitize filesystem paths and tokens and exclude personal accounts, playlists, and song IDs.

## 5. Data Control
You can pause listening/search history, clear cached data, export backups, or disconnect any linked account at any time from **Settings → Privacy & Security** or **Settings → Storage**.
