package dev.mobilearr.app.runtime

import dev.mobilearr.app.core.AppPaths
import dev.mobilearr.app.core.LogBuffer
import dev.mobilearr.app.model.InstalledRuntime
import dev.mobilearr.app.model.RuntimeInstallProgress
import dev.mobilearr.app.model.RuntimePack
import dev.mobilearr.app.model.ServiceId
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException
import java.security.MessageDigest
import java.util.concurrent.TimeUnit

class RuntimeManager(
    private val paths: AppPaths,
    private val logBuffer: LogBuffer,
) {
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(120, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    private val _catalog = MutableStateFlow(RuntimeManifest.defaultCatalog())
    val catalog: StateFlow<List<RuntimePack>> = _catalog.asStateFlow()

    private val _installed = MutableStateFlow<Map<String, InstalledRuntime>>(emptyMap())
    val installed: StateFlow<Map<String, InstalledRuntime>> = _installed.asStateFlow()

    private val _progress = MutableStateFlow<RuntimeInstallProgress?>(null)
    val progress: StateFlow<RuntimeInstallProgress?> = _progress.asStateFlow()

    init {
        loadInstalledState()
    }

    fun loadInstalledState() {
        val file = paths.installedStateFile
        if (!file.exists()) {
            _installed.value = emptyMap()
            return
        }
        try {
            val root = JSONObject(file.readText())
            val map = mutableMapOf<String, InstalledRuntime>()
            val keys = root.keys()
            while (keys.hasNext()) {
                val id = keys.next()
                val obj = root.getJSONObject(id)
                map[id] = InstalledRuntime(
                    id = id,
                    version = obj.optString("version", "installed"),
                    sha256 = obj.optString("sha256", ""),
                    installedAtMs = obj.optLong("installedAtMs", 0L),
                )
            }
            _installed.value = map
        } catch (e: Exception) {
            logBuffer.warn("runtime", "Failed to read installed runtime state: ${e.message}")
        }
    }

    private fun saveInstalledState(map: Map<String, InstalledRuntime>) {
        paths.runtimesDir.mkdirs()
        val root = JSONObject()
        map.forEach { (id, info) ->
            root.put(
                id,
                JSONObject()
                    .put("version", info.version)
                    .put("sha256", info.sha256)
                    .put("installedAtMs", info.installedAtMs),
            )
        }
        val tmp = File(paths.runtimesDir, "installed.json.tmp")
        tmp.writeText(root.toString(2))
        if (!tmp.renameTo(paths.installedStateFile)) {
            paths.installedStateFile.writeText(root.toString(2))
            tmp.delete()
        }
        _installed.value = map
    }

    fun isPackHealthy(pack: RuntimePack): Boolean {
        val dir = paths.runtimeDir(pack.id)
        if (!dir.exists()) return false
        if (pack.anchorFile.isBlank()) return dir.listFiles()?.isNotEmpty() == true
        return File(dir, pack.anchorFile).exists()
    }

    fun isUpdateAvailable(pack: RuntimePack): Boolean {
        if (!isPackHealthy(pack)) return false
        val inst = _installed.value[pack.id] ?: return false
        if (pack.url.isBlank() || !pack.url.startsWith("https://")) return false
        return isUpdateAvailable(installed = inst, candidate = pack)
    }

    fun isServiceRuntimeReady(service: ServiceId): Boolean {
        val packsById = _catalog.value.associateBy { it.id }
        val runtimeFilesReady = service.requiredRuntimeIds.all { id ->
            val pack = packsById[id]
            if (pack != null) isPackHealthy(pack) else paths.runtimeDir(id).exists()
        }
        if (!runtimeFilesReady) return false
        return if (service.isDotNet) {
            paths.hasPackagedNativeLauncher(paths.dotNetLauncher())
        } else {
            paths.hasPackagedNativeLauncher(paths.transmissionLauncher())
        }
    }

    fun missingRequirements(service: ServiceId): List<String> {
        val packsById = _catalog.value.associateBy { it.id }
        val missing = mutableListOf<String>()
        service.requiredRuntimeIds.forEach { id ->
            val pack = packsById[id]
            val ok = if (pack != null) isPackHealthy(pack) else paths.runtimeDir(id).exists()
            if (!ok) missing.add(pack?.name ?: id)
        }
        if (service.isDotNet && !paths.hasPackagedNativeLauncher(paths.dotNetLauncher())) {
            missing.add("libmobilearr_dotnet.so")
        }
        if (!service.isDotNet && !paths.hasPackagedNativeLauncher(paths.transmissionLauncher())) {
            missing.add("libtransmission_daemon.so")
        }
        return missing
    }

    suspend fun refreshManifest(
        manifestUrl: String,
    ): Result<List<RuntimePack>> = withContext(Dispatchers.IO) {
        if (manifestUrl.isBlank() || !manifestUrl.startsWith("https://")) {
            return@withContext Result.failure(IllegalArgumentException("Manifest URL must use HTTPS."))
        }
        try {
            val req = Request.Builder().url(manifestUrl).get().build()
            client.newCall(req).execute().use { res ->
                if (!res.isSuccessful) {
                    return@withContext Result.failure(IOException("HTTP ${res.code} while fetching manifest."))
                }
                val body = res.body.string()
                val parsed = RuntimeManifest.parseJson(body)
                if (parsed.isEmpty()) {
                    return@withContext Result.failure(IOException("Manifest contains no runtime packs."))
                }
                _catalog.value = parsed
                logBuffer.info("runtime", "Loaded manifest with ${parsed.size} runtime packs.")
                Result.success(parsed)
            }
        } catch (e: Exception) {
            logBuffer.warn("runtime", "Manifest refresh failed: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun downloadAndInstall(
        pack: RuntimePack,
    ): Result<InstalledRuntime> = withContext(Dispatchers.IO) {
        if (pack.url.isBlank() || !pack.url.startsWith("https://")) {
            return@withContext Result.failure(
                IllegalStateException("No HTTPS download URL configured for ${pack.name}. Refresh a manifest or import a local archive."),
            )
        }
        if (pack.sha256.length != 64) {
            return@withContext Result.failure(
                SecurityException("Refusing to install ${pack.name} without a valid 64-char SHA-256 checksum."),
            )
        }

        paths.stagingDir.mkdirs()
        val tempArchive = File(paths.stagingDir, "${pack.id}.${pack.archiveFormat}")
        try {
            _progress.value = RuntimeInstallProgress(pack.id, "Downloading", 0f, "Connecting…")
            val req = Request.Builder().url(pack.url).get().build()
            client.newCall(req).execute().use { res ->
                if (!res.isSuccessful) {
                    throw IOException("Download failed with HTTP ${res.code}")
                }
                val body = res.body
                val total = body.contentLength().takeIf { it > 0 } ?: pack.sizeBytes
                var downloaded = 0L
                val buf = ByteArray(64 * 1024)
                body.byteStream().use { input ->
                    FileOutputStream(tempArchive).use { output ->
                        var read = input.read(buf)
                        while (read != -1) {
                            output.write(buf, 0, read)
                            downloaded += read
                            val frac = if (total > 0) (downloaded.toFloat() / total.toFloat()).coerceIn(0f, 1f) else 0f
                            _progress.value = RuntimeInstallProgress(
                                pack.id,
                                "Downloading",
                                frac * 0.6f,
                                "${downloaded / (1024 * 1024)} MB",
                            )
                            read = input.read(buf)
                        }
                    }
                }
            }

            _progress.value = RuntimeInstallProgress(pack.id, "Verifying SHA-256", 0.65f, "Checking integrity…")
            val actualHash = sha256Hex(tempArchive)
            if (!actualHash.equals(pack.sha256, ignoreCase = true)) {
                throw SecurityException("SHA-256 mismatch for ${pack.name}. Expected ${pack.sha256.take(12)}…, got ${actualHash.take(12)}…")
            }

            installFromArchiveFile(pack, tempArchive, actualHash, pack.version)
        } catch (e: Exception) {
            logBuffer.error("runtime", "Install failed for ${pack.id}: ${e.message}")
            Result.failure(e)
        } finally {
            tempArchive.delete()
            _progress.value = null
        }
    }

    suspend fun importLocalArchive(
        pack: RuntimePack,
        archiveFile: File,
        versionLabel: String = "local",
    ): Result<InstalledRuntime> = withContext(Dispatchers.IO) {
        try {
            _progress.value = RuntimeInstallProgress(pack.id, "Hashing", 0.1f, archiveFile.name)
            val hash = sha256Hex(archiveFile)
            installFromArchiveFile(pack, archiveFile, hash, versionLabel)
        } catch (e: Exception) {
            logBuffer.error("runtime", "Local import failed for ${pack.id}: ${e.message}")
            Result.failure(e)
        } finally {
            _progress.value = null
        }
    }

    private fun installFromArchiveFile(
        pack: RuntimePack,
        archiveFile: File,
        verifiedSha256: String,
        versionLabel: String,
    ): Result<InstalledRuntime> {
        val stageDir = File(paths.stagingDir, "extract_${pack.id}")
        if (stageDir.exists()) stageDir.deleteRecursively()
        stageDir.mkdirs()

        _progress.value = RuntimeInstallProgress(pack.id, "Extracting", 0.72f, pack.name)
        val formatHint = ArchiveExtractor.detectFormat(archiveFile.name).ifBlank { pack.archiveFormat }
        ArchiveExtractor.extract(archiveFile, stageDir, formatHint) { frac ->
            _progress.value = RuntimeInstallProgress(pack.id, "Extracting", 0.72f + frac * 0.2f, pack.name)
        }

        // Unwrap a single top-level directory if present so anchor files sit directly in runtimeDir/<id>
        val effectiveRoot = unwrapSingleTopDir(stageDir, pack.anchorFile)
        val targetDir = paths.runtimeDir(pack.id)
        val backupDir = File(paths.stagingDir, "prev_${pack.id}")
        if (backupDir.exists()) backupDir.deleteRecursively()

        _progress.value = RuntimeInstallProgress(pack.id, "Activating", 0.95f, "Atomic swap…")
        if (targetDir.exists()) {
            targetDir.renameTo(backupDir)
        }
        val moved = effectiveRoot.renameTo(targetDir)
        if (!moved) {
            effectiveRoot.copyRecursively(targetDir, overwrite = true)
        }
        if (stageDir.exists()) stageDir.deleteRecursively()

        val record = InstalledRuntime(
            id = pack.id,
            version = versionLabel,
            sha256 = verifiedSha256,
            installedAtMs = System.currentTimeMillis(),
        )
        val updated = _installed.value.toMutableMap().apply { put(pack.id, record) }
        saveInstalledState(updated)
        if (backupDir.exists()) backupDir.deleteRecursively()

        logBuffer.info("runtime", "Installed ${pack.name} ($versionLabel, sha256=${verifiedSha256.take(12)}…)")
        return Result.success(record)
    }

    fun removePack(packId: String) {
        val dir = paths.runtimeDir(packId)
        if (dir.exists()) dir.deleteRecursively()
        val updated = _installed.value.toMutableMap().apply { remove(packId) }
        saveInstalledState(updated)
        logBuffer.info("runtime", "Removed runtime pack: $packId")
    }

    private fun unwrapSingleTopDir(stageDir: File, anchorFile: String): File {
        if (anchorFile.isNotBlank() && File(stageDir, anchorFile).exists()) return stageDir
        val children = stageDir.listFiles()?.filter { it.name != "__MACOSX" }.orEmpty()
        if (children.size == 1 && children[0].isDirectory) {
            return children[0]
        }
        return stageDir
    }

    companion object {
        fun isUpdateAvailable(installed: InstalledRuntime, candidate: RuntimePack): Boolean {
            val candidateHash = candidate.sha256.lowercase()
            if (candidateHash.length == 64 && installed.sha256.length == 64) {
                return !installed.sha256.equals(candidateHash, ignoreCase = true)
            }
            return candidate.version.isNotBlank() &&
                installed.version.isNotBlank() &&
                installed.version != "local" &&
                installed.version != candidate.version
        }

        fun sha256Hex(file: File): String {
            val digest = MessageDigest.getInstance("SHA-256")
            val buf = ByteArray(64 * 1024)
            FileInputStream(file).use { input ->
                var read = input.read(buf)
                while (read != -1) {
                    digest.update(buf, 0, read)
                    read = input.read(buf)
                }
            }
            return digest.digest().joinToString("") { "%02x".format(it) }
        }
    }
}
