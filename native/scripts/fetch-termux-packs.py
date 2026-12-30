#!/usr/bin/env python3
"""
Fetch and stage native Android Bionic ARM64 runtime packs directly from the
official Termux main APT repository (packages.termux.dev) with SHA-256 verification.

Outputs:
  <out_dir>/staged/{dotnet10,ffmpeg,jellyfin,sonarr,radarr,prowlarr,transmission}/
  <out_dir>/jniLibs/arm64-v8a/{libtransmission_daemon.so,libffmpeg.so}
  <out_dir>/cacert.pem
  <out_dir>/packs/mobilearr-<id>-arm64.tar.xz
  <out_dir>/packs/runtime-manifest.json
"""

import argparse
import hashlib
import json
import os
import re
import shutil
import subprocess
import sys
import tempfile
import urllib.request
from pathlib import Path

TERMUX_BASE = "https://packages.termux.dev/apt/termux-main"
INDEX_URL = f"{TERMUX_BASE}/dists/stable/main/binary-aarch64/Packages"
TERMUX_PREFIX = "data/data/com.termux/files/usr"

# Skip packages already provided by Android OS or irrelevant to headless servers
SKIP_DEPS = {
    "apt", "bash", "busybox", "coreutils", "debianutils", "dpkg", "findutils",
    "ncurses", "readline", "sed", "sh", "tar",
    "mono",  # Sonarr runs on .NET 10; we only need libe_sqlite3 & libcurl
}

RUNTIME_GROUPS = {
    "dotnet10": [
        "dotnet-host-10.0",
        "dotnet-hostfxr-10.0",
        "dotnet-runtime-10.0",
        "aspnetcore-runtime-10.0",
        "libesqlite3",
        "libskiasharp",
        "ca-certificates",
    ],
    "ffmpeg": ["jellyfin-ffmpeg"],
    "jellyfin": ["jellyfin-server"],
    "sonarr": ["sonarr", "libsqlite"],
    "radarr": ["radarr"],
    "prowlarr": ["prowlarr"],
    "transmission": ["transmission"],
}

ANCHORS = {
    "dotnet10": ("Core .NET 10 + ASP.NET Core 10 (Bionic ARM64)", "Shared runtime + SQLite/ICU/OpenSSL/SkiaSharp helpers for Jellyfin, Sonarr, Radarr & Prowlarr.", "CORE_RUNTIME", "shared/Microsoft.NETCore.App"),
    "ffmpeg": ("Jellyfin FFmpeg (ARM64 Bionic)", "Media probing & transcoding toolchain matched to Jellyfin Server.", "MEDIA_TOOL", "ffmpeg"),
    "jellyfin": ("Jellyfin Server", "Native Bionic Jellyfin Server assemblies + web UI.", "APP_BUNDLE", "jellyfin.dll"),
    "sonarr": ("Sonarr", "Native Bionic TV series manager.", "APP_BUNDLE", "Sonarr.dll"),
    "radarr": ("Radarr", "Native Bionic movie manager.", "APP_BUNDLE", "Radarr.dll"),
    "prowlarr": ("Prowlarr", "Native Bionic indexer manager & sync.", "APP_BUNDLE", "Prowlarr.dll"),
    "transmission": ("Transmission Daemon", "Native Bionic BitTorrent web UI assets & libs.", "APP_BUNDLE", "web/index.html"),
}


def parse_apt_index(text: str) -> dict:
    pkgs = {}
    for block in text.strip().split("\n\n"):
        entry = {}
        for line in block.splitlines():
            if ": " in line and not line.startswith(" "):
                k, v = line.split(": ", 1)
                entry[k.strip()] = v.strip()
        if "Package" in entry and "Filename" in entry:
            pkgs[entry["Package"]] = entry
    return pkgs


def parse_deps(dep_str: str) -> list:
    out = []
    for part in dep_str.split(","):
        part = part.strip()
        if not part:
            continue
        first_alt = part.split("|")[0].strip()
        name = re.split(r"[\s(]", first_alt, maxsplit=1)[0].strip()
        if name and name not in SKIP_DEPS:
            out.append(name)
    return out


def resolve_closure(index: dict, seeds: list, exclude: set) -> list:
    visited = []
    seen = set(exclude)
    queue = list(seeds)
    while queue:
        pkg = queue.pop(0)
        if pkg in seen or pkg not in index:
            continue
        seen.add(pkg)
        visited.append(pkg)
        for dep in parse_deps(index[pkg].get("Depends", "")):
            if dep not in seen and dep not in exclude:
                queue.append(dep)
    return visited


def sha256_file(path: Path) -> str:
    h = hashlib.sha256()
    with path.open("rb") as f:
        for chunk in iter(lambda: f.read(1024 * 1024), b""):
            h.update(chunk)
    return h.hexdigest()


def download_and_extract_deb(entry: dict, cache_dir: Path, extract_root: Path):
    filename = entry["Filename"]
    expected_sha = entry.get("SHA256", "").lower()
    deb_path = cache_dir / Path(filename).name
    if not deb_path.exists():
        url = f"{TERMUX_BASE}/{filename}"
        print(f"  ↓ {entry['Package']} {entry.get('Version', '')}")
        urllib.request.urlretrieve(url, deb_path)
    if expected_sha:
        actual = sha256_file(deb_path)
        if actual != expected_sha:
            deb_path.unlink(missing_ok=True)
            raise RuntimeError(f"SHA-256 mismatch for {deb_path.name}: {actual} != {expected_sha}")
    subprocess.run(["dpkg-deb", "-x", str(deb_path), str(extract_root)], check=True)


def copy_tree_contents(src: Path, dst: Path):
    if not src.exists():
        return
    dst.mkdir(parents=True, exist_ok=True)
    for item in src.rglob("*"):
        rel = item.relative_to(src)
        target = dst / rel
        if item.is_symlink():
            # Materialize internal symlinks as real files so Android archive extraction
            # never rejects symlinks or breaks versioned SONAMEs (e.g., libfoo.so.1).
            resolved = item.resolve()
            if resolved.is_file():
                target.parent.mkdir(parents=True, exist_ok=True)
                shutil.copy2(resolved, target)
            continue
        if item.is_dir():
            target.mkdir(parents=True, exist_ok=True)
        elif item.is_file():
            target.parent.mkdir(parents=True, exist_ok=True)
            shutil.copy2(item, target)


def stage_group(group_id: str, usr_root: Path, staged_root: Path, jnilibs_dir: Path):
    out = staged_root / group_id
    if out.exists():
        shutil.rmtree(out)
    out.mkdir(parents=True, exist_ok=True)

    lib_dir = usr_root / "lib"
    share_dir = usr_root / "share"
    bin_dir = usr_root / "bin"
    opt_dir = usr_root / "opt"

    if group_id == "dotnet10":
        dotnet_src = lib_dir / "dotnet"
        if not dotnet_src.exists():
            dotnet_src = opt_dir / "dotnet"
        copy_tree_contents(dotnet_src, out)
        # Bundle shared native .so libs needed by .NET/SQLite/SkiaSharp/OpenSSL/ICU.
        # Exclude unversioned SONAMEs that collide with Android's /system/lib64/
        # (libEGL.so, libGLES*.so, libGL*.so, liblzma.so) so child processes like
        # libffmpeg.so / libffprobe.so keep linking against real OS libgui/libunwindstack,
        # while versioned SONAMEs (libEGL.so.1, libGLESv2.so.2, liblzma.so.5) stay for SkiaSharp.
        system_colliding = {
            "libEGL.so", "libGLESv1_CM.so", "libGLESv2.so", "libGL.so", "libGLX.so", "liblzma.so",
        }
        dst_lib = out / "lib"
        dst_lib.mkdir(parents=True, exist_ok=True)
        for p in lib_dir.iterdir():
            if p.name in system_colliding:
                continue
            if p.is_file() or (p.is_symlink() and p.resolve().is_file()):
                if ".so" in p.name:
                    shutil.copy2(p.resolve(), dst_lib / p.name)
        ca = usr_root / "etc/tls/cert.pem"
        if ca.exists():
            shutil.copy2(ca, out / "cacert.pem")

    elif group_id == "ffmpeg":
        system_colliding = {
            "libEGL.so", "libGLESv1_CM.so", "libGLESv2.so", "libGL.so", "libGLX.so", "liblzma.so",
        }
        dst_lib = out / "lib"
        dst_lib.mkdir(parents=True, exist_ok=True)
        for p in lib_dir.iterdir():
            if p.name in system_colliding:
                continue
            if p.is_file() or (p.is_symlink() and p.resolve().is_file()):
                if ".so" in p.name:
                    shutil.copy2(p.resolve(), dst_lib / p.name)
        jf_opt_lib = opt_dir / "jellyfin/lib"
        if jf_opt_lib.exists():
            for p in jf_opt_lib.iterdir():
                if (p.is_file() or (p.is_symlink() and p.resolve().is_file())) and ".so" in p.name:
                    shutil.copy2(p.resolve(), dst_lib / p.name)
        for exe in ("ffmpeg", "ffprobe"):
            for cand in (opt_dir / f"jellyfin/bin/{exe}", lib_dir / f"jellyfin-ffmpeg/{exe}", bin_dir / exe):
                if cand.exists():
                    shutil.copy2(cand.resolve(), out / exe)
                    shutil.copy2(cand.resolve(), jnilibs_dir / f"lib{exe}.so")
                    break

    elif group_id in ("jellyfin", "sonarr", "radarr", "prowlarr"):
        candidates = [
            lib_dir / group_id,
            opt_dir / group_id,
            share_dir / group_id,
            lib_dir / f"{group_id}-server",
            opt_dir / f"{group_id}-server",
        ]
        found = next((c for c in candidates if c.exists()), None)
        if not found:
            raise RuntimeError(f"Could not find extracted directory for {group_id} under {usr_root}")
        copy_tree_contents(found, out)
        # Preserve any jellyfin-web directory alongside jellyfin.dll
        if group_id == "jellyfin":
            for web_cand in (share_dir / "jellyfin/web", opt_dir / "jellyfin/jellyfin-web", lib_dir / "jellyfin/jellyfin-web"):
                if web_cand.exists() and not (out / "jellyfin-web").exists():
                    copy_tree_contents(web_cand, out / "jellyfin-web")
        # Materialize libsqlite3.so.0 for Sonarr's System.Data.SQLite P/Invoke
        if group_id == "sonarr":
            for p in lib_dir.iterdir():
                if p.name.startswith("libsqlite3.so") and (p.is_file() or (p.is_symlink() and p.resolve().is_file())):
                    shutil.copy2(p.resolve(), out / "libsqlite3.so.0")
                    break
        # Include any package-specific .so files directly under lib/
        extra_lib = out / "lib"
        for p in lib_dir.iterdir():
            if (p.is_file() or (p.is_symlink() and p.resolve().is_file())) and ".so" in p.name:
                extra_lib.mkdir(parents=True, exist_ok=True)
                shutil.copy2(p.resolve(), extra_lib / p.name)

    elif group_id == "transmission":
        tx_web = share_dir / "transmission/public_html"
        if not tx_web.exists():
            tx_web = share_dir / "transmission/web"
        copy_tree_contents(tx_web, out / "web")
        dst_lib = out / "lib"
        dst_lib.mkdir(parents=True, exist_ok=True)
        for p in lib_dir.iterdir():
            if (p.is_file() or (p.is_symlink() and p.resolve().is_file())) and ".so" in p.name:
                shutil.copy2(p.resolve(), dst_lib / p.name)
        daemon = bin_dir / "transmission-daemon"
        if daemon.exists():
            shutil.copy2(daemon.resolve(), jnilibs_dir / "libtransmission_daemon.so")


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--out", required=True, help="Output directory")
    parser.add_argument("--base-url", required=True, help="HTTPS release download base URL")
    args = parser.parse_args()

    out_dir = Path(args.out).resolve()
    staged_root = out_dir / "staged"
    packs_dir = out_dir / "packs"
    jnilibs_dir = out_dir / "jniLibs/arm64-v8a"
    cache_dir = out_dir / "deb_cache"
    for d in (staged_root, packs_dir, jnilibs_dir, cache_dir):
        d.mkdir(parents=True, exist_ok=True)

    print(f"Fetching Termux index: {INDEX_URL}")
    with urllib.request.urlopen(INDEX_URL, timeout=60) as resp:
        index = parse_apt_index(resp.read().decode("utf-8", errors="replace"))
    print(f"Indexed {len(index)} aarch64 packages.")

    base_dotnet_closure = set()
    manifest_packs = []

    for group_id, seeds in RUNTIME_GROUPS.items():
        print(f"\n=== Staging {group_id} ===")
        exclude = set() if group_id == "dotnet10" else base_dotnet_closure
        # Never re-bundle dotnet10 or jellyfin-ffmpeg inside app bundles
        if group_id in ("jellyfin", "sonarr", "radarr", "prowlarr"):
            exclude = exclude | {"jellyfin-ffmpeg", "ffmpeg"}
        closure = resolve_closure(index, seeds, exclude)
        if group_id == "dotnet10":
            base_dotnet_closure = set(closure)

        with tempfile.TemporaryDirectory() as tmp:
            extract_root = Path(tmp)
            for pkg in closure:
                download_and_extract_deb(index[pkg], cache_dir, extract_root)
            usr_root = extract_root / TERMUX_PREFIX
            stage_group(group_id, usr_root, staged_root, jnilibs_dir)

        primary_pkg = seeds[-1] if group_id == "dotnet10" else seeds[0]
        if group_id == "dotnet10":
            primary_pkg = "dotnet-runtime-10.0"
        version = index.get(primary_pkg, {}).get("Version", "latest")

        archive_name = f"mobilearr-{group_id}-arm64.tar.xz"
        archive_path = packs_dir / archive_name
        print(f"  → Packing {archive_name}")
        subprocess.run(
            ["tar", "--sort=name", "--owner=0", "--group=0", "--numeric-owner", "-cJf", str(archive_path), "-C", str(staged_root / group_id), "."],
            check=True,
        )
        name, desc, kind, anchor = ANCHORS[group_id]
        manifest_packs.append({
            "id": group_id,
            "name": name,
            "description": desc,
            "version": version,
            "kind": kind,
            "archiveFormat": "tar.xz",
            "url": f"{args.base_url.rstrip('/')}/{archive_name}",
            "sha256": sha256_file(archive_path),
            "sizeBytes": archive_path.stat().st_size,
            "anchorFile": anchor,
        })

    manifest_path = packs_dir / "runtime-manifest.json"
    manifest = {
        "schemaVersion": 1,
        "abi": "arm64-v8a",
        "source": "packages.termux.dev/apt/termux-main",
        "packs": manifest_packs,
    }
    manifest_path.write_text(json.dumps(manifest, indent=2), encoding="utf-8")
    print(f"\nDone! Wrote {manifest_path} ({len(manifest_packs)} packs).")


if __name__ == "__main__":
    main()
