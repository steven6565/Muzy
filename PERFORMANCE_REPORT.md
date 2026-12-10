# MUZY v1.0.0 Performance & Build Report

## Measured Build & Artifact Metrics

- **Universal Release APK (`MUZY-1.0.0-universal.apk`)**: `27,225,213` bytes (~26.0 MiB) — R8 code shrinking + resource shrinking enabled (`isMinifyEnabled = true`, `isShrinkResources = true`).
- **ARM64-v8a Release APK (`MUZY-1.0.0-arm64-v8a.apk`)**: `25,582,218` bytes (~24.4 MiB) — single-ABI build excluding unused architectures.
- **Debug APK (`MUZY-1.0.0-debug.apk`)**: `51,577,512` bytes (~49.2 MiB) — unminified with debug symbols.

## Architectural Optimizations Implemented

- **In-memory DataStore Snapshot**: `installPreferencesSnapshotCollector` mirrors preferences in memory at app startup to avoid blocking disk reads on UI/service threads.
- **Background Warmup**: InnerTube player config and Coil image cache sizing run off the main thread (`Dispatchers.IO`).
- **Throttled Audio Visualizer**: `AudioVisualizerEngine` enforces configurable frame intervals (`LOW_POWER` 20 FPS, `BALANCED` 35 FPS, `HIGH_FPS` 60 FPS), attaches `Visualizer` only while expanded and actively playing, and disables automatically when casting or when `ReducedMotionKey` is enabled.
- **Draw-Phase Navigation & Mini-Player Transforms**: Uses `graphicsLayer` in `MainActivity` to avoid recomposition during sheet expansion.

## Measurement Limitations

- No Macrobenchmark or Android GPU profiling trace was executed on a physical device or emulator in this session; frame-time and cold-start millisecond timings are therefore unmeasured and not claimed here.
