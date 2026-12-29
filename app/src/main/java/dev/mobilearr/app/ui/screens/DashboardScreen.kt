package dev.mobilearr.app.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.Downloading
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.mobilearr.app.model.ServiceId
import dev.mobilearr.app.model.ServiceSnapshot
import dev.mobilearr.app.model.ServiceStatus
import dev.mobilearr.app.ui.MainViewModel
import dev.mobilearr.app.ui.components.MetricChip
import dev.mobilearr.app.ui.components.StatusPill
import dev.mobilearr.app.ui.components.formatUptime

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun DashboardScreen(
    viewModel: MainViewModel,
    onOpenWeb: (ServiceId) -> Unit,
    onOpenRuntimes: () -> Unit,
    onOpenLogs: () -> Unit,
) {
    val context = LocalContext.current
    val services by viewModel.services.collectAsStateWithLifecycle()
    val telemetry by viewModel.telemetry.collectAsStateWithLifecycle()
    val snapshots = ServiceId.entries.map { services[it] ?: ServiceSnapshot(it) }
    val runningCount = snapshots.count { it.isRunning }
    val healthyCount = snapshots.count { it.status == ServiceStatus.HEALTHY }
    val readyCount = snapshots.count { it.runtimeReady }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            HeroStackCard(
                runningCount = runningCount,
                healthyCount = healthyCount,
                totalCount = snapshots.size,
                readyCount = readyCount,
                lanIp = telemetry.lanIp,
                ramUsedMb = telemetry.ramUsedMb,
                ramTotalMb = telemetry.ramTotalMb,
                ramFraction = telemetry.ramFraction,
                onStartAll = viewModel::startAll,
                onStopAll = viewModel::stopAll,
                onOpenRuntimes = onOpenRuntimes,
                onOpenLogs = onOpenLogs,
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                MetricChip(
                    icon = Icons.Rounded.Storage,
                    label = "Storage",
                    value = String.format("%.1f GB", telemetry.storageFreeGb),
                    modifier = Modifier.weight(1f),
                )
                MetricChip(
                    icon = Icons.Rounded.Thermostat,
                    label = "Thermal",
                    value = telemetry.thermalStatus,
                    modifier = Modifier.weight(1f),
                )
                MetricChip(
                    icon = Icons.Rounded.BatteryChargingFull,
                    label = if (telemetry.isCharging) "Charging" else "Battery",
                    value = "${telemetry.batteryPercent}%",
                    modifier = Modifier.weight(1f),
                )
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, start = 4.dp, end = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Services",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = telemetry.deviceLabel.ifBlank { "ARM64 Server" },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        items(snapshots, key = { it.service.id }) { snapshot ->
            ServiceCard(
                snapshot = snapshot,
                lanIp = telemetry.lanIp,
                onStart = { viewModel.startService(snapshot.service) },
                onStop = { viewModel.stopService(snapshot.service) },
                onRestart = { viewModel.restartService(snapshot.service) },
                onOpenWeb = { onOpenWeb(snapshot.service) },
                onOpenExternal = {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(snapshot.lanUrl(telemetry.lanIp)))
                    runCatching { context.startActivity(intent) }
                },
                onSetupRuntime = onOpenRuntimes,
            )
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun HeroStackCard(
    runningCount: Int,
    healthyCount: Int,
    totalCount: Int,
    readyCount: Int,
    lanIp: String?,
    ramUsedMb: Long,
    ramTotalMb: Long,
    ramFraction: Float,
    onStartAll: () -> Unit,
    onStopAll: () -> Unit,
    onOpenRuntimes: () -> Unit,
    onOpenLogs: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(32.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "MobileARR",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = when {
                            readyCount == 0 -> "Install runtime packs to start your stack"
                            runningCount == 0 -> "$readyCount/$totalCount services ready · idle"
                            else -> "$healthyCount/$runningCount healthy · serving locally"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                IconButton(onClick = onOpenLogs) {
                    Icon(Icons.Rounded.Terminal, contentDescription = "Open logs")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.25f),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Wifi,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = lanIp ?: "127.0.0.1 (no Wi-Fi)",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.25f),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Memory,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = String.format("%.1f / %.1f GB", ramUsedMb / 1024.0, ramTotalMb / 1024.0),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            LinearWavyProgressIndicator(
                progress = { ramFraction },
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.35f),
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = if (readyCount == 0) onOpenRuntimes else onStartAll,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                ) {
                    Icon(
                        imageVector = if (readyCount == 0) Icons.Rounded.CloudDownload else Icons.Rounded.PlayArrow,
                        contentDescription = null,
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (readyCount == 0) "Setup Runtimes" else "Start All",
                        fontWeight = FontWeight.Bold,
                    )
                }

                FilledTonalButton(
                    onClick = onStopAll,
                    enabled = runningCount > 0,
                    modifier = Modifier.height(50.dp),
                    shape = CircleShape,
                ) {
                    Icon(Icons.Rounded.Stop, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Stop", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun ServiceCard(
    snapshot: ServiceSnapshot,
    lanIp: String?,
    onStart: () -> Unit,
    onStop: () -> Unit,
    onRestart: () -> Unit,
    onOpenWeb: () -> Unit,
    onOpenExternal: () -> Unit,
    onSetupRuntime: () -> Unit,
) {
    val accent = Color(snapshot.service.accentHex)
    val icon = serviceIcon(snapshot.service)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(accent.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(24.dp),
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = snapshot.service.displayName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = ":${snapshot.port}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Text(
                        text = snapshot.lastMessage ?: snapshot.service.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                StatusPill(status = snapshot.status)
            }

            if (snapshot.isRunning) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Text(
                        text = "Uptime ${formatUptime(snapshot.uptimeMs)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "RAM ${snapshot.memoryRssMb?.let { "$it MB" } ?: "—"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (!lanIp.isNullOrBlank()) {
                        Text(
                            text = "$lanIp:${snapshot.port}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                when {
                    !snapshot.runtimeReady -> {
                        FilledTonalButton(
                            onClick = onSetupRuntime,
                            modifier = Modifier.weight(1f),
                            shape = CircleShape,
                        ) {
                            Icon(Icons.Rounded.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Install Pack")
                        }
                    }

                    snapshot.isRunning -> {
                        FilledTonalButton(
                            onClick = onOpenWeb,
                            modifier = Modifier.weight(1f),
                            shape = CircleShape,
                        ) {
                            Text("Open UI", fontWeight = FontWeight.SemiBold)
                        }
                        FilledTonalIconButton(onClick = onOpenExternal) {
                            Icon(Icons.Rounded.OpenInBrowser, contentDescription = "Open in browser")
                        }
                        FilledTonalIconButton(onClick = onRestart) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Restart")
                        }
                        FilledTonalIconButton(onClick = onStop) {
                            Icon(Icons.Rounded.Stop, contentDescription = "Stop")
                        }
                    }

                    else -> {
                        Button(
                            onClick = onStart,
                            modifier = Modifier.weight(1f),
                            shape = CircleShape,
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Start", fontWeight = FontWeight.SemiBold)
                        }
                        OutlinedButton(
                            onClick = onOpenWeb,
                            shape = CircleShape,
                        ) {
                            Text("Console")
                        }
                    }
                }
            }
        }
    }
}

private fun serviceIcon(service: ServiceId): ImageVector = when (service) {
    ServiceId.JELLYFIN -> Icons.Rounded.PlayCircle
    ServiceId.SONARR -> Icons.Rounded.LiveTv
    ServiceId.RADARR -> Icons.Rounded.Movie
    ServiceId.PROWLARR -> Icons.Rounded.Search
    ServiceId.TRANSMISSION -> Icons.Rounded.Downloading
}
