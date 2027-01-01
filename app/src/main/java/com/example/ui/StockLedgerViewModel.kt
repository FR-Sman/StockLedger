package com.example.ui

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.StockLedgerRepository
import com.example.data.local.DocumentsJsonBackupManager
import com.example.data.local.LedgerPreferences
import com.example.data.local.PreferencesManager
import com.example.data.local.PurchaseEntry
import com.example.data.local.SavedBackupFile
import com.example.data.local.StockLedgerDatabase
import java.util.Calendar
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class LedgerTab(val label: String) {
  LEDGER("Ledger"),
  REPORTS("Reports"),
  TRASH("Trash"),
  BACKUP("Backup"),
}

enum class SecondaryPage(val title: String) {
  NONE(""),
  SETTINGS("Settings"),
  FAQ("FAQ"),
  ABOUT("About"),
  POLICY("Terms & Policy"),
}

enum class DateRangePreset(val label: String) {
  ALL("All Time"),
  DAY_1("1 Day"),
  DAY_7("7 Days"),
  DAY_30("30 Days"),
  YEAR_1("1 Year"),
  CUSTOM("Custom"),
}

enum class ReportSubTab(val label: String) {
  OVERVIEW("Overview"),
  COMPANIES("Suppliers"),
  RATES("Rates"),
}

data class ItemSummaryRow(
  val name: String,
  val totalQty: Double,
  val totalAmount: Double,
  val avgRate: Double,
)

data class ExpenseSummaryRow(
  val name: String,
  val totalAmount: Double,
)

data class CompanySummaryRow(
  val supplier: String,
  val entryCount: Int,
  val totalQty: Double,
  val goodsTotal: Double,
  val expensesTotal: Double,
  val discountTotal: Double,
  val netTotal: Double,
  val lastDateMillis: Long,
)

data class RateLogEntry(
  val entryId: Long,
  val receiptCode: String,
  val supplier: String,
  val dateMillis: Long,
  val qty: Double,
  val rate: Double,
)

data class ItemRateHistory(
  val itemName: String,
  val minRate: Double,
  val maxRate: Double,
  val avgRate: Double,
  val lastRate: Double,
  val logs: List<RateLogEntry>,
)

data class ReportAggregate(
  val entryCount: Int = 0,
  val totalQty: Double = 0.0,
  val goodsTotal: Double = 0.0,
  val expensesTotal: Double = 0.0,
  val discountTotal: Double = 0.0,
  val netTotal: Double = 0.0,
  val itemRows: List<ItemSummaryRow> = emptyList(),
  val expenseRows: List<ExpenseSummaryRow> = emptyList(),
  val companyRows: List<CompanySummaryRow> = emptyList(),
  val rateHistories: List<ItemRateHistory> = emptyList(),
)

sealed interface LedgerUiEvent {
  data class Message(val text: String) : LedgerUiEvent
  data class LaunchShare(val intent: Intent) : LedgerUiEvent
}

data class StockLedgerUiState(
  val currentTab: LedgerTab = LedgerTab.LEDGER,
  val secondaryPage: SecondaryPage = SecondaryPage.NONE,
  val activeEntries: List<PurchaseEntry> = emptyList(),
  val trashedEntries: List<PurchaseEntry> = emptyList(),
  val preferences: LedgerPreferences = LedgerPreferences(),
  val searchQuery: String = "",
  val activeSupplierFilter: String? = null,
  val expandedEntryId: Long? = null,
  val editingEntryId: Long? = null,
  val isSelectionMode: Boolean = false,
  val selectedLedgerIds: Set<Long> = emptySet(),
  val selectedTrashIds: Set<Long> = emptySet(),
  val datePreset: DateRangePreset = DateRangePreset.ALL,
  val customFromMillis: Long? = null,
  val customToMillis: Long? = null,
  val reportSubTab: ReportSubTab = ReportSubTab.OVERVIEW,
  val expandedRateItem: String? = null,
  val savedBackups: List<SavedBackupFile> = emptyList(),
  val backupFolderPath: String = "Documents/StockLedger/",
  val isBackupBusy: Boolean = false,
) {
  val supplierSuggestions: List<String>
    get() = activeEntries
      .map { it.supplier.trim() }
      .filter { it.isNotEmpty() }
      .distinctBy { it.lowercase() }
      .sorted()

  val filteredLedgerEntries: List<PurchaseEntry>
    get() {
      val q = searchQuery.trim().lowercase()
      return activeEntries.filter { entry ->
        val matchesSupplier = activeSupplierFilter == null ||
          entry.supplier.trim().equals(activeSupplierFilter.trim(), ignoreCase = true)
        if (!matchesSupplier) return@filter false
        if (q.isEmpty()) return@filter true
        entry.supplier.lowercase().contains(q) ||
          entry.receiptCode.lowercase().contains(q) ||
          entry.number.toString().contains(q) ||
          entry.formattedDate.lowercase().contains(q) ||
          entry.items.any { it.name.lowercase().contains(q) } ||
          entry.expenses.any { it.name.lowercase().contains(q) } ||
          entry.stats.finalTotal.toLong().toString().contains(q)
      }
    }

  val heroGoodsTotal: Double get() = activeEntries.sumOf { it.stats.itemsTotal }
  val heroExpenseTotal: Double get() = activeEntries.sumOf { it.stats.totalExpenses }
  val heroDiscountTotal: Double get() = activeEntries.sumOf { it.stats.discount }
  val heroNetTotal: Double get() = activeEntries.sumOf { it.stats.finalTotal }

  val reportEntries: List<PurchaseEntry>
    get() {
      val now = System.currentTimeMillis()
      val dayMs = 86_400_000L
      val startOfToday = startOfDayMillis(now)
      return when (datePreset) {
        DateRangePreset.ALL -> activeEntries
        DateRangePreset.DAY_1 -> activeEntries.filter { it.dateMillis >= startOfToday }
        DateRangePreset.DAY_7 -> activeEntries.filter { it.dateMillis >= startOfToday - 6L * dayMs }
        DateRangePreset.DAY_30 -> activeEntries.filter { it.dateMillis >= startOfToday - 29L * dayMs }
        DateRangePreset.YEAR_1 -> activeEntries.filter { it.dateMillis >= startOfToday - 364L * dayMs }
        DateRangePreset.CUSTOM -> {
          val from = customFromMillis?.let(::startOfDayMillis)
          val to = customToMillis?.let { endOfDayMillis(it) }
          activeEntries.filter { entry ->
            val okFrom = from == null || entry.dateMillis >= from
            val okTo = to == null || entry.dateMillis <= to
            okFrom && okTo
          }
        }
      }
    }

  val reportAggregate: ReportAggregate
    get() = computeReportAggregate(reportEntries)
}

private fun startOfDayMillis(millis: Long): Long {
  val cal = Calendar.getInstance().apply {
    timeInMillis = millis
    set(Calendar.HOUR_OF_DAY, 0)
    set(Calendar.MINUTE, 0)
    set(Calendar.SECOND, 0)
    set(Calendar.MILLISECOND, 0)
  }
  return cal.timeInMillis
}

private fun endOfDayMillis(millis: Long): Long {
  val cal = Calendar.getInstance().apply {
    timeInMillis = millis
    set(Calendar.HOUR_OF_DAY, 23)
    set(Calendar.MINUTE, 59)
    set(Calendar.SECOND, 59)
    set(Calendar.MILLISECOND, 999)
  }
  return cal.timeInMillis
}

private fun computeReportAggregate(entries: List<PurchaseEntry>): ReportAggregate {
  if (entries.isEmpty()) return ReportAggregate()
  var totalQty = 0.0
  var goodsTotal = 0.0
  var expensesTotal = 0.0
  var discountTotal = 0.0
  val itemMap = linkedMapOf<String, Pair<Double, Double>>() // name -> (qty, total)
  val itemLabelMap = mutableMapOf<String, String>()
  val expenseMap = linkedMapOf<String, Double>()
  val expenseLabelMap = mutableMapOf<String, String>()
  val companyMap = linkedMapOf<String, MutableList<PurchaseEntry>>()
  val rateMap = linkedMapOf<String, MutableList<RateLogEntry>>()

  entries.forEach { entry ->
    val st = entry.stats
    totalQty += st.totalQty
    goodsTotal += st.itemsTotal
    expensesTotal += st.totalExpenses
    discountTotal += st.discount

    val supplierKey = entry.supplier.trim().ifEmpty { "Unknown / অজানা কোম্পানি" }
    companyMap.getOrPut(supplierKey) { mutableListOf() }.add(entry)

    entry.items.forEach { item ->
      val rawName = item.name.trim()
      if (rawName.isEmpty()) return@forEach
      val key = rawName.lowercase()
      itemLabelMap.putIfAbsent(key, rawName)
      val qty = item.amount ?: 0.0
      val rate = item.price ?: 0.0
      val prev = itemMap[key] ?: (0.0 to 0.0)
      itemMap[key] = (prev.first + qty) to (prev.second + item.total)
      if (rate > 0.0) {
        rateMap.getOrPut(key) { mutableListOf() }.add(
          RateLogEntry(
            entryId = entry.id,
            receiptCode = entry.receiptCode,
            supplier = supplierKey,
            dateMillis = entry.dateMillis,
            qty = qty,
            rate = rate,
          ),
        )
      }
    }

    entry.expenses.forEach { exp ->
      val rawName = exp.name.trim()
      val price = exp.price ?: 0.0
      if (rawName.isEmpty() || price <= 0.0) return@forEach
      val key = rawName.lowercase()
      expenseLabelMap.putIfAbsent(key, rawName)
      expenseMap[key] = (expenseMap[key] ?: 0.0) + price
    }
  }

  val itemRows = itemMap.map { (key, pair) ->
    val avg = if (pair.first > 0.0) pair.second / pair.first else 0.0
    ItemSummaryRow(
      name = itemLabelMap[key] ?: key,
      totalQty = pair.first,
      totalAmount = pair.second,
      avgRate = avg,
    )
  }.filter { it.totalQty > 0.0 || it.totalAmount > 0.0 }
    .sortedByDescending { it.totalAmount }

  val expenseRows = expenseMap.map { (key, total) ->
    ExpenseSummaryRow(name = expenseLabelMap[key] ?: key, totalAmount = total)
  }.sortedByDescending { it.totalAmount }

  val companyRows = companyMap.map { (supplier, list) ->
    CompanySummaryRow(
      supplier = supplier,
      entryCount = list.size,
      totalQty = list.sumOf { it.stats.totalQty },
      goodsTotal = list.sumOf { it.stats.itemsTotal },
      expensesTotal = list.sumOf { it.stats.totalExpenses },
      discountTotal = list.sumOf { it.stats.discount },
      netTotal = list.sumOf { it.stats.finalTotal },
      lastDateMillis = list.maxOfOrNull { it.dateMillis } ?: 0L,
    )
  }.sortedByDescending { it.netTotal }

  val rateHistories = rateMap.map { (key, logs) ->
    val sortedLogs = logs.sortedByDescending { it.dateMillis }
    val rates = sortedLogs.map { it.rate }
    val qtyWithRate = sortedLogs.filter { it.qty > 0.0 }.sumOf { it.qty }
    val weightedAvg = if (qtyWithRate > 0.0) {
      sortedLogs.filter { it.qty > 0.0 }.sumOf { it.qty * it.rate } / qtyWithRate
    } else if (rates.isNotEmpty()) {
      rates.average()
    } else {
      0.0
    }
    ItemRateHistory(
      itemName = itemLabelMap[key] ?: key,
      minRate = rates.minOrNull() ?: 0.0,
      maxRate = rates.maxOrNull() ?: 0.0,
      avgRate = weightedAvg,
      lastRate = sortedLogs.firstOrNull()?.rate ?: 0.0,
      logs = sortedLogs,
    )
  }.sortedBy { it.itemName.lowercase() }

  return ReportAggregate(
    entryCount = entries.size,
    totalQty = totalQty,
    goodsTotal = goodsTotal,
    expensesTotal = expensesTotal,
    discountTotal = discountTotal,
    netTotal = goodsTotal + expensesTotal - discountTotal,
    itemRows = itemRows,
    expenseRows = expenseRows,
    companyRows = companyRows,
    rateHistories = rateHistories,
  )
}

class StockLedgerViewModel(application: Application) : AndroidViewModel(application) {
  private val repository = StockLedgerRepository(
    dao = StockLedgerDatabase.getInstance(application).purchaseEntryDao(),
    backupManager = DocumentsJsonBackupManager(application),
    preferencesManager = PreferencesManager(application),
  )

  private val _uiState = MutableStateFlow(
    StockLedgerUiState(backupFolderPath = repository.backupFolderDisplayPath()),
  )
  val uiState: StateFlow<StockLedgerUiState> = _uiState.asStateFlow()

  private val _events = MutableSharedFlow<LedgerUiEvent>()
  val events: SharedFlow<LedgerUiEvent> = _events.asSharedFlow()

  init {
    viewModelScope.launch {
      combine(
        repository.activeEntriesFlow,
        repository.trashedEntriesFlow,
        repository.preferencesFlow,
      ) { active, trashed, prefs ->
        Triple(active, trashed, prefs)
      }.collect { (active, trashed, prefs) ->
        _uiState.update { current ->
          current.copy(
            activeEntries = active,
            trashedEntries = trashed,
            preferences = prefs,
            selectedLedgerIds = current.selectedLedgerIds.intersect(active.map { it.id }.toSet()),
            selectedTrashIds = current.selectedTrashIds.intersect(trashed.map { it.id }.toSet()),
            expandedEntryId = current.expandedEntryId?.takeIf { id -> active.any { it.id == id } },
            editingEntryId = current.editingEntryId?.takeIf { id -> active.any { it.id == id } },
          )
        }
      }
    }
    refreshSavedBackups()
  }

  fun selectTab(tab: LedgerTab) {
    _uiState.update {
      it.copy(
        currentTab = tab,
        secondaryPage = SecondaryPage.NONE,
        isSelectionMode = false,
        selectedLedgerIds = emptySet(),
        selectedTrashIds = emptySet(),
      )
    }
    if (tab == LedgerTab.BACKUP) {
      refreshSavedBackups()
    }
  }

  fun openSecondaryPage(page: SecondaryPage) {
    _uiState.update {
      it.copy(
        secondaryPage = page,
        isSelectionMode = false,
        selectedLedgerIds = emptySet(),
        selectedTrashIds = emptySet(),
      )
    }
  }

  fun closeSecondaryPage() {
    _uiState.update { it.copy(secondaryPage = SecondaryPage.NONE) }
  }

  fun updateSearchQuery(query: String) {
    _uiState.update { it.copy(searchQuery = query) }
  }

  fun filterBySupplier(supplier: String) {
    _uiState.update {
      it.copy(
        currentTab = LedgerTab.LEDGER,
        activeSupplierFilter = supplier,
        searchQuery = "",
      )
    }
  }

  fun clearSupplierFilter() {
    _uiState.update { it.copy(activeSupplierFilter = null) }
  }

  fun toggleExpandEntry(entryId: Long) {
    _uiState.update { state ->
      if (state.isSelectionMode) {
        val next = if (entryId in state.selectedLedgerIds) {
          state.selectedLedgerIds - entryId
        } else {
          state.selectedLedgerIds + entryId
        }
        state.copy(selectedLedgerIds = next)
      } else {
        val willCollapse = state.expandedEntryId == entryId
        state.copy(
          expandedEntryId = if (willCollapse) null else entryId,
          editingEntryId = if (willCollapse && state.editingEntryId == entryId) null else state.editingEntryId,
        )
      }
    }
  }

  fun startEditingEntry(entryId: Long) {
    _uiState.update { it.copy(expandedEntryId = entryId, editingEntryId = entryId) }
  }

  fun cancelEditingEntry() {
    _uiState.update { it.copy(editingEntryId = null) }
  }

  fun createNewEntry() {
    viewModelScope.launch {
      val hint = _uiState.value.activeSupplierFilter.orEmpty()
      val created = repository.createNewEntry(hint)
      _uiState.update {
        it.copy(
          currentTab = LedgerTab.LEDGER,
          expandedEntryId = created.id,
          editingEntryId = created.id,
          isSelectionMode = false,
          selectedLedgerIds = emptySet(),
        )
      }
    }
  }

  fun duplicateEntry(entry: PurchaseEntry) {
    viewModelScope.launch {
      val copied = repository.duplicateEntry(entry)
      _uiState.update {
        it.copy(expandedEntryId = copied.id, editingEntryId = copied.id)
      }
      _events.emit(LedgerUiEvent.Message("Copied as ${copied.receiptCode}"))
    }
  }

  fun saveEntry(entry: PurchaseEntry) {
    viewModelScope.launch {
      repository.saveEntry(entry)
      _uiState.update { it.copy(editingEntryId = null, expandedEntryId = entry.id) }
      refreshSavedBackups()
      _events.emit(LedgerUiEvent.Message("${entry.receiptCode} saved offline"))
    }
  }

  fun enterSelectionMode(initialId: Long? = null) {
    _uiState.update { state ->
      val next = if (initialId != null) state.selectedLedgerIds + initialId else state.selectedLedgerIds
      state.copy(isSelectionMode = true, selectedLedgerIds = next, editingEntryId = null)
    }
  }

  fun exitSelectionMode() {
    _uiState.update {
      it.copy(isSelectionMode = false, selectedLedgerIds = emptySet(), selectedTrashIds = emptySet())
    }
  }

  fun toggleSelectAllLedger() {
    _uiState.update { state ->
      val visibleIds = state.filteredLedgerEntries.map { it.id }.toSet()
      val allSelected = visibleIds.isNotEmpty() && visibleIds.all { it in state.selectedLedgerIds }
      state.copy(selectedLedgerIds = if (allSelected) emptySet() else visibleIds)
    }
  }

  fun moveEntryToTrash(entryId: Long) {
    viewModelScope.launch {
      repository.moveToTrash(listOf(entryId))
      _events.emit(LedgerUiEvent.Message("Moved to Trash"))
    }
  }

  fun moveSelectedToTrash() {
    val ids = _uiState.value.selectedLedgerIds
    if (ids.isEmpty()) return
    viewModelScope.launch {
      repository.moveToTrash(ids)
      exitSelectionMode()
      _events.emit(LedgerUiEvent.Message("Moved ${ids.size} entries to Trash"))
    }
  }

  fun toggleTrashSelection(entryId: Long) {
    _uiState.update { state ->
      val next = if (entryId in state.selectedTrashIds) {
        state.selectedTrashIds - entryId
      } else {
        state.selectedTrashIds + entryId
      }
      state.copy(selectedTrashIds = next)
    }
  }

  fun toggleSelectAllTrash() {
    _uiState.update { state ->
      val allIds = state.trashedEntries.map { it.id }.toSet()
      val allSelected = allIds.isNotEmpty() && allIds.all { it in state.selectedTrashIds }
      state.copy(selectedTrashIds = if (allSelected) emptySet() else allIds)
    }
  }

  fun restoreTrashEntries(ids: Collection<Long>) {
    if (ids.isEmpty()) return
    viewModelScope.launch {
      val count = repository.restoreFromTrash(ids)
      _uiState.update { it.copy(selectedTrashIds = emptySet()) }
      _events.emit(LedgerUiEvent.Message("Restored $count ${if (count == 1) "entry" else "entries"}"))
    }
  }

  fun deleteTrashPermanently(ids: Collection<Long>) {
    if (ids.isEmpty()) return
    viewModelScope.launch {
      repository.deletePermanently(ids)
      _uiState.update { it.copy(selectedTrashIds = emptySet()) }
      _events.emit(LedgerUiEvent.Message("Deleted permanently"))
    }
  }

  fun clearAllTrash() {
    viewModelScope.launch {
      repository.clearAllTrash()
      _uiState.update { it.copy(selectedTrashIds = emptySet()) }
      _events.emit(LedgerUiEvent.Message("Trash cleared"))
    }
  }

  fun selectDatePreset(preset: DateRangePreset) {
    _uiState.update { it.copy(datePreset = preset) }
  }

  fun setCustomDateRange(fromMillis: Long?, toMillis: Long?) {
    _uiState.update {
      it.copy(
        datePreset = DateRangePreset.CUSTOM,
        customFromMillis = fromMillis,
        customToMillis = toMillis,
      )
    }
  }

  fun selectReportSubTab(subTab: ReportSubTab) {
    _uiState.update { it.copy(reportSubTab = subTab) }
  }

  fun toggleRateItemExpand(itemName: String) {
    _uiState.update { state ->
      state.copy(expandedRateItem = if (state.expandedRateItem == itemName) null else itemName)
    }
  }

  fun refreshSavedBackups() {
    viewModelScope.launch {
      val files = repository.listSavedBackups()
      _uiState.update { it.copy(savedBackups = files) }
    }
  }

  fun saveManualJsonBackup(createTimestampedCopy: Boolean = true) {
    viewModelScope.launch {
      _uiState.update { it.copy(isBackupBusy = true) }
      val result = repository.saveJsonBackup(createTimestampedCopy)
      refreshSavedBackups()
      _uiState.update { it.copy(isBackupBusy = false) }
      result.onSuccess { saved ->
        val folderNote = if (saved.isPublicDocuments) "Documents/StockLedger/${saved.fileName}" else saved.fileName
        _events.emit(LedgerUiEvent.Message("Backup saved: $folderNote"))
      }.onFailure { err ->
        _events.emit(LedgerUiEvent.Message("Backup failed: ${err.message ?: "Storage error"}"))
      }
    }
  }

  fun importBackupFromUri(uri: Uri, replaceExisting: Boolean) {
    viewModelScope.launch {
      _uiState.update { it.copy(isBackupBusy = true) }
      val result = repository.importBackupFromUri(uri, replaceExisting)
      refreshSavedBackups()
      _uiState.update { it.copy(isBackupBusy = false) }
      result.onSuccess { count ->
        val modeLabel = if (replaceExisting) "Restored" else "Merged"
        _events.emit(LedgerUiEvent.Message("$modeLabel $count entries from JSON backup"))
      }.onFailure { err ->
        _events.emit(LedgerUiEvent.Message("Import failed: ${err.message ?: "Invalid JSON"}"))
      }
    }
  }

  fun exportCopyToUri(uri: Uri) {
    viewModelScope.launch {
      _uiState.update { it.copy(isBackupBusy = true) }
      val result = repository.exportCopyToUri(uri)
      _uiState.update { it.copy(isBackupBusy = false) }
      result.onSuccess {
        _events.emit(LedgerUiEvent.Message("JSON copy exported"))
      }.onFailure { err ->
        _events.emit(LedgerUiEvent.Message("Export failed: ${err.message ?: "Write error"}"))
      }
    }
  }

  fun shareLatestBackup() {
    viewModelScope.launch {
      _uiState.update { it.copy(isBackupBusy = true) }
      val result = repository.prepareShareIntent()
      _uiState.update { it.copy(isBackupBusy = false) }
      result.onSuccess { intent ->
        _events.emit(LedgerUiEvent.LaunchShare(Intent.createChooser(intent, "Share StockLedger JSON Backup")))
      }.onFailure { err ->
        _events.emit(LedgerUiEvent.Message("Share failed: ${err.message ?: "Error"}"))
      }
    }
  }

  fun setDarkTheme(enabled: Boolean) {
    viewModelScope.launch { repository.setDarkTheme(enabled) }
  }

  fun toggleDarkTheme() {
    setDarkTheme(!_uiState.value.preferences.darkTheme)
  }

  fun setAccentKey(key: String) {
    viewModelScope.launch { repository.setAccentKey(key) }
  }

  fun setCompactDensity(enabled: Boolean) {
    viewModelScope.launch { repository.setCompactDensity(enabled) }
  }

  fun setAutoJsonBackup(enabled: Boolean) {
    viewModelScope.launch {
      repository.setAutoJsonBackup(enabled)
      if (enabled) saveManualJsonBackup(createTimestampedCopy = false)
    }
  }

  fun setCurrencySymbol(symbol: String) {
    viewModelScope.launch { repository.setCurrencySymbol(symbol) }
  }

  fun setBusinessName(name: String) {
    viewModelScope.launch { repository.setBusinessName(name) }
  }
}
