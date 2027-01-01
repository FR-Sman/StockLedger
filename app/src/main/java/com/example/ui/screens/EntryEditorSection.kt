package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.DEFAULT_EXPENSE_PRESETS
import com.example.data.local.ExpenseItem
import com.example.data.local.LineItem
import com.example.data.local.PurchaseEntry
import com.example.data.local.QUICK_ITEM_PRESETS
import com.example.data.local.formatMoney
import com.example.data.local.formatNumber
import com.example.ui.components.FormulaSummaryStrip
import com.example.ui.components.LedgerDatePickerDialog
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.LedgerTokens

@Composable
fun EntryViewSection(
  entry: PurchaseEntry,
  currencySymbol: String,
  compact: Boolean,
  onEdit: () -> Unit,
  onDuplicate: () -> Unit,
  onTrash: () -> Unit,
) {
  val colors = LedgerTokens.colors
  val padV = if (compact) 8.dp else 12.dp
  val filledItems = entry.items.filter { it.name.isNotBlank() || it.total > 0.0 || (it.amount ?: 0.0) > 0.0 }
  val filledExpenses = entry.expenses.filter { (it.price ?: 0.0) > 0.0 }

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 14.dp, vertical = padV),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    // Items breakdown
    Text(
      text = "মালের বিবরণ (QTY × দর = মোট)",
      style = MaterialTheme.typography.titleSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    if (filledItems.isEmpty()) {
      Text(
        text = "কোনো মাল যোগ করা হয়নি",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    } else {
      Surface(
        shape = RoundedCornerShape(10.dp),
        color = colors.mutedSurface,
        border = BorderStroke(1.dp, colors.borderSubtle),
      ) {
        Column(modifier = Modifier.fillMaxWidth()) {
          filledItems.forEachIndexed { idx, item ->
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = if (compact) 7.dp else 9.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = item.name.ifBlank { "মাল" },
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1.2f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = "${formatNumber(item.amount ?: 0.0)} × ${formatNumber(item.price ?: 0.0)}",
                fontFamily = JetBrainsMono,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
              )
              Text(
                text = formatMoney(item.total, currencySymbol),
                fontFamily = JetBrainsMono,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
            if (idx < filledItems.lastIndex) {
              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .height(1.dp)
                  .background(colors.borderSubtle),
              )
            }
          }
        }
      }
    }

    // Expenses breakdown
    if (filledExpenses.isNotEmpty()) {
      Text(
        text = "অন্যান্য খরচ",
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Surface(
        shape = RoundedCornerShape(10.dp),
        color = colors.mutedSurface,
        border = BorderStroke(1.dp, colors.borderSubtle),
      ) {
        Column(modifier = Modifier.fillMaxWidth()) {
          filledExpenses.forEachIndexed { idx, exp ->
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = if (compact) 6.dp else 8.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = exp.name.ifBlank { "খরচ" },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = formatMoney(exp.price ?: 0.0, currencySymbol),
                fontFamily = JetBrainsMono,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
              )
            }
            if (idx < filledExpenses.lastIndex) {
              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .height(1.dp)
                  .background(colors.borderSubtle),
              )
            }
          }
        }
      }
    }

    FormulaSummaryStrip(stats = entry.stats, currencySymbol = currencySymbol)

    // Actions row
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Button(
        onClick = onEdit,
        modifier = Modifier
          .weight(1f)
          .testTag("entry_edit_button_${entry.id}"),
      ) {
        Icon(Icons.Outlined.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text("Edit")
      }
      OutlinedButton(
        onClick = onDuplicate,
        modifier = Modifier.testTag("entry_copy_button_${entry.id}"),
      ) {
        Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text("Copy")
      }
      IconButton(
        onClick = onTrash,
        modifier = Modifier.testTag("entry_trash_button_${entry.id}"),
      ) {
        Icon(
          Icons.Outlined.DeleteOutline,
          contentDescription = "Move entry to Trash",
          tint = colors.dangerText,
        )
      }
    }
  }
}

private data class EditableItemRow(
  var name: String,
  var qty: String,
  var price: String,
)

private data class EditableExpenseRow(
  var name: String,
  var price: String,
)

@Composable
fun EntryEditSection(
  entry: PurchaseEntry,
  supplierSuggestions: List<String>,
  currencySymbol: String,
  compact: Boolean,
  onSave: (PurchaseEntry) -> Unit,
  onCancel: () -> Unit,
) {
  val colors = LedgerTokens.colors
  val padV = if (compact) 8.dp else 12.dp
  var supplier by remember(entry.id) { mutableStateOf(entry.supplier) }
  var dateMillis by remember(entry.id) { mutableStateOf(entry.dateMillis) }
  var discountText by remember(entry.id) {
    mutableStateOf(if (entry.discount > 0.0) formatNumber(entry.discount) else "")
  }
  var showDatePicker by remember { mutableStateOf(false) }

  val items = remember(entry.id) {
    mutableStateListOf<EditableItemRow>().apply {
      val initial = entry.items.ifEmpty { QUICK_ITEM_PRESETS.map { LineItem(name = it) } }
      initial.forEach {
        add(EditableItemRow(it.name, formatNumber(it.amount), formatNumber(it.price)))
      }
    }
  }
  val expenses = remember(entry.id) {
    mutableStateListOf<EditableExpenseRow>().apply {
      val initial = entry.expenses.ifEmpty { DEFAULT_EXPENSE_PRESETS.map { ExpenseItem(name = it) } }
      initial.forEach {
        add(EditableExpenseRow(it.name, formatNumber(it.price)))
      }
    }
  }

  // Trigger recomposition cleanly with version counters
  var editTick by remember { mutableStateOf(0) }
  val previewEntry = remember(supplier, dateMillis, discountText, editTick, items.size, expenses.size) {
    entry.copy(
      supplier = supplier,
      dateMillis = dateMillis,
      discount = discountText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0,
      items = items.map {
        LineItem(
          name = it.name,
          amount = it.qty.toDoubleOrNull(),
          price = it.price.toDoubleOrNull(),
        )
      },
      expenses = expenses.map {
        ExpenseItem(
          name = it.name,
          price = it.price.toDoubleOrNull(),
        )
      },
    )
  }

  val matchingSuppliers = remember(supplier, supplierSuggestions) {
    val q = supplier.trim().lowercase()
    supplierSuggestions.filter {
      it.lowercase() != q && (q.isEmpty() || it.lowercase().contains(q))
    }.take(6)
  }

  if (showDatePicker) {
    LedgerDatePickerDialog(
      initialDateMillis = dateMillis,
      onDateSelected = { dateMillis = it },
      onDismiss = { showDatePicker = false },
    )
  }

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 14.dp, vertical = padV),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    // Supplier + Date
    OutlinedTextField(
      value = supplier,
      onValueChange = { supplier = it },
      label = { Text("কোম্পানি / সাপ্লায়ারের নাম") },
      placeholder = { Text("e.g. Rahim Enterprise") },
      singleLine = true,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("entry_supplier_input"),
    )
    if (matchingSuppliers.isNotEmpty()) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        matchingSuppliers.forEach { name ->
          Surface(
            shape = RoundedCornerShape(99.dp),
            color = colors.chipBg,
            border = BorderStroke(1.dp, colors.borderSubtle),
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .clickable { supplier = name },
          ) {
            Text(
              text = name,
              style = MaterialTheme.typography.bodySmall,
              fontWeight = FontWeight.Medium,
              color = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            )
          }
        }
      }
    }

    OutlinedButton(
      onClick = { showDatePicker = true },
      modifier = Modifier
        .fillMaxWidth()
        .testTag("entry_date_button"),
    ) {
      Icon(Icons.Outlined.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
      Spacer(Modifier.width(8.dp))
      Text("তারিখ: ${previewEntry.formattedDate}")
    }

    // Quick-add item preset chips
    Text(
      text = "মাল যোগ করুন",
      style = MaterialTheme.typography.titleSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      QUICK_ITEM_PRESETS.forEach { preset ->
        Surface(
          shape = RoundedCornerShape(99.dp),
          color = colors.accentSoft,
          border = BorderStroke(1.dp, colors.accentBorder),
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .clickable {
              items.add(EditableItemRow(preset, "", ""))
              editTick++
            },
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
          ) {
            Icon(Icons.Outlined.Add, contentDescription = null, tint = colors.accentText, modifier = Modifier.size(15.dp))
            Spacer(Modifier.width(4.dp))
            Text(preset, style = MaterialTheme.typography.labelMedium, color = colors.accentText)
          }
        }
      }
    }

    // Item rows
    items.forEachIndexed { idx, row ->
      val lineTotal = (row.qty.toDoubleOrNull() ?: 0.0) * (row.price.toDoubleOrNull() ?: 0.0)
      Surface(
        shape = RoundedCornerShape(10.dp),
        color = colors.mutedSurface,
        border = BorderStroke(1.dp, colors.borderSubtle),
      ) {
        Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
              value = row.name,
              onValueChange = {
                items[idx] = row.copy(name = it)
                editTick++
              },
              label = { Text("মাল") },
              singleLine = true,
              modifier = Modifier.weight(1f),
            )
            IconButton(
              onClick = {
                if (items.size > 1) items.removeAt(idx) else items[0] = EditableItemRow("", "", "")
                editTick++
              },
            ) {
              Icon(Icons.Outlined.Close, contentDescription = "Remove item", tint = colors.dangerText)
            }
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            OutlinedTextField(
              value = row.qty,
              onValueChange = {
                items[idx] = row.copy(qty = sanitizeDecimal(it))
                editTick++
              },
              label = { Text("QTY") },
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
              singleLine = true,
              modifier = Modifier.weight(1f),
            )
            Text("×", fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold)
            OutlinedTextField(
              value = row.price,
              onValueChange = {
                items[idx] = row.copy(price = sanitizeDecimal(it))
                editTick++
              },
              label = { Text("দর") },
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
              singleLine = true,
              modifier = Modifier.weight(1f),
            )
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
          ) {
            Text(
              text = "মোট: ${formatMoney(lineTotal, currencySymbol)}",
              fontFamily = JetBrainsMono,
              fontSize = 12.sp,
              fontWeight = FontWeight.SemiBold,
              color = colors.moneyText,
            )
          }
        }
      }
    }

    TextButton(
      onClick = {
        items.add(EditableItemRow("", "", ""))
        editTick++
      },
      modifier = Modifier.testTag("add_custom_item_row_button"),
    ) {
      Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
      Spacer(Modifier.width(4.dp))
      Text("নতুন মালের সারি যোগ করুন")
    }

    // Expenses section
    Text(
      text = "অন্যান্য খরচ",
      style = MaterialTheme.typography.titleSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    expenses.forEachIndexed { idx, row ->
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        OutlinedTextField(
          value = row.name,
          onValueChange = {
            expenses[idx] = row.copy(name = it)
            editTick++
          },
          label = { Text("খরচের নাম") },
          singleLine = true,
          modifier = Modifier.weight(1.2f),
        )
        OutlinedTextField(
          value = row.price,
          onValueChange = {
            expenses[idx] = row.copy(price = sanitizeDecimal(it))
            editTick++
          },
          label = { Text("টাকা") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          singleLine = true,
          modifier = Modifier.weight(0.9f),
        )
        IconButton(
          onClick = {
            if (expenses.size > 1) expenses.removeAt(idx) else expenses[0] = EditableExpenseRow("", "")
            editTick++
          },
        ) {
          Icon(Icons.Outlined.Close, contentDescription = "Remove expense", tint = colors.dangerText)
        }
      }
    }

    TextButton(
      onClick = {
        expenses.add(EditableExpenseRow("", ""))
        editTick++
      },
      modifier = Modifier.testTag("add_expense_row_button"),
    ) {
      Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
      Spacer(Modifier.width(4.dp))
      Text("আরও খরচ যোগ করুন")
    }

    // Discount input
    OutlinedTextField(
      value = discountText,
      onValueChange = { discountText = sanitizeDecimal(it) },
      label = { Text("ছাড় / কম ($currencySymbol)") },
      placeholder = { Text("0") },
      keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
      singleLine = true,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("entry_discount_input"),
    )

    FormulaSummaryStrip(stats = previewEntry.stats, currencySymbol = currencySymbol)

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      OutlinedButton(
        onClick = onCancel,
        modifier = Modifier.weight(1f),
      ) {
        Text("Cancel")
      }
      Button(
        onClick = { onSave(previewEntry) },
        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
        modifier = Modifier
          .weight(1.4f)
          .testTag("entry_save_button"),
      ) {
        Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text("Save Entry")
      }
    }
  }
}

private fun sanitizeDecimal(raw: String): String {
  val filtered = raw.filter { it.isDigit() || it == '.' }
  val dotIndex = filtered.indexOf('.')
  return if (dotIndex == -1) filtered else {
    filtered.substring(0, dotIndex + 1) + filtered.substring(dotIndex + 1).replace(".", "")
  }
}
