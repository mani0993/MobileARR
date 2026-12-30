package dev.mobilearr.app

import dev.mobilearr.app.model.InstalledRuntime
import dev.mobilearr.app.model.RuntimeKind
import dev.mobilearr.app.model.RuntimePack
import dev.mobilearr.app.runtime.RuntimeManager
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RuntimeUpdateTest {

    private fun pack(version: String, sha256: String) = RuntimePack(
        id = "jellyfin",
        name = "Jellyfin Server",
        description = "",
        version = version,
        kind = RuntimeKind.APP_BUNDLE,
        archiveFormat = "tar.xz",
        url = "https://example.com/jellyfin.tar.xz",
        sha256 = sha256,
        sizeBytes = 100L,
        anchorFile = "jellyfin.dll",
    )

    @Test
    fun detectsUpdateWhenSha256Differs() {
        val inst = InstalledRuntime("jellyfin", "12.4-4", "a".repeat(64), 0L)
        assertTrue(RuntimeManager.isUpdateAvailable(inst, pack("12.4-4", "b".repeat(64))))
    }

    @Test
    fun reportsUpToDateWhenSha256Matches() {
        val hash = "a".repeat(64)
        val inst = InstalledRuntime("jellyfin", "12.4-4", hash, 0L)
        assertFalse(RuntimeManager.isUpdateAvailable(inst, pack("12.4-5", hash.uppercase())))
    }

    @Test
    fun fallsBackToVersionWhenHashUnavailable() {
        val inst = InstalledRuntime("jellyfin", "12.4-4", "", 0L)
        assertTrue(RuntimeManager.isUpdateAvailable(inst, pack("12.5-1", "")))
        assertFalse(RuntimeManager.isUpdateAvailable(inst, pack("12.4-4", "")))
        val local = InstalledRuntime("jellyfin", "local", "", 0L)
        assertFalse(RuntimeManager.isUpdateAvailable(local, pack("12.5-1", "")))
    }
}
