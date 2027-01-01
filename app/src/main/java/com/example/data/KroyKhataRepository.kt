package com.example.data

import android.net.Uri
import com.example.data.local.AppPreferences
import com.example.data.local.BackupLogEntity
import com.example.data.local.BackupType
import com.example.data.local.KroyKhataBackupPayload
import com.example.data.local.KroyKhataDatabase
import com.example.data.local.LocalBackupManager
import com.example.data.local.OrderStatus
import com.example.data.local.PaymentEntity
import com.example.data.local.PreferencesManager
import com.example.data.local.PurchaseOrderEntity
import com.example.data.local.SupplierEntity
import com.example.data.remote.FirestoreBackupRepository
import java.io.File
import java.util.UUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class KroyKhataRepository(
  private val database: KroyKhataDatabase,
  private val cloud: FirestoreBackupRepository,
  val localBackup: LocalBackupManager,
  val preferences: PreferencesManager,
) {
  private val supplierDao = database.supplierDao()
  private val orderDao = database.purchaseOrderDao()
  private val paymentDao = database.paymentDao()
  private val backupLogDao = database.backupLogDao()

  val suppliersFlow: Flow<List<SupplierEntity>> = supplierDao.observeAll()
  val ordersFlow: Flow<List<PurchaseOrderEntity>> = orderDao.observeAll()
  val paymentsFlow: Flow<List<PaymentEntity>> = paymentDao.observeAll()
  val backupLogsFlow: Flow<List<BackupLogEntity>> = backupLogDao.observeAll()
  val prefsFlow: Flow<AppPreferences> = preferences.preferencesFlow

  fun newSafeId(prefix: String): String =
    "${prefix}_${UUID.randomUUID().toString().replace("-", "").take(16)}"

  private suspend fun buildPayload(): KroyKhataBackupPayload {
    val prefs = prefsFlow.first()
    return KroyKhataBackupPayload(
      appName = "KroyKhata",
      schemaVersion = 1,
      exportedAtMillis = System.currentTimeMillis(),
      deviceLabel = localBackup.deviceLabel(),
      currencySymbol = prefs.currencySymbol,
      businessName = prefs.businessName,
      suppliers = supplierDao.getAll(),
      orders = orderDao.getAll(),
      payments = paymentDao.getAll(),
    )
  }

  private suspend fun refreshLocalAutoSnapshot() {
    val payload = buildPayload()
    localBackup.writeAutoSnapshot(payload).onSuccess {
      preferences.setLastLocalBackupMillis(System.currentTimeMillis())
    }
  }

  suspend fun saveSupplier(
    existingId: String?,
    name: String,
    phone: String,
    address: String,
    category: String,
    notes: String,
  ): Result<SupplierEntity> = runCatching {
    val cleanName = name.trim()
    require(cleanName.isNotEmpty() && cleanName.length <= 80) {
      "Company name must be 1–80 characters."
    }
    val entity = SupplierEntity(
      id = existingId?.takeIf { it.isNotBlank() } ?: newSafeId("sup"),
      name = cleanName,
      phone = phone.trim().take(30),
      address = address.trim().take(160),
      category = category.trim().ifBlank { "General" }.take(40),
      notes = notes.trim().take(300),
      updatedAtMillis = System.currentTimeMillis(),
    )
    supplierDao.upsert(entity)
    val prefs = prefsFlow.first()
    if (prefs.autoBackupEnabled) {
      refreshLocalAutoSnapshot()
      cloud.upsertSupplier(entity)
    }
    entity
  }

  suspend fun deleteSupplier(supplierId: String): Result<Unit> = runCatching {
    val supplierOrders = orderDao.getAll().filter { it.supplierId == supplierId }
    val supplierPayments = paymentDao.getAll().filter { it.supplierId == supplierId }
    orderDao.deleteBySupplierId(supplierId)
    paymentDao.deleteBySupplierId(supplierId)
    supplierDao.deleteById(supplierId)
    val prefs = prefsFlow.first()
    if (prefs.autoBackupEnabled) {
      refreshLocalAutoSnapshot()
      supplierOrders.forEach { cloud.deleteDoc("orders", it.id) }
      supplierPayments.forEach { cloud.deleteDoc("payments", it.id) }
      cloud.deleteDoc("suppliers", supplierId)
    }
  }

  suspend fun saveOrder(
    existingId: String?,
    supplier: SupplierEntity,
    invoiceNo: String,
    itemSummary: String,
    quantity: Long,
    totalAmount: Double,
    paidAmount: Double,
    orderDateMillis: Long,
    notes: String,
  ): Result<PurchaseOrderEntity> = runCatching {
    val cleanInvoice = invoiceNo.trim()
    val cleanSummary = itemSummary.trim()
    require(cleanInvoice.isNotEmpty() && cleanInvoice.length <= 40) {
      "Invoice number must be 1–40 characters."
    }
    require(cleanSummary.isNotEmpty() && cleanSummary.length <= 200) {
      "Item summary must be 1–200 characters."
    }
    require(totalAmount >= 0.0 && totalAmount <= 1_000_000_000.0) {
      "Enter a valid total amount."
    }
    val safePaid = paidAmount.coerceIn(0.0, totalAmount)
    val safeQty = quantity.coerceIn(1L, 1_000_000L)
    val entity = PurchaseOrderEntity(
      id = existingId?.takeIf { it.isNotBlank() } ?: newSafeId("ord"),
      supplierId = supplier.id,
      supplierName = supplier.name,
      invoiceNo = cleanInvoice,
      itemSummary = cleanSummary,
      quantity = safeQty,
      totalAmount = totalAmount,
      paidAmount = safePaid,
      status = OrderStatus.derive(totalAmount, safePaid).name,
      orderDateMillis = orderDateMillis.coerceAtLeast(1L),
      notes = notes.trim().take(300),
      updatedAtMillis = System.currentTimeMillis(),
    )
    orderDao.upsert(entity)
    val prefs = prefsFlow.first()
    if (prefs.autoBackupEnabled) {
      refreshLocalAutoSnapshot()
      cloud.upsertOrder(entity)
    }
    entity
  }

  suspend fun deleteOrder(orderId: String): Result<Unit> = runCatching {
    orderDao.deleteById(orderId)
    val prefs = prefsFlow.first()
    if (prefs.autoBackupEnabled) {
      refreshLocalAutoSnapshot()
      cloud.deleteDoc("orders", orderId)
    }
  }

  suspend fun recordPayment(
    supplier: SupplierEntity,
    order: PurchaseOrderEntity?,
    amount: Double,
    method: String,
    reference: String,
    paymentDateMillis: Long,
    notes: String,
  ): Result<PaymentEntity> = runCatching {
    require(amount > 0.0 && amount <= 1_000_000_000.0) {
      "Payment amount must be greater than zero."
    }
    val payment = PaymentEntity(
      id = newSafeId("pay"),
      supplierId = supplier.id,
      supplierName = supplier.name,
      orderId = order?.id ?: "",
      amount = amount,
      method = method,
      reference = reference.trim().take(80),
      paymentDateMillis = paymentDateMillis.coerceAtLeast(1L),
      notes = notes.trim().take(300),
      updatedAtMillis = System.currentTimeMillis(),
    )
    paymentDao.upsert(payment)

    var updatedOrder: PurchaseOrderEntity? = null
    if (order != null) {
      val newPaid = (order.paidAmount + amount).coerceAtMost(order.totalAmount)
      updatedOrder = order.copy(
        paidAmount = newPaid,
        status = OrderStatus.derive(order.totalAmount, newPaid).name,
        updatedAtMillis = System.currentTimeMillis(),
      )
      orderDao.upsert(updatedOrder)
    }

    val prefs = prefsFlow.first()
    if (prefs.autoBackupEnabled) {
      refreshLocalAutoSnapshot()
      cloud.upsertPayment(payment)
      updatedOrder?.let { cloud.upsertOrder(it) }
    }
    payment
  }

  suspend fun deletePayment(payment: PaymentEntity): Result<Unit> = runCatching {
    paymentDao.deleteById(payment.id)
    var updatedOrder: PurchaseOrderEntity? = null
    if (payment.orderId.isNotBlank()) {
      val linked = orderDao.getById(payment.orderId)
      if (linked != null) {
        val newPaid = (linked.paidAmount - payment.amount).coerceAtLeast(0.0)
        updatedOrder = linked.copy(
          paidAmount = newPaid,
          status = OrderStatus.derive(linked.totalAmount, newPaid).name,
          updatedAtMillis = System.currentTimeMillis(),
        )
        orderDao.upsert(updatedOrder)
      }
    }
    val prefs = prefsFlow.first()
    if (prefs.autoBackupEnabled) {
      refreshLocalAutoSnapshot()
      cloud.deleteDoc("payments", payment.id)
      updatedOrder?.let { cloud.upsertOrder(it) }
    }
  }

  /**
   * One-tap full backup: writes local phone JSON snapshot AND pushes every record to Firestore.
   */
  suspend fun runFullBackup(isAuto: Boolean = false): Result<BackupLogEntity> {
    val payload = buildPayload()
    val localResult = localBackup.writeAutoSnapshot(payload)
    if (localResult.isFailure) {
      return Result.failure(localResult.exceptionOrNull() ?: Exception("Local backup failed"))
    }
    val now = System.currentTimeMillis()
    preferences.setLastLocalBackupMillis(now)

    val totalVolume = payload.orders.sumOf { it.totalAmount }
    val log = BackupLogEntity(
      id = newSafeId("bkp"),
      deviceLabel = payload.deviceLabel,
      supplierCount = payload.suppliers.size.toLong(),
      orderCount = payload.orders.size.toLong(),
      paymentCount = payload.payments.size.toLong(),
      totalVolume = totalVolume,
      backupType = if (isAuto) BackupType.AUTO_CLOUD.name else BackupType.MANUAL_CLOUD.name,
      timestampMillis = now,
    )

    val cloudResult = cloud.pushFullSnapshot(
      suppliers = payload.suppliers,
      orders = payload.orders,
      payments = payload.payments,
      log = log,
    )

    return if (cloudResult.isSuccess) {
      preferences.setLastCloudBackupMillis(now)
      backupLogDao.insert(log)
      Result.success(log)
    } else {
      val localOnlyLog = log.copy(backupType = BackupType.LOCAL_EXPORT.name)
      backupLogDao.insert(localOnlyLog)
      Result.failure(
        cloudResult.exceptionOrNull()
          ?: Exception("Saved on phone, but cloud sync could not complete."),
      )
    }
  }

  /**
   * Restores all suppliers, orders, payments, and backup logs from Firestore onto this phone.
   */
  suspend fun restoreFromCloud(replaceLocal: Boolean = true): Result<Triple<Int, Int, Int>> {
    val snapResult = cloud.fetchFullSnapshot()
    val snapshot = snapResult.getOrElse { return Result.failure(it) }
    val now = System.currentTimeMillis()

    if (replaceLocal && (snapshot.suppliers.isNotEmpty() || snapshot.orders.isNotEmpty() || snapshot.payments.isNotEmpty())) {
      orderDao.deleteAll()
      paymentDao.deleteAll()
      supplierDao.deleteAll()
    }

    val supplierEntities = snapshot.suppliers.map {
      SupplierEntity(
        id = it.id,
        name = it.name,
        phone = it.phone,
        address = it.address,
        category = it.category.ifBlank { "General" },
        notes = it.notes,
        updatedAtMillis = it.updatedAt?.toDate()?.time ?: now,
      )
    }
    val orderEntities = snapshot.orders.map {
      PurchaseOrderEntity(
        id = it.id,
        supplierId = it.supplierId,
        supplierName = it.supplierName,
        invoiceNo = it.invoiceNo,
        itemSummary = it.itemSummary,
        quantity = it.quantity.coerceAtLeast(1L),
        totalAmount = it.totalAmount,
        paidAmount = it.paidAmount,
        status = OrderStatus.fromRaw(it.status).name,
        orderDateMillis = it.orderDateMillis.takeIf { d -> d > 0L } ?: now,
        notes = it.notes,
        updatedAtMillis = it.updatedAt?.toDate()?.time ?: now,
      )
    }
    val paymentEntities = snapshot.payments.map {
      PaymentEntity(
        id = it.id,
        supplierId = it.supplierId,
        supplierName = it.supplierName,
        orderId = it.orderId,
        amount = it.amount,
        method = it.method,
        reference = it.reference,
        paymentDateMillis = it.paymentDateMillis.takeIf { d -> d > 0L } ?: now,
        notes = it.notes,
        updatedAtMillis = it.updatedAt?.toDate()?.time ?: now,
      )
    }
    val logEntities = snapshot.backups.map {
      BackupLogEntity(
        id = it.id,
        deviceLabel = it.deviceLabel.ifBlank { "Cloud Device" },
        supplierCount = it.supplierCount,
        orderCount = it.orderCount,
        paymentCount = it.paymentCount,
        totalVolume = it.totalVolume,
        backupType = it.backupType,
        timestampMillis = it.createdAt?.toDate()?.time ?: now,
      )
    }

    supplierDao.upsertAll(supplierEntities)
    orderDao.upsertAll(orderEntities)
    paymentDao.upsertAll(paymentEntities)
    if (logEntities.isNotEmpty()) {
      backupLogDao.insertAll(logEntities)
    }
    backupLogDao.insert(
      BackupLogEntity(
        id = newSafeId("bkp"),
        deviceLabel = localBackup.deviceLabel(),
        supplierCount = supplierEntities.size.toLong(),
        orderCount = orderEntities.size.toLong(),
        paymentCount = paymentEntities.size.toLong(),
        totalVolume = orderEntities.sumOf { it.totalAmount },
        backupType = BackupType.CLOUD_RESTORE.name,
        timestampMillis = now,
      ),
    )
    refreshLocalAutoSnapshot()
    preferences.setLastCloudBackupMillis(now)
    return Result.success(Triple(supplierEntities.size, orderEntities.size, paymentEntities.size))
  }

  suspend fun exportJsonBackup(uri: Uri): Result<Unit> {
    val payload = buildPayload()
    val result = localBackup.exportToUri(uri, payload)
    if (result.isSuccess) {
      val now = System.currentTimeMillis()
      preferences.setLastLocalBackupMillis(now)
      backupLogDao.insert(
        BackupLogEntity(
          id = newSafeId("bkp"),
          deviceLabel = payload.deviceLabel,
          supplierCount = payload.suppliers.size.toLong(),
          orderCount = payload.orders.size.toLong(),
          paymentCount = payload.payments.size.toLong(),
          totalVolume = payload.orders.sumOf { it.totalAmount },
          backupType = BackupType.LOCAL_EXPORT.name,
          timestampMillis = now,
        ),
      )
    }
    return result
  }

  suspend fun importJsonBackup(uri: Uri): Result<Triple<Int, Int, Int>> {
    val payload = localBackup.importFromUri(uri).getOrElse { return Result.failure(it) }
    val now = System.currentTimeMillis()
    supplierDao.upsertAll(payload.suppliers)
    orderDao.upsertAll(payload.orders)
    paymentDao.upsertAll(payload.payments)
    if (payload.currencySymbol.isNotBlank()) {
      preferences.setCurrencySymbol(payload.currencySymbol)
    }
    if (payload.businessName.isNotBlank()) {
      preferences.setBusinessName(payload.businessName)
    }
    refreshLocalAutoSnapshot()
    val log = BackupLogEntity(
      id = newSafeId("bkp"),
      deviceLabel = localBackup.deviceLabel(),
      supplierCount = payload.suppliers.size.toLong(),
      orderCount = payload.orders.size.toLong(),
      paymentCount = payload.payments.size.toLong(),
      totalVolume = payload.orders.sumOf { it.totalAmount },
      backupType = BackupType.LOCAL_IMPORT.name,
      timestampMillis = now,
    )
    backupLogDao.insert(log)
    val prefs = prefsFlow.first()
    if (prefs.autoBackupEnabled) {
      cloud.pushFullSnapshot(
        suppliers = supplierDao.getAll(),
        orders = orderDao.getAll(),
        payments = paymentDao.getAll(),
        log = log.copy(backupType = BackupType.AUTO_CLOUD.name),
      )
    }
    return Result.success(Triple(payload.suppliers.size, payload.orders.size, payload.payments.size))
  }

  suspend fun prepareShareBackupFile(): Result<File> {
    val payload = buildPayload()
    val res = localBackup.writeAutoSnapshot(payload)
    if (res.isSuccess) {
      preferences.setLastLocalBackupMillis(System.currentTimeMillis())
    }
    return res
  }

  suspend fun clearLocalDataOnSignOut() {
    orderDao.deleteAll()
    paymentDao.deleteAll()
    supplierDao.deleteAll()
    backupLogDao.deleteAll()
  }

  suspend fun autoRestoreIfEmpty(): Boolean {
    val hasLocal = supplierDao.getAll().isNotEmpty() || orderDao.getAll().isNotEmpty()
    if (hasLocal) return false
    val result = restoreFromCloud(replaceLocal = false)
    val counts = result.getOrNull() ?: return false
    return (counts.first + counts.second + counts.third) > 0
  }
}
