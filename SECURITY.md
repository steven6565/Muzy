# Security Policy

## Reporting a Vulnerability

If you discover a security vulnerability in **MUZY**, please do **not** open a public issue with sensitive exploit details.

Instead, report it privately via GitHub Security Advisories on `https://github.com/steven6565/Muzy/security/advisories/new` or contact the maintainer (**Suhail Butt** / `@steven6565`).

## Security Design Principles in MUZY

- **No embedded secrets**: Personal API tokens, GitHub PATs, and release keystore passwords are never committed to source code or packaged into APKs.
- **Verified updates**: In-app GitHub updates verify `SHA256SUMS.txt` digests, package ID (`com.suhailbutt.muzy`), and signing certificate equality against the installed APK before launching Android's package installer.
- **Credential safety**: OAuth tokens and session cookies are stored locally on-device using Android DataStore / encrypted preferences and redacted from diagnostic logs.
- **No DRM bypass**: MUZY only uses official/authorized playback paths and never implements DRM circumvention or password harvesting.
