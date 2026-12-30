package dev.mobilearr.app.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import dev.mobilearr.app.MobileArrApp
import dev.mobilearr.app.model.BackupRecord
import dev.mobilearr.app.model.DeviceTelemetry
import dev.mobilearr.app.model.InstalledRuntime
import dev.mobilearr.app.model.LogEntry
import dev.mobilearr.app.model.RuntimeInstallProgress
import dev.mobilearr.app.model.RuntimePack
import dev.mobilearr.app.model.ServiceGroup
import dev.mobilearr.app.model.ServiceId
import dev.mobilearr.app.model.ServiceSnapshot
import dev.mobilearr.app.model.ServiceStatus
import dev.mobilearr.app.model.WireStepResult
import dev.mobilearr.app.oem.OemFamily
import dev.mobilearr.app.oem.OemSurvivalHelper
import dev.mobilearr.app.oem.SurvivalCheckItem
import dev.mobilearr.app.service.ServerSupervisorService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as MobileArrApp

    val services: StateFlow<Map<ServiceId, ServiceSnapshot>> = ServerSupervisorService.serviceStates
    val runtimeCatalog: StateFlow<List<RuntimePack>> = app.runtimeManager.catalog
    val installedRuntimes: StateFlow<Map<String, InstalledRuntime>> = app.runtimeManager.installed
    val runtimeProgress: StateFlow<RuntimeInstallProgress?> = app.runtimeManager.progress
    val logs: StateFlow<List<LogEntry>> = app.logBuffer.flow

    private val _telemetry = MutableStateFlow(DeviceTelemetry())
    val telemetry: StateFlow<DeviceTelemetry> = _telemetry.asStateFlow()

    private val _wireResults = MutableStateFlow<List<WireStepResult>>(emptyList())
    val wireResults: StateFlow<List<WireStepResult>> = _wireResults.asStateFlow()

    private val _isWiring = MutableStateFlow(false)
    val isWiring: StateFlow<Boolean> = _isWiring.asStateFlow()

    private val _backups = MutableStateFlow<List<BackupRecord>>(emptyList())
    val backups: StateFlow<List<BackupRecord>> = _backups.asStateFlow()

    private val _isBackupBusy = MutableStateFlow(false)
    val isBackupBusy: StateFlow<Boolean> = _isBackupBusy.asStateFlow()

    private val _survivalItems = MutableStateFlow<List<SurvivalCheckItem>>(emptyList())
    val survivalItems: StateFlow<List<SurvivalCheckItem>> = _survivalItems.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _manifestUrl = MutableStateFlow(app.prefs.manifestUrl)
    val manifestUrl: StateFlow<String> = _manifestUrl.asStateFlow()

    private val _mediaRootPath = MutableStateFlow(
        app.prefs.mediaRootPath.ifBlank { app.paths.mediaRoot().absolutePath },
    )
    val mediaRootPath: StateFlow<String> = _mediaRootPath.asStateFlow()

    private val _lowMemoryMode = MutableStateFlow(app.prefs.lowMemoryMode)
    val lowMemoryMode: StateFlow<Boolean> = _lowMemoryMode.asStateFlow()

    private val _autoRestart = MutableStateFlow(app.prefs.autoRestartOnCrash)
    val autoRestart: StateFlow<Boolean> = _autoRestart.asStateFlow()

    private val _autoStartBoot = MutableStateFlow(app.prefs.autoStartOnBoot)
    val autoStartBoot: StateFlow<Boolean> = _autoStartBoot.asStateFlow()

    private val _bindLan = MutableStateFlow(app.prefs.bindLanAddress)
    val bindLan: StateFlow<Boolean> = _bindLan.asStateFlow()

    private val _wifiLock = MutableStateFlow(app.prefs.keepWifiLock)
    val wifiLock: StateFlow<Boolean> = _wifiLock.asStateFlow()

    val oemFamily: OemFamily = OemSurvivalHelper.detectOem()
    val hasDotNetLauncher: Boolean get() = app.paths.hasPackagedNativeLauncher(app.paths.dotNetLauncher())
    val hasTransmissionLauncher: Boolean get() = app.paths.hasPackagedNativeLauncher(app.paths.transmissionLauncher())

    init {
        refreshRuntimeReadiness()
        refreshBackups()
        refreshSurvivalChecklist()
        startTelemetryLoop()
    }

    private fun startTelemetryLoop() {
        viewModelScope.launch {
            while (isActive) {
                val snap = withContext(Dispatchers.IO) {
                    app.deviceMonitor.snapshot(app.paths.mediaRoot(app.prefs.mediaRootPath.ifBlank { null }))
                }
                _telemetry.value = snap
                delay(3000L)
            }
        }
    }

    fun refreshRuntimeReadiness() {
        val installed = app.runtimeManager.installed.value
        ServiceId.entries.forEach { service ->
            val ready = app.runtimeManager.isServiceRuntimeReady(service)
            val missing = if (ready) emptyList() else app.runtimeManager.missingRequirements(service)
            ServerSupervisorService.updateSnapshot(service) { prev ->
                prev.copy(
                    port = app.prefs.portFor(service),
                    runtimeReady = ready,
                    installedVersion = installed[service.id]?.version,
                    status = when {
                        prev.isRunning -> prev.status
                        ready && prev.status == ServiceStatus.MISSING_RUNTIME -> ServiceStatus.STOPPED
                        !ready -> ServiceStatus.MISSING_RUNTIME
                        else -> prev.status
                    },
                    lastMessage = when {
                        prev.isRunning -> prev.lastMessage
                        !ready -> "Needs ${missing.size} pack${if (missing.size == 1) "" else "s"} · tap Install"
                        else -> "Ready"
                    },
                )
            }
        }
    }

    fun startAll() {
        ServerSupervisorService.sendCommand(app, ServerSupervisorService.ACTION_START_ALL)
    }

    fun stopAll() {
        ServerSupervisorService.sendCommand(app, ServerSupervisorService.ACTION_STOP_ALL)
    }

    fun startGroup(group: ServiceGroup) {
        ServerSupervisorService.sendGroupCommand(
            app,
            ServerSupervisorService.ACTION_START_GROUP,
            group,
        )
    }

    fun stopGroup(group: ServiceGroup) {
        ServerSupervisorService.sendGroupCommand(
            app,
            ServerSupervisorService.ACTION_STOP_GROUP,
            group,
        )
    }

    fun startService(service: ServiceId) {
        ServerSupervisorService.sendCommand(app, ServerSupervisorService.ACTION_START_ONE, service)
    }

    fun stopService(service: ServiceId) {
        ServerSupervisorService.sendCommand(app, ServerSupervisorService.ACTION_STOP_ONE, service)
    }

    fun restartService(service: ServiceId) {
        ServerSupervisorService.sendCommand(app, ServerSupervisorService.ACTION_RESTART_ONE, service)
    }

    fun isPackHealthy(pack: RuntimePack): Boolean = app.runtimeManager.isPackHealthy(pack)

    fun isUpdateAvailable(pack: RuntimePack): Boolean = app.runtimeManager.isUpdateAvailable(pack)

    fun refreshManifest() {
        viewModelScope.launch {
            app.runtimeManager.refreshManifest(_manifestUrl.value)
                .onSuccess { packs ->
                    val installedCount = packs.count { app.runtimeManager.isPackHealthy(it) }
                    val updateCount = packs.count { app.runtimeManager.isUpdateAvailable(it) }
                    _toastMessage.value = when {
                        updateCount > 0 ->
                            "$updateCount update${if (updateCount == 1) "" else "s"} available."
                        installedCount > 0 && installedCount == packs.size ->
                            "All $installedCount packs are up to date."
                        else -> "Loaded ${packs.size} runtime packs."
                    }
                    refreshRuntimeReadiness()
                }
                .onFailure { _toastMessage.value = it.message ?: "Update check failed." }
        }
    }

    fun updateAllOutdatedPacks() {
        val pending = runtimeCatalog.value.filter {
            it.url.startsWith("https://") && app.runtimeManager.isUpdateAvailable(it)
        }
        if (pending.isEmpty()) {
            _toastMessage.value = "All installed packs are up to date."
            return
        }
        viewModelScope.launch {
            var ok = 0
            for (pack in pending) {
                app.runtimeManager.downloadAndInstall(pack)
                    .onSuccess {
                        ok++
                        refreshRuntimeReadiness()
                    }
                    .onFailure {
                        _toastMessage.value = "Stopped at ${pack.name}: ${it.message}"
                        return@launch
                    }
            }
            _toastMessage.value = "Updated $ok/${pending.size} runtime pack${if (pending.size == 1) "" else "s"}."
        }
    }

    fun installPack(pack: RuntimePack) {
        viewModelScope.launch {
            app.runtimeManager.downloadAndInstall(pack)
                .onSuccess {
                    refreshRuntimeReadiness()
                    _toastMessage.value = "Installed ${pack.name}."
                }
                .onFailure { _toastMessage.value = it.message ?: "Install failed." }
        }
    }

    fun installAllMissingPacks() {
        val pending = runtimeCatalog.value.filter {
            it.url.startsWith("https://") && !app.runtimeManager.isPackHealthy(it)
        }
        if (pending.isEmpty()) {
            _toastMessage.value = "All packs already installed (or fetch manifest first)."
            return
        }
        viewModelScope.launch {
            var ok = 0
            for (pack in pending) {
                app.runtimeManager.downloadAndInstall(pack)
                    .onSuccess {
                        ok++
                        refreshRuntimeReadiness()
                    }
                    .onFailure {
                        _toastMessage.value = "Stopped at ${pack.name}: ${it.message}"
                        return@launch
                    }
            }
            _toastMessage.value = "Installed $ok/${pending.size} runtime packs."
        }
    }

    fun importPackFromUri(pack: RuntimePack, uri: Uri, displayName: String) {
        viewModelScope.launch {
            val tempFile = withContext(Dispatchers.IO) {
                app.paths.stagingDir.mkdirs()
                val safeName = displayName.ifBlank { "${pack.id}.tar.xz" }
                val target = File(app.paths.stagingDir, safeName)
                app.contentResolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(target).use { output -> input.copyTo(output) }
                } ?: throw IllegalStateException("Could not open selected file.")
                target
            }
            app.runtimeManager.importLocalArchive(pack, tempFile)
                .onSuccess {
                    refreshRuntimeReadiness()
                    _toastMessage.value = "Imported ${pack.name}."
                }
                .onFailure { _toastMessage.value = it.message ?: "Import failed." }
            tempFile.delete()
        }
    }

    fun removePack(packId: String) {
        app.runtimeManager.removePack(packId)
        refreshRuntimeReadiness()
        _toastMessage.value = "Removed $packId."
    }

    fun runAutoWire() {
        if (_isWiring.value) return
        viewModelScope.launch {
            _isWiring.value = true
            try {
                _wireResults.value = app.autoWireEngine.wireAll()
                val okCount = _wireResults.value.count { it.success }
                _toastMessage.value = "Auto-Wire finished: $okCount/${_wireResults.value.size} checks passed."
            } finally {
                _isWiring.value = false
            }
        }
    }

    fun refreshBackups() {
        _backups.value = app.backupManager.listBackups()
    }

    fun createBackup() {
        if (_isBackupBusy.value) return
        viewModelScope.launch {
            _isBackupBusy.value = true
            try {
                app.backupManager.createBackup()
                    .onSuccess {
                        refreshBackups()
                        _toastMessage.value = "Created ${it.fileName}."
                    }
                    .onFailure { _toastMessage.value = it.message ?: "Backup failed." }
            } finally {
                _isBackupBusy.value = false
            }
        }
    }

    fun restoreBackup(path: String) {
        if (_isBackupBusy.value) return
        viewModelScope.launch {
            _isBackupBusy.value = true
            try {
                app.backupManager.restoreBackup(File(path))
                    .onSuccess { _toastMessage.value = "Restored: ${it.joinToString(", ")}. Restart services to apply." }
                    .onFailure { _toastMessage.value = it.message ?: "Restore failed." }
            } finally {
                _isBackupBusy.value = false
            }
        }
    }

    fun restoreBackupFromUri(uri: Uri) {
        if (_isBackupBusy.value) return
        viewModelScope.launch {
            _isBackupBusy.value = true
            try {
                val temp = withContext(Dispatchers.IO) {
                    app.paths.stagingDir.mkdirs()
                    val file = File(app.paths.stagingDir, "import_backup.tar.gz")
                    app.contentResolver.openInputStream(uri)?.use { input ->
                        FileOutputStream(file).use { output -> input.copyTo(output) }
                    } ?: throw IllegalStateException("Could not read selected backup archive.")
                    file
                }
                app.backupManager.restoreBackup(temp)
                    .onSuccess { _toastMessage.value = "Restored: ${it.joinToString(", ")}." }
                    .onFailure { _toastMessage.value = it.message ?: "Restore failed." }
                temp.delete()
            } catch (e: Exception) {
                _toastMessage.value = e.message ?: "Restore failed."
            } finally {
                _isBackupBusy.value = false
            }
        }
    }

    fun deleteBackup(path: String) {
        app.backupManager.deleteBackup(File(path))
        refreshBackups()
    }

    fun clearLogs(serviceFilter: String?) = app.logBuffer.clear(serviceFilter)

    fun exportLogs(serviceFilter: String?): File {
        val file = File(app.paths.logsDir, "mobilearr-logs-${System.currentTimeMillis()}.txt")
        return app.logBuffer.exportTo(file, serviceFilter)
    }

    fun updateMediaRoot(path: String) {
        app.prefs.mediaRootPath = path
        _mediaRootPath.value = path.ifBlank { app.paths.mediaRoot().absolutePath }
        app.paths.ensureBaseDirectories(path.ifBlank { null })
        _toastMessage.value = "Media root updated."
    }

    fun setLowMemoryMode(enabled: Boolean) {
        _lowMemoryMode.value = enabled
        app.prefs.lowMemoryMode = enabled
    }

    fun setAutoRestart(enabled: Boolean) {
        _autoRestart.value = enabled
        app.prefs.autoRestartOnCrash = enabled
    }

    fun setAutoStartBoot(enabled: Boolean) {
        _autoStartBoot.value = enabled
        app.prefs.autoStartOnBoot = enabled
    }

    fun setBindLan(enabled: Boolean) {
        _bindLan.value = enabled
        app.prefs.bindLanAddress = enabled
    }

    fun setWifiLock(enabled: Boolean) {
        _wifiLock.value = enabled
        app.prefs.keepWifiLock = enabled
    }

    fun refreshSurvivalChecklist() {
        _survivalItems.value = OemSurvivalHelper.checklist(app)
    }

    fun showMessage(message: String) {
        _toastMessage.value = message
    }

    fun clearToast() {
        _toastMessage.value = null
    }
}
