#!/usr/bin/env bash
set -euo pipefail

# Packages staged runtime directories into deterministic .tar.xz bundles
# and emits runtime-manifest.json with exact byte sizes and SHA-256 hashes.
#
# Usage:
#   ./native/scripts/build-runtime-packs.sh <staged_dir> <output_dir> <base_https_url>

STAGED_DIR="${1:?Pass staged directory containing dotnet10/, ffmpeg/, jellyfin/, sonarr/, radarr/, prowlarr/, transmission/}"
OUT_DIR="${2:?Pass output directory for .tar.xz packs and runtime-manifest.json}"
BASE_URL="${3:?Pass HTTPS release download base URL (no trailing slash)}"

mkdir -p "$OUT_DIR"

python3 - "$STAGED_DIR" "$OUT_DIR" "$BASE_URL" <<'PY'
import hashlib, json, os, subprocess, sys

staged_dir, out_dir, base_url = sys.argv[1], sys.argv[2], sys.argv[3].rstrip("/")

specs = [
    ("dotnet10", ".NET 10 Runtime (Bionic ARM64)", "Shared runtime + SQLite/MonoPosix/OpenSSL helpers (16 KB aligned).", "10.0.16-2", "CORE_RUNTIME", "shared/Microsoft.NETCore.App"),
    ("ffmpeg", "FFmpeg (ARM64 Bionic)", "Media probing & transcoding toolchain for Jellyfin Server.", "12.4-4", "MEDIA_TOOL", "ffmpeg"),
    ("jellyfin", "Jellyfin Server", "Framework-dependent Jellyfin 12.4.x server + web client.", "12.4-4", "APP_BUNDLE", "jellyfin.dll"),
    ("sonarr", "Sonarr", "Automated TV series manager (framework-dependent .NET).", "4.0.20.3014-3", "APP_BUNDLE", "Sonarr.dll"),
    ("radarr", "Radarr", "Automated movie manager (framework-dependent .NET).", "7.1.2.11103-1", "APP_BUNDLE", "Radarr.dll"),
    ("prowlarr", "Prowlarr", "Indexer manager synced with Sonarr & Radarr.", "3.2.1.5871-1", "APP_BUNDLE", "Prowlarr.dll"),
    ("transmission", "Transmission Daemon", "Native Bionic ARM64 BitTorrent web UI assets.", "4.1.5-1", "APP_BUNDLE", "web/index.html"),
]

packs = []
for pid, name, desc, version, kind, anchor in specs:
    src = os.path.join(staged_dir, pid)
    if not os.path.isdir(src):
        print(f"Skipping {pid}: {src} not found")
        continue
    archive_name = f"mobilearr-{pid}-arm64.tar.xz"
    archive_path = os.path.join(out_dir, archive_name)
    print(f"Packing {pid} -> {archive_path}")
    subprocess.run(
        ["tar", "--sort=name", "--owner=0", "--group=0", "--numeric-owner", "-cJf", archive_path, "-C", src, "."],
        check=True,
    )
    h = hashlib.sha256()
    with open(archive_path, "rb") as f:
        for chunk in iter(lambda: f.read(1024 * 1024), b""):
            h.update(chunk)
    size = os.path.getsize(archive_path)
    packs.append({
        "id": pid,
        "name": name,
        "description": desc,
        "version": version,
        "kind": kind,
        "archiveFormat": "tar.xz",
        "url": f"{base_url}/{archive_name}",
        "sha256": h.hexdigest(),
        "sizeBytes": size,
        "anchorFile": anchor,
    })

manifest_path = os.path.join(out_dir, "runtime-manifest.json")
with open(manifest_path, "w", encoding="utf-8") as f:
    json.dump({"schemaVersion": 1, "abi": "arm64-v8a", "pageAlignmentBytes": 16384, "packs": packs}, f, indent=2)
print(f"Wrote {manifest_path} with {len(packs)} packs.")
PY
