package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.PurchaseEntryStats
import com.example.data.local.formatMoney
import com.example.ui.theme.DisplaySans
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.LedgerTokens

@Composable
fun BrandLogoMark(sizeDp: Int = 32, modifier: Modifier = Modifier) {
  val inPreview = LocalInspectionMode.current
  if (inPreview) {
    Image(
      painter = painterResource(R.drawable.ic_stockledger_mark),
      contentDescription = "StockLedger logo",
      contentScale = ContentScale.Crop,
      modifier = modifier
        .size(sizeDp.dp)
        .clip(RoundedCornerShape((sizeDp * 0.24f).dp)),
    )
  } else {
    AsyncImage(
      model = R.drawable.ic_stockledger_mark,
      contentDescription = "StockLedger logo",
      contentScale = ContentScale.Crop,
      modifier = modifier
        .size(sizeDp.dp)
        .clip(RoundedCornerShape((sizeDp * 0.24f).dp)),
    )
  }
}

@Composable
fun StockLedgerTopBar(
  title: String,
  showBack: Boolean,
  darkTheme: Boolean,
  onBack: () -> Unit,
  onOpenDrawer: () -> Unit,
  onToggleTheme: () -> Unit,
  onBackupNow: () -> Unit,
  onOpenSettings: () -> Unit,
  onOpenFaq: () -> Unit,
  onOpenAbout: () -> Unit,
  onOpenPolicy: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = LedgerTokens.colors
  var menuExpanded by remember { mutableStateOf(false) }

  Surface(
    color = MaterialTheme.colorScheme.surface,
    modifier = modifier.fillMaxWidth(),
  ) {
    Column {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .height(58.dp)
          .padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        if (showBack) {
          IconButton(
            onClick = onBack,
            modifier = Modifier.testTag("topbar_back_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = "Back",
              tint = MaterialTheme.colorScheme.onSurface,
            )
          }
        } else {
          IconButton(
            onClick = onOpenDrawer,
            modifier = Modifier.testTag("topbar_menu_button"),
          ) {
            Icon(
              imageVector = Icons.Outlined.Menu,
              contentDescription = "Menu",
              tint = MaterialTheme.colorScheme.onSurface,
            )
          }
        }

        if (!showBack) {
          BrandLogoMark(sizeDp = 28)
          Spacer(Modifier.width(10.dp))
        }

        Text(
          text = title,
          fontFamily = DisplaySans,
          fontWeight = FontWeight.Bold,
          fontSize = 18.sp,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f),
        )

        Box {
          IconButton(
            onClick = { menuExpanded = true },
            modifier = Modifier.testTag("topbar_more_button"),
          ) {
            Icon(
              imageVector = Icons.Outlined.MoreVert,
              contentDescription = "More options",
              tint = MaterialTheme.colorScheme.onSurface,
            )
          }
          DropdownMenu(
            expanded = menuExpanded,
            onDismissRequest = { menuExpanded = false },
            containerColor = MaterialTheme.colorScheme.surface,
          ) {
            DropdownMenuItem(
              text = { Text("Settings") },
              leadingIcon = { Icon(Icons.Outlined.Settings, contentDescription = null) },
              onClick = {
                menuExpanded = false
                onOpenSettings()
              },
              modifier = Modifier.testTag("overflow_settings"),
            )
            DropdownMenuItem(
              text = { Text("Backup Now") },
              leadingIcon = { Icon(Icons.Outlined.Backup, contentDescription = null) },
              onClick = {
                menuExpanded = false
                onBackupNow()
              },
              modifier = Modifier.testTag("overflow_backup"),
            )
            DropdownMenuItem(
              text = { Text(if (darkTheme) "Light Mode" else "Dark Mode") },
              leadingIcon = {
                Icon(
                  if (darkTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                  contentDescription = null,
                )
              },
              onClick = {
                menuExpanded = false
                onToggleTheme()
              },
              modifier = Modifier.testTag("overflow_theme"),
            )
            HorizontalDivider(color = colors.borderSubtle)
            DropdownMenuItem(
              text = { Text("FAQ") },
              leadingIcon = { Icon(Icons.Outlined.HelpOutline, contentDescription = null) },
              onClick = {
                menuExpanded = false
                onOpenFaq()
              },
              modifier = Modifier.testTag("overflow_faq"),
            )
            DropdownMenuItem(
              text = { Text("About") },
              leadingIcon = { Icon(Icons.Outlined.Info, contentDescription = null) },
              onClick = {
                menuExpanded = false
                onOpenAbout()
              },
              modifier = Modifier.testTag("overflow_about"),
            )
            DropdownMenuItem(
              text = { Text("Terms & Policy") },
              leadingIcon = { Icon(Icons.Outlined.Description, contentDescription = null) },
              onClick = {
                menuExpanded = false
                onOpenPolicy()
              },
              modifier = Modifier.testTag("overflow_policy"),
            )
          }
        }
      }
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(1.dp)
          .background(colors.borderSubtle),
      )
    }
  }
}

@Composable
fun FormulaSummaryStrip(
  stats: PurchaseEntryStats,
  currencySymbol: String,
  modifier: Modifier = Modifier,
) {
  val colors = LedgerTokens.colors
  Surface(
    shape = RoundedCornerShape(10.dp),
    color = colors.mutedSurface,
    border = BorderStroke(1.dp, colors.borderSubtle),
    modifier = modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
      if (stats.totalQty > 0.0) {
        LedgerKvRow("মোট সংখ্যা (QTY)", com.example.data.local.formatNumber(stats.totalQty))
        LedgerKvRow("গড় দর (Avg Rate)", formatMoney(stats.avgPrice, currencySymbol))
      }
      LedgerKvRow("মালের মোট (Items)", formatMoney(stats.itemsTotal, currencySymbol))
      LedgerKvRow("অন্যান্য খরচ (Expenses)", formatMoney(stats.totalExpenses, currencySymbol))
      LedgerKvRow(
        "ছাড় / কম (Discount)",
        if (stats.discount > 0.0) "−${formatMoney(stats.discount, currencySymbol)}" else formatMoney(0.0, currencySymbol),
        valueColor = if (stats.discount > 0.0) colors.discountText else MaterialTheme.colorScheme.onSurfaceVariant,
      )
      HorizontalDivider(color = colors.borderSubtle, modifier = Modifier.padding(vertical = 2.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text("নিট সর্বমোট (Net Total)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        Text(
          text = formatMoney(stats.finalTotal, currencySymbol),
          fontFamily = JetBrainsMono,
          fontWeight = FontWeight.Bold,
          fontSize = 16.sp,
          color = colors.moneyText,
        )
      }
    }
  }
}

@Composable
fun LedgerKvRow(
  label: String,
  value: String,
  valueColor: Color = MaterialTheme.colorScheme.onSurface,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Text(
      text = value,
      fontFamily = JetBrainsMono,
      fontSize = 13.sp,
      fontWeight = FontWeight.Medium,
      color = valueColor,
    )
  }
}

@Composable
fun MiniStat(
  label: String,
  value: String,
  modifier: Modifier = Modifier,
  valueColor: Color = MaterialTheme.colorScheme.onSurface,
) {
  Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
    Text(
      text = value,
      fontFamily = JetBrainsMono,
      fontWeight = FontWeight.SemiBold,
      fontSize = 13.sp,
      color = valueColor,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
fun EmptyLedgerCard(
  title: String,
  actionLabel: String? = null,
  onAction: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  val colors = LedgerTokens.colors
  Column(
    modifier = modifier
      .fillMaxWidth()
      .padding(vertical = 40.dp, horizontal = 24.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Surface(
      shape = RoundedCornerShape(12.dp),
      color = colors.mutedSurface,
      border = BorderStroke(1.dp, colors.borderSubtle),
      modifier = Modifier.size(48.dp),
    ) {
      Box(contentAlignment = Alignment.Center) {
        Icon(
          imageVector = Icons.Rounded.ReceiptLong,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(22.dp),
        )
      }
    }
    Text(
      text = title,
      style = MaterialTheme.typography.titleMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    if (actionLabel != null && onAction != null) {
      Button(
        onClick = onAction,
        shape = RoundedCornerShape(10.dp),
        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
        modifier = Modifier.testTag("empty_state_action_button"),
      ) {
        Text(actionLabel)
      }
    }
  }
}

@Composable
fun ConfirmActionDialog(
  title: String,
  message: String,
  confirmLabel: String,
  isDanger: Boolean = false,
  onConfirm: () -> Unit,
  onDismiss: () -> Unit,
) {
  val colors = LedgerTokens.colors
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(title, style = MaterialTheme.typography.titleMedium) },
    text = { Text(message, style = MaterialTheme.typography.bodyMedium) },
    confirmButton = {
      Button(
        onClick = {
          onConfirm()
          onDismiss()
        },
        colors = ButtonDefaults.buttonColors(
          containerColor = if (isDanger) colors.dangerText else MaterialTheme.colorScheme.primary,
          contentColor = Color.White,
        ),
        modifier = Modifier.testTag("confirm_dialog_button"),
      ) {
        Text(confirmLabel)
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("Cancel")
      }
    },
  )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LedgerDatePickerDialog(
  initialDateMillis: Long,
  onDateSelected: (Long) -> Unit,
  onDismiss: () -> Unit,
) {
  val state = rememberDatePickerState(initialSelectedDateMillis = initialDateMillis)
  DatePickerDialog(
    onDismissRequest = onDismiss,
    confirmButton = {
      TextButton(
        onClick = {
          state.selectedDateMillis?.let(onDateSelected)
          onDismiss()
        },
        modifier = Modifier.testTag("date_picker_confirm"),
      ) {
        Text("OK")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("Cancel")
      }
    },
  ) {
    DatePicker(state = state)
  }
}
