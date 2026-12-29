# MobileARR

A standalone, from-scratch **Material 3 Expressive** Android control plane for running a complete local media stack on ARM64 phones — **no root, no Docker, no Termux, and no Fishbowl fork**.

## Services Included
| Service | Port | Runtime |
| :--- | :--- | :--- |
| **Jellyfin Server** | `8096` | Shared `.NET 10` (Bionic ARM64) + FFmpeg |
| **Sonarr** | `8989` | Shared `.NET 10` (framework-dependent) |
| **Radarr** | `7878` | Shared `.NET 10` (framework-dependent) |
| **Prowlarr** | `9696` | Shared `.NET 10` (framework-dependent) |
| **Transmission** | `9091` | Native Bionic ARM64 C++ daemon |

*(Seerr is intentionally omitted to avoid bundling a Node.js runtime and save RAM/storage.)*

## Target Hardware
- **Primary:** Poco M2 Pro (6 GB RAM, Snapdragon 720G, stock MIUI Android 11 / API 30)
- **Future:** OnePlus Nord 5 (Snapdragon 8s Gen 3, Android 15+ / OxygenOS 15+, 16 KB page-size aligned, `specialUse` foreground service to avoid Android 15's 6-hour `dataSync` timeout)

## Features (Full v1)
- **Material 3 Expressive UI** (`material3:1.5.0`, `MaterialExpressiveTheme`, `MotionScheme.expressive()`, wavy progress indicators, dynamic colors on Android 12+ with oceanic slate fallback on Android 11)
- **Foreground Service Supervisor** (`specialUse`, wake lock, Wi-Fi lock, per-service health checks, crash backoff, live RSS/uptime, `.NET` Workstation GC + thread caps tuned for 6 GB RAM, dynamic DNS `resolv.conf`)
- **Modular Runtime Manager** (slim APK + HTTPS SHA-256 verified runtime pack downloader & local `.tar.xz`/`.tar.gz`/`.zip` importer with ZipSlip/symlink protections and atomic swaps)
- **Embedded Web Consoles** (per-service WebView with clean renderer teardown on dispose)
- **Live Logs** (2,500-entry ring buffer, service filter, search, share/export)
- **Auto-Wire** (reads `*arr` `config.xml` API keys & wires Transmission → Sonarr/Radarr, Prowlarr → Sonarr/Radarr, and shared `/MobileARR/Media/{Movies,TV}` + `/Downloads`)
- **Backup & Restore** (portable SHA-256 verified `.tar.gz` archive of all 5 services' configs & databases for one-tap migration from Poco M2 Pro → OnePlus Nord 5)
- **OEM Keep-Alive Guide** (auto-detects Xiaomi/MIUI and OnePlus/OxygenOS with live permission checks and direct settings deep-links)

## Building
```bash
# Unit tests
./gradlew testDebugUnitTest

# Debug APK
./gradlew assembleDebug
```

## Runtime Packs & Native Launchers
MobileARR intentionally ships as a slim APK without embedded server binaries.

1. Run `.github/workflows/build-runtimes.yml` (or cross-compile `native/dotnet-host/` with NDK r28) to build **16 KB-aligned** `libmobilearr_dotnet.so` and place it (plus your Bionic `libtransmission_daemon.so`) in `app/src/main/jniLibs/arm64-v8a/`.
2. Stage your runtime directories (`dotnet10/`, `ffmpeg/`, `jellyfin/`, `sonarr/`, `radarr/`, `prowlarr/`, `transmission/`) and run:
   ```bash
   ./native/scripts/build-runtime-packs.sh ./staged ./dist https://github.com/<you>/mobilearr-runtimes/releases/download/v1.0.0
   ```
3. Point MobileARR's **Runtimes → HTTPS Manifest URL** to your published `runtime-manifest.json` (or use **Import** per pack offline).
