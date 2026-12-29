package dev.mobilearr.app.wiring

import dev.mobilearr.app.core.AppPaths
import dev.mobilearr.app.core.AppPreferences
import dev.mobilearr.app.core.LogBuffer
import dev.mobilearr.app.model.ServiceId
import dev.mobilearr.app.model.WireStepResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import java.io.File
import java.util.concurrent.TimeUnit

/**
 * Automatically wires Transmission -> Sonarr & Radarr, Prowlarr -> Sonarr & Radarr,
 * and shared root folders (/Movies, /TV, /Downloads) using local loopback REST APIs.
 */
class AutoWireEngine(
    private val paths: AppPaths,
    private val prefs: AppPreferences,
    private val logBuffer: LogBuffer,
) {
    private val client = OkHttpClient.Builder()
        .connectTimeout(4, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    private val jsonType = "application/json; charset=utf-8".toMediaType()

    suspend fun wireAll(): List<WireStepResult> = withContext(Dispatchers.IO) {
        val results = mutableListOf<WireStepResult>()
        val customMedia = prefs.mediaRootPath.ifBlank { null }
        val moviesDir = paths.moviesDir(customMedia)
        val tvDir = paths.tvDir(customMedia)
        val downloadsDir = paths.downloadsDir(customMedia)
        val incompleteDir = paths.incompleteDownloadsDir(customMedia)

        paths.ensureBaseDirectories(customMedia)

        val sonarrPort = prefs.portFor(ServiceId.SONARR)
        val radarrPort = prefs.portFor(ServiceId.RADARR)
        val prowlarrPort = prefs.portFor(ServiceId.PROWLARR)
        val txPort = prefs.portFor(ServiceId.TRANSMISSION)

        val sonarrKey = ConfigParsers.readArrApiKey(File(paths.configDir(ServiceId.SONARR), "config.xml"))
        val radarrKey = ConfigParsers.readArrApiKey(File(paths.configDir(ServiceId.RADARR), "config.xml"))
        val prowlarrKey = ConfigParsers.readArrApiKey(File(paths.configDir(ServiceId.PROWLARR), "config.xml"))

        // 1. Ensure Transmission settings point to shared Downloads folder
        runCatching {
            ConfigParsers.ensureTransmissionDefaults(
                settingsFile = File(paths.configDir(ServiceId.TRANSMISSION), "settings.json"),
                port = txPort,
                downloadDir = downloadsDir,
                incompleteDir = incompleteDir,
                bindLan = prefs.bindLanAddress,
            )
            WireStepResult(
                "Transmission paths",
                true,
                "Configured RPC :$txPort & ${downloadsDir.absolutePath}",
            )
        }.onSuccess { results.add(it) }
            .onFailure { results.add(WireStepResult("Transmission paths", false, it.message ?: "Failed")) }

        // 2. Sonarr root folder & Transmission download client
        if (sonarrKey == null) {
            results.add(WireStepResult("Sonarr API key", false, "Start Sonarr once so config.xml is generated."))
        } else {
            results.add(
                ensureRootFolder(
                    label = "Sonarr TV root folder",
                    baseUrl = "http://127.0.0.1:$sonarrPort/api/v3/rootfolder",
                    apiKey = sonarrKey,
                    path = tvDir.absolutePath,
                ),
            )
            results.add(
                ensureDownloadClient(
                    label = "Transmission -> Sonarr",
                    baseUrl = "http://127.0.0.1:$sonarrPort/api/v3/downloadclient",
                    apiKey = sonarrKey,
                    payload = ConfigParsers.buildTransmissionClientPayload(
                        name = "MobileARR Transmission",
                        port = txPort,
                        categoryField = "tvCategory",
                        categoryValue = "tv",
                    ),
                ),
            )
        }

        // 3. Radarr root folder & Transmission download client
        if (radarrKey == null) {
            results.add(WireStepResult("Radarr API key", false, "Start Radarr once so config.xml is generated."))
        } else {
            results.add(
                ensureRootFolder(
                    label = "Radarr Movies root folder",
                    baseUrl = "http://127.0.0.1:$radarrPort/api/v3/rootfolder",
                    apiKey = radarrKey,
                    path = moviesDir.absolutePath,
                ),
            )
            results.add(
                ensureDownloadClient(
                    label = "Transmission -> Radarr",
                    baseUrl = "http://127.0.0.1:$radarrPort/api/v3/downloadclient",
                    apiKey = radarrKey,
                    payload = ConfigParsers.buildTransmissionClientPayload(
                        name = "MobileARR Transmission",
                        port = txPort,
                        categoryField = "movieCategory",
                        categoryValue = "movies",
                    ),
                ),
            )
        }

        // 4. Prowlarr -> Sonarr & Radarr app sync
        if (prowlarrKey == null) {
            results.add(WireStepResult("Prowlarr API key", false, "Start Prowlarr once so config.xml is generated."))
        } else {
            val prowlarrUrl = "http://127.0.0.1:$prowlarrPort"
            if (sonarrKey != null) {
                results.add(
                    ensureProwlarrApp(
                        label = "Prowlarr -> Sonarr",
                        baseUrl = "$prowlarrUrl/api/v1/applications",
                        prowlarrKey = prowlarrKey,
                        appName = "MobileARR Sonarr",
                        payload = ConfigParsers.buildProwlarrAppPayload(
                            name = "MobileARR Sonarr",
                            appUrl = "http://127.0.0.1:$sonarrPort",
                            prowlarrUrl = prowlarrUrl,
                            apiKey = sonarrKey,
                            implementation = "Sonarr",
                            configContract = "SonarrSettings",
                            syncCategories = listOf(5000, 5010, 5020, 5030, 5040, 5045, 5050),
                        ),
                    ),
                )
            }
            if (radarrKey != null) {
                results.add(
                    ensureProwlarrApp(
                        label = "Prowlarr -> Radarr",
                        baseUrl = "$prowlarrUrl/api/v1/applications",
                        prowlarrKey = prowlarrKey,
                        appName = "MobileARR Radarr",
                        payload = ConfigParsers.buildProwlarrAppPayload(
                            name = "MobileARR Radarr",
                            appUrl = "http://127.0.0.1:$radarrPort",
                            prowlarrUrl = prowlarrUrl,
                            apiKey = radarrKey,
                            implementation = "Radarr",
                            configContract = "RadarrSettings",
                            syncCategories = listOf(2000, 2010, 2020, 2030, 2040, 2045, 2050, 2060),
                        ),
                    ),
                )
            }
        }

        // 5. Jellyfin shared folder reminder (initial wizard completes Jellyfin admin user)
        results.add(
            WireStepResult(
                "Jellyfin media folders",
                moviesDir.exists() && tvDir.exists(),
                "Ready at ${moviesDir.absolutePath} and ${tvDir.absolutePath}. Add them inside Jellyfin's library wizard.",
            ),
        )

        results.forEach { r ->
            if (r.success) logBuffer.info("autowire", "${r.title}: ${r.detail}")
            else logBuffer.warn("autowire", "${r.title}: ${r.detail}")
        }
        results
    }

    private fun ensureRootFolder(
        label: String,
        baseUrl: String,
        apiKey: String,
        path: String,
    ): WireStepResult {
        return try {
            val existing = getJsonArray(baseUrl, apiKey)
            val alreadyPresent = (0 until existing.length()).any {
                existing.getJSONObject(it).optString("path").equals(path, ignoreCase = false)
            }
            if (alreadyPresent) {
                return WireStepResult(label, true, "Already configured: $path")
            }
            val code = postJson(baseUrl, apiKey, ConfigParsers.buildSonarrRootFolderPayload(path))
            if (code in 200..299) {
                WireStepResult(label, true, "Added $path")
            } else {
                WireStepResult(label, false, "HTTP $code (is the service running?)")
            }
        } catch (e: Exception) {
            WireStepResult(label, false, e.message ?: "Connection failed")
        }
    }

    private fun ensureDownloadClient(
        label: String,
        baseUrl: String,
        apiKey: String,
        payload: String,
    ): WireStepResult {
        return try {
            val existing = getJsonArray(baseUrl, apiKey)
            val alreadyPresent = (0 until existing.length()).any {
                existing.getJSONObject(it).optString("name") == "MobileARR Transmission"
            }
            if (alreadyPresent) {
                return WireStepResult(label, true, "Already linked.")
            }
            val code = postJson(baseUrl, apiKey, payload)
            if (code in 200..299) {
                WireStepResult(label, true, "Linked MobileARR Transmission.")
            } else {
                WireStepResult(label, false, "HTTP $code")
            }
        } catch (e: Exception) {
            WireStepResult(label, false, e.message ?: "Connection failed")
        }
    }

    private fun ensureProwlarrApp(
        label: String,
        baseUrl: String,
        prowlarrKey: String,
        appName: String,
        payload: String,
    ): WireStepResult {
        return try {
            val existing = getJsonArray(baseUrl, prowlarrKey)
            val alreadyPresent = (0 until existing.length()).any {
                existing.getJSONObject(it).optString("name") == appName
            }
            if (alreadyPresent) {
                return WireStepResult(label, true, "Already synced.")
            }
            val code = postJson(baseUrl, prowlarrKey, payload)
            if (code in 200..299) {
                WireStepResult(label, true, "Synced $appName.")
            } else {
                WireStepResult(label, false, "HTTP $code")
            }
        } catch (e: Exception) {
            WireStepResult(label, false, e.message ?: "Connection failed")
        }
    }

    private fun getJsonArray(url: String, apiKey: String): JSONArray {
        val req = Request.Builder()
            .url(url)
            .header("X-Api-Key", apiKey)
            .get()
            .build()
        client.newCall(req).execute().use { res ->
            if (!res.isSuccessful) throw IllegalStateException("HTTP ${res.code}")
            return JSONArray(res.body.string())
        }
    }

    private fun postJson(url: String, apiKey: String, body: String): Int {
        val req = Request.Builder()
            .url(url)
            .header("X-Api-Key", apiKey)
            .post(body.toRequestBody(jsonType))
            .build()
        client.newCall(req).execute().use { return it.code }
    }
}
