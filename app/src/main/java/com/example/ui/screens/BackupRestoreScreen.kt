package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LauncherPreferencesRepository
import com.example.model.ThemeMode
import com.example.ui.LauncherUiState
import com.example.ui.LauncherViewModel
import com.example.ui.theme.SettingsBadgePalette
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private sealed class BackupStatusBanner {
    data class Success(val message: String) : BackupStatusBanner()
    data class Error(val message: String) : BackupStatusBanner()
}

@Composable
fun BackupRestoreScreen(
    uiState: LauncherUiState,
    viewModel: LauncherViewModel,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val clipboard = LocalClipboardManager.current
    val settings = uiState.settings

    var banner by remember { mutableStateOf<BackupStatusBanner?>(null) }
    var pendingRestore by remember { mutableStateOf<LauncherPreferencesRepository.ParsedBackup?>(null) }
    var isBusy by remember { mutableStateOf(false) }
    var jsonPreview by remember { mutableStateOf<String?>(null) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                isBusy = true
                val result = viewModel.exportBackupToUri(uri)
                isBusy = false
                result.onSuccess { exportedJson ->
                    if (jsonPreview != null) {
                        jsonPreview = exportedJson
                    }
                    banner = BackupStatusBanner.Success(
                        "Backup saved (${uiState.homeItems.size} Home & dock items + all settings)."
                    )
                }.onFailure { err ->
                    banner = BackupStatusBanner.Error(
                        err.message ?: "Failed to export backup JSON."
                    )
                }
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                isBusy = true
                val result = viewModel.parseBackupFromUri(uri)
                isBusy = false
                result.onSuccess { parsed ->
                    pendingRestore = parsed
                }.onFailure { err ->
                    banner = BackupStatusBanner.Error(
                        err.message ?: "Could not read backup JSON file."
                    )
                }
            }
        }
    }

    val isDark = when (settings.themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    ExpressiveSettingsScreen(
        title = "Backup & restore",
        onBack = onBack,
        modifier = Modifier.testTag("settings_backup_screen")
    ) {
        item {
            val neutralBadge = SettingsBadgePalette.systemNeutral(isDark)
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(neutralBadge.container),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Backup,
                                contentDescription = null,
                                tint = neutralBadge.iconTint,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Current configuration",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 18.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Export or restore your layout and settings as JSON.",
                                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.5.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(top = 2.dp)
                    ) {
                        BackupStatPill("${settings.gridColumns} × ${settings.gridRows} grid")
                        BackupStatPill("${uiState.homeItems.size} items")
                        BackupStatPill("${settings.homePageCount} pages")
                    }
                }
            }
        }

        item {
            AnimatedVisibility(visible = banner != null) {
                banner?.let { status ->
                    val isError = status is BackupStatusBanner.Error
                    val msg = when (status) {
                        is BackupStatusBanner.Success -> status.message
                        is BackupStatusBanner.Error -> status.message
                    }
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (isError) {
                            MaterialTheme.colorScheme.errorContainer
                        } else {
                            MaterialTheme.colorScheme.tertiaryContainer
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                            .testTag("backup_status_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (isError) Icons.Outlined.ErrorOutline else Icons.Outlined.CheckCircle,
                                contentDescription = null,
                                tint = if (isError) {
                                    MaterialTheme.colorScheme.onErrorContainer
                                } else {
                                    MaterialTheme.colorScheme.onTertiaryContainer
                                }
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = msg,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (isError) {
                                    MaterialTheme.colorScheme.onErrorContainer
                                } else {
                                    MaterialTheme.colorScheme.onTertiaryContainer
                                }
                            )
                        }
                    }
                }
            }
        }

        item {
            ExpressiveSectionLabel("JSON Backup Actions")
        }
        item {
            ExpressiveSettingsRow(
                title = "Export to JSON file",
                subtitle = "Save layout grid, folders, widgets & settings",
                icon = Icons.Outlined.UploadFile,
                badgeColors = SettingsBadgePalette.desktop(isDark),
                shape = expressiveGroupItemShape(0, 2),
                onClick = {
                    if (!isBusy) {
                        val stamp = SimpleDateFormat("yyyyMMdd-HHmm", Locale.US).format(Date())
                        exportLauncher.launch("khichadi-backup-$stamp.json")
                    }
                },
                modifier = Modifier.testTag("export_backup_button")
            )
        }
        item {
            ExpressiveSettingsRow(
                title = "Import from JSON file",
                subtitle = "Restore a saved launcher configuration backup",
                icon = Icons.Outlined.Download,
                badgeColors = SettingsBadgePalette.defaultHome(isDark),
                shape = expressiveGroupItemShape(1, 2),
                onClick = {
                    if (!isBusy) {
                        importLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                    }
                },
                modifier = Modifier.testTag("import_backup_button")
            )
        }

        item {
            ExpressiveSectionLabel("JSON Inspector")
        }
        item {
            SettingsCardGroup {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            if (jsonPreview != null) {
                                jsonPreview = null
                            } else {
                                scope.launch {
                                    jsonPreview = viewModel.buildBackupPreviewJson()
                                }
                            }
                        }
                        .padding(horizontal = 18.dp, vertical = 16.dp)
                        .testTag("toggle_json_preview_button"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val codeBadge = SettingsBadgePalette.systemNeutral(isDark)
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(codeBadge.container),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Code,
                            contentDescription = null,
                            tint = codeBadge.iconTint,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    Spacer(Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (jsonPreview == null) "Preview current JSON" else "Hide JSON preview",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Normal,
                                fontSize = 18.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Inspect or copy raw configuration JSON",
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.5.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                jsonPreview?.let { raw ->
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 18.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            FilledTonalButton(
                                onClick = {
                                    clipboard.setText(AnnotatedString(raw))
                                    banner = BackupStatusBanner.Success("Copied JSON configuration to clipboard.")
                                },
                                modifier = Modifier.testTag("copy_json_backup_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.ContentCopy,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text("Copy JSON")
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = raw.take(3500) + if (raw.length > 3500) "\n... (${raw.length} chars total)" else "",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp,
                                    lineHeight = 16.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                overflow = TextOverflow.Clip,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    pendingRestore?.let { backup ->
        val exportedDate = remember(backup.exportedAtMillis) {
            if (backup.exportedAtMillis > 0L) {
                SimpleDateFormat("MMM d, yyyy HH:mm", Locale.getDefault()).format(Date(backup.exportedAtMillis))
            } else {
                "Unknown date"
            }
        }
        AlertDialog(
            onDismissRequest = { pendingRestore = null },
            title = { Text("Restore backup?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "This will replace your current Home layout and launcher settings.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "• Build: ${backup.versionName}\n• Exported: $exportedDate\n• Grid: ${backup.settings.gridColumns} × ${backup.settings.gridRows} (${backup.settings.homePageCount} pages)\n• Home & Dock items: ${backup.homeItems.size}\n• Experimental flags: ${backup.settings.enabledFeatures.size}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                FilledTonalButton(
                    onClick = {
                        val toApply = backup
                        pendingRestore = null
                        scope.launch {
                            isBusy = true
                            val res = viewModel.applyBackup(toApply)
                            isBusy = false
                            res.onSuccess {
                                if (jsonPreview != null) {
                                    jsonPreview = viewModel.buildBackupPreviewJson()
                                }
                                banner = BackupStatusBanner.Success(
                                    "Restored ${toApply.homeItems.size} items and settings from backup."
                                )
                            }.onFailure { err ->
                                banner = BackupStatusBanner.Error(
                                    err.message ?: "Failed to apply backup."
                                )
                            }
                        }
                    },
                    modifier = Modifier.testTag("confirm_restore_backup_button")
                ) {
                    Text("Restore")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingRestore = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun BackupStatPill(text: String) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}
