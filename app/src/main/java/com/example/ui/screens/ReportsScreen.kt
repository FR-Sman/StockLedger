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
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 32.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    // Date filter pills
    item(key = "date_pills") {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        DateRangePreset.entries.forEach { preset ->
          val active = state.datePreset == preset
          Surface(
            shape = RoundedCornerShape(99.dp),
            color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, if (active) MaterialTheme.colorScheme.primary else colors.borderSubtle),
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .clickable { onSelectDatePreset(preset) }
              .testTag("report_range_${preset.name.lowercase()}"),
          ) {
            Text(
              text = preset.label,
              style = MaterialTheme.typography.labelMedium,
              color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
            )
          }
        }
      }
    }

    if (state.datePreset == DateRangePreset.CUSTOM) {
      item(key = "custom_dates") {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OutlinedButton(
            onClick = { showFromPicker = true },
            modifier = Modifier.weight(1f),
          ) {
            Icon(Icons.Outlined.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(state.customFromMillis?.let(::formatDateShort) ?: "From Date", maxLines = 1)
          }
          OutlinedButton(
            onClick = { showToPicker = true },
            modifier = Modifier.weight(1f),
          ) {
            Icon(Icons.Outlined.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(state.customToMillis?.let(::formatDateShort) ?: "To Date", maxLines = 1)
          }
        }
      }
    }

    // 3 sub-tabs: হিসাব / কোম্পানি / দরের ইতিহাস
    item(key = "subtabs") {
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = colors.mutedSurface,
        border = BorderStroke(1.dp, colors.borderSubtle),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(modifier = Modifier.padding(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
          ReportSubTab.entries.forEach { tab ->
            val active = state.reportSubTab == tab
            Surface(
              shape = RoundedCornerShape(9.dp),
              color = if (active) MaterialTheme.colorScheme.surface else Color.Transparent,
              border = if (active) BorderStroke(1.dp, colors.borderSubtle) else null,
              modifier = Modifier
                .weight(1f)
                .minimumInteractiveComponentSize()
                .clickable { onSelectSubTab(tab) }
                .testTag("report_tab_${tab.name.lowercase()}"),
            ) {
              Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
              ) {
                Text(
                  text = tab.label,
                  style = MaterialTheme.typography.labelLarge,
                  fontSize = 13.sp,
                  color = if (active) colors.accentText else MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }
        }
      }
    }

    if (agg.entryCount == 0) {
      item(key = "empty_report") {
        EmptyLedgerCard(
          title = "এই সময়ে কোনো হিসাব নেই",
          subtitle = "অন্য তারিখ নির্বাচন করুন অথবা ক্রয় খাতায় নতুন এন্ট্রি যোগ করুন।",
        )
      }
    } else {
      when (state.reportSubTab) {
        ReportSubTab.OVERVIEW -> {
          item(key = "overview_card") {
            OverviewReportSection(agg = agg, currencySymbol = symbol)
          }
        }
        ReportSubTab.COMPANIES -> {
          items(agg.companyRows, key = { it.supplier }) { company ->
            CompanyRollupCard(
              company = company,
              currencySymbol = symbol,
              onJump = { onJumpToSupplier(company.supplier) },
            )
          }
        }
        ReportSubTab.RATES -> {
          if (agg.rateHistories.isEmpty()) {
            item(key = "no_rates") {
              EmptyLedgerCard(
                title = "কোনো দরের ইতিহাস নেই",
                subtitle = "মালের QTY ও দর লিখে সেভ করলে এখানে সর্বনিম্ন, সর্বোচ্চ ও গড় দর দেখা যাবে।",
              )
            }
          } else {
            items(agg.rateHistories, key = { it.itemName }) { history ->
              RateHistoryCard(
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

@Composable
private fun OverviewReportSection(agg: ReportAggregate, currencySymbol: String) {
  val colors = LedgerTokens.colors
  val gross = (agg.goodsTotal + agg.expensesTotal).coerceAtLeast(1.0)
  val goodsRatio = (agg.goodsTotal / gross).toFloat().coerceIn(0f, 1f)

  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    Surface(
      shape = RoundedCornerShape(16.dp),
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, colors.borderSubtle),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column {
            Text("নিট সর্বমোট", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
              text = formatMoney(agg.netTotal, currencySymbol),
              fontFamily = JetBrainsMono,
              fontWeight = FontWeight.Bold,
              fontSize = 24.sp,
              color = colors.moneyText,
            )
          }
          Surface(shape = RoundedCornerShape(99.dp), color = colors.accentSoft) {
            Text(
              text = "${agg.entryCount} এন্ট্রি • QTY ${formatNumber(agg.totalQty)}",
              fontSize = 11.sp,
              fontWeight = FontWeight.SemiBold,
              color = colors.accentText,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            )
          }
        }

        // Stacked goods vs expense bar
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .height(14.dp)
              .clip(RoundedCornerShape(99.dp))
              .background(colors.chipBg),
          ) {
            if (goodsRatio > 0f) {
              Box(
                modifier = Modifier
                  .fillMaxHeight()
                  .weight(goodsRatio.coerceAtLeast(0.01f))
                  .background(MaterialTheme.colorScheme.primary),
              )
            }
            if (goodsRatio < 1f) {
              Box(
                modifier = Modifier
                  .fillMaxHeight()
                  .weight((1f - goodsRatio).coerceAtLeast(0.01f))
                  .background(AmberBar),
              )
            }
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            MiniStat("মালের মোট (${(goodsRatio * 100).toInt()}%)", formatMoney(agg.goodsTotal, currencySymbol), Modifier.weight(1f))
            MiniStat("অন্যান্য খরচ", formatMoney(agg.expensesTotal, currencySymbol), Modifier.weight(1f), valueColor = colors.amberText)
            MiniStat(
              "মোট ছাড়",
              if (agg.discountTotal > 0.0) "−${formatMoney(agg.discountTotal, currencySymbol)}" else formatMoney(0.0, currencySymbol),
              Modifier.weight(1f),
              valueColor = if (agg.discountTotal > 0.0) colors.discountText else MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }

    // Item summary table
    if (agg.itemRows.isNotEmpty()) {
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, colors.borderSubtle),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text("মালের সারাংশ", style = MaterialTheme.typography.titleMedium)
          agg.itemRows.forEachIndexed { idx, row ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(row.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                Text(
                  text = "QTY ${formatNumber(row.totalQty)} • গড় দর ${formatMoney(row.avgRate, currencySymbol)}",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Text(
                text = formatMoney(row.totalAmount, currencySymbol),
                fontFamily = JetBrainsMono,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
              )
            }
            if (idx < agg.itemRows.lastIndex) {
              Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(colors.borderSubtle))
            }
          }
        }
      }
    }

    // Expense breakdown
    if (agg.expenseRows.isNotEmpty()) {
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, colors.borderSubtle),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text("খরচের হিসাব", style = MaterialTheme.typography.titleMedium)
          agg.expenseRows.forEachIndexed { idx, row ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Text(row.name, style = MaterialTheme.typography.bodyMedium)
              Text(
                text = formatMoney(row.totalAmount, currencySymbol),
                fontFamily = JetBrainsMono,
                fontWeight = FontWeight.SemiBold,
                color = colors.amberText,
              )
            }
            if (idx < agg.expenseRows.lastIndex) {
              Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(colors.borderSubtle))
            }
          }
        }
      }
    }
  }
}

@Composable
private fun CompanyRollupCard(
  company: CompanySummaryRow,
  currencySymbol: String,
  onJump: () -> Unit,
) {
  val colors = LedgerTokens.colors
  Surface(
    shape = RoundedCornerShape(14.dp),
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
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = company.supplier,
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = "${company.entryCount} এন্ট্রি • শেষ তারিখ ${formatDateShort(company.lastDateMillis)}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Text(
          text = formatMoney(company.netTotal, currencySymbol),
          fontFamily = JetBrainsMono,
          fontWeight = FontWeight.Bold,
          fontSize = 15.sp,
          color = colors.moneyText,
        )
      }
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        MiniStat("মালের মোট", formatMoney(company.goodsTotal, currencySymbol), Modifier.weight(1f))
        MiniStat("খরচ", formatMoney(company.expensesTotal, currencySymbol), Modifier.weight(1f))
        MiniStat("ছাড়", formatMoney(company.discountTotal, currencySymbol), Modifier.weight(1f), valueColor = colors.discountText)
      }
      OutlinedButton(
        onClick = onJump,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text("এই কোম্পানির এন্ট্রি দেখুন")
        Spacer(Modifier.width(6.dp))
        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
      }
    }
  }
}

@Composable
private fun RateHistoryCard(
  history: ItemRateHistory,
  currencySymbol: String,
  isExpanded: Boolean,
  onToggle: () -> Unit,
) {
  val colors = LedgerTokens.colors
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, if (isExpanded) colors.accentBorder else colors.borderSubtle),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .clickable(onClick = onToggle)
          .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(history.itemName, style = MaterialTheme.typography.titleMedium)
            Text(
              text = "${history.logs.size} বার কেনা হয়েছে",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Icon(
            imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
            contentDescription = if (isExpanded) "Collapse rate logs" else "Expand rate logs",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          RatePillBox("Min", formatMoney(history.minRate, currencySymbol), colors.moneyBg, colors.moneyText, Modifier.weight(1f))
          RatePillBox("Max", formatMoney(history.maxRate, currencySymbol), colors.amberBg, colors.amberText, Modifier.weight(1f))
          RatePillBox("Avg", formatMoney(history.avgRate, currencySymbol), colors.chipBg, MaterialTheme.colorScheme.onSurface, Modifier.weight(1f))
          RatePillBox("Last", formatMoney(history.lastRate, currencySymbol), colors.accentSoft, colors.accentText, Modifier.weight(1f))
        }
      }

      AnimatedVisibility(visible = isExpanded) {
        Column(modifier = Modifier.padding(start = 14.dp, end = 14.dp, bottom = 12.dp)) {
          Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(colors.borderSubtle))
          Spacer(Modifier.height(8.dp))
          history.logs.forEachIndexed { idx, log ->
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 5.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "${log.receiptCode} • ${log.supplier}",
                  style = MaterialTheme.typography.bodyMedium,
                  fontWeight = FontWeight.Medium,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text = "${formatDateShort(log.dateMillis)} • QTY ${formatNumber(log.qty)}",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Text(
                text = formatMoney(log.rate, currencySymbol),
                fontFamily = JetBrainsMono,
                fontWeight = FontWeight.Bold,
                color = if (log.rate == history.maxRate && history.minRate != history.maxRate) colors.amberText else MaterialTheme.colorScheme.onSurface,
              )
            }
            if (idx < history.logs.lastIndex) {
              Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(colors.borderSubtle))
            }
          }
        }
      }
    }
  }
}

@Composable
private fun RatePillBox(
  label: String,
  value: String,
  bg: Color,
  fg: Color,
  modifier: Modifier = Modifier,
) {
  Surface(shape = RoundedCornerShape(8.dp), color = bg, modifier = modifier) {
    Column(
      modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(label, fontSize = 10.sp, color = fg.copy(alpha = 0.85f), fontWeight = FontWeight.SemiBold)
      Text(
        text = value,
        fontFamily = JetBrainsMono,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        color = fg,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}
