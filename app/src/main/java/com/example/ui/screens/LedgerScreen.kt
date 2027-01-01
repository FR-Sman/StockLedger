package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckBox
import androidx.compose.material.icons.outlined.CheckBoxOutlineBlank
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.example.data.local.PurchaseEntry
import com.example.data.local.formatMoney
import com.example.ui.StockLedgerUiState
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.EmptyLedgerCard
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.LedgerTokens

@Composable
fun LedgerScreen(
  state: StockLedgerUiState,
  onSearchChange: (String) -> Unit,
  onClearSupplierFilter: () -> Unit,
  onToggleExpand: (Long) -> Unit,
  onLongPressEntry: (Long) -> Unit,
  onEnterSelectionMode: () -> Unit,
  onStartEdit: (Long) -> Unit,
  onCancelEdit: () -> Unit,
  onSaveEntry: (PurchaseEntry) -> Unit,
  onDuplicateEntry: (PurchaseEntry) -> Unit,
  onTrashEntry: (Long) -> Unit,
  onCreateNewEntry: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = LedgerTokens.colors
  val symbol = state.preferences.currencySymbol
  val compact = state.preferences.compactDensity
  var pendingTrashId by remember { mutableStateOf<Long?>(null) }

  if (pendingTrashId != null) {
    ConfirmActionDialog(
      title = "Move to Trash?",
      message = "Entry will be moved to Trash.",
      confirmLabel = "Move",
      isDanger = true,
      onConfirm = { pendingTrashId?.let(onTrashEntry) },
      onDismiss = { pendingTrashId = null },
    )
  }

  val entries = state.filteredLedgerEntries
  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 92.dp),
    verticalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 8.dp),
  ) {
    // Sleek flat white metric strip (no bulky hero card)
    item(key = "summary_strip") {
      CompactMetricStrip(
        entryCount = state.activeEntries.size,
        goodsTotal = state.heroGoodsTotal,
        expenseTotal = state.heroExpenseTotal,
        discountTotal = state.heroDiscountTotal,
        netTotal = state.heroNetTotal,
        currencySymbol = symbol,
      )
    }

    if (state.activeSupplierFilter != null) {
      item(key = "supplier_filter") {
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = colors.accentSoft,
          border = BorderStroke(1.dp, colors.accentBorder),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(start = 12.dp, end = 2.dp, top = 2.dp, bottom = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(Icons.Outlined.FilterList, contentDescription = null, tint = colors.accentText, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(8.dp))
            Text(
              text = state.activeSupplierFilter,
              style = MaterialTheme.typography.titleSmall,
              color = colors.accentText,
              modifier = Modifier.weight(1f),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            IconButton(
              onClick = onClearSupplierFilter,
              modifier = Modifier.testTag("clear_supplier_filter_button"),
            ) {
              Icon(Icons.Outlined.Close, contentDescription = "Clear", tint = colors.accentText)
            }
          }
        }
      }
    }

    // Flat search row + compact select icon button
    item(key = "search") {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedTextField(
          value = state.searchQuery,
          onValueChange = onSearchChange,
          placeholder = { Text("Search...") },
          leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
          trailingIcon = {
            if (state.searchQuery.isNotEmpty()) {
              IconButton(onClick = { onSearchChange("") }) {
                Icon(Icons.Outlined.Close, contentDescription = "Clear")
              }
            }
          },
          singleLine = true,
          shape = RoundedCornerShape(10.dp),
          colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedBorderColor = colors.borderSubtle,
          ),
          modifier = Modifier
            .weight(1f)
            .testTag("ledger_search_input"),
        )
        if (!state.isSelectionMode && entries.isNotEmpty()) {
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, colors.borderSubtle),
          ) {
            IconButton(
              onClick = onEnterSelectionMode,
              modifier = Modifier
                .size(52.dp)
                .testTag("enter_select_mode_button"),
            ) {
              Icon(
                Icons.Rounded.Checklist,
                contentDescription = "Select",
                tint = MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        }
      }
    }

    if (entries.isEmpty()) {
      item(key = "empty") {
        val hasQuery = state.searchQuery.isNotBlank() || state.activeSupplierFilter != null
        EmptyLedgerCard(
          title = if (hasQuery) "No results" else "No entries",
          actionLabel = if (hasQuery) "Clear" else "New Entry",
          onAction = if (hasQuery) {
            {
              onSearchChange("")
              onClearSupplierFilter()
            }
          } else {
            onCreateNewEntry
          },
        )
      }
    } else {
      items(entries, key = { it.id }) { entry ->
        val isExpanded = state.expandedEntryId == entry.id
        val isEditing = state.editingEntryId == entry.id
        val isSelected = entry.id in state.selectedLedgerIds
        LedgerEntryRow(
          entry = entry,
          currencySymbol = symbol,
          compact = compact,
          isExpanded = isExpanded && !state.isSelectionMode,
          isEditing = isEditing && !state.isSelectionMode,
          isSelectionMode = state.isSelectionMode,
          isSelected = isSelected,
          supplierSuggestions = state.supplierSuggestions,
          onClick = { onToggleExpand(entry.id) },
          onLongClick = { onLongPressEntry(entry.id) },
          onStartEdit = { onStartEdit(entry.id) },
          onCancelEdit = onCancelEdit,
          onSave = onSaveEntry,
          onDuplicate = { onDuplicateEntry(entry) },
          onTrash = { pendingTrashId = entry.id },
        )
      }
    }
  }
}

@Composable
private fun CompactMetricStrip(
  entryCount: Int,
  goodsTotal: Double,
  expenseTotal: Double,
  discountTotal: Double,
  netTotal: Double,
  currencySymbol: String,
) {
  val colors = LedgerTokens.colors
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, colors.borderSubtle),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column {
          Text(
            text = "NET TOTAL",
            fontFamily = JetBrainsMono,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            text = formatMoney(netTotal, currencySymbol),
            fontFamily = JetBrainsMono,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = colors.accentSoft,
          border = BorderStroke(1.dp, colors.accentBorder),
        ) {
          Text(
            text = "$entryCount",
            fontFamily = JetBrainsMono,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = colors.accentText,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
          )
        }
      }
      HorizontalDivider(color = colors.borderSubtle)
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 14.dp, vertical = 9.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        MetricCell("Items", formatMoney(goodsTotal, currencySymbol), Modifier.weight(1f))
        MetricCell("Expenses", formatMoney(expenseTotal, currencySymbol), Modifier.weight(1f))
        MetricCell(
          "Discount",
          if (discountTotal > 0.0) "−${formatMoney(discountTotal, currencySymbol)}" else formatMoney(0.0, currencySymbol),
          Modifier.weight(1f),
          valueColor = if (discountTotal > 0.0) colors.discountText else MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@Composable
private fun MetricCell(
  label: String,
  value: String,
  modifier: Modifier = Modifier,
  valueColor: Color = MaterialTheme.colorScheme.onSurface,
) {
  Column(modifier = modifier) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      fontSize = 11.sp,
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

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun LedgerEntryRow(
  entry: PurchaseEntry,
  currencySymbol: String,
  compact: Boolean,
  isExpanded: Boolean,
  isEditing: Boolean,
  isSelectionMode: Boolean,
  isSelected: Boolean,
  supplierSuggestions: List<String>,
  onClick: () -> Unit,
  onLongClick: () -> Unit,
  onStartEdit: () -> Unit,
  onCancelEdit: () -> Unit,
  onSave: (PurchaseEntry) -> Unit,
  onDuplicate: () -> Unit,
  onTrash: () -> Unit,
) {
  val colors = LedgerTokens.colors
  val stats = entry.stats

  Surface(
    shape = RoundedCornerShape(10.dp),
    color = if (isSelected) colors.selectedBg else MaterialTheme.colorScheme.surface,
    border = BorderStroke(
      width = if (isSelected || isExpanded) 1.5.dp else 1.dp,
      color = if (isSelected || isExpanded) colors.accentBorder else colors.borderSubtle,
    ),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("entry_card_${entry.id}"),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .combinedClickable(onClick = onClick, onLongClick = onLongClick)
          .padding(horizontal = 12.dp, vertical = if (compact) 8.dp else 11.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        if (isSelectionMode) {
          Icon(
            imageVector = if (isSelected) Icons.Outlined.CheckBox else Icons.Outlined.CheckBoxOutlineBlank,
            contentDescription = if (isSelected) "Selected" else "Unselected",
            tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(end = 8.dp),
          )
        }
        Surface(
          shape = RoundedCornerShape(6.dp),
          color = colors.mutedSurface,
          border = BorderStroke(1.dp, colors.borderSubtle),
        ) {
          Text(
            text = entry.receiptCode,
            fontFamily = JetBrainsMono,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            color = colors.accentText,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
          )
        }
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(
              text = entry.supplier.ifBlank { "Untitled" },
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.SemiBold,
              color = if (entry.supplier.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f, fill = false),
            )
            if (entry.hasRestoredDot) {
              Box(
                modifier = Modifier
                  .size(6.dp)
                  .clip(CircleShape)
                  .background(colors.dangerText),
              )
            }
          }
          Text(
            text = entry.formattedDate,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 11.sp,
          )
        }
        Text(
          text = formatMoney(stats.finalTotal, currencySymbol),
          fontFamily = JetBrainsMono,
          fontWeight = FontWeight.Bold,
          fontSize = 14.sp,
          color = colors.moneyText,
        )
        if (!isSelectionMode) {
          Icon(
            imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
              .padding(start = 2.dp)
              .size(20.dp),
          )
        }
      }

      AnimatedVisibility(visible = isExpanded) {
        Column {
          HorizontalDivider(color = colors.borderSubtle)
          if (isEditing) {
            EntryEditSection(
              entry = entry,
              supplierSuggestions = supplierSuggestions,
              currencySymbol = currencySymbol,
              compact = compact,
              onSave = onSave,
              onCancel = onCancelEdit,
            )
          } else {
            EntryViewSection(
              entry = entry,
              currencySymbol = currencySymbol,
              compact = compact,
              onEdit = onStartEdit,
              onDuplicate = onDuplicate,
              onTrash = onTrash,
            )
          }
        }
      }
    }
  }
}
