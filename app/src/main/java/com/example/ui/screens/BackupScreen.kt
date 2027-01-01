package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.BackupType
import com.example.ui.MainUiState
import com.example.ui.components.SectionHeader
import com.example.ui.components.formatCurrency
import com.example.ui.components.formatDateTime
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.KroyKhataTokens

@Composable
fun BackupScreen(
  state: MainUiState,
  userDisplayName: String,
  userEmail: String,
  onBackupNow: () -> Unit,
  onRestoreCloud: () -> Unit,
  onExportJson: () -> Unit,
  onImportJson: () -> Unit,
  onShareBackup: () -> Unit,
  onAutoBackupToggle: (Boolean) -> Unit,
  onDarkThemeToggle: (Boolean) -> Unit,
  onCurrencyChange: (String) -> Unit,
  onBusinessNameSave: (String) -> Unit,
  onSignOut: () -> Unit,
) {
  val prefs = state.preferences
  var shopNameInput by remember(prefs.businessName) { mutableStateOf(prefs.businessName) }

  Box(
    modifier = Modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 720.dp),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Glowing Shield Status Card
      item {
        Surface(
          shape = RoundedCornerShape(22.dp),
          color = KroyKhataTokens.semantic.successContainer,
          border = BorderStroke(1.5.dp, KroyKhataTokens.semantic.success.copy(alpha = 0.55f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Surface(
              shape = RoundedCornerShape(16.dp),
              color = KroyKhataTokens.semantic.success.copy(alpha = 0.16f),
              modifier = Modifier.size(58.dp),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = Icons.Rounded.Shield,
                  contentDescription = "Backup protection shield",
                  tint = KroyKhataTokens.semantic.success,
                  modifier = Modifier.size(32.dp),
                )
              }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
              text = if (prefs.autoBackupEnabled) "Auto-Backup Active" else "Manual Backup Mode",
              style = MaterialTheme.typography.titleLarge,
              fontWeight = FontWeight.Bold,
              color = KroyKhataTokens.semantic.success,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "Every entry stays safe on this phone and syncs to your Google account so switching phones restores everything.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(14.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                modifier = Modifier.weight(1f),
              ) {
                Row(
                  modifier = Modifier.padding(10.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.PhoneAndroid,
                    contentDescription = null,
                    tint = KroyKhataTokens.semantic.info,
                    modifier = Modifier.size(18.dp),
                  )
                  Column {
                    Text("Phone Save", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                      text = if (state.localBackupSizeKb > 0) "${state.localBackupSizeKb} KB" else "Ready",
                      style = MaterialTheme.typography.labelMedium,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                  }
                }
              }
              Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                modifier = Modifier.weight(1f),
              ) {
                Row(
                  modifier = Modifier.padding(10.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.CloudDone,
                    contentDescription = null,
                    tint = KroyKhataTokens.semantic.success,
                    modifier = Modifier.size(18.dp),
                  )
                  Column {
                    Text("Cloud Sync", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                      text = formatDateTime(prefs.lastCloudBackupMillis),
                      style = MaterialTheme.typography.labelMedium,
                      color = MaterialTheme.colorScheme.onSurface,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                }
              }
            }
          }
        }
      }

      // Primary One-Tap Backup Action
      item {
        Button(
          onClick = onBackupNow,
          enabled = !state.isBackupBusy,
          shape = RoundedCornerShape(14.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
          ),
          modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .testTag("backup_now_button"),
        ) {
          if (state.isBackupBusy) {
            CircularProgressIndicator(
              modifier = Modifier.size(20.dp),
              color = MaterialTheme.colorScheme.onPrimary,
              strokeWidth = 2.dp,
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text("Backing up...", style = MaterialTheme.typography.labelLarge)
          } else {
            Icon(Icons.Rounded.CloudUpload, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(stringResource(R.string.backup_now), style = MaterialTheme.typography.labelLarge)
          }
        }
      }

      // Secondary Restore / Export / Import / Share Actions
      item {
        Surface(
          shape = RoundedCornerShape(18.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, KroyKhataTokens.semantic.border),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            OutlinedButton(
              onClick = onRestoreCloud,
              enabled = !state.isBackupBusy,
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("restore_cloud_button"),
            ) {
              Icon(Icons.Rounded.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(8.dp))
              Text(stringResource(R.string.restore_cloud))
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              OutlinedButton(
                onClick = onExportJson,
                enabled = !state.isBackupBusy,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                  .weight(1f)
                  .height(48.dp)
                  .testTag("export_json_button"),
              ) {
                Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Export JSON", maxLines = 1)
              }
              OutlinedButton(
                onClick = onImportJson,
                enabled = !state.isBackupBusy,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                  .weight(1f)
                  .height(48.dp)
                  .testTag("import_json_button"),
              ) {
                Icon(Icons.Rounded.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Import JSON", maxLines = 1)
              }
            }

            OutlinedButton(
              onClick = onShareBackup,
              enabled = !state.isBackupBusy,
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("share_backup_button"),
            ) {
              Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(8.dp))
              Text(stringResource(R.string.share_backup))
            }
          }
        }
      }

      // Settings Card (Auto-backup toggle, Theme, Currency, Shop Name, Account)
      item {
        Surface(
          shape = RoundedCornerShape(18.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, KroyKhataTokens.semantic.border),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = stringResource(R.string.auto_backup_label),
                  style = MaterialTheme.typography.titleSmall,
                )
                Text(
                  text = "Save locally & sync on every edit",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Switch(
                checked = prefs.autoBackupEnabled,
                onCheckedChange = onAutoBackupToggle,
                modifier = Modifier.testTag("auto_backup_switch"),
              )
            }

            HorizontalDivider(color = KroyKhataTokens.semantic.border.copy(alpha = 0.5f))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(Icons.Rounded.DarkMode, contentDescription = null, modifier = Modifier.size(18.dp))
                Text("Dark Obsidian Theme", style = MaterialTheme.typography.titleSmall)
              }
              Switch(
                checked = prefs.darkTheme,
                onCheckedChange = onDarkThemeToggle,
                modifier = Modifier.testTag("theme_switch"),
              )
            }

            HorizontalDivider(color = KroyKhataTokens.semantic.border.copy(alpha = 0.5f))

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
              Text("Currency Symbol", style = MaterialTheme.typography.titleSmall)
              Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                listOf("৳" to "BDT ৳", "₹" to "INR ₹", "$" to "USD $", "€" to "EUR €").forEach { (sym, label) ->
                  FilterChip(
                    selected = prefs.currencySymbol == sym,
                    onClick = { onCurrencyChange(sym) },
                    label = { Text(label) },
                  )
                }
              }
            }

            HorizontalDivider(color = KroyKhataTokens.semantic.border.copy(alpha = 0.5f))

            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              OutlinedTextField(
                value = shopNameInput,
                onValueChange = { shopNameInput = it.take(60) },
                leadingIcon = { Icon(Icons.Rounded.Storefront, contentDescription = null) },
                label = { Text("My Shop / Business Name") },
                singleLine = true,
                modifier = Modifier.weight(1f),
              )
              Button(
                onClick = { onBusinessNameSave(shopNameInput) },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.height(52.dp),
              ) {
                Text("Save")
              }
            }

            HorizontalDivider(color = KroyKhataTokens.semantic.border.copy(alpha = 0.5f))

            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = userDisplayName.ifBlank { "Google Account" },
                  style = MaterialTheme.typography.titleSmall,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text = userEmail.ifBlank { "Connected for cloud backup" },
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              OutlinedButton(
                onClick = onSignOut,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.testTag("sign_out_button"),
              ) {
                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Sign Out")
              }
            }
          }
        }
      }

      // Backup History Timeline
      item {
        SectionHeader(title = "Backup History")
      }

      if (state.backupLogs.isEmpty()) {
        item {
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, KroyKhataTokens.semantic.border),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = "No backup logs yet. Tap \"Backup Now\" to save your first snapshot on phone & cloud.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(16.dp),
            )
          }
        }
      } else {
        items(state.backupLogs, key = { it.id }) { log ->
          val type = BackupType.fromRaw(log.backupType)
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, KroyKhataTokens.semantic.border),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = type.label,
                  style = MaterialTheme.typography.titleSmall,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = "${log.deviceLabel} • ${formatDateTime(log.timestampMillis)}",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text = "${log.supplierCount} companies • ${log.orderCount} orders • ${log.paymentCount} payments",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Text(
                text = formatCurrency(log.totalVolume, prefs.currencySymbol),
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                color = KroyKhataTokens.semantic.success,
              )
            }
          }
        }
      }

      item { Spacer(modifier = Modifier.height(36.dp)) }
    }
  }
}
