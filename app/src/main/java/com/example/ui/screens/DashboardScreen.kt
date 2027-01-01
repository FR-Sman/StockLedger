package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddShoppingCart
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.PurchaseOrderEntity
import com.example.ui.MainUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MetricPill
import com.example.ui.components.MonthlySpendChart
import com.example.ui.components.OrderStatusBadge
import com.example.ui.components.PaymentProgressBar
import com.example.ui.components.SectionHeader
import com.example.ui.components.formatCurrency
import com.example.ui.components.formatShortDate
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.KroyKhataTokens

@Composable
fun DashboardScreen(
  state: MainUiState,
  onAddSupplier: () -> Unit,
  onAddOrder: () -> Unit,
  onAddPayment: () -> Unit,
  onOpenBackup: () -> Unit,
  onViewSuppliers: () -> Unit,
  onViewOrders: () -> Unit,
  onQuickPayOrder: (PurchaseOrderEntity) -> Unit,
) {
  val currency = state.preferences.currencySymbol
  val metrics = state.metrics

  Box(
    modifier = Modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 720.dp),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Hero Purchase Summary Card
      item {
        Surface(
          shape = RoundedCornerShape(22.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, KroyKhataTokens.semantic.border),
          tonalElevation = 2.dp,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier
              .background(
                Brush.linearGradient(
                  colors = listOf(
                    MaterialTheme.colorScheme.surface,
                    KroyKhataTokens.semantic.cardElevated,
                  ),
                ),
              )
              .padding(20.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "Total Purchased",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Surface(
                shape = RoundedCornerShape(8.dp),
                color = KroyKhataTokens.semantic.warningContainer,
              ) {
                Text(
                  text = "${metrics.supplierCount} Companies",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
              }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
              text = formatCurrency(metrics.totalPurchased, currency),
              style = MaterialTheme.typography.displaySmall,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(14.dp))
            PaymentProgressBar(progress = metrics.paidRatio)
            Spacer(modifier = Modifier.height(14.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              MetricPill(
                label = "Paid",
                value = formatCurrency(metrics.totalPaid, currency),
                accent = KroyKhataTokens.semantic.success,
                modifier = Modifier.weight(1f),
              )
              MetricPill(
                label = "Total Due",
                value = formatCurrency(metrics.totalDue, currency),
                accent = KroyKhataTokens.semantic.danger,
                modifier = Modifier.weight(1f),
              )
            }
          }
        }
      }

      // Quick Actions Row
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          QuickActionTile(
            icon = Icons.Rounded.AddShoppingCart,
            label = "New Order",
            accent = MaterialTheme.colorScheme.primary,
            onClick = onAddOrder,
            testTag = "quick_add_order",
            modifier = Modifier.weight(1f),
          )
          QuickActionTile(
            icon = Icons.Rounded.Business,
            label = "Company",
            accent = KroyKhataTokens.semantic.info,
            onClick = onAddSupplier,
            testTag = "quick_add_supplier",
            modifier = Modifier.weight(1f),
          )
          QuickActionTile(
            icon = Icons.Rounded.Payments,
            label = "Pay Due",
            accent = KroyKhataTokens.semantic.success,
            onClick = onAddPayment,
            testTag = "quick_add_payment",
            modifier = Modifier.weight(1f),
          )
          QuickActionTile(
            icon = Icons.Rounded.CloudUpload,
            label = "Backup",
            accent = KroyKhataTokens.semantic.warning,
            onClick = onOpenBackup,
            testTag = "quick_open_backup",
            modifier = Modifier.weight(1f),
          )
        }
      }

      // Monthly Purchasing Trend Chart
      if (state.orders.isNotEmpty()) {
        item {
          Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, KroyKhataTokens.semantic.border),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.padding(16.dp)) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.TrendingUp,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(18.dp),
                )
                Text(
                  text = "6-Month Purchase Activity",
                  style = MaterialTheme.typography.titleSmall,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
              Spacer(modifier = Modifier.height(14.dp))
              MonthlySpendChart(points = metrics.monthlySpend, currencySymbol = currency)
            }
          }
        }
      }

      // Top Due Companies
      val dueSuppliers = state.supplierSummaries.filter { it.totalDue > 0.0 }.take(3)
      if (dueSuppliers.isNotEmpty()) {
        item {
          SectionHeader(
            title = "Top Due Companies",
            actionLabel = "See All",
            onAction = onViewSuppliers,
          )
        }
        items(dueSuppliers, key = { "due_${it.supplier.id}" }) { summary ->
          Surface(
            onClick = onViewSuppliers,
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, KroyKhataTokens.semantic.border),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = summary.supplier.name,
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text = "${summary.supplier.category} • ${summary.orderCount} orders",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Column(horizontalAlignment = Alignment.End) {
                Text(
                  text = formatCurrency(summary.totalDue, currency),
                  style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMono),
                  color = KroyKhataTokens.semantic.danger,
                )
                Text(
                  text = "Due",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }
      }

      // Recent Purchase Orders
      item {
        SectionHeader(
          title = "Recent Purchases",
          actionLabel = if (state.orders.isNotEmpty()) "All Orders" else null,
          onAction = if (state.orders.isNotEmpty()) onViewOrders else null,
        )
      }

      if (state.orders.isEmpty()) {
        item {
          EmptyStateCard(
            icon = Icons.Rounded.ReceiptLong,
            title = "Your purchase khata is ready",
            subtitle = if (state.suppliers.isEmpty()) {
              "Start by adding a company you buy goods from, then record your first order."
            } else {
              "Record your first purchase invoice to track stock spend and company dues."
            },
            actionLabel = if (state.suppliers.isEmpty()) "Add First Company" else "Add First Order",
            onAction = if (state.suppliers.isEmpty()) onAddSupplier else onAddOrder,
          )
        }
      } else {
        items(state.orders.take(5), key = { it.id }) { order ->
          Surface(
            onClick = { onQuickPayOrder(order) },
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, KroyKhataTokens.semantic.border),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Text(
                    text = order.supplierName,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                  )
                  OrderStatusBadge(order.status)
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                  text = order.itemSummary,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text = "${order.invoiceNo} • ${formatShortDate(order.orderDateMillis)}",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Column(
                horizontalAlignment = Alignment.End,
                modifier = Modifier.padding(start = 12.dp),
              ) {
                Text(
                  text = formatCurrency(order.totalAmount, currency),
                  style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMono),
                  color = MaterialTheme.colorScheme.onSurface,
                )
                if (order.dueAmount > 0.0) {
                  Text(
                    text = "Due ${formatCurrency(order.dueAmount, currency)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = KroyKhataTokens.semantic.danger,
                  )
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

@Composable
private fun QuickActionTile(
  icon: ImageVector,
  label: String,
  accent: Color,
  onClick: () -> Unit,
  testTag: String,
  modifier: Modifier = Modifier,
) {
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, KroyKhataTokens.semantic.border),
    modifier = modifier.testTag(testTag),
  ) {
    Column(
      modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Surface(
        shape = RoundedCornerShape(10.dp),
        color = accent.copy(alpha = 0.14f),
        modifier = Modifier.size(36.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = icon,
            contentDescription = label,
            tint = accent,
            modifier = Modifier.size(20.dp),
          )
        }
      }
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}
