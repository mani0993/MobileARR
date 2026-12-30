package dev.mobilearr.app.oem

import android.Manifest
import android.annotation.SuppressLint
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Environment
import android.os.PowerManager
import android.provider.Settings
import androidx.core.content.ContextCompat
import androidx.core.net.toUri

enum class OemFamily(val displayName: String) {
    XIAOMI_MIUI("Xiaomi / POCO (MIUI / HyperOS)"),
    ONEPLUS_OXYGEN("OnePlus (OxygenOS / ColorOS)"),
    GENERIC("Android"),
}

data class SurvivalCheckItem(
    val id: String,
    val title: String,
    val description: String,
    val completed: Boolean?,
    val actionLabel: String,
)

object OemSurvivalHelper {

    fun detectOem(): OemFamily {
        val mfg = Build.MANUFACTURER.lowercase()
        val brand = Build.BRAND.lowercase()
        return when {
            mfg.contains("xiaomi") || brand.contains("poco") || brand.contains("redmi") ->
                OemFamily.XIAOMI_MIUI
            mfg.contains("oneplus") || brand.contains("oneplus") ->
                OemFamily.ONEPLUS_OXYGEN
            else -> OemFamily.GENERIC
        }
    }

    fun isIgnoringBatteryOptimizations(context: Context): Boolean {
        val pm = context.getSystemService(Context.POWER_SERVICE) as PowerManager
        return pm.isIgnoringBatteryOptimizations(context.packageName)
    }

    fun hasAllFilesAccess(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Environment.isExternalStorageManager()
        } else {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.WRITE_EXTERNAL_STORAGE,
            ) == PackageManager.PERMISSION_GRANTED
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun checklist(context: Context): List<SurvivalCheckItem> {
        val oem = detectOem()
        val base = mutableListOf(
            SurvivalCheckItem(
                id = "battery",
                title = "Unrestricted battery usage",
                description = "Exempt MobileARR from Doze so streams & downloads continue with the screen off.",
                completed = isIgnoringBatteryOptimizations(context),
                actionLabel = "Grant",
            ),
            SurvivalCheckItem(
                id = "storage",
                title = "All-files media access",
                description = "Lets Jellyfin, Sonarr, Radarr & Transmission share /MobileARR without duplicate files.",
                completed = hasAllFilesAccess(context),
                actionLabel = "Allow",
            ),
            SurvivalCheckItem(
                id = "notifications",
                title = "Persistent notification permission",
                description = "Keeps the foreground server status notification visible on Android 13–16.",
                completed = hasNotificationPermission(context),
                actionLabel = "Allow",
            ),
        )

        when (oem) {
            OemFamily.XIAOMI_MIUI -> {
                base.add(
                    SurvivalCheckItem(
                        id = "miui_autostart",
                        title = "MIUI Autostart",
                        description = "Enable Autostart for MobileARR in Security / App info so MIUI doesn't block restarts.",
                        completed = null,
                        actionLabel = "Open",
                    ),
                )
                base.add(
                    SurvivalCheckItem(
                        id = "miui_battery_saver",
                        title = "MIUI Battery Saver: No restrictions",
                        description = "Set Battery saver to \"No restrictions\" and lock MobileARR in Recents.",
                        completed = null,
                        actionLabel = "App Info",
                    ),
                )
            }

            OemFamily.ONEPLUS_OXYGEN -> {
                base.add(
                    SurvivalCheckItem(
                        id = "oneplus_bg",
                        title = "OxygenOS Background Activity",
                        description = "Enable \"Allow background activity\" and disable \"Pause app activity if unused\".",
                        completed = null,
                        actionLabel = "App Info",
                    ),
                )
            }

            OemFamily.GENERIC -> {
                base.add(
                    SurvivalCheckItem(
                        id = "app_info",
                        title = "Lock app in Recents",
                        description = "Keep background activity unrestricted so the server stays reachable 24/7.",
                        completed = null,
                        actionLabel = "App Info",
                    ),
                )
            }
        }
        return base
    }

    // Self-hosted sideloaded media server (not distributed via Play Store) needs Doze exemption.
    @SuppressLint("BatteryLife")
    fun openBatteryOptimization(context: Context) {
        val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
            data = "package:${context.packageName}".toUri()
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        launchSafely(context, intent) { openAppDetails(context) }
    }

    fun openAllFilesAccess(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION).apply {
                data = "package:${context.packageName}".toUri()
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            launchSafely(context, intent) {
                val fallback = Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                launchSafely(context, fallback) { openAppDetails(context) }
            }
        } else {
            openAppDetails(context)
        }
    }

    fun openNotificationSettings(context: Context) {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        } else {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = "package:${context.packageName}".toUri()
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }
        launchSafely(context, intent) { openAppDetails(context) }
    }

    fun openMiuiAutostart(context: Context) {
        val intent = Intent().apply {
            component = ComponentName(
                "com.miui.securitycenter",
                "com.miui.permcenter.autostart.AutoStartManagementActivity",
            )
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        launchSafely(context, intent) { openAppDetails(context) }
    }

    fun openAppDetails(context: Context) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = "package:${context.packageName}".toUri()
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    private fun launchSafely(context: Context, intent: Intent, fallback: () -> Unit) {
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            fallback()
        }
    }
}
