package dev.mobilearr.app.core

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import dev.mobilearr.app.model.ServiceId

class AppPreferences(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("mobilearr_prefs", Context.MODE_PRIVATE)

    var manifestUrl: String
        get() = prefs.getString(KEY_MANIFEST_URL, DEFAULT_MANIFEST_URL).orEmpty()
        set(value) = prefs.edit { putString(KEY_MANIFEST_URL, value.trim()) }

    var mediaRootPath: String
        get() = prefs.getString(KEY_MEDIA_ROOT, "").orEmpty()
        set(value) = prefs.edit { putString(KEY_MEDIA_ROOT, value.trim()) }

    var autoStartOnBoot: Boolean
        get() = prefs.getBoolean(KEY_AUTO_START_BOOT, false)
        set(value) = prefs.edit { putBoolean(KEY_AUTO_START_BOOT, value) }

    var autoRestartOnCrash: Boolean
        get() = prefs.getBoolean(KEY_AUTO_RESTART, true)
        set(value) = prefs.edit { putBoolean(KEY_AUTO_RESTART, value) }

    var keepWifiLock: Boolean
        get() = prefs.getBoolean(KEY_WIFI_LOCK, true)
        set(value) = prefs.edit { putBoolean(KEY_WIFI_LOCK, value) }

    var lowMemoryMode: Boolean
        get() = prefs.getBoolean(KEY_LOW_MEMORY_MODE, false)
        set(value) = prefs.edit { putBoolean(KEY_LOW_MEMORY_MODE, value) }

    var bindLanAddress: Boolean
        get() = prefs.getBoolean(KEY_BIND_LAN, true)
        set(value) = prefs.edit { putBoolean(KEY_BIND_LAN, value) }

    fun portFor(service: ServiceId): Int =
        prefs.getInt("port_${service.id}", service.defaultPort)

    fun isEnabledForStartAll(service: ServiceId): Boolean =
        prefs.getBoolean("autostart_${service.id}", true)

    companion object {
        const val DEFAULT_MANIFEST_URL =
            "https://github.com/mani0993/MobileARR/releases/download/runtimes-v1/runtime-manifest.json"

        private const val KEY_MANIFEST_URL = "manifest_url"
        private const val KEY_MEDIA_ROOT = "media_root"
        private const val KEY_AUTO_START_BOOT = "auto_start_boot"
        private const val KEY_AUTO_RESTART = "auto_restart_crash"
        private const val KEY_WIFI_LOCK = "keep_wifi_lock"
        private const val KEY_LOW_MEMORY_MODE = "low_memory_mode"
        private const val KEY_BIND_LAN = "bind_lan"
    }
}
