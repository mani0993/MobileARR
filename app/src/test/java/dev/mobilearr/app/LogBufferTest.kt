package dev.mobilearr.app

import dev.mobilearr.app.core.LogBuffer
import dev.mobilearr.app.model.LogLevel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class LogBufferTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun enforcesRingBufferLimitAndExports() {
        val buffer = LogBuffer(maxEntries = 3)
        buffer.info("sonarr", "msg1")
        buffer.warn("radarr", "msg2")
        buffer.error("jellyfin", "msg3")
        buffer.info("prowlarr", "msg4")

        val entries = buffer.flow.value
        assertEquals(3, entries.size)
        assertEquals("msg2", entries[0].message)
        assertEquals("msg4", entries[2].message)

        val out = tempFolder.newFile("export.txt")
        buffer.exportTo(out, serviceFilter = "jellyfin")
        val text = out.readText()
        assertTrue(text.contains("[ERROR] [jellyfin] msg3"))
        assertEquals(LogLevel.ERROR, buffer.inferLevel("Unhandled Exception: boom"))
    }
}
