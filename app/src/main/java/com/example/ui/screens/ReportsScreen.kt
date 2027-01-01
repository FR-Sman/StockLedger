package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import com.example.data.local.formatDateShort
import com.example.data.local.formatMoney
import com.example.data.local.formatNumber
import com.example.ui.CompanySummaryRow
import com.example.ui.DateRangePreset
import com.example.ui.ItemRateHistory
import com.example.ui.ReportAggregate
import com.example.ui.ReportSubTab
import com.example.ui.StockLedgerUiState
import com.example.ui.components.EmptyLedgerCard
import com.example.ui.components.LedgerDatePickerDialog
import com.example.ui.components.MiniStat
import com.example.ui.theme.AmberBar
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.LedgerTokens

@Composable
fun ReportsScreen(
  state: StockLedgerUiState,
  onSelectDatePreset: (DateRangePreset) -> Unit,
  onSetCustomDateRange: (Long?, Long?) -> Unit,
  onSelectSubTab: (ReportSubTab) -> Unit,
  onJumpToSupplier: (String) -> Unit,
  onToggleRateExpand: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = LedgerTokens.colors
  val symbol = state.preferences.currencySymbol
  val agg = state.reportAggregate
  var showFromPicker by remember { mutableStateOf(false) }
  var showToPicker by remember { mutableStateOf(false) }

  if (showFromPicker) {
    LedgerDatePickerDialog(
      initialDateMillis = state.customFromMillis ?: System.currentTimeMillis(),
      onDateSelected = { onSetCustomDateRange(it, state.customToMillis) },
      onDismiss = { showFromPicker = false },
    )
  }
  if (showToPicker) {
    LedgerDatePickerDialog(
      initialDateMillis = state.customToMillis ?: System.currentTimeMillis(),
      onDateSelected = { onSetCustomDateRange(state.customFromMillis, it) },
      onDismiss = { showToPicker = false },
    )
  }

  Column(modifier = modifier.fillMaxSize()) {
    // Clean underlined Material TabRow
    TabRow(
      selectedTabIndex = state.reportSubTab.ordinal,
      containerColor = MaterialTheme.colorScheme.surface,
    ) {
      ReportSubTab.entries.forEach { tab ->
        Tab(
          selected = state.reportSubTab == tab,
          onClick = { onSelectSubTab(tab) },
          text = { Text(tab.label, fontWeight = FontWeight.SemiBold) },
          modifier = Modifier.testTag("report_tab_${tab.name.lowercase()}"),
        )
      }
    }

    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      item(key = "date_pills") {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          DateRangePreset.entries.forEach { preset ->
            val active = state.datePreset == preset
            val shortLabel = when (preset) {
              DateRangePreset.ALL -> "All"
              DateRangePreset.DAY_1 -> "1D"
              DateRangePreset.DAY_7 -> "7D"
              DateRangePreset.DAY_30 -> "30D"
              DateRangePreset.YEAR_1 -> "1Y"
              DateRangePreset.CUSTOM -> "Custom"
            }
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
              border = BorderStroke(1.dp, if (active) MaterialTheme.colorScheme.primary else colors.borderSubtle),
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .clickable { onSelectDatePreset(preset) }
                .testTag("report_range_${preset.name.lowercase()}"),
            ) {
              Text(
                text = shortLabel,
                fontFamily = JetBrainsMono,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
              )
            }
          }
        }
      }

      if (state.datePreset == DateRangePreset.CUSTOM) {
        item(key = "custom_dates") {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { showFromPicker = true }, shape = RoundedCornerShape(8.dp), modifier = Modifier.weight(1f)) {
              Icon(Icons.Outlined.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(6.dp))
              Text(state.customFromMillis?.let(::formatDateShort) ?: "From", maxLines = 1)
            }
            OutlinedButton(onClick = { showToPicker = true }, shape = RoundedCornerShape(8.dp), modifier = Modifier.weight(1f)) {
              Icon(Icons.Outlined.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(6.dp))
              Text(state.customToMillis?.let(::formatDateShort) ?: "To", maxLines = 1)
            }
          }
        }
      }

      if (agg.entryCount == 0) {
        item(key = "empty") { EmptyLedgerCard(title = "No records") }
      } else {
        when (state.reportSubTab) {
          ReportSubTab.OVERVIEW -> item(key = "overview") { OverviewSection(agg, symbol) }
          ReportSubTab.COMPANIES -> items(agg.companyRows, key = { it.supplier }) { company ->
            CompanyRowCard(company, symbol) { onJumpToSupplier(company.supplier) }
          }
          ReportSubTab.RATES -> {
            if (agg.rateHistories.isEmpty()) {
              item(key = "no_rates") { EmptyLedgerCard(title = "No rates") }
            } else {
              items(agg.rateHistories, key = { it.itemName }) { history ->
                RateCard(
                  history = history,
                  currencySymbol = symbol,
                  isExpanded = state.expandedRateItem == history.itemName,
                  onToggle = { onToggleRateExpand(history.itemName) },
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun OverviewSection(agg: ReportAggregate, currencySymbol: String) {
  val colors = LedgerTokens.colors
  val gross = (agg.goodsTotal + agg.expensesTotal).coerceAtLeast(1.0)
  val goodsRatio = (agg.goodsTotal / gross).toFloat().coerceIn(0f, 1f)

  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Surface(
      shape = RoundedCornerShape(12.dp),
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, colors.borderSubtle),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = formatMoney(agg.netTotal, currencySymbol),
            fontFamily = JetBrainsMono,
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            color = colors.moneyText,
          )
          Text(
            text = "${agg.entryCount} entries",
            fontFamily = JetBrainsMono,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .height(10.dp)
            .clip(RoundedCornerShape(99.dp))
            .background(colors.chipBg),
        ) {
          if (goodsRatio > 0f) {
            Box(modifier = Modifier.fillMaxHeight().weight(goodsRatio.coerceAtLeast(0.01f)).background(MaterialTheme.colorScheme.primary))
          }
          if (goodsRatio < 1f) {
            Box(modifier = Modifier.fillMaxHeight().weight((1f - goodsRatio).coerceAtLeast(0.01f)).background(AmberBar))
          }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
          MiniStat("Items", formatMoney(agg.goodsTotal, currencySymbol), Modifier.weight(1f))
          MiniStat("Expenses", formatMoney(agg.expensesTotal, currencySymbol), Modifier.weight(1f), valueColor = colors.amberText)
          MiniStat(
            "Discount",
            if (agg.discountTotal > 0.0) "−${formatMoney(agg.discountTotal, currencySymbol)}" else formatMoney(0.0, currencySymbol),
            Modifier.weight(1f),
            valueColor = if (agg.discountTotal > 0.0) colors.discountText else MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }

    if (agg.itemRows.isNotEmpty()) {
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, colors.borderSubtle),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text("ITEMS", fontFamily = JetBrainsMono, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
          agg.itemRows.forEachIndexed { idx, row ->
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
              Column(modifier = Modifier.weight(1f)) {
                Text(row.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                Text(
                  text = "${formatNumber(row.totalQty)} × ${formatMoney(row.avgRate, currencySymbol)}",
                  fontFamily = JetBrainsMono,
                  fontSize = 11.sp,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Text(formatMoney(row.totalAmount, currencySymbol), fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
            if (idx < agg.itemRows.lastIndex) HorizontalDivider(color = colors.borderSubtle)
          }
        }
      }
    }

    if (agg.expenseRows.isNotEmpty()) {
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, colors.borderSubtle),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text("EXPENSES", fontFamily = JetBrainsMono, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
          agg.expenseRows.forEachIndexed { idx, row ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Text(row.name, style = MaterialTheme.typography.bodyMedium)
              Text(formatMoney(row.totalAmount, currencySymbol), fontFamily = JetBrainsMono, fontWeight = FontWeight.SemiBold, color = colors.amberText)
            }
            if (idx < agg.expenseRows.lastIndex) HorizontalDivider(color = colors.borderSubtle)
          }
        }
      }
    }
  }
}

@Composable
private fun CompanyRowCard(
  company: CompanySummaryRow,
  currencySymbol: String,
  onJump: () -> Unit,
) {
  val colors = LedgerTokens.colors
  Surface(
    shape = RoundedCornerShape(10.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, colors.borderSubtle),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(company.supplier, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
          Text(
            text = "${company.entryCount} • ${formatDateShort(company.lastDateMillis)}",
            fontFamily = JetBrainsMono,
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Text(formatMoney(company.netTotal, currencySymbol), fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = colors.moneyText)
      }
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        MiniStat("Items", formatMoney(company.goodsTotal, currencySymbol), Modifier.weight(1f))
        MiniStat("Expenses", formatMoney(company.expensesTotal, currencySymbol), Modifier.weight(1f))
        MiniStat("Discount", formatMoney(company.discountTotal, currencySymbol), Modifier.weight(1f), valueColor = colors.discountText)
      }
      OutlinedButton(onClick = onJump, shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
        Text("View Entries")
        Spacer(Modifier.width(6.dp))
        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
      }
    }
  }
}

@Composable
private fun RateCard(
  history: ItemRateHistory,
  currencySymbol: String,
  isExpanded: Boolean,
  onToggle: () -> Unit,
) {
  val colors = LedgerTokens.colors
  Surface(
    shape = RoundedCornerShape(10.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, if (isExpanded) colors.accentBorder else colors.borderSubtle),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .clickable(onClick = onToggle)
          .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(history.itemName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
          Icon(
            if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          RateCell("MIN", formatMoney(history.minRate, currencySymbol), colors.moneyBg, colors.moneyText, Modifier.weight(1f))
          RateCell("MAX", formatMoney(history.maxRate, currencySymbol), colors.amberBg, colors.amberText, Modifier.weight(1f))
          RateCell("AVG", formatMoney(history.avgRate, currencySymbol), colors.chipBg, MaterialTheme.colorScheme.onSurface, Modifier.weight(1f))
          RateCell("LAST", formatMoney(history.lastRate, currencySymbol), colors.accentSoft, colors.accentText, Modifier.weight(1f))
        }
      }
      AnimatedVisibility(visible = isExpanded) {
        Column(modifier = Modifier.padding(start = 12.dp, end = 12.dp, bottom = 10.dp)) {
          HorizontalDivider(color = colors.borderSubtle)
          history.logs.forEachIndexed { idx, log ->
            Row(
              modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text("${log.receiptCode} • ${log.supplier}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("${formatDateShort(log.dateMillis)} • ${formatNumber(log.qty)}", fontFamily = JetBrainsMono, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
              }
              Text(
                text = formatMoney(log.rate, currencySymbol),
                fontFamily = JetBrainsMono,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = if (log.rate == history.maxRate && history.minRate != history.maxRate) colors.amberText else MaterialTheme.colorScheme.onSurface,
              )
            }
            if (idx < history.logs.lastIndex) HorizontalDivider(color = colors.borderSubtle)
          }
        }
      }
    }
  }
}

@Composable
private fun RateCell(label: String, value: String, bg: Color, fg: Color, modifier: Modifier = Modifier) {
  Surface(shape = RoundedCornerShape(6.dp), color = bg, modifier = modifier) {
    Column(modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
      Text(label, fontFamily = JetBrainsMono, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = fg.copy(alpha = 0.8f))
      Text(value, fontFamily = JetBrainsMono, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = fg, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
  }
}
