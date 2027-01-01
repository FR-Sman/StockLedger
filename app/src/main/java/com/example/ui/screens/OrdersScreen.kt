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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.PurchaseOrderEntity
import com.example.ui.MainUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.OrderStatusBadge
import com.example.ui.components.PaymentProgressBar
import com.example.ui.components.formatCurrency
import com.example.ui.components.formatShortDate
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.KroyKhataTokens

@Composable
fun OrdersScreen(
  state: MainUiState,
  searchQuery: String,
  statusFilter: String,
  onSearchChange: (String) -> Unit,
  onStatusFilterChange: (String) -> Unit,
  onAddOrder: () -> Unit,
  onEditOrder: (PurchaseOrderEntity) -> Unit,
  onDeleteOrder: (PurchaseOrderEntity) -> Unit,
  onPayOrder: (PurchaseOrderEntity) -> Unit,
) {
  val currency = state.preferences.currencySymbol
  val filtered = remember(state.orders, searchQuery, statusFilter) {
    val q = searchQuery.trim().lowercase()
    state.orders.filter { order ->
      val statusOk = statusFilter == "ALL" || order.status == statusFilter
      val queryOk = q.isEmpty() ||
        order.supplierName.lowercase().contains(q) ||
        order.invoiceNo.lowercase().contains(q) ||
        order.itemSummary.lowercase().contains(q)
      statusOk && queryOk
    }
  }

  Box(
    modifier = Modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 720.dp),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedTextField(
          value = searchQuery,
          onValueChange = onSearchChange,
          leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Search orders") },
          placeholder = { Text("Search invoice, goods, company...") },
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth(),
        )
        Row(
          modifier = Modifier.horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          listOf("ALL" to "All", "DUE" to "Due", "PARTIAL" to "Partial", "PAID" to "Paid").forEach { (key, label) ->
            FilterChip(
              selected = statusFilter == key,
              onClick = { onStatusFilterChange(key) },
              label = { Text(label) },
            )
          }
        }
      }

      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        if (filtered.isEmpty()) {
          item {
            EmptyStateCard(
              icon = Icons.Rounded.ReceiptLong,
              title = if (state.orders.isEmpty()) "No purchase orders yet" else "No matching orders",
              subtitle = "Keep every company memo, quantity, total, and remaining due organized in one place.",
              actionLabel = "Add Purchase Order",
              onAction = onAddOrder,
            )
          }
        } else {
          items(filtered, key = { it.id }) { order ->
            val progress = if (order.totalAmount > 0.0) {
              (order.paidAmount / order.totalAmount).toFloat().coerceIn(0f, 1f)
            } else {
              1f
            }
            Surface(
              shape = RoundedCornerShape(18.dp),
              color = MaterialTheme.colorScheme.surface,
              border = BorderStroke(1.dp, KroyKhataTokens.semantic.border),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(modifier = Modifier.padding(14.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Row(
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                      Text(
                        text = order.invoiceNo,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                      )
                      OrderStatusBadge(order.status)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                      text = order.supplierName,
                      style = MaterialTheme.typography.titleMedium,
                      color = MaterialTheme.colorScheme.onSurface,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                  Row {
                    IconButton(onClick = { onEditOrder(order) }) {
                      Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "Edit ${order.invoiceNo}",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                      )
                    }
                    IconButton(onClick = { onDeleteOrder(order) }) {
                      Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Delete ${order.invoiceNo}",
                        tint = KroyKhataTokens.semantic.danger,
                        modifier = Modifier.size(20.dp),
                      )
                    }
                  }
                }

                Text(
                  text = "${order.itemSummary} (Qty: ${order.quantity})",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 2,
                  overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                  text = formatShortDate(order.orderDateMillis),
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Spacer(modifier = Modifier.height(10.dp))
                PaymentProgressBar(progress = progress)
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Column {
                    Text(
                      text = "Total ${formatCurrency(order.totalAmount, currency)}",
                      style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMono),
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                      text = "Paid ${formatCurrency(order.paidAmount, currency)} • Due ${formatCurrency(order.dueAmount, currency)}",
                      style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMono),
                      color = if (order.dueAmount > 0.0) KroyKhataTokens.semantic.danger else KroyKhataTokens.semantic.success,
                    )
                  }
                }

                if (order.dueAmount > 0.0) {
                  Spacer(modifier = Modifier.height(10.dp))
                  OutlinedButton(
                    onClick = { onPayOrder(order) },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                  ) {
                    Icon(Icons.Rounded.Payments, contentDescription = null, modifier = Modifier.size(16.dp))
                    Text("  Pay Due (${formatCurrency(order.dueAmount, currency)})")
                  }
                }
              }
            }
          }
        }
        item { Spacer(modifier = Modifier.height(76.dp)) }
      }
    }
  }
}
