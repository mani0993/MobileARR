package dev.mobilearr.app.ui.screens

import android.provider.OpenableColumns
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.mobilearr.app.ui.icons.MobileArrIcons
import dev.mobilearr.app.ui.icons.CheckCircle
import dev.mobilearr.app.ui.icons.DeleteOutline
import dev.mobilearr.app.ui.icons.Download
import dev.mobilearr.app.ui.icons.FolderOpen
import dev.mobilearr.app.ui.icons.Refresh
import dev.mobilearr.app.ui.icons.SystemUpdateAlt
import dev.mobilearr.app.ui.icons.WarningAmber
import dev.mobilearr.app.model.RuntimePack
import dev.mobilearr.app.ui.MainViewModel
import dev.mobilearr.app.ui.components.ExpressiveBusyBanner
import dev.mobilearr.app.ui.components.formatBytes

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun RuntimesScreen(viewModel: MainViewModel) {
    val context = LocalContext.current
    val catalog by viewModel.runtimeCatalog.collectAsStateWithLifecycle()
    val installed by viewModel.installedRuntimes.collectAsStateWithLifecycle()
    val progress by viewModel.runtimeProgress.collectAsStateWithLifecycle()

    var pendingImportPack by remember { mutableStateOf<RuntimePack?>(null) }

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        val pack = pendingImportPack
        pendingImportPack = null
        if (uri != null && pack != null) {
            var displayName = "${pack.id}.tar.xz"
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        cursor.getString(0)?.let { displayName = it }
                    }
                }
            viewModel.importPackFromUri(pack, uri, displayName)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(
                text = "Runtime Packs",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
            )
        }

        if (!viewModel.hasDotNetLauncher || !viewModel.hasTransmissionLauncher) {
            item {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Icon(MobileArrIcons.WarningAmber, contentDescription = null)
                        Column {
                            Text(
                                text = "Native host launchers not embedded yet",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "Build libmobilearr_dotnet.so and libtransmission_daemon.so via GitHub Actions (build-runtimes.yml) and place them in jniLibs/arm64-v8a/ before launching services.",
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                }
            }
        }

        progress?.let { p ->
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ExpressiveBusyBanner(
                        title = "${p.phase}: ${p.packId}",
                        subtitle = p.detail,
                    )
                    LinearWavyProgressIndicator(
                        progress = { p.progress },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilledTonalButton(
                    onClick = viewModel::refreshManifest,
                    enabled = progress == null,
                    modifier = Modifier.weight(1f),
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                ) {
                    Icon(MobileArrIcons.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Check Updates", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                }
                val missingCount = catalog.count { it.url.startsWith("https://") && !viewModel.isPackHealthy(it) }
                val updateCount = catalog.count { viewModel.isUpdateAvailable(it) }
                when {
                    missingCount > 0 -> {
                        Button(
                            onClick = viewModel::installAllMissingPacks,
                            enabled = progress == null,
                            shape = CircleShape,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        ) {
                            Icon(MobileArrIcons.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Install All", maxLines = 1, softWrap = false)
                        }
                    }
                    updateCount > 0 -> {
                        Button(
                            onClick = viewModel::updateAllOutdatedPacks,
                            enabled = progress == null,
                            shape = CircleShape,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        ) {
                            Icon(MobileArrIcons.SystemUpdateAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Update ($updateCount)", maxLines = 1, softWrap = false)
                        }
                    }
                }
            }
        }

        items(catalog, key = { it.id }) { pack ->
            val inst = installed[pack.id]
            val healthy = viewModel.isPackHealthy(pack)
            val updateAvailable = viewModel.isUpdateAvailable(pack)
            val busy = progress != null

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainer,
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = pack.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            val versionLabel = when {
                                updateAvailable && inst != null && inst.version != pack.version ->
                                    "v${inst.version} → v${pack.version}"
                                else -> "v${inst?.version ?: pack.version}"
                            }
                            Text(
                                text = "$versionLabel · ~${formatBytes(pack.sizeBytes)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        when {
                            updateAvailable -> {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.tertiaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                                ) {
                                    Text(
                                        text = "Update available",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    )
                                }
                            }
                            healthy -> {
                                Icon(
                                    imageVector = MobileArrIcons.CheckCircle,
                                    contentDescription = "Up to date",
                                    tint = Color(0xFF34D399),
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = pack.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )

                    if (inst != null && inst.sha256.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "SHA-256: ${inst.sha256.take(16)}…",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (healthy && !updateAvailable) {
                            FilledTonalButton(
                                onClick = { viewModel.installPack(pack) },
                                enabled = !busy && pack.url.startsWith("https://"),
                                modifier = Modifier.weight(1f),
                                shape = CircleShape,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            ) {
                                Icon(MobileArrIcons.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Reinstall", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                            }
                        } else {
                            Button(
                                onClick = { viewModel.installPack(pack) },
                                enabled = !busy && pack.url.startsWith("https://"),
                                modifier = Modifier.weight(1f),
                                shape = CircleShape,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            ) {
                                Icon(
                                    imageVector = if (updateAvailable) MobileArrIcons.SystemUpdateAlt else MobileArrIcons.Download,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (updateAvailable) "Update" else "Download",
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        OutlinedButton(
                            onClick = {
                                pendingImportPack = pack
                                filePicker.launch(arrayOf("*/*"))
                            },
                            enabled = !busy,
                            shape = CircleShape,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        ) {
                            Icon(MobileArrIcons.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Import", maxLines = 1, softWrap = false)
                        }
                        if (healthy) {
                            IconButton(onClick = { viewModel.removePack(pack.id) }) {
                                Icon(MobileArrIcons.DeleteOutline, contentDescription = "Remove pack")
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}
