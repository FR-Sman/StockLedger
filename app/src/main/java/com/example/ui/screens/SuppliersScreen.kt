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
import androidx.compose.material.icons.rounded.AddShoppingCart
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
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
import com.example.data.local.SupplierEntity
import com.example.ui.MainUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.formatCurrency
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.KroyKhataTokens

@Composable
fun SuppliersScreen(
  state: MainUiState,
  searchQuery: String,
  selectedCategory: String,
  onSearchChange: (String) -> Unit,
  onCategoryChange: (String) -> Unit,
  onAddSupplier: () -> Unit,
  onEditSupplier: (SupplierEntity) -> Unit,
  onDeleteSupplier: (SupplierEntity) -> Unit,
  onNewOrderFor: (SupplierEntity) -> Unit,
  onRecordPaymentFor: (SupplierEntity) -> Unit,
) {
  val currency = state.preferences.currencySymbol
  val categories = remember(state.suppliers) {
    listOf("All") + state.suppliers.map { it.category }.distinct().sorted()
  }
  val filtered = remember(state.supplierSummaries, searchQuery, selectedCategory) {
    state.supplierSummaries.filter { summary ->
      val catOk = selectedCategory == "All" || summary.supplier.category == selectedCategory
      val q = searchQuery.trim().lowercase()
      val queryOk = q.isEmpty() ||
        summary.supplier.name.lowercase().contains(q) ||
        summary.supplier.phone.lowercase().contains(q) ||
        summary.supplier.address.lowercase().contains(q)
      catOk && queryOk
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
          leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Search companies") },
          placeholder = { Text("Search company, phone, market...") },
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth(),
        )
        if (categories.size > 1) {
          Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            categories.forEach { cat ->
              FilterChip(
                selected = selectedCategory == cat,
                onClick = { onCategoryChange(cat) },
                label = { Text(cat) },
              )
            }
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
              icon = Icons.Rounded.Business,
              title = if (state.suppliers.isEmpty()) "No companies added yet" else "No matching companies",
              subtitle = if (state.suppliers.isEmpty()) {
                "Add the wholesale companies or dealers you purchase goods from."
              } else {
                "Try clearing your search or selecting another category."
              },
              actionLabel = "Add Company",
              onAction = onAddSupplier,
            )
          }
        } else {
          items(filtered, key = { it.supplier.id }) { summary ->
            val supplier = summary.supplier
            Surface(
              shape = RoundedCornerShape(18.dp),
              color = MaterialTheme.colorScheme.surface,
              border = BorderStroke(1.dp, KroyKhataTokens.semantic.border),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(modifier = Modifier.padding(14.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  verticalAlignment = Alignment.Top,
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = supplier.name,
                      style = MaterialTheme.typography.titleMedium,
                      color = MaterialTheme.colorScheme.onSurface,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                      text = listOf(supplier.category, supplier.address)
                        .filter { it.isNotBlank() }
                        .joinToString(" • "),
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                    if (supplier.phone.isNotBlank()) {
                      Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(top = 2.dp),
                      ) {
                        Icon(
                          imageVector = Icons.Rounded.Phone,
                          contentDescription = null,
                          tint = KroyKhataTokens.semantic.info,
                          modifier = Modifier.size(13.dp),
                        )
                        Text(
                          text = supplier.phone,
                          style = MaterialTheme.typography.labelSmall,
                          color = KroyKhataTokens.semantic.info,
                        )
                      }
                    }
                  }
                  Row {
                    IconButton(onClick = { onEditSupplier(supplier) }) {
                      Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "Edit ${supplier.name}",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                      )
                    }
                    IconButton(onClick = { onDeleteSupplier(supplier) }) {
                      Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Delete ${supplier.name}",
                        tint = KroyKhataTokens.semantic.danger,
                        modifier = Modifier.size(20.dp),
                      )
                    }
                  }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Column {
                    Text("Bought", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                      text = formatCurrency(summary.totalPurchased, currency),
                      style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMono),
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                  }
                  Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Paid", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                      text = formatCurrency(summary.totalPaid, currency),
                      style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMono),
                      color = KroyKhataTokens.semantic.success,
                    )
                  }
                  Column(horizontalAlignment = Alignment.End) {
                    Text("Due", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                      text = formatCurrency(summary.totalDue, currency),
                      style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMono),
                      color = if (summary.totalDue > 0.0) KroyKhataTokens.semantic.danger else KroyKhataTokens.semantic.success,
                    )
                  }
                }

                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = KroyKhataTokens.semantic.border.copy(alpha = 0.6f))
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  OutlinedButton(
                    onClick = { onNewOrderFor(supplier) },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                  ) {
                    Icon(Icons.Rounded.AddShoppingCart, contentDescription = null, modifier = Modifier.size(16.dp))
                    Text("  Order", maxLines = 1)
                  }
                  OutlinedButton(
                    onClick = { onRecordPaymentFor(supplier) },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                  ) {
                    Icon(Icons.Rounded.Payments, contentDescription = null, modifier = Modifier.size(16.dp))
                    Text("  Pay", maxLines = 1)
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
