package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.outlined.CheckBox
import androidx.compose.material.icons.outlined.CheckBoxOutlineBlank
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.RestoreFromTrash
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import com.example.data.local.formatMoney
import com.example.ui.StockLedgerUiState
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.EmptyLedgerCard
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.LedgerTokens

@Composable
fun TrashScreen(
  state: StockLedgerUiState,
  onToggleSelect: (Long) -> Unit,
  onToggleSelectAll: () -> Unit,
  onRestoreSelected: (Collection<Long>) -> Unit,
  onDeletePermanently: (Collection<Long>) -> Unit,
  onClearAll: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = LedgerTokens.colors
  val symbol = state.preferences.currencySymbol
  var showDeleteDialog by remember { mutableStateOf(false) }
  var showClearAllDialog by remember { mutableStateOf(false) }
  var pendingSingleDeleteId by remember { mutableStateOf<Long?>(null) }

  if (showDeleteDialog) {
    ConfirmActionDialog(
      title = "Delete permanently?",
      message = "Delete ${state.selectedTrashIds.size} selected entries forever.",
      confirmLabel = "Delete",
      isDanger = true,
      onConfirm = { onDeletePermanently(state.selectedTrashIds) },
      onDismiss = { showDeleteDialog = false },
    )
  }

  if (showClearAllDialog) {
    ConfirmActionDialog(
      title = "Empty Trash?",
      message = "Delete all ${state.trashedEntries.size} entries forever.",
      confirmLabel = "Empty",
      isDanger = true,
      onConfirm = onClearAll,
      onDismiss = { showClearAllDialog = false },
    )
  }

  if (pendingSingleDeleteId != null) {
    ConfirmActionDialog(
      title = "Delete permanently?",
      message = "This action cannot be undone.",
      confirmLabel = "Delete",
      isDanger = true,
      onConfirm = { pendingSingleDeleteId?.let { onDeletePermanently(listOf(it)) } },
      onDismiss = { pendingSingleDeleteId = null },
    )
  }

  val allSelected = state.trashedEntries.isNotEmpty() &&
    state.trashedEntries.all { it.id in state.selectedTrashIds }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(14.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    if (state.trashedEntries.isNotEmpty()) {
      item(key = "trash_toolbar") {
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, colors.borderSubtle),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                  .clickable(onClick = onToggleSelectAll)
                  .padding(4.dp),
              ) {
                Icon(
                  if (allSelected) Icons.Outlined.CheckBox else Icons.Outlined.CheckBoxOutlineBlank,
                  contentDescription = "Select all",
                  tint = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.width(8.dp))
                Text(
                  text = if (state.selectedTrashIds.isEmpty()) "All (${state.trashedEntries.size})" else "${state.selectedTrashIds.size} selected",
                  style = MaterialTheme.typography.titleSmall,
                )
              }
              TextButton(
                onClick = { showClearAllDialog = true },
                modifier = Modifier.testTag("empty_trash_button"),
              ) {
                Text("Empty", color = colors.dangerText)
              }
            }
            if (state.selectedTrashIds.isNotEmpty()) {
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                  onClick = { onRestoreSelected(state.selectedTrashIds) },
                  shape = RoundedCornerShape(8.dp),
                  modifier = Modifier.weight(1f).testTag("restore_selected_button"),
                ) {
                  Icon(Icons.Outlined.RestoreFromTrash, contentDescription = null, modifier = Modifier.size(16.dp))
                  Spacer(Modifier.width(6.dp))
                  Text("Restore")
                }
                OutlinedButton(
                  onClick = { showDeleteDialog = true },
                  shape = RoundedCornerShape(8.dp),
                  colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.dangerText),
                  border = BorderStroke(1.dp, colors.dangerText),
                  modifier = Modifier.weight(1f).testTag("delete_selected_forever_button"),
                ) {
                  Icon(Icons.Outlined.DeleteForever, contentDescription = null, modifier = Modifier.size(16.dp))
                  Spacer(Modifier.width(6.dp))
                  Text("Delete")
                }
              }
            }
          }
        }
      }
    }

    if (state.trashedEntries.isEmpty()) {
      item(key = "trash_empty") { EmptyLedgerCard(title = "Trash is empty") }
    } else {
      items(state.trashedEntries, key = { it.id }) { entry ->
        val selected = entry.id in state.selectedTrashIds
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = if (selected) colors.selectedBg else MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, if (selected) colors.accentBorder else colors.borderSubtle),
          modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggleSelect(entry.id) }
            .testTag("trash_card_${entry.id}"),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              if (selected) Icons.Outlined.CheckBox else Icons.Outlined.CheckBoxOutlineBlank,
              contentDescription = null,
              tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "${entry.receiptCode} • ${entry.supplier.ifBlank { "Untitled" }}",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = "${entry.formattedDate} • ${formatMoney(entry.stats.finalTotal, symbol)}",
                fontFamily = JetBrainsMono,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            IconButton(
              onClick = { onRestoreSelected(listOf(entry.id)) },
              modifier = Modifier.testTag("trash_restore_${entry.id}"),
            ) {
              Icon(Icons.Outlined.RestoreFromTrash, contentDescription = "Restore", tint = colors.moneyText)
            }
            IconButton(
              onClick = { pendingSingleDeleteId = entry.id },
              modifier = Modifier.testTag("trash_delete_${entry.id}"),
            ) {
              Icon(Icons.Outlined.DeleteForever, contentDescription = "Delete", tint = colors.dangerText)
            }
          }
        }
      }
    }
  }
}
