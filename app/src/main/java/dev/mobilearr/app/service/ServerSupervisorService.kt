package dev.mobilearr.app.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.net.wifi.WifiManager
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import androidx.lifecycle.LifecycleService
import dev.mobilearr.app.MainActivity
import dev.mobilearr.app.MobileArrApp
import dev.mobilearr.app.R
import dev.mobilearr.app.core.ProcessEnvBuilder
import dev.mobilearr.app.model.ServiceId
import dev.mobilearr.app.model.ServiceSnapshot
import dev.mobilearr.app.model.ServiceStatus
import dev.mobilearr.app.wiring.ConfigParsers
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader
import java.util.concurrent.ConcurrentHashMap

class ServerSupervisorService : LifecycleService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val processes = ConcurrentHashMap<ServiceId, Process>()
    private val startedAt = ConcurrentHashMap<ServiceId, Long>()
    private val restartAttempts = ConcurrentHashMap<ServiceId, Int>()
    private val desiredRunning = ConcurrentHashMap.newKeySet<ServiceId>()
    private val logJobs = ConcurrentHashMap<ServiceId, Job>()

    private var wakeLock: PowerManager.WakeLock? = null
    private var wifiLock: WifiManager.WifiLock? = null
    private var monitorJob: Job? = null

    private val app: MobileArrApp
        get() = application as MobileArrApp

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        app.paths.ensureBaseDirectories(app.prefs.mediaRootPath.ifBlank { null })
        app.networkConfigWriter.refresh()
        syncRuntimeStates()
        startMonitorLoop()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)
        promoteToForeground("Preparing MobileARR services…")

        when (intent?.action) {
            ACTION_START_ALL -> {
                val enabled = ServiceId.entries.filter { app.prefs.isEnabledForStartAll(it) }
                enabled.forEach { startServiceInternal(it) }
            }

            ACTION_STOP_ALL -> {
                stopAllInternal()
                stopSelf()
            }

            ACTION_START_ONE -> {
                ServiceId.fromId(intent.getStringExtra(EXTRA_SERVICE_ID))?.let {
                    startServiceInternal(it)
                }
            }

            ACTION_STOP_ONE -> {
                ServiceId.fromId(intent.getStringExtra(EXTRA_SERVICE_ID))?.let {
                    stopServiceInternal(it)
                    if (desiredRunning.isEmpty() && processes.isEmpty()) {
                        stopSelf()
                    }
                }
            }

            ACTION_RESTART_ONE -> {
                ServiceId.fromId(intent.getStringExtra(EXTRA_SERVICE_ID))?.let { id ->
                    scope.launch {
                        stopServiceInternal(id)
                        delay(800)
                        startServiceInternal(id)
                    }
                }
            }
        }
        return START_STICKY
    }

    override fun onBind(intent: Intent): IBinder? {
        super.onBind(intent)
        return null
    }

    override fun onDestroy() {
        stopAllInternal()
        monitorJob?.cancel()
        releaseLocks()
        scope.cancel()
        super.onDestroy()
    }

    private fun startServiceInternal(service: ServiceId) {
        if (processes.containsKey(service)) return
        app.runtimeManager.loadInstalledState()
        val missing = app.runtimeManager.missingRequirements(service)
        if (missing.isNotEmpty()) {
            val msg = "Missing: ${missing.joinToString(", ")}"
            updateSnapshot(service) {
                it.copy(
                    status = ServiceStatus.MISSING_RUNTIME,
                    runtimeReady = false,
                    lastMessage = msg,
                )
            }
            app.logBuffer.warn(service.id, "Cannot start — $msg")
            updateNotification()
            return
        }

        desiredRunning.add(service)
        acquireLocks()

        val port = app.prefs.portFor(service)
        val dnsServers = app.networkConfigWriter.refresh()
        val mediaRoot = app.paths.mediaRoot(app.prefs.mediaRootPath.ifBlank { null })
        app.paths.ensureBaseDirectories(mediaRoot.absolutePath)

        if (service == ServiceId.TRANSMISSION) {
            ConfigParsers.ensureTransmissionDefaults(
                settingsFile = File(app.paths.configDir(service), "settings.json"),
                port = port,
                downloadDir = app.paths.downloadsDir(mediaRoot.absolutePath),
                incompleteDir = app.paths.incompleteDownloadsDir(mediaRoot.absolutePath),
                bindLan = app.prefs.bindLanAddress,
            )
        }

        updateSnapshot(service) {
            it.copy(
                status = ServiceStatus.STARTING,
                port = port,
                runtimeReady = true,
                lastMessage = "Launching process…",
            )
        }

        scope.launch {
            try {
                val cmd = buildCommand(service, port)
                val env = ProcessEnvBuilder.build(
                    service = service,
                    port = port,
                    totalRamMb = app.deviceMonitor.totalRamMb(),
                    lowMemoryMode = app.prefs.lowMemoryMode,
                    nativeLibDir = app.paths.nativeLibDir,
                    dotNetRuntimeDir = app.paths.runtimeDir("dotnet10"),
                    configDir = app.paths.configDir(service),
                    cacheDir = app.paths.cacheDir(service),
                    tmpDir = app.paths.tmpDir,
                    resolvConf = app.paths.resolvConfFile,
                    caBundle = app.paths.caBundleFile,
                    ffmpegDir = app.paths.runtimeDir("ffmpeg").takeIf { it.exists() },
                    bindLan = app.prefs.bindLanAddress,
                    dnsServers = dnsServers,
                )

                val pb = ProcessBuilder(cmd)
                    .directory(app.paths.configDir(service))
                    .redirectErrorStream(true)
                pb.environment().putAll(env)

                app.logBuffer.info(service.id, "Starting: ${cmd.joinToString(" ")}")
                val process = pb.start()
                processes[service] = process
                startedAt[service] = System.currentTimeMillis()
                val pid = extractPid(process)

                updateSnapshot(service) {
                    it.copy(
                        status = ServiceStatus.STARTING,
                        pid = pid,
                        port = port,
                        lastMessage = "Waiting for health check…",
                    )
                }

                // Pipe stdout/stderr into live ring buffer
                logJobs[service]?.cancel()
                logJobs[service] = scope.launch {
                    try {
                        BufferedReader(InputStreamReader(process.inputStream)).use { reader ->
                            var line = reader.readLine()
                            while (line != null && isActive) {
                                app.logBuffer.append(service.id, app.logBuffer.inferLevel(line), line)
                                line = reader.readLine()
                            }
                        }
                    } catch (_: Exception) {
                        // Expected when process.destroy() closes stdout/stderr during stop/restart.
                    }
                }

                val exitCode = process.waitFor()
                processes.remove(service)
                startedAt.remove(service)
                logJobs.remove(service)?.cancel()

                if (desiredRunning.contains(service)) {
                    val attempts = (restartAttempts[service] ?: 0) + 1
                    restartAttempts[service] = attempts
                    app.logBuffer.warn(service.id, "Exited unexpectedly (code=$exitCode, attempt=$attempts)")
                    if (app.prefs.autoRestartOnCrash && attempts <= MAX_CRASH_RETRIES) {
                        val backoffMs = (attempts * 3000L).coerceAtMost(15_000L)
                        updateSnapshot(service) {
                            it.copy(
                                status = ServiceStatus.ERROR,
                                pid = null,
                                restartCount = attempts,
                                lastMessage = "Crashed ($exitCode), retrying in ${backoffMs / 1000}s…",
                            )
                        }
                        delay(backoffMs)
                        if (desiredRunning.contains(service)) {
                            startServiceInternal(service)
                        }
                    } else {
                        desiredRunning.remove(service)
                        updateSnapshot(service) {
                            it.copy(
                                status = ServiceStatus.ERROR,
                                pid = null,
                                restartCount = attempts,
                                lastMessage = "Stopped after crash (code=$exitCode)",
                            )
                        }
                    }
                } else {
                    restartAttempts.remove(service)
                    updateSnapshot(service) {
                        it.copy(
                            status = ServiceStatus.STOPPED,
                            pid = null,
                            uptimeMs = 0L,
                            memoryRssMb = null,
                            lastMessage = "Stopped",
                        )
                    }
                    app.logBuffer.info(service.id, "Stopped cleanly (code=$exitCode).")
                }
                if (processes.isEmpty() && desiredRunning.isEmpty()) {
                    releaseLocks()
                }
                updateNotification()
            } catch (e: Exception) {
                processes.remove(service)
                startedAt.remove(service)
                desiredRunning.remove(service)
                app.logBuffer.error(service.id, "Failed to launch: ${e.message}")
                updateSnapshot(service) {
                    it.copy(
                        status = ServiceStatus.ERROR,
                        pid = null,
                        lastMessage = "Launch error: ${e.message}",
                    )
                }
                updateNotification()
            }
        }
    }

    private fun stopServiceInternal(service: ServiceId) {
        desiredRunning.remove(service)
        val process = processes.remove(service)
        logJobs.remove(service)?.cancel()
        if (process != null) {
            updateSnapshot(service) { it.copy(status = ServiceStatus.STOPPING, lastMessage = "Stopping…") }
            try {
                process.destroy()
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    val exited = process.waitFor(5, java.util.concurrent.TimeUnit.SECONDS)
                    if (!exited) process.destroyForcibly()
                }
            } catch (_: Exception) {
                runCatching { process.destroyForcibly() }
            }
        }
        startedAt.remove(service)
        restartAttempts.remove(service)
        updateSnapshot(service) {
            it.copy(
                status = ServiceStatus.STOPPED,
                pid = null,
                uptimeMs = 0L,
                memoryRssMb = null,
                lastMessage = "Stopped",
            )
        }
        if (processes.isEmpty()) releaseLocks()
        updateNotification()
    }

    private fun stopAllInternal() {
        ServiceId.entries.forEach { stopServiceInternal(it) }
        releaseLocks()
    }

    private fun buildCommand(service: ServiceId, port: Int): List<String> {
        val cfgDir = app.paths.configDir(service)
        val dataDir = app.paths.dataDir(service)
        val cacheDir = app.paths.cacheDir(service)

        return if (service.isDotNet) {
            val host = app.paths.dotNetLauncher().absolutePath
            val runtimeDir = app.paths.runtimeDir(service.id)
            val dll = File(runtimeDir, service.entryDllName ?: "${service.id}.dll").absolutePath
            val args = buildList {
                add(host)
                add(dll)
                when (service) {
                    ServiceId.JELLYFIN -> {
                        add("--datadir"); add(dataDir.absolutePath)
                        add("--configdir"); add(cfgDir.absolutePath)
                        add("--cachedir"); add(cacheDir.absolutePath)
                        add("--logdir"); add(File(cfgDir, "logs").absolutePath)
                        val webDir = File(runtimeDir, "jellyfin-web")
                        if (webDir.exists()) {
                            add("--webdir"); add(webDir.absolutePath)
                        }
                        val packagedFfmpeg = app.paths.ffmpegLauncher()
                        val bundledFfmpeg = File(app.paths.runtimeDir("ffmpeg"), "ffmpeg")
                        when {
                            packagedFfmpeg.exists() -> {
                                add("--ffmpeg"); add(packagedFfmpeg.absolutePath)
                            }
                            bundledFfmpeg.exists() -> {
                                add("--ffmpeg"); add(bundledFfmpeg.absolutePath)
                            }
                        }
                    }

                    ServiceId.SONARR, ServiceId.RADARR, ServiceId.PROWLARR -> {
                        add("--nobrowser")
                        add("--data=${cfgDir.absolutePath}")
                    }

                    else -> Unit
                }
            }
            args
        } else {
            val bin = app.paths.transmissionLauncher().absolutePath
            listOf(
                bin,
                "--foreground",
                "--config-dir", cfgDir.absolutePath,
                "--port", port.toString(),
                "--log-level=info",
            )
        }
    }

    private fun startMonitorLoop() {
        monitorJob?.cancel()
        monitorJob = scope.launch {
            while (isActive) {
                ServiceId.entries.forEach { service ->
                    val process = processes[service]
                    val current = _serviceStates.value[service] ?: ServiceSnapshot(service)
                    if (process != null && process.isAlive) {
                        val port = app.prefs.portFor(service)
                        val healthy = app.healthChecker.check(service, port)
                        val pid = current.pid ?: extractPid(process)
                        val rss = pid?.let { app.deviceMonitor.readProcessRssMb(it) }
                        val uptime = startedAt[service]?.let { System.currentTimeMillis() - it } ?: 0L
                        val nextStatus = when {
                            healthy -> ServiceStatus.HEALTHY
                            uptime < 45_000L -> ServiceStatus.STARTING
                            else -> ServiceStatus.UNHEALTHY
                        }
                        if (healthy) restartAttempts.remove(service)
                        updateSnapshot(service) {
                            it.copy(
                                status = nextStatus,
                                port = port,
                                pid = pid,
                                uptimeMs = uptime,
                                memoryRssMb = rss,
                                runtimeReady = true,
                                lastMessage = if (healthy) "Serving on :$port" else it.lastMessage,
                            )
                        }
                    }
                }
                updateNotification()
                delay(4000L)
            }
        }
    }

    private fun syncRuntimeStates() {
        val installed = app.runtimeManager.installed.value
        ServiceId.entries.forEach { service ->
            val ready = app.runtimeManager.isServiceRuntimeReady(service)
            val version = installed[service.id]?.version
            updateSnapshot(service) {
                it.copy(
                    port = app.prefs.portFor(service),
                    runtimeReady = ready,
                    installedVersion = version,
                    status = if (!it.isRunning && !ready) ServiceStatus.MISSING_RUNTIME else it.status,
                )
            }
        }
    }

    private fun acquireLocks() {
        try {
            if (wakeLock == null) {
                val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
                wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "MobileARR::ServerWakeLock")
                    .apply { setReferenceCounted(false) }
            }
            if (wakeLock?.isHeld == false) {
                wakeLock?.acquire(12 * 60 * 60 * 1000L)
            }
        } catch (_: Exception) {
        }

        if (app.prefs.keepWifiLock) {
            try {
                if (wifiLock == null) {
                    val wm = applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
                    @Suppress("DEPRECATION")
                    val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        WifiManager.WIFI_MODE_FULL_LOW_LATENCY
                    } else {
                        WifiManager.WIFI_MODE_FULL_HIGH_PERF
                    }
                    wifiLock = wm.createWifiLock(mode, "MobileARR::WifiLock")
                        .apply { setReferenceCounted(false) }
                }
                if (wifiLock?.isHeld == false) {
                    wifiLock?.acquire()
                }
            } catch (_: Exception) {
            }
        }
    }

    private fun releaseLocks() {
        runCatching { if (wakeLock?.isHeld == true) wakeLock?.release() }
        runCatching { if (wifiLock?.isHeld == true) wifiLock?.release() }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_LOW,
            ).apply {
                description = getString(R.string.notification_channel_desc)
                setShowBadge(false)
            }
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    private fun buildNotification(text: String): Notification {
        val openIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val stopIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, ServerSupervisorService::class.java).apply { action = ACTION_STOP_ALL },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_notify_sync_noanim)
            .setContentTitle("MobileARR")
            .setContentText(text)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(openIntent)
            .addAction(android.R.drawable.ic_media_pause, "Stop All", stopIntent)
            .build()
    }

    private fun promoteToForeground(text: String) {
        val notification = buildNotification(text)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun updateNotification() {
        val states = _serviceStates.value.values
        val healthy = states.count { it.status == ServiceStatus.HEALTHY }
        val active = states.count { it.isRunning }
        val lanIp = app.deviceMonitor.findLanIpv4()
        val text = when {
            active == 0 -> "Idle — no services running"
            lanIp != null -> "$healthy/$active healthy · $lanIp"
            else -> "$healthy/$active services healthy"
        }
        getSystemService(NotificationManager::class.java)
            .notify(NOTIFICATION_ID, buildNotification(text))
    }

    private fun extractPid(process: Process): Long? {
        return try {
            val field = process.javaClass.getDeclaredField("pid")
            field.isAccessible = true
            (field.get(process) as? Number)?.toLong()
        } catch (_: Exception) {
            null
        }
    }

    companion object {
        const val CHANNEL_ID = "mobilearr_supervisor"
        const val NOTIFICATION_ID = 4201
        private const val MAX_CRASH_RETRIES = 4

        const val ACTION_START_ALL = "dev.mobilearr.action.START_ALL"
        const val ACTION_STOP_ALL = "dev.mobilearr.action.STOP_ALL"
        const val ACTION_START_ONE = "dev.mobilearr.action.START_ONE"
        const val ACTION_STOP_ONE = "dev.mobilearr.action.STOP_ONE"
        const val ACTION_RESTART_ONE = "dev.mobilearr.action.RESTART_ONE"
        const val EXTRA_SERVICE_ID = "service_id"

        private val _serviceStates = MutableStateFlow(
            ServiceId.entries.associateWith { ServiceSnapshot(it) },
        )
        val serviceStates: StateFlow<Map<ServiceId, ServiceSnapshot>> = _serviceStates.asStateFlow()

        fun updateSnapshot(service: ServiceId, transform: (ServiceSnapshot) -> ServiceSnapshot) {
            val current = _serviceStates.value.toMutableMap()
            val prev = current[service] ?: ServiceSnapshot(service)
            current[service] = transform(prev)
            _serviceStates.value = current
        }

        fun sendCommand(context: Context, action: String, service: ServiceId? = null) {
            val intent = Intent(context, ServerSupervisorService::class.java).apply {
                this.action = action
                if (service != null) putExtra(EXTRA_SERVICE_ID, service.id)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }
    }
}
