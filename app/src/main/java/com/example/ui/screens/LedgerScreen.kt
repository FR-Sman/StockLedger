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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
      message = "এই এন্ট্রি Trash-এ চলে যাবে। চাইলে পরে Restore করতে পারবেন।",
      confirmLabel = "Move to Trash",
      isDanger = true,
      onConfirm = { pendingTrashId?.let(onTrashEntry) },
      onDismiss = { pendingTrashId = null },
    )
  }

  val entries = state.filteredLedgerEntries
  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 96.dp),
    verticalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 12.dp),
  ) {
    // Hero net summary card
    item(key = "hero") {
      HeroSummaryCard(
        entryCount = state.activeEntries.size,
        goodsTotal = state.heroGoodsTotal,
        expenseTotal = state.heroExpenseTotal,
        discountTotal = state.heroDiscountTotal,
        netTotal = state.heroNetTotal,
        currencySymbol = symbol,
        compact = compact,
      )
    }

    // Active supplier filter banner
    if (state.activeSupplierFilter != null) {
      item(key = "supplier_filter") {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = colors.accentSoft,
          border = BorderStroke(1.dp, colors.accentBorder),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              Icons.Outlined.FilterList,
              contentDescription = null,
              tint = colors.accentText,
              modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
              text = "কোম্পানি: ${state.activeSupplierFilter}",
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
              Icon(Icons.Outlined.Close, contentDescription = "Clear supplier filter", tint = colors.accentText)
            }
          }
        }
      }
    }

    // Search bar + Select button
    item(key = "search") {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedTextField(
          value = state.searchQuery,
          onValueChange = onSearchChange,
          placeholder = { Text("কোম্পানি, মাল, #001 বা তারিখ খুঁজুন...") },
          leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
          trailingIcon = {
            if (state.searchQuery.isNotEmpty()) {
              IconButton(onClick = { onSearchChange("") }) {
                Icon(Icons.Outlined.Close, contentDescription = "Clear search")
              }
            }
          },
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
          ),
          modifier = Modifier
            .weight(1f)
            .testTag("ledger_search_input"),
        )
        if (!state.isSelectionMode && entries.isNotEmpty()) {
          OutlinedButton(
            onClick = onEnterSelectionMode,
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 14.dp),
            modifier = Modifier.testTag("enter_select_mode_button"),
          ) {
            Icon(Icons.Rounded.Checklist, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(4.dp))
            Text("Select")
          }
        }
      }
    }

    // Empty state
    if (entries.isEmpty()) {
      item(key = "empty") {
        val hasQuery = state.searchQuery.isNotBlank() || state.activeSupplierFilter != null
        EmptyLedgerCard(
          title = if (hasQuery) "কোনো মিল পাওয়া যায়নি" else "আপনার ক্রয় খাতা খালি",
          subtitle = if (hasQuery) {
            "অন্য শব্দ দিয়ে খুঁজুন অথবা ফিল্টার পরিষ্কার করুন।"
          } else {
            "নতুন কেনার হিসাব লিখতে নিচের '+ New' বাটনে ট্যাপ করুন। সব ডেটা ফোনেই অফলাইনে সেভ থাকবে।"
          },
          actionLabel = if (hasQuery) "Clear Filter" else "নতুন এন্ট্রি যোগ করুন",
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
        LedgerEntryCard(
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
private fun HeroSummaryCard(
  entryCount: Int,
  goodsTotal: Double,
  expenseTotal: Double,
  discountTotal: Double,
  netTotal: Double,
  currencySymbol: String,
  compact: Boolean,
) {
  val primary = MaterialTheme.colorScheme.primary
  val onPrimary = MaterialTheme.colorScheme.onPrimary
  Surface(
    shape = RoundedCornerShape(18.dp),
    color = primary,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(if (compact) 14.dp else 18.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = "নিট সর্বমোট",
            style = MaterialTheme.typography.labelLarge,
            color = onPrimary.copy(alpha = 0.85f),
          )
          Text(
            text = formatMoney(netTotal, currencySymbol),
            fontFamily = JetBrainsMono,
            fontWeight = FontWeight.Bold,
            fontSize = if (compact) 24.sp else 28.sp,
            color = onPrimary,
          )
        }
        Surface(
          shape = RoundedCornerShape(99.dp),
          color = onPrimary.copy(alpha = 0.16f),
        ) {
          Text(
            text = "$entryCount এন্ট্রি",
            style = MaterialTheme.typography.labelMedium,
            color = onPrimary,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
          )
        }
      }
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(1.dp)
          .background(onPrimary.copy(alpha = 0.18f)),
      )
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        HeroSubStat("মালের মোট", formatMoney(goodsTotal, currencySymbol), onPrimary, Modifier.weight(1f))
        HeroSubStat("অন্যান্য খরচ", formatMoney(expenseTotal, currencySymbol), onPrimary, Modifier.weight(1f))
        HeroSubStat(
          "মোট ছাড়",
          if (discountTotal > 0.0) "−${formatMoney(discountTotal, currencySymbol)}" else formatMoney(0.0, currencySymbol),
          onPrimary,
          Modifier.weight(1f),
        )
      }
    }
  }
}

@Composable
private fun HeroSubStat(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
  Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodySmall,
      color = color.copy(alpha = 0.78f),
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
    Text(
      text = value,
      fontFamily = JetBrainsMono,
      fontWeight = FontWeight.SemiBold,
      fontSize = 13.sp,
      color = color,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun LedgerEntryCard(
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
    shape = RoundedCornerShape(14.dp),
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
          .padding(horizontal = 14.dp, vertical = if (compact) 10.dp else 13.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        if (isSelectionMode) {
          Icon(
            imageVector = if (isSelected) Icons.Outlined.CheckBox else Icons.Outlined.CheckBoxOutlineBlank,
            contentDescription = if (isSelected) "Selected" else "Not selected",
            tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(end = 10.dp),
          )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Surface(
              shape = RoundedCornerShape(6.dp),
              color = colors.accentSoft,
            ) {
              Text(
                text = entry.receiptCode,
                fontFamily = JetBrainsMono,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = colors.accentText,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
              )
            }
            if (entry.hasRestoredDot) {
              Surface(
                shape = RoundedCornerShape(99.dp),
                color = colors.dangerBg,
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                ) {
                  Box(
                    modifier = Modifier
                      .size(6.dp)
                      .clip(CircleShape)
                      .background(colors.dangerText),
                  )
                  Spacer(Modifier.width(4.dp))
                  Text(
                    text = "Restored",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.dangerText,
                  )
                }
              }
            }
            Text(
              text = entry.formattedDate,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
          Text(
            text = entry.supplier.ifBlank { "কোম্পানির নাম লিখুন..." },
            style = MaterialTheme.typography.titleMedium,
            color = if (entry.supplier.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = formatMoney(stats.finalTotal, currencySymbol),
            fontFamily = JetBrainsMono,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = colors.moneyText,
          )
          if (stats.discount > 0.0) {
            Text(
              text = "ছাড় ${formatMoney(stats.discount, currencySymbol)}",
              fontSize = 10.sp,
              color = colors.discountText,
              fontFamily = JetBrainsMono,
            )
          }
        }
        if (!isSelectionMode) {
          Spacer(Modifier.width(4.dp))
          Icon(
            imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
            contentDescription = if (isExpanded) "Collapse" else "Expand",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      AnimatedVisibility(visible = isExpanded) {
        Column {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(1.dp)
              .background(colors.borderSubtle),
          )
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
