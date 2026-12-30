package dev.mobilearr.app.model

enum class ServiceGroup(
    val id: String,
    val displayName: String,
    val shortName: String,
) {
    MEDIA(
        id = "media",
        displayName = "Media Server",
        shortName = "Jellyfin",
    ),
    ARR(
        id = "arr",
        displayName = "ARR",
        shortName = "ARR",
    );

    companion object {
        fun fromId(raw: String?): ServiceGroup? = entries.firstOrNull { it.id == raw }
    }
}

enum class ServiceId(
    val id: String,
    val displayName: String,
    val subtitle: String,
    val group: ServiceGroup,
    val defaultPort: Int,
    val healthPath: String,
    val isDotNet: Boolean,
    val accentHex: Long,
    val requiredRuntimeIds: List<String>,
    val entryDllName: String? = null,
    val nativeBinaryName: String? = null,
) {
    JELLYFIN(
        id = "jellyfin",
        displayName = "Jellyfin",
        subtitle = "Media streaming server",
        group = ServiceGroup.MEDIA,
        defaultPort = 8096,
        healthPath = "/health",
        isDotNet = true,
        accentHex = 0xFF9B59B6,
        requiredRuntimeIds = listOf("dotnet10", "ffmpeg", "jellyfin"),
        entryDllName = "jellyfin.dll",
    ),
    SONARR(
        id = "sonarr",
        displayName = "Sonarr",
        subtitle = "TV series automation",
        group = ServiceGroup.ARR,
        defaultPort = 8989,
        healthPath = "/ping",
        isDotNet = true,
        accentHex = 0xFF35C5F4,
        requiredRuntimeIds = listOf("dotnet10", "sonarr"),
        entryDllName = "Sonarr.dll",
    ),
    RADARR(
        id = "radarr",
        displayName = "Radarr",
        subtitle = "Movie library automation",
        group = ServiceGroup.ARR,
        defaultPort = 7878,
        healthPath = "/ping",
        isDotNet = true,
        accentHex = 0xFFFFC230,
        requiredRuntimeIds = listOf("dotnet10", "radarr"),
        entryDllName = "Radarr.dll",
    ),
    PROWLARR(
        id = "prowlarr",
        displayName = "Prowlarr",
        subtitle = "Indexer proxy & sync",
        group = ServiceGroup.ARR,
        defaultPort = 9696,
        healthPath = "/ping",
        isDotNet = true,
        accentHex = 0xFFE66001,
        requiredRuntimeIds = listOf("dotnet10", "prowlarr"),
        entryDllName = "Prowlarr.dll",
    ),
    TRANSMISSION(
        id = "transmission",
        displayName = "Transmission",
        subtitle = "Lightweight BitTorrent daemon",
        group = ServiceGroup.ARR,
        defaultPort = 9091,
        healthPath = "/transmission/web/",
        isDotNet = false,
        accentHex = 0xFFD93025,
        requiredRuntimeIds = listOf("transmission"),
        nativeBinaryName = "libtransmission_daemon.so",
    );

    companion object {
        fun fromId(raw: String?): ServiceId? = entries.firstOrNull { it.id == raw }
        fun inGroup(group: ServiceGroup): List<ServiceId> = entries.filter { it.group == group }
    }
}

enum class ServiceStatus {
    STOPPED,
    STARTING,
    HEALTHY,
    UNHEALTHY,
    STOPPING,
    MISSING_RUNTIME,
    ERROR,
}

data class ServiceSnapshot(
    val service: ServiceId,
    val status: ServiceStatus = ServiceStatus.STOPPED,
    val port: Int = service.defaultPort,
    val pid: Long? = null,
    val uptimeMs: Long = 0L,
    val restartCount: Int = 0,
    val memoryRssMb: Int? = null,
    val lastMessage: String? = null,
    val runtimeReady: Boolean = false,
    val installedVersion: String? = null,
) {
    val isRunning: Boolean
        get() = status == ServiceStatus.STARTING ||
            status == ServiceStatus.HEALTHY ||
            status == ServiceStatus.UNHEALTHY

    fun localUrl(): String = "http://127.0.0.1:$port"

    fun lanUrl(lanIp: String?): String =
        if (lanIp.isNullOrBlank()) localUrl() else "http://$lanIp:$port"
}

enum class RuntimeKind {
    CORE_RUNTIME,
    MEDIA_TOOL,
    APP_BUNDLE,
}

data class RuntimePack(
    val id: String,
    val name: String,
    val description: String,
    val version: String,
    val kind: RuntimeKind,
    val archiveFormat: String,
    val url: String,
    val sha256: String,
    val sizeBytes: Long,
    val anchorFile: String,
)

data class InstalledRuntime(
    val id: String,
    val version: String,
    val sha256: String,
    val installedAtMs: Long,
)

data class RuntimeInstallProgress(
    val packId: String,
    val phase: String,
    val progress: Float,
    val detail: String,
)

data class DeviceTelemetry(
    val ramUsedMb: Long = 0L,
    val ramTotalMb: Long = 0L,
    val storageFreeGb: Double = 0.0,
    val storageTotalGb: Double = 0.0,
    val lanIp: String? = null,
    val batteryPercent: Int = 0,
    val isCharging: Boolean = false,
    val thermalStatus: String = "Nominal",
    val deviceLabel: String = "",
    val androidVersion: String = "",
) {
    val ramFraction: Float
        get() = if (ramTotalMb > 0L) (ramUsedMb.toFloat() / ramTotalMb.toFloat()).coerceIn(0f, 1f) else 0f

    val storageUsedFraction: Float
        get() = if (storageTotalGb > 0.0) {
            ((storageTotalGb - storageFreeGb) / storageTotalGb).toFloat().coerceIn(0f, 1f)
        } else 0f
}

data class LogEntry(
    val timestampMs: Long,
    val service: String,
    val level: LogLevel,
    val message: String,
)

enum class LogLevel {
    DEBUG,
    INFO,
    WARN,
    ERROR,
}

data class WireStepResult(
    val title: String,
    val success: Boolean,
    val detail: String,
)

data class BackupRecord(
    val fileName: String,
    val path: String,
    val sizeBytes: Long,
    val createdAtMs: Long,
    val servicesIncluded: List<String>,
)
