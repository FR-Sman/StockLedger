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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.PaymentEntity
import com.example.data.local.PaymentMethod
import com.example.ui.MainUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.formatCurrency
import com.example.ui.components.formatShortDate
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.KroyKhataTokens

@Composable
fun PaymentsScreen(
  state: MainUiState,
  methodFilter: String,
  onMethodFilterChange: (String) -> Unit,
  onAddPayment: () -> Unit,
  onDeletePayment: (PaymentEntity) -> Unit,
) {
  val currency = state.preferences.currencySymbol
  val filtered = remember(state.payments, methodFilter) {
    if (methodFilter == "ALL") state.payments
    else state.payments.filter { it.method == methodFilter }
  }
  val totalShown = remember(filtered) { filtered.sumOf { it.amount } }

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
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = KroyKhataTokens.semantic.successContainer,
          border = BorderStroke(1.dp, KroyKhataTokens.semantic.success.copy(alpha = 0.35f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column {
              Text(
                text = "Total Paid (${filtered.size})",
                style = MaterialTheme.typography.labelMedium,
                color = KroyKhataTokens.semantic.success,
              )
              Text(
                text = formatCurrency(totalShown, currency),
                style = MaterialTheme.typography.headlineSmall.copy(fontFamily = JetBrainsMono),
                color = KroyKhataTokens.semantic.success,
              )
            }
            Icon(
              imageVector = Icons.Rounded.AccountBalance,
              contentDescription = null,
              tint = KroyKhataTokens.semantic.success,
              modifier = Modifier.size(30.dp),
            )
          }
        }

        Row(
          modifier = Modifier.horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          FilterChip(
            selected = methodFilter == "ALL",
            onClick = { onMethodFilterChange("ALL") },
            label = { Text("All") },
          )
          PaymentMethod.entries.forEach { method ->
            FilterChip(
              selected = methodFilter == method.name,
              onClick = { onMethodFilterChange(method.name) },
              label = { Text(method.label) },
            )
          }
        }
      }

      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        if (filtered.isEmpty()) {
          item {
            EmptyStateCard(
              icon = Icons.Rounded.Payments,
              title = "No payments logged yet",
              subtitle = "Record Cash, bKash, Nagad, Bank, or Cheque payments to automatically reduce supplier dues.",
              actionLabel = "Record Payment",
              onAction = onAddPayment,
            )
          }
        } else {
          items(filtered, key = { it.id }) { payment ->
            val method = PaymentMethod.fromRaw(payment.method)
            Surface(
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
                      text = payment.supplierName,
                      style = MaterialTheme.typography.titleMedium,
                      color = MaterialTheme.colorScheme.onSurface,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                      modifier = Modifier.weight(1f, fill = false),
                    )
                    Surface(
                      shape = CircleShape,
                      color = KroyKhataTokens.semantic.infoContainer,
                    ) {
                      Text(
                        text = method.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = KroyKhataTokens.semantic.info,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                      )
                    }
                  }
                  Spacer(modifier = Modifier.height(3.dp))
                  Text(
                    text = buildString {
                      append(formatShortDate(payment.paymentDateMillis))
                      if (payment.reference.isNotBlank()) append(" • Ref: ${payment.reference}")
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                  if (payment.notes.isNotBlank()) {
                    Text(
                      text = payment.notes,
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Text(
                    text = formatCurrency(payment.amount, currency),
                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMono),
                    color = KroyKhataTokens.semantic.success,
                  )
                  IconButton(onClick = { onDeletePayment(payment) }) {
                    Icon(
                      imageVector = Icons.Rounded.DeleteOutline,
                      contentDescription = "Delete payment",
                      tint = KroyKhataTokens.semantic.danger,
                      modifier = Modifier.size(20.dp),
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
}
