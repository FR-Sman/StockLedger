package com.example.ui.screens

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FileOpen
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.SavedBackupFile
import com.example.data.local.formatDateTime
import com.example.ui.StockLedgerUiState
import com.example.ui.theme.AccentPreset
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
  onSetDarkTheme: (Boolean) -> Unit,
  onSetAccentKey: (String) -> Unit,
  onSetCompactDensity: (Boolean) -> Unit,
  onSetCurrencySymbol: (String) -> Unit,
  onSetBusinessName: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = LedgerTokens.colors
  val prefs = state.preferences
  var pendingRestoreFile by remember { mutableStateOf<SavedBackupFile?>(null) }
  var shopNameDraft by remember(prefs.businessName) { mutableStateOf(prefs.businessName) }

  if (pendingRestoreFile != null) {
    val file = pendingRestoreFile!!
    AlertDialog(
      onDismissRequest = { pendingRestoreFile = null },
      title = { Text("Import JSON Backup") },
      text = {
        Text("\"${file.fileName}\" থেকে এন্ট্রি ইমপোর্ট করবেন কীভাবে? Replace করলে বর্তমান ডেটা রিপ্লেস হবে, Merge করলে নতুন এন্ট্রি হিসেবে যোগ হবে।")
      },
      confirmButton = {
        Button(
          onClick = {
            onImportFromSavedFile(Uri.parse(file.uriString), true)
            pendingRestoreFile = null
          },
          modifier = Modifier.testTag("restore_replace_button"),
        ) {
          Text("Replace All")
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
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 32.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    // Documents/StockLedger/ Offline JSON Status Card
    item(key = "folder_card") {
      Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.16f),
              modifier = Modifier.size(44.dp),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  Icons.Outlined.Folder,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onPrimary,
                  modifier = Modifier.size(24.dp),
                )
              }
            }
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Local JSON Backup",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimary,
              )
              Text(
                text = "100% Offline • No Login Required",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
              )
            }
            if (state.isBackupBusy) {
              CircularProgressIndicator(
                color = MaterialTheme.colorScheme.onPrimary,
                strokeWidth = 2.dp,
                modifier = Modifier.size(22.dp),
              )
            }
          }

          Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.14f),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text(
                text = "ফোনের ফোল্ডার লোকেশন",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f),
              )
              Text(
                text = state.backupFolderPath,
                fontFamily = JetBrainsMono,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onPrimary,
              )
              Text(
                text = "Last saved: ${formatDateTime(prefs.lastBackupMillis)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
              )
            }
          }

          Button(
            onClick = onSaveJsonBackup,
            enabled = !state.isBackupBusy,
            colors = ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.onPrimary,
              contentColor = MaterialTheme.colorScheme.primary,
            ),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("save_json_backup_button"),
          ) {
            Icon(Icons.Outlined.Save, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Save JSON Backup Now")
          }
        }
      }
    }

    // Import / Export / Share actions
    item(key = "actions_card") {
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, colors.borderSubtle),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text("ফাইল ইমপোর্ট ও শেয়ার", style = MaterialTheme.typography.titleMedium)
          Text(
            text = "অন্য ফোন থেকে আনা অথবা Documents/StockLedger/ ফোল্ডারের যেকোনো .json ফাইল ইমপোর্ট করুন।",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          OutlinedButton(
            onClick = onPickJsonToImport,
            enabled = !state.isBackupBusy,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("browse_json_import_button"),
          ) {
            Icon(Icons.Outlined.FileOpen, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Browse Any JSON File (Import)")
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            OutlinedButton(
              onClick = onExportCopy,
              enabled = !state.isBackupBusy,
              modifier = Modifier
                .weight(1f)
                .testTag("export_json_copy_button"),
            ) {
              Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(6.dp))
              Text("Save Copy")
            }
            OutlinedButton(
              onClick = onShareLatest,
              enabled = !state.isBackupBusy,
              modifier = Modifier
                .weight(1f)
                .testTag("share_json_button"),
            ) {
              Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(6.dp))
              Text("Share JSON")
            }
          }

          Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(colors.borderSubtle))

          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text("Auto JSON Backup", style = MaterialTheme.typography.titleSmall)
              Text(
                text = "এন্ট্রি সেভ করলেই stockledger_latest.json আপডেট হবে",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Switch(
              checked = prefs.autoJsonBackup,
              onCheckedChange = onToggleAutoBackup,
              modifier = Modifier.testTag("auto_backup_switch"),
            )
          }
        }
      }
    }

    // Saved local JSON files list
    item(key = "saved_header") {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = "Saved JSON Files (${state.savedBackups.size})",
          style = MaterialTheme.typography.titleMedium,
        )
        IconButton(
          onClick = onRefreshBackups,
          modifier = Modifier.testTag("refresh_backups_button"),
        ) {
          Icon(Icons.Rounded.Refresh, contentDescription = "Refresh backup list")
        }
      }
    }

    if (state.savedBackups.isEmpty()) {
      item(key = "no_saved_backups") {
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = colors.mutedSurface,
          border = BorderStroke(1.dp, colors.borderSubtle),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = "এখনো Documents/StockLedger/ ফোল্ডারে কোনো JSON ফাইল পাওয়া যায়নি। উপরের 'Save JSON Backup Now' বাটনে ট্যাপ করুন।",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(14.dp),
          )
        }
      }
    } else {
      items(state.savedBackups, key = { it.uriString }) { file ->
        Surface(
          shape = RoundedCornerShape(12.dp),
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
            Icon(
              Icons.Outlined.UploadFile,
              contentDescription = null,
              tint = colors.accentText,
              modifier = Modifier.size(22.dp),
            )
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
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            OutlinedButton(
              onClick = { pendingRestoreFile = file },
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
              modifier = Modifier.testTag("restore_file_${file.fileName}"),
            ) {
              Text("Import", fontSize = 12.sp)
            }
          }
        }
      }
    }

    // Appearance & Shop settings
    item(key = "appearance_card") {
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, colors.borderSubtle),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Text("Appearance & Ledger Settings", style = MaterialTheme.typography.titleMedium)

          // Accent Ink swatches
          Text("Accent Ink", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            AccentPreset.entries.forEach { preset ->
              val selected = prefs.accentKey == preset.key
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (selected) colors.accentSoft else colors.mutedSurface,
                border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) colors.accentBorder else colors.borderSubtle),
                modifier = Modifier
                  .weight(1f)
                  .minimumInteractiveComponentSize()
                  .clickable { onSetAccentKey(preset.key) }
                  .testTag("accent_${preset.key}"),
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.Center,
                  modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                ) {
                  Box(
                    modifier = Modifier
                      .size(16.dp)
                      .clip(CircleShape)
                      .background(Color(preset.previewHex)),
                    contentAlignment = Alignment.Center,
                  ) {
                    if (selected) {
                      Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(11.dp))
                    }
                  }
                  Spacer(Modifier.width(6.dp))
                  Text(preset.label, style = MaterialTheme.typography.labelMedium)
                }
              }
            }
          }

          // Theme & Density toggles
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column {
              Text("Midnight Dark Theme", style = MaterialTheme.typography.titleSmall)
              Text(
                text = if (prefs.darkTheme) "Midnight Dark active" else "Paper Light active",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Switch(
              checked = prefs.darkTheme,
              onCheckedChange = onSetDarkTheme,
              modifier = Modifier.testTag("dark_theme_switch"),
            )
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column {
              Text("Compact Row Density", style = MaterialTheme.typography.titleSmall)
              Text(
                text = if (prefs.compactDensity) "Compact spacing" else "Comfortable spacing",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Switch(
              checked = prefs.compactDensity,
              onCheckedChange = onSetCompactDensity,
              modifier = Modifier.testTag("compact_density_switch"),
            )
          }

          // Currency symbol
          Text("Currency Symbol", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("৳", "₹", "$").forEach { sym ->
              val active = prefs.currencySymbol == sym
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (active) MaterialTheme.colorScheme.primary else colors.mutedSurface,
                border = BorderStroke(1.dp, if (active) MaterialTheme.colorScheme.primary else colors.borderSubtle),
                modifier = Modifier
                  .minimumInteractiveComponentSize()
                  .clickable { onSetCurrencySymbol(sym) }
                  .testTag("currency_$sym"),
              ) {
                Text(
                  text = sym,
                  fontFamily = JetBrainsMono,
                  fontWeight = FontWeight.Bold,
                  fontSize = 15.sp,
                  color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                  modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                )
              }
            }
          }

          // Shop name
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            OutlinedTextField(
              value = shopNameDraft,
              onValueChange = { shopNameDraft = it },
              label = { Text("দোকান / ব্যবসার নাম") },
              singleLine = true,
              modifier = Modifier.weight(1f),
            )
            OutlinedButton(
              onClick = { onSetBusinessName(shopNameDraft) },
              modifier = Modifier.testTag("save_shop_name_button"),
            ) {
              Text("Save")
            }
          }
        }
      }
    }
  }
}
