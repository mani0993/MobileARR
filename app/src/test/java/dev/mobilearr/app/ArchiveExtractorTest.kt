package dev.mobilearr.app

import dev.mobilearr.app.runtime.ArchiveExtractor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class ArchiveExtractorTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun detectsSupportedFormats() {
        assertEquals("tar.xz", ArchiveExtractor.detectFormat("dotnet10.tar.xz"))
        assertEquals("tar.gz", ArchiveExtractor.detectFormat("backup.tar.gz"))
        assertEquals("tar.gz", ArchiveExtractor.detectFormat("backup.tgz"))
        assertEquals("zip", ArchiveExtractor.detectFormat("pack.ZIP"))
        assertEquals("", ArchiveExtractor.detectFormat("notes.txt"))
    }

    @Test
    fun rejectsPathTraversalAndAbsolutePaths() {
        val dest = tempFolder.newFolder("extract")
        assertThrows(SecurityException::class.java) {
            ArchiveExtractor.resolveSafeTarget(dest, "../evil.sh")
        }
        assertThrows(SecurityException::class.java) {
            ArchiveExtractor.resolveSafeTarget(dest, "/system/bin/sh")
        }
        assertThrows(SecurityException::class.java) {
            ArchiveExtractor.resolveSafeTarget(dest, "sub/../../outside.txt")
        }
    }

    @Test
    fun extractsValidZipArchive() {
        val zipFile = tempFolder.newFile("sample.zip")
        ZipOutputStream(FileOutputStream(zipFile)).use { zos ->
            zos.putNextEntry(ZipEntry("hello/world.txt"))
            zos.write("mobilearr".toByteArray())
            zos.closeEntry()
        }
        val dest = tempFolder.newFolder("out")
        ArchiveExtractor.extract(zipFile, dest, "zip")
        val extracted = File(dest, "hello/world.txt")
        assertTrue(extracted.exists())
        assertEquals("mobilearr", extracted.readText())
    }
}
