package dev.mobilearr.app

import dev.mobilearr.app.backup.BackupManager
import dev.mobilearr.app.model.ServiceId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class BackupManagerTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun roundTripsBackupAndSkipsCache() {
        val configs = tempFolder.newFolder("configs")
        val backups = tempFolder.newFolder("backups")
        val staging = tempFolder.newFolder("staging")

        val sonarrDir = File(configs, "sonarr").apply { mkdirs() }
        File(sonarrDir, "config.xml").writeText("<Config><ApiKey>testkey</ApiKey></Config>")
        File(sonarrDir, "cache").mkdirs()
        File(sonarrDir, "cache/temp.bin").writeText("ignored")

        val record = BackupManager.createArchive(configs, backups, listOf(ServiceId.SONARR))
        assertTrue(File(record.path).exists())
        assertEquals(listOf("sonarr"), record.servicesIncluded)

        val restoredRoot = tempFolder.newFolder("restored")
        val restored = BackupManager.restoreArchive(File(record.path), restoredRoot, staging)
        assertEquals(listOf("sonarr"), restored)
        assertEquals(
            "<Config><ApiKey>testkey</ApiKey></Config>",
            File(restoredRoot, "sonarr/config.xml").readText(),
        )
        assertFalse(File(restoredRoot, "sonarr/cache/temp.bin").exists())
    }
}
