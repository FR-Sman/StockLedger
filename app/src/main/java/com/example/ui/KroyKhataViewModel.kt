package com.example.ui

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.KroyKhataRepository
import com.example.data.local.AppPreferences
import com.example.data.local.BackupLogEntity
import com.example.data.local.OrderStatus
import com.example.data.local.PaymentEntity
import com.example.data.local.PurchaseOrderEntity
import com.example.data.local.SupplierEntity
import com.example.data.local.SupplierSummary
import com.google.firebase.firestore.FirebaseFirestoreException
import java.io.File
import java.util.Calendar
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MonthlySpendPoint(
  val label: String,
  val amount: Double,
)

data class DashboardMetrics(
  val totalPurchased: Double = 0.0,
  val totalPaid: Double = 0.0,
  val totalDue: Double = 0.0,
  val supplierCount: Int = 0,
  val openOrderCount: Int = 0,
  val paymentCount: Int = 0,
  val paidRatio: Float = 0f,
  val monthlySpend: List<MonthlySpendPoint> = emptyList(),
)

data class MainUiState(
  val suppliers: List<SupplierEntity> = emptyList(),
  val supplierSummaries: List<SupplierSummary> = emptyList(),
  val orders: List<PurchaseOrderEntity> = emptyList(),
  val payments: List<PaymentEntity> = emptyList(),
  val backupLogs: List<BackupLogEntity> = emptyList(),
  val preferences: AppPreferences = AppPreferences(),
  val metrics: DashboardMetrics = DashboardMetrics(),
  val isBackupBusy: Boolean = false,
  val localBackupSizeKb: Long = 0L,
  val deviceLabel: String = "",
  val errorMessage: String? = null,
)

sealed interface UiEvent {
  data class ShowMessage(val message: String, val isError: Boolean = false) : UiEvent
  data class ShareBackup(val file: File) : UiEvent
}

class KroyKhataViewModel(
  private val repository: KroyKhataRepository,
  val currentUserId: String,
  val userDisplayName: String,
  val userEmail: String,
) : ViewModel() {

  private val _isBackupBusy = MutableStateFlow(false)
  private val _localSizeKb = MutableStateFlow(repository.localBackup.getLocalBackupSizeKb())
  private val _error = MutableStateFlow<String?>(null)
  private val _events = MutableSharedFlow<UiEvent>(extraBufferCapacity = 8)
  val events: SharedFlow<UiEvent> = _events.asSharedFlow()

  private val _supplierSearch = MutableStateFlow("")
  val supplierSearch: StateFlow<String> = _supplierSearch.asStateFlow()

  private val _selectedCategory = MutableStateFlow("All")
  val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

  private val _orderSearch = MutableStateFlow("")
  val orderSearch: StateFlow<String> = _orderSearch.asStateFlow()

  private val _orderStatusFilter = MutableStateFlow("ALL")
  val orderStatusFilter: StateFlow<String> = _orderStatusFilter.asStateFlow()

  private val _paymentMethodFilter = MutableStateFlow("ALL")
  val paymentMethodFilter: StateFlow<String> = _paymentMethodFilter.asStateFlow()

  val uiState: StateFlow<MainUiState> = combine(
    repository.suppliersFlow,
    repository.ordersFlow,
    repository.paymentsFlow,
    repository.backupLogsFlow,
    repository.prefsFlow,
  ) { suppliers, orders, payments, logs, prefs ->
    val summaries = suppliers.map { supplier ->
      val matchingOrders = orders.filter { it.supplierId == supplier.id }
      val purchased = matchingOrders.sumOf { it.totalAmount }
      val paid = matchingOrders.sumOf { it.paidAmount }
      SupplierSummary(
        supplier = supplier,
        orderCount = matchingOrders.size,
        totalPurchased = purchased,
        totalPaid = paid,
      )
    }.sortedByDescending { it.totalDue }

    val totalPurchased = orders.sumOf { it.totalAmount }
    val totalPaid = orders.sumOf { it.paidAmount }
    val totalDue = (totalPurchased - totalPaid).coerceAtLeast(0.0)
    val ratio = if (totalPurchased > 0.0) (totalPaid / totalPurchased).toFloat().coerceIn(0f, 1f) else 0f
    val openOrders = orders.count { OrderStatus.fromRaw(it.status) != OrderStatus.PAID }

    MainUiState(
      suppliers = suppliers,
      supplierSummaries = summaries,
      orders = orders,
      payments = payments,
      backupLogs = logs,
      preferences = prefs,
      metrics = DashboardMetrics(
        totalPurchased = totalPurchased,
        totalPaid = totalPaid,
        totalDue = totalDue,
        supplierCount = suppliers.size,
        openOrderCount = openOrders,
        paymentCount = payments.size,
        paidRatio = ratio,
        monthlySpend = buildMonthlyPoints(orders),
      ),
      isBackupBusy = _isBackupBusy.value,
      localBackupSizeKb = _localSizeKb.value,
      deviceLabel = repository.localBackup.deviceLabel(),
      errorMessage = _error.value,
    )
  }.combine(combine(_isBackupBusy, _localSizeKb, _error) { b, s, e -> Triple(b, s, e) }) { state, flags ->
    state.copy(
      isBackupBusy = flags.first,
      localBackupSizeKb = flags.second,
      errorMessage = flags.third,
    )
  }.catch { error ->
    val firestoreError = generateSequence(error) { it.cause }
      .filterIsInstance<FirebaseFirestoreException>()
      .firstOrNull()
    if (firestoreError == null && error is CancellationException) throw error
    val message = (firestoreError ?: error).localizedMessage ?: "Failed to load ledger data"
    _error.value = message
    emit(MainUiState(errorMessage = message, deviceLabel = repository.localBackup.deviceLabel()))
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5000L),
    initialValue = MainUiState(deviceLabel = repository.localBackup.deviceLabel()),
  )

  init {
    // Automatically pull cloud backup onto a fresh/empty phone upon sign-in
    viewModelScope.launch {
      if (currentUserId.isNotBlank()) {
        val restored = repository.autoRestoreIfEmpty()
        if (restored) {
          _localSizeKb.value = repository.localBackup.getLocalBackupSizeKb()
          _events.emit(UiEvent.ShowMessage("Restored your saved cloud backup onto this phone."))
        }
      }
    }
  }

  fun updateSupplierSearch(q: String) { _supplierSearch.value = q }
  fun updateSelectedCategory(cat: String) { _selectedCategory.value = cat }
  fun updateOrderSearch(q: String) { _orderSearch.value = q }
  fun updateOrderStatusFilter(status: String) { _orderStatusFilter.value = status }
  fun updatePaymentMethodFilter(method: String) { _paymentMethodFilter.value = method }
  fun clearError() { _error.value = null }

  fun suggestedBackupFileName(): String = repository.localBackup.suggestedBackupFileName()

  fun saveSupplier(
    existingId: String?,
    name: String,
    phone: String,
    address: String,
    category: String,
    notes: String,
    onDone: () -> Unit,
  ) {
    viewModelScope.launch {
      repository.saveSupplier(existingId, name, phone, address, category, notes)
        .onSuccess {
          _localSizeKb.value = repository.localBackup.getLocalBackupSizeKb()
          _events.emit(
            UiEvent.ShowMessage(if (existingId == null) "Company added & saved." else "Company updated."),
          )
          onDone()
        }
        .onFailure { err ->
          _events.emit(UiEvent.ShowMessage(err.message ?: "Could not save company.", isError = true))
        }
    }
  }

  fun deleteSupplier(supplier: SupplierEntity) {
    viewModelScope.launch {
      repository.deleteSupplier(supplier.id)
        .onSuccess {
          _localSizeKb.value = repository.localBackup.getLocalBackupSizeKb()
          _events.emit(UiEvent.ShowMessage("Removed ${supplier.name}."))
        }
        .onFailure { err ->
          _events.emit(UiEvent.ShowMessage(err.message ?: "Delete failed.", isError = true))
        }
    }
  }

  fun saveOrder(
    existingId: String?,
    supplier: SupplierEntity,
    invoiceNo: String,
    itemSummary: String,
    quantity: Long,
    totalAmount: Double,
    paidAmount: Double,
    orderDateMillis: Long,
    notes: String,
    onDone: () -> Unit,
  ) {
    viewModelScope.launch {
      repository.saveOrder(
        existingId = existingId,
        supplier = supplier,
        invoiceNo = invoiceNo,
        itemSummary = itemSummary,
        quantity = quantity,
        totalAmount = totalAmount,
        paidAmount = paidAmount,
        orderDateMillis = orderDateMillis,
        notes = notes,
      ).onSuccess {
        _localSizeKb.value = repository.localBackup.getLocalBackupSizeKb()
        _events.emit(
          UiEvent.ShowMessage(if (existingId == null) "Purchase order saved." else "Order updated."),
        )
        onDone()
      }.onFailure { err ->
        _events.emit(UiEvent.ShowMessage(err.message ?: "Could not save order.", isError = true))
      }
    }
  }

  fun deleteOrder(order: PurchaseOrderEntity) {
    viewModelScope.launch {
      repository.deleteOrder(order.id)
        .onSuccess {
          _localSizeKb.value = repository.localBackup.getLocalBackupSizeKb()
          _events.emit(UiEvent.ShowMessage("Deleted invoice ${order.invoiceNo}."))
        }
        .onFailure { err ->
          _events.emit(UiEvent.ShowMessage(err.message ?: "Delete failed.", isError = true))
        }
    }
  }

  fun recordPayment(
    supplier: SupplierEntity,
    order: PurchaseOrderEntity?,
    amount: Double,
    method: String,
    reference: String,
    paymentDateMillis: Long,
    notes: String,
    onDone: () -> Unit,
  ) {
    viewModelScope.launch {
      repository.recordPayment(supplier, order, amount, method, reference, paymentDateMillis, notes)
        .onSuccess {
          _localSizeKb.value = repository.localBackup.getLocalBackupSizeKb()
          _events.emit(UiEvent.ShowMessage("Payment recorded & backed up."))
          onDone()
        }
        .onFailure { err ->
          _events.emit(UiEvent.ShowMessage(err.message ?: "Could not record payment.", isError = true))
        }
    }
  }

  fun deletePayment(payment: PaymentEntity) {
    viewModelScope.launch {
      repository.deletePayment(payment)
        .onSuccess {
          _localSizeKb.value = repository.localBackup.getLocalBackupSizeKb()
          _events.emit(UiEvent.ShowMessage("Payment removed."))
        }
        .onFailure { err ->
          _events.emit(UiEvent.ShowMessage(err.message ?: "Delete failed.", isError = true))
        }
    }
  }

  fun runBackupNow() {
    if (_isBackupBusy.value) return
    viewModelScope.launch {
      _isBackupBusy.value = true
      repository.runFullBackup(isAuto = false)
        .onSuccess { log ->
          _localSizeKb.value = repository.localBackup.getLocalBackupSizeKb()
          _events.emit(
            UiEvent.ShowMessage(
              "Backup saved on phone & cloud (${log.supplierCount} companies, ${log.orderCount} orders).",
            ),
          )
        }
        .onFailure { err ->
          _localSizeKb.value = repository.localBackup.getLocalBackupSizeKb()
          _events.emit(
            UiEvent.ShowMessage(
              err.message ?: "Saved on phone, cloud sync failed.",
              isError = true,
            ),
          )
        }
      _isBackupBusy.value = false
    }
  }

  fun restoreFromCloud() {
    if (_isBackupBusy.value) return
    viewModelScope.launch {
      _isBackupBusy.value = true
      repository.restoreFromCloud(replaceLocal = true)
        .onSuccess { (sups, ords, pays) ->
          _localSizeKb.value = repository.localBackup.getLocalBackupSizeKb()
          _events.emit(
            UiEvent.ShowMessage("Restored $sups companies, $ords orders & $pays payments from cloud."),
          )
        }
        .onFailure { err ->
          _events.emit(
            UiEvent.ShowMessage(err.message ?: "Cloud restore failed.", isError = true),
          )
        }
      _isBackupBusy.value = false
    }
  }

  fun exportBackupToUri(uri: Uri) {
    viewModelScope.launch {
      _isBackupBusy.value = true
      repository.exportJsonBackup(uri)
        .onSuccess {
          _localSizeKb.value = repository.localBackup.getLocalBackupSizeKb()
          _events.emit(UiEvent.ShowMessage("JSON backup file saved to your phone."))
        }
        .onFailure { err ->
          _events.emit(UiEvent.ShowMessage(err.message ?: "Export failed.", isError = true))
        }
      _isBackupBusy.value = false
    }
  }

  fun importBackupFromUri(uri: Uri) {
    viewModelScope.launch {
      _isBackupBusy.value = true
      repository.importJsonBackup(uri)
        .onSuccess { (sups, ords, pays) ->
          _localSizeKb.value = repository.localBackup.getLocalBackupSizeKb()
          _events.emit(
            UiEvent.ShowMessage("Imported $sups companies, $ords orders & $pays payments."),
          )
        }
        .onFailure { err ->
          _events.emit(UiEvent.ShowMessage(err.message ?: "Import failed.", isError = true))
        }
      _isBackupBusy.value = false
    }
  }

  fun shareBackupFile() {
    viewModelScope.launch {
      _isBackupBusy.value = true
      repository.prepareShareBackupFile()
        .onSuccess { file ->
          _localSizeKb.value = repository.localBackup.getLocalBackupSizeKb()
          _events.emit(UiEvent.ShareBackup(file))
        }
        .onFailure { err ->
          _events.emit(UiEvent.ShowMessage(err.message ?: "Unable to prepare backup file.", isError = true))
        }
      _isBackupBusy.value = false
    }
  }

  fun setAutoBackupEnabled(enabled: Boolean) {
    viewModelScope.launch {
      repository.preferences.setAutoBackupEnabled(enabled)
      _events.emit(
        UiEvent.ShowMessage(
          if (enabled) "Auto-Backup enabled (phone + cloud)." else "Auto-Backup paused.",
        ),
      )
    }
  }

  fun setDarkTheme(enabled: Boolean) {
    viewModelScope.launch { repository.preferences.setDarkTheme(enabled) }
  }

  fun setCurrencySymbol(symbol: String) {
    viewModelScope.launch {
      repository.preferences.setCurrencySymbol(symbol)
      _events.emit(UiEvent.ShowMessage("Currency updated to $symbol"))
    }
  }

  fun setBusinessName(name: String) {
    viewModelScope.launch {
      repository.preferences.setBusinessName(name)
      _events.emit(UiEvent.ShowMessage("Shop name updated."))
    }
  }

  suspend fun clearLocalCacheForSignOut() {
    repository.clearLocalDataOnSignOut()
  }

  private fun buildMonthlyPoints(orders: List<PurchaseOrderEntity>): List<MonthlySpendPoint> {
    val months = arrayOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
    val cal = Calendar.getInstance()
    val result = mutableListOf<MonthlySpendPoint>()
    for (offset in 5 downTo 0) {
      val bucket = Calendar.getInstance().apply {
        set(Calendar.DAY_OF_MONTH, 1)
        add(Calendar.MONTH, -offset)
      }
      val targetYear = bucket.get(Calendar.YEAR)
      val targetMonth = bucket.get(Calendar.MONTH)
      val sum = orders.sumOf { order ->
        cal.timeInMillis = order.orderDateMillis
        if (cal.get(Calendar.YEAR) == targetYear && cal.get(Calendar.MONTH) == targetMonth) {
          order.totalAmount
        } else {
          0.0
        }
      }
      result.add(MonthlySpendPoint(months[targetMonth], sum))
    }
    return result
  }
}
