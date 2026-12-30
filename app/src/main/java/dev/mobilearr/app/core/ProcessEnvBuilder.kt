package dev.mobilearr.app.core

import dev.mobilearr.app.model.ServiceId
import java.io.File

/**
 * Generates clean, predictable process environments tuned for mobile ARM64 hardware.
 * Workstation GC and capped thread pools keep RAM low on 6 GB devices
 * while still allowing healthy headroom on 8–12 GB devices.
 */
object ProcessEnvBuilder {

    fun build(
        service: ServiceId,
        port: Int,
        totalRamMb: Long,
        lowMemoryMode: Boolean,
        nativeLibDir: File,
        dotNetRuntimeDir: File,
        configDir: File,
        cacheDir: File,
        tmpDir: File,
        resolvConf: File,
        caBundle: File,
        ffmpegDir: File?,
        bindLan: Boolean,
        dnsServers: List<String> = emptyList(),
    ): Map<String, String> {
        val env = linkedMapOf<String, String>()
        val constrained = lowMemoryMode || totalRamMb in 1..6200

        env["HOME"] = configDir.absolutePath
        env["TMPDIR"] = tmpDir.absolutePath
        env["TEMP"] = tmpDir.absolutePath
        env["TMP"] = tmpDir.absolutePath
        env["XDG_CONFIG_HOME"] = configDir.absolutePath
        env["XDG_DATA_HOME"] = File(configDir, "data").absolutePath
        env["XDG_CACHE_HOME"] = cacheDir.absolutePath

        // Android linker & native library resolution
        val runtimesRoot = dotNetRuntimeDir.parentFile
        val ldPaths = buildList {
            add(nativeLibDir.absolutePath)
            add(dotNetRuntimeDir.absolutePath)
            listOf(
                File(dotNetRuntimeDir, "lib"),
                File(dotNetRuntimeDir, "shared"),
                ffmpegDir,
                ffmpegDir?.let { File(it, "lib") },
                runtimesRoot?.let { File(it, "${service.id}/lib") },
                runtimesRoot?.let { File(it, "transmission/lib") },
            ).forEach { dir ->
                if (dir != null && dir.exists()) add(dir.absolutePath)
            }
        }.distinct()
        env["LD_LIBRARY_PATH"] = ldPaths.joinToString(":")

        // DNS & TLS roots for Bionic processes (no hardcoded Termux paths)
        env["MOBILEARR_RESOLV_CONF"] = resolvConf.absolutePath
        if (dnsServers.isNotEmpty()) {
            env["MOBILEARR_DNS_SERVERS"] = dnsServers.joinToString(",")
        }
        val effectiveCa = when {
            caBundle.exists() -> caBundle
            File(dotNetRuntimeDir, "cacert.pem").exists() -> File(dotNetRuntimeDir, "cacert.pem")
            else -> null
        }
        if (effectiveCa != null) {
            env["SSL_CERT_FILE"] = effectiveCa.absolutePath
            env["CURL_CA_BUNDLE"] = effectiveCa.absolutePath
        }
        env["OPENSSL_CONF"] = "/dev/null"

        val bindHost = if (bindLan) "0.0.0.0" else "127.0.0.1"
        env["MOBILEARR_SERVICE"] = service.id
        env["MOBILEARR_PORT"] = port.toString()
        env["MOBILEARR_BIND_HOST"] = bindHost

        if (service.isDotNet) {
            env["DOTNET_ROOT"] = dotNetRuntimeDir.absolutePath
            env["DOTNET_CLI_TELEMETRY_OPTOUT"] = "1"
            env["DOTNET_NOLOGO"] = "1"
            env["DOTNET_EnableDiagnostics"] = "0"
            // Workstation GC avoids multi-heap server GC ballooning across 4 .NET processes
            env["DOTNET_gcServer"] = "0"
            env["DOTNET_GCConserveMemory"] = if (constrained) "7" else "4"
            env["DOTNET_GCHeapHardLimitPercent"] = when {
                service == ServiceId.JELLYFIN && constrained -> "25"
                service == ServiceId.JELLYFIN -> "35"
                constrained -> "12"
                else -> "18"
            }
            val maxWorkers = when {
                service == ServiceId.JELLYFIN && constrained -> "8"
                service == ServiceId.JELLYFIN -> "12"
                constrained -> "4"
                else -> "8"
            }
            env["DOTNET_ThreadPool_ForceMaxWorkerThreads"] = maxWorkers
            env["ASPNETCORE_URLS"] = "http://$bindHost:$port"
            env["DOTNET_SYSTEM_GLOBALIZATION_INVARIANT"] = "false"
            val shim = File(nativeLibDir, "libmobilearr_shim.so")
            if (shim.exists()) {
                env["LD_PRELOAD"] = shim.absolutePath
            }
            val packagedFfprobe = File(nativeLibDir, "libffprobe.so")
            when {
                packagedFfprobe.exists() -> env["MOBILEARR_FFPROBE"] = packagedFfprobe.absolutePath
                ffmpegDir != null -> env["MOBILEARR_FFPROBE"] = File(ffmpegDir, "ffprobe").absolutePath
            }
        }

        if (service == ServiceId.JELLYFIN) {
            env["JELLYFIN_DATA_DIR"] = File(configDir, "data").absolutePath
            env["JELLYFIN_CONFIG_DIR"] = configDir.absolutePath
            env["JELLYFIN_LOG_DIR"] = File(configDir, "logs").absolutePath
            env["JELLYFIN_CACHE_DIR"] = cacheDir.absolutePath
            val packagedFfmpeg = File(nativeLibDir, "libffmpeg.so")
            when {
                packagedFfmpeg.exists() -> env["JELLYFIN_FFMPEG"] = packagedFfmpeg.absolutePath
                ffmpegDir != null -> env["JELLYFIN_FFMPEG"] = File(ffmpegDir, "ffmpeg").absolutePath
            }
        }

        if (service == ServiceId.TRANSMISSION) {
            env["TRANSMISSION_HOME"] = configDir.absolutePath
            val webHome = File(dotNetRuntimeDir.parentFile ?: configDir, "transmission/web")
            if (webHome.exists()) {
                env["TRANSMISSION_WEB_HOME"] = webHome.absolutePath
            }
        }

        return env
    }
}
