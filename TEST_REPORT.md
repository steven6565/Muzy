# MUZY v1.0.0 Test Report

**Commit Tested:** `a3d025f` (`v1.0.0`)  
**Package ID:** `com.suhailbutt.muzy`  
**Build Environment:** GitHub Actions `ubuntu-latest`, JDK 21 (Temurin), Android Compile SDK 37 / Target SDK 36 / Build Tools 35.0.0

## Executed & Passed Checks

| Check | Command / Step | Outcome | Notes |
|---|---|---|---|
| Version & Changelog Validation | `parse_changelog.sh` / workflow check | **PASS** | `versionName = 1.0.0`, `versionCode = 10000`, `---v1.0.0` verified |
| Unit Tests (`:app` & `:innertube`) | `./gradlew :app:testFossDebugUnitTest :innertube:test` | **PASS** | All unit tests passed (including `MuzyUpdaterTest` and `MuzyProvidersTest`) |
| Android Lint | `./gradlew :app:lintFossDebug` | **PASS** | Completed with exit code 0 on Android CI (`48484467199`) |
| Universal Release Build | `./gradlew :app:assembleFossRelease` | **PASS** | Minified & resource-shrunk via R8 (`27,225,213` bytes) |
| ARM64-v8a Release Build | `./gradlew :app:assembleFossRelease -PabiSplit=arm64-v8a` | **PASS** | Single-ABI split (`25,582,218` bytes) |
| Debug Build | `./gradlew :app:assembleFossDebug` | **PASS** | Debuggable APK (`51,577,512` bytes) |
| APK Signature Verification | `apksigner verify --verbose` | **PASS** | APK Signature Scheme v2 & v3 verified for both release APKs |
| Checksum Integrity | `sha256sum -c SHA256SUMS.txt` | **PASS** | Verified locally in `release-output/` |

## SHA-256 Checksums
```text
82feaef7af68f3e35603d965ba4cc45e72238d257d7863dd729ccd742759884e  MUZY-1.0.0-arm64-v8a.apk
95a79ec331728a6369aece1b2f5bb3f28e351579a308a8af7382dc2151519970  MUZY-1.0.0-debug.apk
49863f8a6de27dd0a851276c8a951a0a4f8cfdf43c98a9e43c5837ff8aac4109  MUZY-1.0.0-universal.apk
```

## Not Executed (Requires Physical Device or Android Emulator)

The following interactive / hardware tests require installing the APK onto an Android device or emulator (Android 8.0–15) and were **not** executed in this headless CI/PRoot environment:
- Visual inspection of splash screen, theme switches, and screen rotation
- Runtime permissions prompts (`READ_MEDIA_AUDIO`, `POST_NOTIFICATIONS`, `RECORD_AUDIO`, `REQUEST_INSTALL_PACKAGES`)
- Physical Bluetooth headset / lock-screen MediaSession controls / screen-off playback
- Live network interruption, airplane mode, and Android 15 interactive Macrobenchmark runs
- Real in-app OTA APK upgrade flow from `v1.0.0` to a future `v1.0.1`
