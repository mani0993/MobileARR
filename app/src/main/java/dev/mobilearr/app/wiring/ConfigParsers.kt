package dev.mobilearr.app.wiring

import org.json.JSONObject
import java.io.File

/**
 * Pure Kotlin config parsers for *arr config.xml and Transmission settings.json.
 * Kept free of Android framework dependencies for fast JVM unit testing.
 */
object ConfigParsers {

    fun extractArrApiKey(configXmlContent: String): String? {
        val regex = Regex("<ApiKey>\\s*([^<\\s]+)\\s*</ApiKey>", RegexOption.IGNORE_CASE)
        return regex.find(configXmlContent)?.groupValues?.getOrNull(1)?.takeIf { it.isNotBlank() }
    }

    fun readArrApiKey(configXmlFile: File): String? {
        if (!configXmlFile.exists()) return null
        return runCatching { extractArrApiKey(configXmlFile.readText()) }.getOrNull()
    }

    fun extractArrPort(configXmlContent: String): Int? {
        val regex = Regex("<Port>\\s*(\\d+)\\s*</Port>", RegexOption.IGNORE_CASE)
        return regex.find(configXmlContent)?.groupValues?.getOrNull(1)?.toIntOrNull()
    }

    fun buildTransmissionSettingsJson(
        existingJson: String?,
        port: Int,
        downloadDir: File,
        incompleteDir: File,
        bindLan: Boolean,
    ): String {
        val obj = if (!existingJson.isNullOrBlank()) {
            runCatching { JSONObject(existingJson) }.getOrElse { JSONObject() }
        } else {
            JSONObject()
        }

        obj.put("rpc-enabled", true)
        obj.put("rpc-port", port)
        obj.put("rpc-bind-address", if (bindLan) "0.0.0.0" else "127.0.0.1")
        obj.put("rpc-whitelist-enabled", false)
        obj.put("rpc-host-whitelist-enabled", false)
        obj.put("rpc-authentication-required", false)
        obj.put("download-dir", downloadDir.absolutePath)
        obj.put("incomplete-dir-enabled", true)
        obj.put("incomplete-dir", incompleteDir.absolutePath)
        obj.put("ratio-limit-enabled", false)
        obj.put("umask", 2)
        obj.put("cache-size-mb", 8)
        return obj.toString(2)
    }

    fun ensureTransmissionDefaults(
        settingsFile: File,
        port: Int,
        downloadDir: File,
        incompleteDir: File,
        bindLan: Boolean,
    ) {
        settingsFile.parentFile?.mkdirs()
        val existing = if (settingsFile.exists()) settingsFile.readText() else null
        val updated = buildTransmissionSettingsJson(existing, port, downloadDir, incompleteDir, bindLan)
        settingsFile.writeText(updated)
    }

    fun buildSonarrRootFolderPayload(path: String): String =
        JSONObject().put("path", path).toString()

    fun buildTransmissionClientPayload(
        name: String,
        port: Int,
        categoryField: String,
        categoryValue: String,
        implementation: String = "Transmission",
        configContract: String = "TransmissionSettings",
    ): String {
        val fields = org.json.JSONArray()
            .put(JSONObject().put("name", "host").put("value", "127.0.0.1"))
            .put(JSONObject().put("name", "port").put("value", port))
            .put(JSONObject().put("name", "urlBase").put("value", "/transmission/"))
            .put(JSONObject().put("name", "useSsl").put("value", false))
            .put(JSONObject().put("name", categoryField).put("value", categoryValue))

        return JSONObject()
            .put("enable", true)
            .put("protocol", "torrent")
            .put("priority", 1)
            .put("name", name)
            .put("implementation", implementation)
            .put("configContract", configContract)
            .put("fields", fields)
            .toString()
    }

    fun buildProwlarrAppPayload(
        name: String,
        appUrl: String,
        prowlarrUrl: String,
        apiKey: String,
        implementation: String,
        configContract: String,
        syncCategories: List<Int>,
    ): String {
        val cats = org.json.JSONArray()
        syncCategories.forEach { cats.put(it) }
        val fields = org.json.JSONArray()
            .put(JSONObject().put("name", "prowlarrUrl").put("value", prowlarrUrl))
            .put(JSONObject().put("name", "baseUrl").put("value", appUrl))
            .put(JSONObject().put("name", "apiKey").put("value", apiKey))
            .put(JSONObject().put("name", "syncCategories").put("value", cats))

        return JSONObject()
            .put("name", name)
            .put("syncLevel", "fullSync")
            .put("implementation", implementation)
            .put("configContract", configContract)
            .put("fields", fields)
            .toString()
    }
}
