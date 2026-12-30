package dev.mobilearr.app.core

import android.content.Context
import android.os.Environment
import dev.mobilearr.app.model.ServiceId
import java.io.File

/**
 * Single source of truth for MobileARR's directory layout.
 *
 * Internal private storage holds runtimes, configs, databases, and logs.
 * Shared media storage holds movies, TV shows, and download staging so every
 * service can import/hardlink/move media without duplicating flash storage.
 */
class AppPaths(private val context: Context) {

    val filesRoot: File get() = context.filesDir
    val nativeLibDir: File get() = File(context.applicationInfo.nativeLibraryDir)

    val runtimesDir: File get() = File(filesRoot, "runtimes")
    val stagingDir: File get() = File(filesRoot, "staging")
    val configsDir: File get() = File(filesRoot, "configs")
    val etcDir: File get() = File(filesRoot, "etc")
    val tmpDir: File get() = File(context.cacheDir, "server_tmp")
    val logsDir: File get() = File(context.cacheDir, "logs")
    val backupsDir: File get() = File(filesRoot, "backups")
    val installedStateFile: File get() = File(runtimesDir, "installed.json")
    val resolvConfFile: File get() = File(etcDir, "resolv.conf")
    val hostsFile: File get() = File(etcDir, "hosts")
    val caBundleFile: File get() = File(etcDir, "cacert.pem")

    fun runtimeDir(id: String): File = File(runtimesDir, id)
    fun configDir(service: ServiceId): File = File(configsDir, service.id)
    fun dataDir(service: ServiceId): File = File(configDir(service), "data")
    fun cacheDir(service: ServiceId): File = File(configDir(service), "cache")

    fun mediaRoot(customPath: String? = null): File {
        if (!customPath.isNullOrBlank()) return File(customPath)
        val external = Environment.getExternalStorageDirectory()
        return File(external, "MobileARR")
    }

    fun moviesDir(customMediaRoot: String? = null): File = File(mediaRoot(customMediaRoot), "Media/Movies")
    fun tvDir(customMediaRoot: String? = null): File = File(mediaRoot(customMediaRoot), "Media/TV")
    fun downloadsDir(customMediaRoot: String? = null): File = File(mediaRoot(customMediaRoot), "Downloads")
    fun incompleteDownloadsDir(customMediaRoot: String? = null): File = File(mediaRoot(customMediaRoot), "Downloads/incomplete")

    fun ensureBaseDirectories(customMediaRoot: String? = null) {
        listOf(runtimesDir, stagingDir, configsDir, etcDir, tmpDir, logsDir, backupsDir)
            .forEach { it.mkdirs() }
        ServiceId.entries.forEach { service ->
            configDir(service).mkdirs()
            dataDir(service).mkdirs()
            cacheDir(service).mkdirs()
        }
        try {
            listOf(
                moviesDir(customMediaRoot),
                tvDir(customMediaRoot),
                downloadsDir(customMediaRoot),
                incompleteDownloadsDir(customMediaRoot),
            ).forEach { it.mkdirs() }
        } catch (_: SecurityException) {
            // Shared storage permission may not be granted yet.
        }
    }

    fun dotNetLauncher(): File = File(nativeLibDir, "libmobilearr_dotnet.so")
    fun transmissionLauncher(): File = File(nativeLibDir, "libtransmission_daemon.so")
    fun ffmpegLauncher(): File = File(nativeLibDir, "libffmpeg.so")

    fun hasPackagedNativeLauncher(file: File): Boolean = file.exists() && file.canExecute()
}
