package dev.mobilearr.app.core

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import android.os.PowerManager
import android.os.StatFs
import dev.mobilearr.app.model.DeviceTelemetry
import java.io.File
import java.net.Inet4Address
import java.net.NetworkInterface

class DeviceMonitor(private val context: Context) {

    fun snapshot(storagePath: File): DeviceTelemetry {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        am.getMemoryInfo(memInfo)
        val totalMb = memInfo.totalMem / (1024L * 1024L)
        val availMb = memInfo.availMem / (1024L * 1024L)
        val usedMb = (totalMb - availMb).coerceAtLeast(0L)

        val (freeGb, totalGb) = readStorageGb(storagePath)
        val (batteryPct, charging) = readBattery()
        val thermal = readThermalStatus()

        return DeviceTelemetry(
            ramUsedMb = usedMb,
            ramTotalMb = totalMb,
            storageFreeGb = freeGb,
            storageTotalGb = totalGb,
            lanIp = findLanIpv4(),
            batteryPercent = batteryPct,
            isCharging = charging,
            thermalStatus = thermal,
            deviceLabel = "${Build.MANUFACTURER.replaceFirstChar { it.uppercase() }} ${Build.MODEL}",
            androidVersion = "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})",
        )
    }

    fun totalRamMb(): Long {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        am.getMemoryInfo(memInfo)
        return memInfo.totalMem / (1024L * 1024L)
    }

    fun readProcessRssMb(pid: Long): Int? {
        return try {
            val status = File("/proc/$pid/status")
            if (!status.exists()) return null
            status.useLines { lines ->
                val line = lines.firstOrNull { it.startsWith("VmRSS:") } ?: return@useLines null
                val kb = line.substringAfter("VmRSS:").trim().substringBefore(" ").toLongOrNull()
                    ?: return@useLines null
                (kb / 1024L).toInt()
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun readStorageGb(path: File): Pair<Double, Double> {
        return try {
            val target = if (path.exists()) path else context.filesDir
            val stat = StatFs(target.absolutePath)
            val free = stat.availableBytes.toDouble() / (1024.0 * 1024.0 * 1024.0)
            val total = stat.totalBytes.toDouble() / (1024.0 * 1024.0 * 1024.0)
            free to total
        } catch (_: Exception) {
            0.0 to 0.0
        }
    }

    private fun readBattery(): Pair<Int, Boolean> {
        return try {
            val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
                ?: return 0 to false
            val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
            val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
            val pct = if (level >= 0) ((level * 100f) / scale).toInt() else 0
            val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                status == BatteryManager.BATTERY_STATUS_FULL
            pct to charging
        } catch (_: Exception) {
            0 to false
        }
    }

    private fun readThermalStatus(): String {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return "Normal"
        return try {
            val pm = context.getSystemService(Context.POWER_SERVICE) as PowerManager
            when (pm.currentThermalStatus) {
                PowerManager.THERMAL_STATUS_NONE -> "Cool"
                PowerManager.THERMAL_STATUS_LIGHT -> "Warm"
                PowerManager.THERMAL_STATUS_MODERATE -> "Moderate"
                PowerManager.THERMAL_STATUS_SEVERE -> "Hot"
                PowerManager.THERMAL_STATUS_CRITICAL -> "Critical"
                PowerManager.THERMAL_STATUS_EMERGENCY,
                PowerManager.THERMAL_STATUS_SHUTDOWN -> "Throttling"
                else -> "Normal"
            }
        } catch (_: Exception) {
            "Normal"
        }
    }

    fun findLanIpv4(): String? {
        return try {
            val interfaces = NetworkInterface.getNetworkInterfaces()?.toList().orEmpty()
            interfaces
                .filter { it.isUp && !it.isLoopback }
                .sortedByDescending { it.name.startsWith("wlan") || it.name.startsWith("eth") }
                .flatMap { it.inetAddresses.toList() }
                .firstOrNull { it is Inet4Address && !it.isLoopbackAddress && it.isSiteLocalAddress }
                ?.hostAddress
        } catch (_: Exception) {
            null
        }
    }
}
