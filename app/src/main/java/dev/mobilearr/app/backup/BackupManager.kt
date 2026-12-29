package dev.mobilearr.app.backup

import dev.mobilearr.app.core.AppPaths
import dev.mobilearr.app.core.LogBuffer
import dev.mobilearr.app.model.BackupRecord
import dev.mobilearr.app.model.ServiceId
import dev.mobilearr.app.runtime.ArchiveExtractor
import dev.mobilearr.app.runtime.RuntimeManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.apache.commons.compress.archivers.tar.TarArchiveEntry
import org.apache.commons.compress.archivers.tar.TarArchiveOutputStream
import org.apache.commons.compress.compressors.gzip.GzipCompressorOutputStream
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Creates and restores portable .tar.gz backups of all 5 services' configs,
 * SQLite databases, API keys, and metadata — making Poco M2 Pro -> OnePlus Nord 5
 * migration a single tap.
 */
class BackupManager(
    private val paths: AppPaths,
    private val logBuffer: LogBuffer,
) {
    suspend fun createBackup(
        includeServices: List<ServiceId> = ServiceId.entries,
    ): Result<BackupRecord> = withContext(Dispatchers.IO) {
        try {
            val record = createArchive(
                configsRoot = paths.configsDir,
                backupsDir = paths.backupsDir,
                includeServices = includeServices,
            )
            logBuffer.info("backup", "Created backup ${record.fileName} (${record.sizeBytes / 1024} KB)")
            Result.success(record)
        } catch (e: Exception) {
            logBuffer.error("backup", "Backup failed: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun restoreBackup(archiveFile: File): Result<List<String>> = withContext(Dispatchers.IO) {
        try {
            val restored = restoreArchive(
                archiveFile = archiveFile,
                configsRoot = paths.configsDir,
                stagingDir = paths.stagingDir,
            )
            logBuffer.info("backup", "Restored backup ${archiveFile.name}: ${restored.joinToString(", ")}")
            Result.success(restored)
        } catch (e: Exception) {
            logBuffer.error("backup", "Restore failed: ${e.message}")
            Result.failure(e)
        }
    }

    fun listBackups(): List<BackupRecord> {
        val dir = paths.backupsDir
        if (!dir.exists()) return emptyList()
        return dir.listFiles()
            ?.filter { it.isFile && it.name.endsWith(".tar.gz") }
            ?.sortedByDescending { it.lastModified() }
            ?.map {
                BackupRecord(
                    fileName = it.name,
                    path = it.absolutePath,
                    sizeBytes = it.length(),
                    createdAtMs = it.lastModified(),
                    servicesIncluded = ServiceId.entries.map { s -> s.displayName },
                )
            }
            .orEmpty()
    }

    fun deleteBackup(file: File): Boolean {
        val ok = file.delete()
        if (ok) logBuffer.info("backup", "Deleted backup ${file.name}")
        return ok
    }

    companion object {
        const val MANIFEST_NAME = "mobilearr-backup-manifest.json"

        fun createArchive(
            configsRoot: File,
            backupsDir: File,
            includeServices: List<ServiceId>,
        ): BackupRecord {
            backupsDir.mkdirs()
            val stamp = SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(Date())
            val outFile = File(backupsDir, "mobilearr-backup-$stamp.tar.gz")
            val includedIds = mutableListOf<String>()
            val fileHashes = JSONObject()

            TarArchiveOutputStream(
                GzipCompressorOutputStream(BufferedOutputStream(FileOutputStream(outFile))),
            ).use { tar ->
                tar.setLongFileMode(TarArchiveOutputStream.LONGFILE_POSIX)
                includeServices.forEach { service ->
                    val serviceDir = File(configsRoot, service.id)
                    if (!serviceDir.exists()) return@forEach
                    includedIds.add(service.id)
                    serviceDir.walkTopDown()
                        .filter { it.isFile && !isTransientCacheFile(serviceDir, it) }
                        .forEach { file ->
                            val rel = "${service.id}/${file.relativeTo(serviceDir).invariantSeparatorsPath}"
                            val entry = TarArchiveEntry(file, rel)
                            entry.size = file.length()
                            tar.putArchiveEntry(entry)
                            FileInputStream(file).use { it.copyTo(tar) }
                            tar.closeArchiveEntry()
                            fileHashes.put(rel, RuntimeManager.sha256Hex(file))
                        }
                }

                val manifest = JSONObject()
                    .put("format", "mobilearr-backup-v1")
                    .put("createdAtMs", System.currentTimeMillis())
                    .put("services", JSONArray(includedIds))
                    .put("sha256", fileHashes)
                    .toString(2)
                    .toByteArray(Charsets.UTF_8)

                val manifestEntry = TarArchiveEntry(MANIFEST_NAME)
                manifestEntry.size = manifest.size.toLong()
                tar.putArchiveEntry(manifestEntry)
                tar.write(manifest)
                tar.closeArchiveEntry()
                tar.finish()
            }

            return BackupRecord(
                fileName = outFile.name,
                path = outFile.absolutePath,
                sizeBytes = outFile.length(),
                createdAtMs = outFile.lastModified(),
                servicesIncluded = includedIds,
            )
        }

        fun restoreArchive(
            archiveFile: File,
            configsRoot: File,
            stagingDir: File,
        ): List<String> {
            val stage = File(stagingDir, "restore_${System.currentTimeMillis()}")
            if (stage.exists()) stage.deleteRecursively()
            stage.mkdirs()

            try {
                ArchiveExtractor.extract(archiveFile, stage, "tar.gz")
                val manifestFile = File(stage, MANIFEST_NAME)
                if (!manifestFile.exists()) {
                    throw IllegalStateException("Archive is missing $MANIFEST_NAME.")
                }
                val manifest = JSONObject(manifestFile.readText())
                val hashes = manifest.optJSONObject("sha256") ?: JSONObject()
                val keys = hashes.keys()
                while (keys.hasNext()) {
                    val rel = keys.next()
                    val expected = hashes.getString(rel)
                    val extracted = ArchiveExtractor.resolveSafeTarget(stage, rel)
                    if (!extracted.exists()) {
                        throw IllegalStateException("Backup file missing: $rel")
                    }
                    val actual = RuntimeManager.sha256Hex(extracted)
                    if (!actual.equals(expected, ignoreCase = true)) {
                        throw SecurityException("Checksum mismatch in backup for $rel")
                    }
                }

                val services = manifest.optJSONArray("services") ?: JSONArray()
                val restoredNames = mutableListOf<String>()
                configsRoot.mkdirs()
                for (i in 0 until services.length()) {
                    val id = services.getString(i)
                    val src = File(stage, id)
                    if (!src.isDirectory) continue
                    val dst = File(configsRoot, id)
                    if (dst.exists()) dst.deleteRecursively()
                    src.copyRecursively(dst, overwrite = true)
                    restoredNames.add(id)
                }
                return restoredNames
            } finally {
                stage.deleteRecursively()
            }
        }

        private fun isTransientCacheFile(serviceRoot: File, file: File): Boolean {
            val rel = file.relativeTo(serviceRoot).invariantSeparatorsPath
            return rel.startsWith("cache/") ||
                rel.startsWith("logs/") ||
                rel.endsWith(".lock") ||
                rel.endsWith(".pid")
        }
    }
}
