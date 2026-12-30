package dev.mobilearr.app.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.mobilearr.app.ui.MainViewModel
import dev.mobilearr.app.ui.components.ExpressiveBusyBanner
import dev.mobilearr.app.ui.components.formatBytes
import dev.mobilearr.app.ui.icons.AutoFixHigh
import dev.mobilearr.app.ui.icons.Backup
import dev.mobilearr.app.ui.icons.CheckCircle
import dev.mobilearr.app.ui.icons.DeleteOutline
import dev.mobilearr.app.ui.icons.ErrorOutline
import dev.mobilearr.app.ui.icons.MobileArrIcons
import dev.mobilearr.app.ui.icons.Restore

@Composable
fun ToolsScreen(viewModel: MainViewModel) {
    val wireResults by viewModel.wireResults.collectAsStateWithLifecycle()
    val isWiring by viewModel.isWiring.collectAsStateWithLifecycle()
    val backups by viewModel.backups.collectAsStateWithLifecycle()
    val isBackupBusy by viewModel.isBackupBusy.collectAsStateWithLifecycle()
    val mediaRoot by viewModel.mediaRootPath.collectAsStateWithLifecycle()
    val lowMemory by viewModel.lowMemoryMode.collectAsStateWithLifecycle()
    val autoRestart by viewModel.autoRestart.collectAsStateWithLifecycle()
    val autoStartBoot by viewModel.autoStartBoot.collectAsStateWithLifecycle()
    val bindLan by viewModel.bindLan.collectAsStateWithLifecycle()
    val wifiLock by viewModel.wifiLock.collectAsStateWithLifecycle()

    val backupPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) viewModel.restoreBackupFromUri(uri)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(
                text = "Tools & Settings",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
            )
        }

        // Auto-Wire section
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainer,
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(MobileArrIcons.AutoFixHigh, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Auto-Wire Stack", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        text = "Links Transmission → Sonarr & Radarr, syncs Prowlarr → Sonarr & Radarr, and registers shared /Movies, /TV & /Downloads folders using local API keys.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (isWiring) {
                        ExpressiveBusyBanner("Wiring services…", "Talking to local *arr REST APIs")
                    } else {
                        Button(
                            onClick = viewModel::runAutoWire,
                            modifier = Modifier.fillMaxWidth(),
                            shape = CircleShape,
                        ) {
                            Icon(MobileArrIcons.AutoFixHigh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Run Auto-Wire")
                        }
                    }

                    wireResults.forEach { step ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Icon(
                                imageVector = if (step.success) MobileArrIcons.CheckCircle else MobileArrIcons.ErrorOutline,
                                contentDescription = null,
                                tint = if (step.success) Color(0xFF34D399) else MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(18.dp),
                            )
                            Column {
                                Text(step.title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                                Text(step.detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }

        // Backup & Restore section
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainer,
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(MobileArrIcons.Backup, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Backup & Restore", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        text = "Packages all 5 services' databases, configs, and API keys into a single SHA-256 verified .tar.gz — ready for migrating between Android devices.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    if (isBackupBusy) {
                        ExpressiveBusyBanner("Processing archive…", "Computing checksums safely")
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Button(
                                onClick = viewModel::createBackup,
                                modifier = Modifier.weight(1f),
                                shape = CircleShape,
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            ) {
                                Icon(MobileArrIcons.Backup, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Backup Now", maxLines = 1, softWrap = false)
                            }
                            OutlinedButton(
                                onClick = { backupPicker.launch(arrayOf("*/*")) },
                                shape = CircleShape,
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            ) {
                                Icon(MobileArrIcons.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Import", maxLines = 1, softWrap = false)
                            }
                        }
                    }

                    backups.forEach { backup ->
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(backup.fileName, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                                Text(formatBytes(backup.sizeBytes), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            FilledTonalButton(
                                onClick = { viewModel.restoreBackup(backup.path) },
                                shape = CircleShape,
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            ) {
                                Text("Restore", maxLines = 1, softWrap = false)
                            }
                            IconButton(onClick = { viewModel.deleteBackup(backup.path) }) {
                                Icon(MobileArrIcons.DeleteOutline, contentDescription = "Delete backup")
                            }
                        }
                    }
                }
            }
        }

        // Storage & Tuning section
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainer,
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text("Storage & Server Tuning", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = mediaRoot,
                        onValueChange = viewModel::updateMediaRoot,
                        label = { Text("Shared media root folder") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                    )
                    ToggleRow(
                        title = "Low-memory GC profile",
                        subtitle = "Tighter .NET heap caps for running all 5 services on 6 GB RAM.",
                        checked = lowMemory,
                        onCheckedChange = viewModel::setLowMemoryMode,
                    )
                    ToggleRow(
                        title = "Auto-restart crashed services",
                        subtitle = "Retries up to 4 times with backoff if MIUI kills a daemon.",
                        checked = autoRestart,
                        onCheckedChange = viewModel::setAutoRestart,
                    )
                    ToggleRow(
                        title = "Expose on local Wi-Fi (0.0.0.0)",
                        subtitle = "Turn off to restrict all ports strictly to 127.0.0.1.",
                        checked = bindLan,
                        onCheckedChange = viewModel::setBindLan,
                    )
                    ToggleRow(
                        title = "Keep Wi-Fi awake",
                        subtitle = "Holds a Wi-Fi lock while any server is running.",
                        checked = wifiLock,
                        onCheckedChange = viewModel::setWifiLock,
                    )
                    ToggleRow(
                        title = "Start stack on boot",
                        subtitle = "Automatically launch enabled services after device reboot.",
                        checked = autoStartBoot,
                        onCheckedChange = viewModel::setAutoStartBoot,
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
