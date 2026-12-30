package dev.mobilearr.app.runtime

import dev.mobilearr.app.model.RuntimeKind
import dev.mobilearr.app.model.RuntimePack
import org.json.JSONArray
import org.json.JSONObject

object RuntimeManifest {

    fun parseJson(raw: String): List<RuntimePack> {
        val root = JSONObject(raw)
        val array = root.optJSONArray("packs") ?: JSONArray()
        val result = mutableListOf<RuntimePack>()
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            val kindRaw = obj.optString("kind", "APP_BUNDLE")
            val kind = runCatching { RuntimeKind.valueOf(kindRaw.uppercase()) }
                .getOrDefault(RuntimeKind.APP_BUNDLE)
            val pack = RuntimePack(
                id = obj.getString("id"),
                name = obj.optString("name", obj.getString("id")),
                description = obj.optString("description", ""),
                version = obj.optString("version", "0.0.0"),
                kind = kind,
                archiveFormat = obj.optString("archiveFormat", "tar.xz"),
                url = obj.optString("url", ""),
                sha256 = obj.optString("sha256", "").lowercase(),
                sizeBytes = obj.optLong("sizeBytes", 0L),
                anchorFile = obj.optString("anchorFile", ""),
            )
            result.add(pack)
        }
        return result
    }

    /**
     * Built-in catalog describing the 7 modular packs required for MobileARR.
     * Note: Seerr is intentionally excluded per project requirements.
     * SHA-256 values are populated when a live runtime-manifest.json is fetched
     * from GitHub Releases or imported locally.
     */
    fun defaultCatalog(): List<RuntimePack> = listOf(
        RuntimePack(
            id = "dotnet10",
            name = "Core .NET 10 + ASP.NET Core 10 (Bionic ARM64)",
            description = "Shared runtime + SQLite/ICU/OpenSSL/SkiaSharp helpers for Jellyfin, Sonarr, Radarr & Prowlarr.",
            version = "10.0.16-2",
            kind = RuntimeKind.CORE_RUNTIME,
            archiveFormat = "tar.xz",
            url = "",
            sha256 = "",
            sizeBytes = 28L * 1024L * 1024L,
            anchorFile = "shared/Microsoft.NETCore.App",
        ),
        RuntimePack(
            id = "ffmpeg",
            name = "Jellyfin FFmpeg (ARM64 Bionic)",
            description = "Media probing & transcoding toolchain matched to Jellyfin Server.",
            version = "12.4-4",
            kind = RuntimeKind.MEDIA_TOOL,
            archiveFormat = "tar.xz",
            url = "",
            sha256 = "",
            sizeBytes = 10L * 1024L * 1024L,
            anchorFile = "ffmpeg",
        ),
        RuntimePack(
            id = "jellyfin",
            name = "Jellyfin Server",
            description = "Native Bionic Jellyfin Server assemblies + web UI.",
            version = "12.4-4",
            kind = RuntimeKind.APP_BUNDLE,
            archiveFormat = "tar.xz",
            url = "",
            sha256 = "",
            sizeBytes = 42L * 1024L * 1024L,
            anchorFile = "jellyfin.dll",
        ),
        RuntimePack(
            id = "sonarr",
            name = "Sonarr",
            description = "Native Bionic TV series manager.",
            version = "4.0.20.3014-3",
            kind = RuntimeKind.APP_BUNDLE,
            archiveFormat = "tar.xz",
            url = "",
            sha256 = "",
            sizeBytes = 16L * 1024L * 1024L,
            anchorFile = "Sonarr.dll",
        ),
        RuntimePack(
            id = "radarr",
            name = "Radarr",
            description = "Native Bionic movie manager.",
            version = "7.1.2.11103-1",
            kind = RuntimeKind.APP_BUNDLE,
            archiveFormat = "tar.xz",
            url = "",
            sha256 = "",
            sizeBytes = 16L * 1024L * 1024L,
            anchorFile = "Radarr.dll",
        ),
        RuntimePack(
            id = "prowlarr",
            name = "Prowlarr",
            description = "Native Bionic indexer manager & sync.",
            version = "3.2.1.5871-1",
            kind = RuntimeKind.APP_BUNDLE,
            archiveFormat = "tar.xz",
            url = "",
            sha256 = "",
            sizeBytes = 15L * 1024L * 1024L,
            anchorFile = "Prowlarr.dll",
        ),
        RuntimePack(
            id = "transmission",
            name = "Transmission Daemon",
            description = "Native Bionic BitTorrent web UI assets & libs.",
            version = "4.1.5-1",
            kind = RuntimeKind.APP_BUNDLE,
            archiveFormat = "tar.xz",
            url = "",
            sha256 = "",
            sizeBytes = 6L * 1024L * 1024L,
            anchorFile = "web/index.html",
        ),
    )
}
