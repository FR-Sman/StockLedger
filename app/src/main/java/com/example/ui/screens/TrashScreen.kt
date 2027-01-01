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
import androidx.compose.ui.graphics.Color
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
      message = "সিলেক্ট করা ${state.selectedTrashIds.size}টি এন্ট্রি স্থায়ীভাবে মুছে যাবে। আর ফেরত আনা যাবে না।",
      confirmLabel = "Delete Forever",
      isDanger = true,
      onConfirm = { onDeletePermanently(state.selectedTrashIds) },
      onDismiss = { showDeleteDialog = false },
    )
  }

  if (showClearAllDialog) {
    ConfirmActionDialog(
      title = "Empty Recycle Bin?",
      message = "Trash-এর সব ${state.trashedEntries.size}টি এন্ট্রি স্থায়ীভাবে মুছে যাবে।",
      confirmLabel = "Empty Trash",
      isDanger = true,
      onConfirm = onClearAll,
      onDismiss = { showClearAllDialog = false },
    )
  }

  if (pendingSingleDeleteId != null) {
    ConfirmActionDialog(
      title = "Delete permanently?",
      message = "এই এন্ট্রিটি স্থায়ীভাবে মুছে যাবে।",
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
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 32.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    if (state.trashedEntries.isNotEmpty()) {
      item(key = "trash_toolbar") {
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, colors.borderSubtle),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                  .clickable(onClick = onToggleSelectAll)
                  .padding(vertical = 4.dp, horizontal = 4.dp),
              ) {
                Icon(
                  imageVector = if (allSelected) Icons.Outlined.CheckBox else Icons.Outlined.CheckBoxOutlineBlank,
                  contentDescription = "Select all trash entries",
                  tint = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.width(8.dp))
                Text(
                  text = if (state.selectedTrashIds.isEmpty()) "Select All (${state.trashedEntries.size})"
                  else "${state.selectedTrashIds.size} Selected",
                  style = MaterialTheme.typography.titleSmall,
                )
              }
              TextButton(
                onClick = { showClearAllDialog = true },
                modifier = Modifier.testTag("empty_trash_button"),
              ) {
                Text("Empty Trash", color = colors.dangerText)
              }
            }
            if (state.selectedTrashIds.isNotEmpty()) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Button(
                  onClick = { onRestoreSelected(state.selectedTrashIds) },
                  modifier = Modifier
                    .weight(1f)
                    .testTag("restore_selected_button"),
                ) {
                  Icon(Icons.Outlined.RestoreFromTrash, contentDescription = null, modifier = Modifier.size(18.dp))
                  Spacer(Modifier.width(6.dp))
                  Text("Restore")
                }
                OutlinedButton(
                  onClick = { showDeleteDialog = true },
                  colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.dangerText),
                  border = BorderStroke(1.dp, colors.dangerText),
                  modifier = Modifier
                    .weight(1f)
                    .testTag("delete_selected_forever_button"),
                ) {
                  Icon(Icons.Outlined.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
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
      item(key = "trash_empty") {
        EmptyLedgerCard(
          title = "Recycle Bin খালি",
          subtitle = "মুছে ফেলা এন্ট্রিগুলো এখানে জমা থাকবে এবং প্রয়োজনে Restore করা যাবে।",
        )
      }
    } else {
      items(state.trashedEntries, key = { it.id }) { entry ->
        val selected = entry.id in state.selectedTrashIds
        Surface(
          shape = RoundedCornerShape(14.dp),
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
              .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = if (selected) Icons.Outlined.CheckBox else Icons.Outlined.CheckBoxOutlineBlank,
              contentDescription = if (selected) "Selected" else "Not selected",
              tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Text(
                text = "${entry.receiptCode} • ${entry.supplier.ifBlank { "No supplier" }}",
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = "${entry.formattedDate} • ${formatMoney(entry.stats.finalTotal, symbol)}",
                fontFamily = JetBrainsMono,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            IconButton(
              onClick = { onRestoreSelected(listOf(entry.id)) },
              modifier = Modifier.testTag("trash_restore_${entry.id}"),
            ) {
              Icon(
                Icons.Outlined.RestoreFromTrash,
                contentDescription = "Restore entry",
                tint = colors.moneyText,
              )
            }
            IconButton(
              onClick = { pendingSingleDeleteId = entry.id },
              modifier = Modifier.testTag("trash_delete_${entry.id}"),
            ) {
              Icon(
                Icons.Outlined.DeleteForever,
                contentDescription = "Delete permanently",
                tint = colors.dangerText,
              )
            }
          }
        }
      }
    }
  }
}
