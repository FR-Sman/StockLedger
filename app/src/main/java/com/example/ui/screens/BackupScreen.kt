package com.example.ui.screens

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FileOpen
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.SavedBackupFile
import com.example.data.local.formatDateTime
import com.example.ui.StockLedgerUiState
import com.example.ui.components.EmptyLedgerCard
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.LedgerTokens

@Composable
fun BackupScreen(
  state: StockLedgerUiState,
  onSaveJsonBackup: () -> Unit,
  onPickJsonToImport: () -> Unit,
  onExportCopy: () -> Unit,
  onShareLatest: () -> Unit,
  onRefreshBackups: () -> Unit,
  onImportFromSavedFile: (Uri, Boolean) -> Unit,
  onToggleAutoBackup: (Boolean) -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = LedgerTokens.colors
  val prefs = state.preferences
  var pendingRestoreFile by remember { mutableStateOf<SavedBackupFile?>(null) }

  if (pendingRestoreFile != null) {
    val file = pendingRestoreFile!!
    AlertDialog(
      onDismissRequest = { pendingRestoreFile = null },
      title = { Text("Import JSON") },
      text = { Text(file.fileName) },
      confirmButton = {
        Button(
          onClick = {
            onImportFromSavedFile(Uri.parse(file.uriString), true)
            pendingRestoreFile = null
          },
          modifier = Modifier.testTag("restore_replace_button"),
        ) {
          Text("Replace")
        }
      },
      dismissButton = {
        Row {
          TextButton(
            onClick = {
              onImportFromSavedFile(Uri.parse(file.uriString), false)
              pendingRestoreFile = null
            },
          ) {
            Text("Merge")
          }
          TextButton(onClick = { pendingRestoreFile = null }) {
            Text("Cancel")
          }
        }
      },
    )
  }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(14.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    item(key = "backup_panel") {
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, colors.borderSubtle),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(Icons.Outlined.Folder, contentDescription = null, tint = colors.accentText, modifier = Modifier.size(22.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(state.backupFolderPath, fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold, fontSize = 13.sp)
              Text(
                text = formatDateTime(prefs.lastBackupMillis),
                fontFamily = JetBrainsMono,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            if (state.isBackupBusy) {
              CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
            }
          }

          Button(
            onClick = onSaveJsonBackup,
            enabled = !state.isBackupBusy,
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.fillMaxWidth().testTag("save_json_backup_button"),
          ) {
            Icon(Icons.Outlined.Save, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(8.dp))
            Text("Backup Now")
          }

          OutlinedButton(
            onClick = onPickJsonToImport,
            enabled = !state.isBackupBusy,
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.fillMaxWidth().testTag("browse_json_import_button"),
          ) {
            Icon(Icons.Outlined.FileOpen, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(8.dp))
            Text("Import JSON")
          }

          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
              onClick = onExportCopy,
              enabled = !state.isBackupBusy,
              shape = RoundedCornerShape(8.dp),
              modifier = Modifier.weight(1f).testTag("export_json_copy_button"),
            ) {
              Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(6.dp))
              Text("Export")
            }
            OutlinedButton(
              onClick = onShareLatest,
              enabled = !state.isBackupBusy,
              shape = RoundedCornerShape(8.dp),
              modifier = Modifier.weight(1f).testTag("share_json_button"),
            ) {
              Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(6.dp))
              Text("Share")
            }
          }

          HorizontalDivider(color = colors.borderSubtle)

          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text("Auto Backup", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
            Switch(
              checked = prefs.autoJsonBackup,
              onCheckedChange = onToggleAutoBackup,
              modifier = Modifier.testTag("auto_backup_switch"),
            )
          }
        }
      }
    }

    item(key = "files_header") {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = "SAVED FILES (${state.savedBackups.size})",
          fontFamily = JetBrainsMono,
          fontSize = 11.sp,
          fontWeight = FontWeight.SemiBold,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(start = 4.dp),
        )
        IconButton(onClick = onRefreshBackups, modifier = Modifier.testTag("refresh_backups_button")) {
          Icon(Icons.Rounded.Refresh, contentDescription = "Refresh")
        }
      }
    }

    if (state.savedBackups.isEmpty()) {
      item(key = "empty_backups") { EmptyLedgerCard(title = "No backups") }
    } else {
      items(state.savedBackups, key = { it.uriString }) { file ->
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, colors.borderSubtle),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(Icons.Outlined.UploadFile, contentDescription = null, tint = colors.accentText, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = file.fileName,
                fontFamily = JetBrainsMono,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              val kb = ((file.sizeBytes + 512) / 1024).coerceAtLeast(1)
              Text(
                text = "$kb KB • ${formatDateTime(file.modifiedMillis)}",
                fontFamily = JetBrainsMono,
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            OutlinedButton(
              onClick = { pendingRestoreFile = file },
              shape = RoundedCornerShape(8.dp),
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
              modifier = Modifier.testTag("restore_file_${file.fileName}"),
            ) {
              Text("Import", fontSize = 12.sp)
            }
          }
        }
      }
    }
  }
}
