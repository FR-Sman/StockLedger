package com.example.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.PaymentMethod
import com.example.data.local.PurchaseOrderEntity
import com.example.data.local.SupplierEntity

private val SupplierCategories = listOf("Grocery", "Beverage", "Electronics", "Garments", "Hardware", "Pharma", "General")

@Composable
fun SupplierDialog(
  initial: SupplierEntity?,
  onDismiss: () -> Unit,
  onSave: (name: String, phone: String, address: String, category: String, notes: String) -> Unit,
) {
  var name by remember { mutableStateOf(initial?.name ?: "") }
  var phone by remember { mutableStateOf(initial?.phone ?: "") }
  var address by remember { mutableStateOf(initial?.address ?: "") }
  var category by remember { mutableStateOf(initial?.category ?: "Grocery") }
  var notes by remember { mutableStateOf(initial?.notes ?: "") }
  var error by remember { mutableStateOf<String?>(null) }

  AlertDialog(
    onDismissRequest = onDismiss,
    shape = RoundedCornerShape(22.dp),
    title = {
      Text(
        text = if (initial == null) "Add Company / Supplier" else "Edit Company",
        style = MaterialTheme.typography.titleLarge,
      )
    },
    text = {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedTextField(
          value = name,
          onValueChange = { name = it.take(80); error = null },
          label = { Text("Company Name *") },
          singleLine = true,
          isError = error != null,
          modifier = Modifier.fillMaxWidth().testTag("supplier_name_input"),
        )
        OutlinedTextField(
          value = phone,
          onValueChange = { phone = it.take(30) },
          label = { Text("Phone Number") },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = address,
          onValueChange = { address = it.take(160) },
          label = { Text("Market / Address") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        Text(
          text = "Category",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
          modifier = Modifier.horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          SupplierCategories.forEach { cat ->
            FilterChip(
              selected = category == cat,
              onClick = { category = cat },
              label = { Text(cat) },
            )
          }
        }
        OutlinedTextField(
          value = notes,
          onValueChange = { notes = it.take(300) },
          label = { Text("Notes (credit terms, rep name)") },
          maxLines = 2,
          modifier = Modifier.fillMaxWidth(),
        )
        if (error != null) {
          Text(
            text = error!!,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
          )
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          if (name.trim().isEmpty()) {
            error = "Please enter the company name."
          } else {
            onSave(name, phone, address, category, notes)
          }
        },
        modifier = Modifier.testTag("save_supplier_button"),
      ) {
        Text(if (initial == null) "Save Company" else "Update")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Cancel") }
    },
  )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PurchaseOrderDialog(
  suppliers: List<SupplierEntity>,
  initial: PurchaseOrderEntity?,
  preselectedSupplierId: String?,
  currencySymbol: String,
  nextInvoiceNumber: String,
  onDismiss: () -> Unit,
  onSave: (
    supplier: SupplierEntity,
    invoiceNo: String,
    itemSummary: String,
    quantity: Long,
    totalAmount: Double,
    paidAmount: Double,
    notes: String,
  ) -> Unit,
) {
  var selectedSupplier by remember {
    mutableStateOf(
      suppliers.firstOrNull { it.id == (initial?.supplierId ?: preselectedSupplierId) }
        ?: suppliers.firstOrNull(),
    )
  }
  var dropdownExpanded by remember { mutableStateOf(false) }
  var invoiceNo by remember { mutableStateOf(initial?.invoiceNo ?: nextInvoiceNumber) }
  var itemSummary by remember { mutableStateOf(initial?.itemSummary ?: "") }
  var qtyText by remember { mutableStateOf((initial?.quantity ?: 1L).toString()) }
  var totalText by remember { mutableStateOf(initial?.totalAmount?.let { if (it % 1.0 == 0.0) it.toLong().toString() else it.toString() } ?: "") }
  var paidText by remember { mutableStateOf(initial?.paidAmount?.let { if (it % 1.0 == 0.0) it.toLong().toString() else it.toString() } ?: "0") }
  var notes by remember { mutableStateOf(initial?.notes ?: "") }
  var error by remember { mutableStateOf<String?>(null) }

  AlertDialog(
    onDismissRequest = onDismiss,
    shape = RoundedCornerShape(22.dp),
    title = {
      Text(
        text = if (initial == null) "New Purchase Order" else "Edit Purchase Order",
        style = MaterialTheme.typography.titleLarge,
      )
    },
    text = {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        if (suppliers.isEmpty()) {
          Text(
            text = "Add a company first before recording a purchase order.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
          )
        } else {
          ExposedDropdownMenuBox(
            expanded = dropdownExpanded,
            onExpandedChange = { dropdownExpanded = it },
          ) {
            OutlinedTextField(
              value = selectedSupplier?.name ?: "Select Company",
              onValueChange = {},
              readOnly = true,
              label = { Text("Company *") },
              trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownExpanded) },
              modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(MenuAnchorType.PrimaryNotEditable),
            )
            ExposedDropdownMenu(
              expanded = dropdownExpanded,
              onDismissRequest = { dropdownExpanded = false },
            ) {
              suppliers.forEach { sup ->
                DropdownMenuItem(
                  text = { Text(sup.name) },
                  onClick = {
                    selectedSupplier = sup
                    dropdownExpanded = false
                  },
                )
              }
            }
          }
        }
        OutlinedTextField(
          value = invoiceNo,
          onValueChange = { invoiceNo = it.take(40) },
          label = { Text("Memo / Invoice No *") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("order_invoice_input"),
        )
        OutlinedTextField(
          value = itemSummary,
          onValueChange = { itemSummary = it.take(200); error = null },
          label = { Text("Goods / Items Bought *") },
          placeholder = { Text("e.g. Rice 50kg x10, Oil 5L x6") },
          maxLines = 2,
          modifier = Modifier.fillMaxWidth().testTag("order_items_input"),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = qtyText,
            onValueChange = { qtyText = it.filter(Char::isDigit).take(6) },
            label = { Text("Qty") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.weight(0.8f),
          )
          OutlinedTextField(
            value = totalText,
            onValueChange = { totalText = it.filter { ch -> ch.isDigit() || ch == '.' }.take(12); error = null },
            label = { Text("Total ($currencySymbol) *") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.weight(1.2f).testTag("order_total_input"),
          )
        }
        OutlinedTextField(
          value = paidText,
          onValueChange = { paidText = it.filter { ch -> ch.isDigit() || ch == '.' }.take(12) },
          label = { Text("Paid Now ($currencySymbol)") },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = notes,
          onValueChange = { notes = it.take(300) },
          label = { Text("Notes") },
          maxLines = 2,
          modifier = Modifier.fillMaxWidth(),
        )
        if (error != null) {
          Text(
            text = error!!,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
          )
        }
      }
    },
    confirmButton = {
      Button(
        enabled = suppliers.isNotEmpty() && selectedSupplier != null,
        onClick = {
          val sup = selectedSupplier ?: return@Button
          val total = totalText.toDoubleOrNull()
          val paid = paidText.toDoubleOrNull() ?: 0.0
          val qty = qtyText.toLongOrNull() ?: 1L
          when {
            invoiceNo.isBlank() -> error = "Invoice number is required."
            itemSummary.isBlank() -> error = "Describe the goods purchased."
            total == null || total < 0.0 -> error = "Enter a valid total amount."
            else -> onSave(sup, invoiceNo, itemSummary, qty.coerceAtLeast(1L), total, paid.coerceIn(0.0, total), notes)
          }
        },
        modifier = Modifier.testTag("save_order_button"),
      ) {
        Text(if (initial == null) "Save Order" else "Update Order")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Cancel") }
    },
  )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentDialog(
  suppliers: List<SupplierEntity>,
  orders: List<PurchaseOrderEntity>,
  preselectedSupplierId: String?,
  preselectedOrder: PurchaseOrderEntity?,
  currencySymbol: String,
  onDismiss: () -> Unit,
  onSave: (
    supplier: SupplierEntity,
    order: PurchaseOrderEntity?,
    amount: Double,
    method: String,
    reference: String,
    notes: String,
  ) -> Unit,
) {
  var selectedSupplier by remember {
    mutableStateOf(
      suppliers.firstOrNull { it.id == (preselectedOrder?.supplierId ?: preselectedSupplierId) }
        ?: suppliers.firstOrNull(),
    )
  }
  var supDropdown by remember { mutableStateOf(false) }
  var selectedOrder by remember { mutableStateOf(preselectedOrder) }
  var amountText by remember {
    mutableStateOf(
      preselectedOrder?.dueAmount?.takeIf { it > 0.0 }?.let {
        if (it % 1.0 == 0.0) it.toLong().toString() else it.toString()
      } ?: "",
    )
  }
  var method by remember { mutableStateOf(PaymentMethod.CASH) }
  var reference by remember { mutableStateOf("") }
  var notes by remember { mutableStateOf("") }
  var error by remember { mutableStateOf<String?>(null) }

  val supplierOpenOrders = remember(selectedSupplier, orders) {
    orders.filter { it.supplierId == selectedSupplier?.id && it.dueAmount > 0.0 }
  }

  AlertDialog(
    onDismissRequest = onDismiss,
    shape = RoundedCornerShape(22.dp),
    title = {
      Text(text = "Record Payment", style = MaterialTheme.typography.titleLarge)
    },
    text = {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        if (suppliers.isEmpty()) {
          Text(
            text = "Add a company first before logging a payment.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
          )
        } else {
          ExposedDropdownMenuBox(
            expanded = supDropdown,
            onExpandedChange = { supDropdown = it },
          ) {
            OutlinedTextField(
              value = selectedSupplier?.name ?: "Select Company",
              onValueChange = {},
              readOnly = true,
              label = { Text("Company *") },
              trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = supDropdown) },
              modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(MenuAnchorType.PrimaryNotEditable),
            )
            ExposedDropdownMenu(
              expanded = supDropdown,
              onDismissRequest = { supDropdown = false },
            ) {
              suppliers.forEach { sup ->
                DropdownMenuItem(
                  text = { Text(sup.name) },
                  onClick = {
                    selectedSupplier = sup
                    selectedOrder = null
                    supDropdown = false
                  },
                )
              }
            }
          }
        }

        if (supplierOpenOrders.isNotEmpty()) {
          Text(
            text = "Link to Due Invoice (optional)",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            FilterChip(
              selected = selectedOrder == null,
              onClick = { selectedOrder = null },
              label = { Text("General") },
            )
            supplierOpenOrders.forEach { ord ->
              FilterChip(
                selected = selectedOrder?.id == ord.id,
                onClick = {
                  selectedOrder = ord
                  amountText = if (ord.dueAmount % 1.0 == 0.0) ord.dueAmount.toLong().toString() else ord.dueAmount.toString()
                },
                label = { Text("${ord.invoiceNo} (${formatCurrency(ord.dueAmount, currencySymbol)})") },
              )
            }
          }
        }

        OutlinedTextField(
          value = amountText,
          onValueChange = { amountText = it.filter { ch -> ch.isDigit() || ch == '.' }.take(12); error = null },
          label = { Text("Payment Amount ($currencySymbol) *") },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          modifier = Modifier.fillMaxWidth().testTag("payment_amount_input"),
        )

        Text(
          text = "Method",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
          modifier = Modifier.horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          PaymentMethod.entries.forEach { m ->
            FilterChip(
              selected = method == m,
              onClick = { method = m },
              label = { Text(m.label) },
            )
          }
        }

        OutlinedTextField(
          value = reference,
          onValueChange = { reference = it.take(80) },
          label = { Text("TrxID / Cheque / Receipt No") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )

        OutlinedTextField(
          value = notes,
          onValueChange = { notes = it.take(300) },
          label = { Text("Notes") },
          maxLines = 2,
          modifier = Modifier.fillMaxWidth(),
        )

        if (error != null) {
          Text(
            text = error!!,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
          )
        }
      }
    },
    confirmButton = {
      Button(
        enabled = suppliers.isNotEmpty() && selectedSupplier != null,
        onClick = {
          val sup = selectedSupplier ?: return@Button
          val amt = amountText.toDoubleOrNull()
          if (amt == null || amt <= 0.0) {
            error = "Enter a valid amount greater than zero."
          } else {
            onSave(sup, selectedOrder, amt, method.name, reference, notes)
          }
        },
        modifier = Modifier.testTag("save_payment_button"),
      ) {
        Text("Save Payment")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Cancel") }
    },
  )
}

@Composable
fun ConfirmDeleteDialog(
  title: String,
  message: String,
  onConfirm: () -> Unit,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    shape = RoundedCornerShape(20.dp),
    title = { Text(title, style = MaterialTheme.typography.titleLarge) },
    text = { Text(message, style = MaterialTheme.typography.bodyMedium) },
    confirmButton = {
      Button(
        onClick = onConfirm,
        colors = ButtonDefaults.buttonColors(
          containerColor = MaterialTheme.colorScheme.error,
          contentColor = MaterialTheme.colorScheme.onError,
        ),
      ) {
        Text("Delete")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("Cancel")
      }
    },
  )
}
