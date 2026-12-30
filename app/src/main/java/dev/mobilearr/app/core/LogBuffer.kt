package dev.mobilearr.app.core

import dev.mobilearr.app.model.LogEntry
import dev.mobilearr.app.model.LogLevel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Thread-safe bounded ring buffer capturing live stdout/stderr and supervisor events.
 */
class LogBuffer(
    private val maxEntries: Int = 2000,
) {
    private val lock = Any()
    private val entries = ArrayDeque<LogEntry>(maxEntries.coerceAtMost(256))
    private val _flow = MutableStateFlow<List<LogEntry>>(emptyList())
    val flow: StateFlow<List<LogEntry>> = _flow.asStateFlow()

    fun append(service: String, level: LogLevel, message: String) {
        val clean = message.trimEnd()
        if (clean.isEmpty()) return
        val entry = LogEntry(
            timestampMs = System.currentTimeMillis(),
            service = service,
            level = level,
            message = clean,
        )
        synchronized(lock) {
            if (entries.size >= maxEntries) {
                entries.removeFirst()
            }
            entries.addLast(entry)
            _flow.value = entries.toList()
        }
    }

    fun info(service: String, message: String) = append(service, LogLevel.INFO, message)
    fun warn(service: String, message: String) = append(service, LogLevel.WARN, message)
    fun error(service: String, message: String) = append(service, LogLevel.ERROR, message)

    fun clear(serviceFilter: String? = null) {
        synchronized(lock) {
            if (serviceFilter == null) {
                entries.clear()
            } else {
                val kept = entries.filterNot { it.service == serviceFilter }
                entries.clear()
                kept.forEach { entries.addLast(it) }
            }
            _flow.value = entries.toList()
        }
    }

    fun exportTo(file: File, serviceFilter: String? = null): File {
        file.parentFile?.mkdirs()
        val fmt = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.US)
        val snapshot = synchronized(lock) {
            if (serviceFilter == null) entries.toList()
            else entries.filter { it.service == serviceFilter }
        }
        file.bufferedWriter().use { writer ->
            snapshot.forEach { entry ->
                val ts = fmt.format(Date(entry.timestampMs))
                writer.appendLine("$ts [${entry.level.name}] [${entry.service}] ${entry.message}")
            }
        }
        return file
    }

    fun inferLevel(line: String): LogLevel = when {
        line.contains("[ERR", ignoreCase = true) ||
            line.contains("[FTL", ignoreCase = true) ||
            line.contains("Exception:", ignoreCase = true) ||
            line.contains("fatal", ignoreCase = true) -> LogLevel.ERROR

        line.contains("[WRN", ignoreCase = true) ||
            line.contains("Warn|", ignoreCase = true) ||
            line.contains("warning", ignoreCase = true) -> LogLevel.WARN

        line.contains("[DBG", ignoreCase = true) ||
            line.contains("Debug|", ignoreCase = true) -> LogLevel.DEBUG

        else -> LogLevel.INFO
    }
}
