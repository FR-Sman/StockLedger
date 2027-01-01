package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.SecondaryPage
import com.example.ui.StockLedgerUiState
import com.example.ui.components.BrandLogoMark
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.theme.AccentPreset
import com.example.ui.theme.DisplaySans
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.LedgerTokens

@Composable
fun SettingsScreen(
  state: StockLedgerUiState,
  onSetDarkTheme: (Boolean) -> Unit,
  onSetAccentKey: (String) -> Unit,
  onSetCompactDensity: (Boolean) -> Unit,
  onSetAutoBackup: (Boolean) -> Unit,
  onSetCurrencySymbol: (String) -> Unit,
  onSetBusinessName: (String) -> Unit,
  onClearTrash: () -> Unit,
  onOpenPage: (SecondaryPage) -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = LedgerTokens.colors
  val prefs = state.preferences
  var shopName by remember(prefs.businessName) { mutableStateOf(prefs.businessName) }
  var showClearTrash by remember { mutableStateOf(false) }

  if (showClearTrash) {
    ConfirmActionDialog(
      title = "Clear Trash?",
      message = "${state.trashedEntries.size} entries will be deleted permanently.",
      confirmLabel = "Delete All",
      isDanger = true,
      onConfirm = onClearTrash,
      onDismiss = { showClearTrash = false },
    )
  }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    item(key = "business") {
      SettingsGroup(title = "Business") {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          OutlinedTextField(
            value = shopName,
            onValueChange = { shopName = it },
            label = { Text("Shop Name") },
            singleLine = true,
            modifier = Modifier.weight(1f),
          )
          OutlinedButton(
            onClick = { onSetBusinessName(shopName) },
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.testTag("settings_save_shop_name"),
          ) {
            Text("Save")
          }
        }
        HorizontalDivider(color = colors.borderSubtle)
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 12.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text("Currency", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("৳", "₹", "$").forEach { sym ->
              val active = prefs.currencySymbol == sym
              Surface(
                shape = RoundedCornerShape(8.dp),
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
                  fontSize = 14.sp,
                  color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                  modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                )
              }
            }
          }
        }
      }
    }

    item(key = "appearance") {
      SettingsGroup(title = "Appearance") {
        SettingsSwitchRow(
          label = "Dark Mode",
          checked = prefs.darkTheme,
          onCheckedChange = onSetDarkTheme,
          testTag = "dark_theme_switch",
        )
        HorizontalDivider(color = colors.borderSubtle)
        SettingsSwitchRow(
          label = "Compact Rows",
          checked = prefs.compactDensity,
          onCheckedChange = onSetCompactDensity,
          testTag = "compact_density_switch",
        )
        HorizontalDivider(color = colors.borderSubtle)
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text("Accent Color", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AccentPreset.entries.forEach { preset ->
              val selected = prefs.accentKey == preset.key
              Surface(
                shape = RoundedCornerShape(8.dp),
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
                  modifier = Modifier.padding(vertical = 9.dp),
                ) {
                  Box(
                    modifier = Modifier
                      .size(14.dp)
                      .clip(CircleShape)
                      .background(Color(preset.previewHex)),
                    contentAlignment = Alignment.Center,
                  ) {
                    if (selected) {
                      Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(10.dp))
                    }
                  }
                  Spacer(Modifier.width(6.dp))
                  Text(preset.label, style = MaterialTheme.typography.labelMedium)
                }
              }
            }
          }
        }
      }
    }

    item(key = "storage") {
      SettingsGroup(title = "Storage") {
        SettingsSwitchRow(
          label = "Auto JSON Backup",
          checked = prefs.autoJsonBackup,
          onCheckedChange = onSetAutoBackup,
          testTag = "auto_backup_switch",
        )
        HorizontalDivider(color = colors.borderSubtle)
        SettingsNavRow(
          icon = Icons.Outlined.DeleteSweep,
          label = "Empty Trash (${state.trashedEntries.size})",
          tint = if (state.trashedEntries.isNotEmpty()) colors.dangerText else MaterialTheme.colorScheme.onSurfaceVariant,
          onClick = { if (state.trashedEntries.isNotEmpty()) showClearTrash = true },
          testTag = "settings_empty_trash",
        )
      }
    }

    item(key = "info") {
      SettingsGroup(title = "Information") {
        SettingsNavRow(
          icon = Icons.Outlined.HelpOutline,
          label = "FAQ",
          onClick = { onOpenPage(SecondaryPage.FAQ) },
          testTag = "settings_nav_faq",
        )
        HorizontalDivider(color = colors.borderSubtle)
        SettingsNavRow(
          icon = Icons.Outlined.Info,
          label = "About",
          onClick = { onOpenPage(SecondaryPage.ABOUT) },
          testTag = "settings_nav_about",
        )
        HorizontalDivider(color = colors.borderSubtle)
        SettingsNavRow(
          icon = Icons.Outlined.Description,
          label = "Terms & Policy",
          onClick = { onOpenPage(SecondaryPage.POLICY) },
          testTag = "settings_nav_policy",
        )
      }
    }
  }
}

@Composable
private fun SettingsGroup(
  title: String,
  content: @Composable () -> Unit,
) {
  val colors = LedgerTokens.colors
  Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
    Text(
      text = title.uppercase(),
      fontFamily = JetBrainsMono,
      fontSize = 11.sp,
      fontWeight = FontWeight.SemiBold,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.padding(horizontal = 4.dp),
    )
    Surface(
      shape = RoundedCornerShape(12.dp),
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, colors.borderSubtle),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column { content() }
    }
  }
}

@Composable
private fun SettingsSwitchRow(
  label: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  testTag: String,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 14.dp, vertical = 6.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Text(label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
    Switch(
      checked = checked,
      onCheckedChange = onCheckedChange,
      modifier = Modifier.testTag(testTag),
    )
  }
}

@Composable
private fun SettingsNavRow(
  icon: ImageVector,
  label: String,
  onClick: () -> Unit,
  testTag: String,
  tint: Color = MaterialTheme.colorScheme.onSurface,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onClick)
      .padding(horizontal = 14.dp, vertical = 14.dp)
      .testTag(testTag),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
    Spacer(Modifier.width(12.dp))
    Text(
      text = label,
      style = MaterialTheme.typography.bodyMedium,
      fontWeight = FontWeight.Medium,
      color = tint,
      modifier = Modifier.weight(1f),
    )
    Icon(
      Icons.Outlined.ChevronRight,
      contentDescription = null,
      tint = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.size(20.dp),
    )
  }
}

private data class FaqItem(val q: String, val a: String)

private val FaqEntries = listOf(
  FaqItem("Does StockLedger need internet?", "No. All records stay offline inside your phone storage."),
  FaqItem("Where are JSON backups saved?", "Inside Internal Storage/Documents/StockLedger/ as stockledger_latest.json and timestamped snapshots."),
  FaqItem("How do I move data to a new phone?", "Save or share your JSON file, open Backup on the new phone, tap Import JSON, then pick Replace or Merge."),
  FaqItem("What is the total formula?", "Net Total = Items Total + Expenses − Discount."),
  FaqItem("Can I recover deleted entries?", "Yes. Open Trash from the menu or bottom bar, select entries, and tap Restore."),
  FaqItem("How is Rate History calculated?", "Every saved item rate updates Min, Max, Avg, and Last automatically inside Reports → Rates."),
)

@Composable
fun FaqScreen(modifier: Modifier = Modifier) {
  val colors = LedgerTokens.colors
  var openIndex by remember { mutableStateOf<Int?>(0) }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    itemsIndexed(FaqEntries) { idx, item ->
      val expanded = openIndex == idx
      Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, if (expanded) colors.accentBorder else colors.borderSubtle),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .clickable { openIndex = if (expanded) null else idx }
            .padding(horizontal = 14.dp, vertical = 12.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = item.q,
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.SemiBold,
              modifier = Modifier.weight(1f),
            )
            Icon(
              if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          AnimatedVisibility(visible = expanded) {
            Text(
              text = item.a,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(top = 8.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
fun AboutScreen(
  entryCount: Int,
  backupPath: String,
  modifier: Modifier = Modifier,
) {
  val colors = LedgerTokens.colors
  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    item(key = "hero") {
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, colors.borderSubtle),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 28.dp, horizontal = 20.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          BrandLogoMark(sizeDp = 72)
          Spacer(Modifier.height(4.dp))
          Text(
            text = "StockLedger",
            fontFamily = DisplaySans,
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
          )
          Text(
            text = "Purchase Ledger • v1.0.0",
            fontFamily = JetBrainsMono,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }

    item(key = "meta") {
      SettingsGroup(title = "Application") {
        AboutRow("Package", "com.stock.ledger")
        HorizontalDivider(color = colors.borderSubtle)
        AboutRow("Mode", "Offline Local")
        HorizontalDivider(color = colors.borderSubtle)
        AboutRow("Active Entries", entryCount.toString())
        HorizontalDivider(color = colors.borderSubtle)
        AboutRow("Backup Path", backupPath)
        HorizontalDivider(color = colors.borderSubtle)
        AboutRow("Storage", "Room SQLite + JSON")
      }
    }
  }
}

@Composable
private fun AboutRow(label: String, value: String) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 14.dp, vertical = 12.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    Text(value, fontFamily = JetBrainsMono, fontSize = 12.sp, fontWeight = FontWeight.Medium)
  }
}

@Composable
fun TermsPolicyScreen(modifier: Modifier = Modifier) {
  val sections = listOf(
    "Local Storage & Privacy" to "StockLedger operates completely offline. It has no internet permission, no account login, no analytics, and transmits zero data to external servers.",
    "Data Ownership" to "All entries, supplier records, rates, and JSON backup files remain solely on your device under your control.",
    "Backups" to "JSON backups are written to Documents/StockLedger/ on your device. Keeping external copies before uninstalling or resetting your phone is your responsibility.",
    "Accuracy" to "Always review calculated totals, quantities, discounts, and imported JSON snapshots before settling financial transactions.",
    "License" to "Provided as-is without warranties of any kind. By using StockLedger, you agree to these terms.",
  )

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    item(key = "updated") {
      Text(
        text = "Effective: January 2027",
        fontFamily = JetBrainsMono,
        fontSize = 11.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    itemsIndexed(sections) { _, (title, body) ->
      val colors = LedgerTokens.colors
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, colors.borderSubtle),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
          Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }
}
