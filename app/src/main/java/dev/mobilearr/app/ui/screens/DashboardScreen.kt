package dev.mobilearr.app.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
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
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.mobilearr.app.ui.icons.CloudDownload
import dev.mobilearr.app.ui.icons.ContentCopy
import dev.mobilearr.app.ui.icons.Downloading
import dev.mobilearr.app.ui.icons.LiveTv
import dev.mobilearr.app.ui.icons.Memory
import dev.mobilearr.app.ui.icons.MobileArrIcons
import dev.mobilearr.app.ui.icons.Movie
import dev.mobilearr.app.ui.icons.OpenInBrowser
import dev.mobilearr.app.ui.icons.PlayArrow
import dev.mobilearr.app.ui.icons.PlayCircle
import dev.mobilearr.app.ui.icons.Refresh
import dev.mobilearr.app.ui.icons.Search
import dev.mobilearr.app.ui.icons.Stop
import dev.mobilearr.app.ui.icons.Storage
import dev.mobilearr.app.ui.icons.Terminal
import dev.mobilearr.app.ui.icons.Thermostat
import dev.mobilearr.app.ui.icons.Wifi
import dev.mobilearr.app.model.ServiceGroup
import dev.mobilearr.app.model.ServiceId
import dev.mobilearr.app.model.ServiceSnapshot
import dev.mobilearr.app.model.ServiceStatus
import dev.mobilearr.app.ui.MainViewModel
import dev.mobilearr.app.ui.components.MetricChip
import dev.mobilearr.app.ui.components.StatusPill
import dev.mobilearr.app.ui.components.formatUptime
import java.util.Locale

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun DashboardScreen(
    viewModel: MainViewModel,
    onOpenRuntimes: () -> Unit,
    onOpenLogs: () -> Unit,
) {
    val context = LocalContext.current
    val services by viewModel.services.collectAsStateWithLifecycle()
    val telemetry by viewModel.telemetry.collectAsStateWithLifecycle()
    val snapshots = ServiceId.entries.map { services[it] ?: ServiceSnapshot(it) }
    val mediaSnapshots = snapshots.filter { it.service.group == ServiceGroup.MEDIA }
    val arrSnapshots = snapshots.filter { it.service.group == ServiceGroup.ARR }

    val runningCount = snapshots.count { it.isRunning }
    val healthyCount = snapshots.count { it.status == ServiceStatus.HEALTHY }
    val readySnapshots = snapshots.filter { it.runtimeReady }
    val readyCount = readySnapshots.size
    val allReadyRunning = readySnapshots.isNotEmpty() && readySnapshots.all { it.isRunning }
    val anyStarting = snapshots.any { it.status == ServiceStatus.STARTING }

    val mediaRunning = mediaSnapshots.count { it.isRunning }
    val mediaHealthy = mediaSnapshots.count { it.status == ServiceStatus.HEALTHY }
    val arrRunning = arrSnapshots.count { it.isRunning }
    val arrHealthy = arrSnapshots.count { it.status == ServiceStatus.HEALTHY }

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
                allReadyRunning = allReadyRunning,
                anyStarting = anyStarting,
                mediaRunning = mediaRunning,
                mediaHealthy = mediaHealthy,
                arrRunning = arrRunning,
                arrHealthy = arrHealthy,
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
                    icon = MobileArrIcons.Storage,
                    label = "Storage",
                    value = String.format(Locale.US, "%.1f GB", telemetry.storageFreeGb),
                    modifier = Modifier.weight(1f),
                )
                MetricChip(
                    icon = MobileArrIcons.Thermostat,
                    label = "Thermal",
                    value = telemetry.thermalStatus,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        item {
            ServiceGroupHeader(
                group = ServiceGroup.MEDIA,
                snapshots = mediaSnapshots,
                showCountAndActions = false,
                onStartGroup = { viewModel.startGroup(ServiceGroup.MEDIA) },
                onStopGroup = { viewModel.stopGroup(ServiceGroup.MEDIA) },
            )
        }

        items(mediaSnapshots, key = { it.service.id }) { snapshot ->
            val serviceUrl = snapshot.lanUrl(telemetry.lanIp)
            ServiceCard(
                snapshot = snapshot,
                onStart = { viewModel.startService(snapshot.service) },
                onStop = { viewModel.stopService(snapshot.service) },
                onRestart = { viewModel.restartService(snapshot.service) },
                onCopyUrl = {
                    copyUrlToClipboard(context, snapshot.service.displayName, serviceUrl)
                    viewModel.showMessage("Copied $serviceUrl")
                },
                onOpenExternal = {
                    val intent = Intent(Intent.ACTION_VIEW, serviceUrl.toUri())
                    runCatching { context.startActivity(intent) }
                },
                onSetupRuntime = onOpenRuntimes,
            )
        }

        item {
            ServiceGroupHeader(
                group = ServiceGroup.ARR,
                snapshots = arrSnapshots,
                showCountAndActions = true,
                onStartGroup = { viewModel.startGroup(ServiceGroup.ARR) },
                onStopGroup = { viewModel.stopGroup(ServiceGroup.ARR) },
                modifier = Modifier.padding(top = 6.dp),
            )
        }

        items(arrSnapshots, key = { it.service.id }) { snapshot ->
            val serviceUrl = snapshot.lanUrl(telemetry.lanIp)
            ServiceCard(
                snapshot = snapshot,
                onStart = { viewModel.startService(snapshot.service) },
                onStop = { viewModel.stopService(snapshot.service) },
                onRestart = { viewModel.restartService(snapshot.service) },
                onCopyUrl = {
                    copyUrlToClipboard(context, snapshot.service.displayName, serviceUrl)
                    viewModel.showMessage("Copied $serviceUrl")
                },
                onOpenExternal = {
                    val intent = Intent(Intent.ACTION_VIEW, serviceUrl.toUri())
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
    allReadyRunning: Boolean,
    anyStarting: Boolean,
    mediaRunning: Int,
    mediaHealthy: Int,
    arrRunning: Int,
    arrHealthy: Int,
    lanIp: String?,
    ramUsedMb: Long,
    ramTotalMb: Long,
    ramFraction: Float,
    onStartAll: () -> Unit,
    onStopAll: () -> Unit,
    onOpenRuntimes: () -> Unit,
    onOpenLogs: () -> Unit,
) {
    val startButtonEnabled = readyCount == 0 || !allReadyRunning
    val startButtonLabel = when {
        readyCount == 0 -> "Setup Runtimes"
        allReadyRunning && anyStarting -> "Starting"
        allReadyRunning -> "All Running"
        else -> "Start All"
    }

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
                            readyCount == 0 -> "Install Runtime Packs to Start Your Stack"
                            runningCount == 0 -> "$readyCount/$totalCount Services Ready · Idle"
                            mediaRunning > 0 && arrRunning == 0 ->
                                "Jellyfin Only · $mediaHealthy/$mediaRunning Healthy · ARR Idle"
                            mediaRunning == 0 && arrRunning > 0 ->
                                "ARR Only · $arrHealthy/$arrRunning Healthy · Jellyfin Idle"
                            else -> "$healthyCount/$runningCount Healthy · Media + ARR"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                FilledTonalIconButton(onClick = onOpenLogs) {
                    Icon(MobileArrIcons.Terminal, contentDescription = "Open live logs")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                HeroInfoPill(
                    icon = MobileArrIcons.Wifi,
                    text = lanIp ?: "127.0.0.1 (no Wi-Fi)",
                )
                HeroInfoPill(
                    icon = MobileArrIcons.Memory,
                    text = String.format(Locale.US, "%.1f / %.1f GB", ramUsedMb / 1024.0, ramTotalMb / 1024.0),
                )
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
                    enabled = startButtonEnabled,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                ) {
                    Icon(
                        imageVector = if (readyCount == 0) MobileArrIcons.CloudDownload else MobileArrIcons.PlayArrow,
                        contentDescription = null,
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = startButtonLabel,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                FilledTonalButton(
                    onClick = onStopAll,
                    enabled = runningCount > 0,
                    modifier = Modifier.height(50.dp),
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                ) {
                    Icon(MobileArrIcons.Stop, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Stop All",
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroInfoPill(
    icon: ImageVector,
    text: String,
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
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}

@Composable
private fun ServiceGroupHeader(
    group: ServiceGroup,
    snapshots: List<ServiceSnapshot>,
    showCountAndActions: Boolean,
    onStartGroup: () -> Unit,
    onStopGroup: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val readySnapshots = snapshots.filter { it.runtimeReady }
    val runningCount = snapshots.count { it.isRunning }
    val canStart = readySnapshots.any { !it.isRunning }
    val canStop = runningCount > 0

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = group.displayName,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (showCountAndActions) {
                Surface(
                    shape = CircleShape,
                    color = if (runningCount > 0) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHighest
                    },
                    contentColor = if (runningCount > 0) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                ) {
                    Text(
                        text = "$runningCount/${snapshots.size}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    )
                }
            }
        }

        if (showCountAndActions) {
            Spacer(modifier = Modifier.width(8.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FilledTonalButton(
                    onClick = onStartGroup,
                    enabled = canStart,
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.height(34.dp),
                ) {
                    Icon(
                        imageVector = MobileArrIcons.PlayArrow,
                        contentDescription = "Start ${group.shortName}",
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = "Start",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
                OutlinedButton(
                    onClick = onStopGroup,
                    enabled = canStop,
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.height(34.dp),
                ) {
                    Icon(
                        imageVector = MobileArrIcons.Stop,
                        contentDescription = "Stop ${group.shortName}",
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = "Stop",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
        }
    }
}

@Composable
private fun ServiceCard(
    snapshot: ServiceSnapshot,
    onStart: () -> Unit,
    onStop: () -> Unit,
    onRestart: () -> Unit,
    onCopyUrl: () -> Unit,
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
                    Text(
                        text = snapshot.service.displayName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    val baseSubtitle = snapshot.lastMessage ?: snapshot.service.subtitle
                    val subtitleText = if (snapshot.isRunning) {
                        "$baseSubtitle · ${formatUptime(snapshot.uptimeMs)} · ${snapshot.memoryRssMb?.let { "$it MB" } ?: "—"}"
                    } else {
                        baseSubtitle
                    }
                    Text(
                        text = subtitleText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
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
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp),
                            shape = CircleShape,
                        ) {
                            Icon(MobileArrIcons.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Install Pack", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                        }
                    }

                    snapshot.isRunning -> {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            FilledTonalIconButton(
                                onClick = onOpenExternal,
                                modifier = Modifier.size(40.dp),
                            ) {
                                Icon(MobileArrIcons.OpenInBrowser, contentDescription = "Open in browser", modifier = Modifier.size(20.dp))
                            }
                            FilledTonalIconButton(
                                onClick = onCopyUrl,
                                modifier = Modifier.size(40.dp),
                            ) {
                                Icon(MobileArrIcons.ContentCopy, contentDescription = "Copy URL", modifier = Modifier.size(19.dp))
                            }
                            FilledTonalIconButton(
                                onClick = onRestart,
                                modifier = Modifier.size(40.dp),
                            ) {
                                Icon(MobileArrIcons.Refresh, contentDescription = "Restart", modifier = Modifier.size(20.dp))
                            }
                            FilledTonalIconButton(
                                onClick = onStop,
                                modifier = Modifier.size(40.dp),
                            ) {
                                Icon(MobileArrIcons.Stop, contentDescription = "Stop", modifier = Modifier.size(20.dp))
                            }
                        }
                        Spacer(modifier = Modifier.weight(1f))
                    }

                    else -> {
                        Button(
                            onClick = onStart,
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp),
                            shape = CircleShape,
                        ) {
                            Icon(MobileArrIcons.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Start", fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false)
                        }
                    }
                }
                StatusPill(status = snapshot.status)
            }
        }
    }
}

private fun copyUrlToClipboard(context: Context, label: String, url: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cm.setPrimaryClip(ClipData.newPlainText(label, url))
}

private fun serviceIcon(service: ServiceId): ImageVector = when (service) {
    ServiceId.JELLYFIN -> MobileArrIcons.PlayCircle
    ServiceId.SONARR -> MobileArrIcons.LiveTv
    ServiceId.RADARR -> MobileArrIcons.Movie
    ServiceId.PROWLARR -> MobileArrIcons.Search
    ServiceId.TRANSMISSION -> MobileArrIcons.Downloading
}
