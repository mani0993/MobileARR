package dev.mobilearr.app

import dev.mobilearr.app.wiring.ConfigParsers
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class ConfigParsersTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun extractsApiKeyAndPortFromConfigXml() {
        val xml = """
            <Config>
              <Port>8989</Port>
              <ApiKey>abc123def456789</ApiKey>
            </Config>
        """.trimIndent()
        assertEquals("abc123def456789", ConfigParsers.extractArrApiKey(xml))
        assertEquals(8989, ConfigParsers.extractArrPort(xml))
        assertNull(ConfigParsers.extractArrApiKey("<Config></Config>"))
    }

    @Test
    fun buildsTransmissionSettingsPreservingExistingKeys() {
        val downloads = tempFolder.newFolder("Downloads")
        val incomplete = tempFolder.newFolder("incomplete")
        val result = ConfigParsers.buildTransmissionSettingsJson(
            existingJson = """{"speed-limit-down": 500}""",
            port = 9091,
            downloadDir = downloads,
            incompleteDir = incomplete,
            bindLan = true,
        )
        val obj = JSONObject(result)
        assertEquals(500, obj.getInt("speed-limit-down"))
        assertEquals(9091, obj.getInt("rpc-port"))
        assertEquals("0.0.0.0", obj.getString("rpc-bind-address"))
        assertTrue(obj.getBoolean("rpc-enabled"))
        assertEquals(downloads.absolutePath, obj.getString("download-dir"))
    }

    @Test
    fun buildsValidProwlarrPayload() {
        val payload = ConfigParsers.buildProwlarrAppPayload(
            name = "MobileARR Sonarr",
            appUrl = "http://127.0.0.1:8989",
            prowlarrUrl = "http://127.0.0.1:9696",
            apiKey = "secret",
            implementation = "Sonarr",
            configContract = "SonarrSettings",
            syncCategories = listOf(5000, 5040),
        )
        val obj = JSONObject(payload)
        assertEquals("Sonarr", obj.getString("implementation"))
        assertEquals("fullSync", obj.getString("syncLevel"))
        assertEquals(4, obj.getJSONArray("fields").length())
    }
}
