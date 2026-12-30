package dev.mobilearr.app

import android.app.Application
import dev.mobilearr.app.backup.BackupManager
import dev.mobilearr.app.core.AppPaths
import dev.mobilearr.app.core.AppPreferences
import dev.mobilearr.app.core.DeviceMonitor
import dev.mobilearr.app.core.LogBuffer
import dev.mobilearr.app.core.NetworkConfigWriter
import dev.mobilearr.app.core.ServiceHealthChecker
import dev.mobilearr.app.runtime.RuntimeManager
import dev.mobilearr.app.wiring.AutoWireEngine

class MobileArrApp : Application() {

    lateinit var paths: AppPaths
        private set
    lateinit var prefs: AppPreferences
        private set
    lateinit var logBuffer: LogBuffer
        private set
    lateinit var deviceMonitor: DeviceMonitor
        private set
    lateinit var networkConfigWriter: NetworkConfigWriter
        private set
    lateinit var healthChecker: ServiceHealthChecker
        private set
    lateinit var runtimeManager: RuntimeManager
        private set
    lateinit var autoWireEngine: AutoWireEngine
        private set
    lateinit var backupManager: BackupManager
        private set

    override fun onCreate() {
        super.onCreate()
        paths = AppPaths(this)
        prefs = AppPreferences(this)
        logBuffer = LogBuffer(maxEntries = 2500)
        deviceMonitor = DeviceMonitor(this)
        networkConfigWriter = NetworkConfigWriter(this, paths)
        healthChecker = ServiceHealthChecker()
        runtimeManager = RuntimeManager(paths, logBuffer)
        autoWireEngine = AutoWireEngine(paths, prefs, logBuffer)
        backupManager = BackupManager(paths, logBuffer)

        paths.ensureBaseDirectories(prefs.mediaRootPath.ifBlank { null })
        logBuffer.info("app", "MobileARR initialized (${deviceMonitor.snapshot(paths.filesRoot).deviceLabel})")
    }
}
