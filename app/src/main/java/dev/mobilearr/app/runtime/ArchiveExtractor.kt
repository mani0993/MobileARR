package dev.mobilearr.app.runtime

import org.apache.commons.compress.archivers.tar.TarArchiveInputStream
import org.apache.commons.compress.compressors.gzip.GzipCompressorInputStream
import org.apache.commons.compress.compressors.xz.XZCompressorInputStream
import java.io.BufferedInputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException
import java.util.zip.ZipInputStream

/**
 * Safely extracts .tar.xz, .tar.gz, .tgz, and .zip archives while blocking
 * ZipSlip path traversal, absolute paths, and escaping symlinks.
 */
object ArchiveExtractor {

    fun extract(
        archive: File,
        destDir: File,
        formatHint: String? = null,
        onProgress: ((Float) -> Unit)? = null,
    ) {
        destDir.mkdirs()
        val canonicalDest = destDir.canonicalFile
        val format = (formatHint ?: detectFormat(archive.name)).lowercase()

        when (format) {
            "tar.xz", "txz" -> {
                FileInputStream(archive).use { fis ->
                    BufferedInputStream(fis).use { bis ->
                        XZCompressorInputStream(bis).use { xzis ->
                            extractTar(TarArchiveInputStream(xzis), canonicalDest, onProgress)
                        }
                    }
                }
            }

            "tar.gz", "tgz" -> {
                FileInputStream(archive).use { fis ->
                    BufferedInputStream(fis).use { bis ->
                        GzipCompressorInputStream(bis).use { gzis ->
                            extractTar(TarArchiveInputStream(gzis), canonicalDest, onProgress)
                        }
                    }
                }
            }

            "zip" -> {
                extractZip(archive, canonicalDest, onProgress)
            }

            else -> throw IOException("Unsupported archive format: $format (${archive.name})")
        }
    }

    fun detectFormat(fileName: String): String {
        val lower = fileName.lowercase()
        return when {
            lower.endsWith(".tar.xz") || lower.endsWith(".txz") -> "tar.xz"
            lower.endsWith(".tar.gz") || lower.endsWith(".tgz") -> "tar.gz"
            lower.endsWith(".zip") -> "zip"
            else -> ""
        }
    }

    fun resolveSafeTarget(destDir: File, rawEntryName: String): File {
        if (rawEntryName.isBlank()) throw SecurityException("Empty archive entry path")
        if (rawEntryName.startsWith("/") || rawEntryName.startsWith("\\")) {
            throw SecurityException("Absolute path rejected in archive: $rawEntryName")
        }
        val canonicalDest = destDir.canonicalFile
        val normalized = rawEntryName.replace('\\', '/')
        val candidate = File(canonicalDest, normalized).canonicalFile
        val destPrefix = canonicalDest.path.let { if (it.endsWith(File.separator)) it else it + File.separator }
        if (candidate != canonicalDest && !candidate.path.startsWith(destPrefix)) {
            throw SecurityException("Path traversal rejected in archive: $rawEntryName")
        }
        return candidate
    }

    private fun extractTar(
        tis: TarArchiveInputStream,
        canonicalDest: File,
        onProgress: ((Float) -> Unit)?,
    ) {
        var count = 0
        val buffer = ByteArray(64 * 1024)
        tis.use { stream ->
            var entry = stream.nextEntry
            while (entry != null) {
                if (entry.isSymbolicLink || entry.isLink) {
                    // Reject symlinks escaping extraction root; skip symlinks inside untrusted bundles safely
                    val targetName = entry.linkName
                    if (targetName.startsWith("/") || targetName.contains("..")) {
                        throw SecurityException("Unsafe symlink rejected: ${entry.name} -> $targetName")
                    }
                    entry = stream.nextEntry
                    continue
                }
                val outFile = resolveSafeTarget(canonicalDest, entry.name)
                if (entry.isDirectory) {
                    outFile.mkdirs()
                } else {
                    outFile.parentFile?.mkdirs()
                    FileOutputStream(outFile).use { fos ->
                        var read = stream.read(buffer)
                        while (read != -1) {
                            fos.write(buffer, 0, read)
                            read = stream.read(buffer)
                        }
                    }
                    val exec = (entry.mode and 0b001_000_000) != 0
                    if (exec) outFile.setExecutable(true, true)
                }
                count++
                if (count % 50 == 0) onProgress?.invoke(0.5f)
                entry = stream.nextEntry
            }
        }
        onProgress?.invoke(1f)
    }

    private fun extractZip(
        archive: File,
        canonicalDest: File,
        onProgress: ((Float) -> Unit)?,
    ) {
        var count = 0
        val buffer = ByteArray(64 * 1024)
        ZipInputStream(BufferedInputStream(FileInputStream(archive))).use { zis ->
            var entry = zis.nextEntry
            while (entry != null) {
                val outFile = resolveSafeTarget(canonicalDest, entry.name)
                if (entry.isDirectory) {
                    outFile.mkdirs()
                } else {
                    outFile.parentFile?.mkdirs()
                    FileOutputStream(outFile).use { fos ->
                        var read = zis.read(buffer)
                        while (read != -1) {
                            fos.write(buffer, 0, read)
                            read = zis.read(buffer)
                        }
                    }
                }
                zis.closeEntry()
                count++
                if (count % 50 == 0) onProgress?.invoke(0.5f)
                entry = zis.nextEntry
            }
        }
        onProgress?.invoke(1f)
    }
}
