package com.example.data

import android.content.Intent
import android.net.Uri
import com.example.data.local.DEFAULT_EXPENSE_PRESETS
import com.example.data.local.DocumentsJsonBackupManager
import com.example.data.local.ExpenseItem
import com.example.data.local.LedgerPreferences
import com.example.data.local.LineItem
import com.example.data.local.PreferencesManager
import com.example.data.local.PurchaseEntry
import com.example.data.local.PurchaseEntryBackupDto
import com.example.data.local.PurchaseEntryDao
import com.example.data.local.PurchaseEntryEntity
import com.example.data.local.QUICK_ITEM_PRESETS
import com.example.data.local.SavedBackupFile
import com.example.data.local.StockLedgerBackupPayload
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class StockLedgerRepository(
  private val dao: PurchaseEntryDao,
  private val backupManager: DocumentsJsonBackupManager,
  private val preferencesManager: PreferencesManager,
) {
  val activeEntriesFlow: Flow<List<PurchaseEntry>> =
    dao.observeActiveEntries().map { list -> list.map(::toDomain) }

  val trashedEntriesFlow: Flow<List<PurchaseEntry>> =
    dao.observeTrashedEntries().map { list -> list.map(::toDomain) }

  val preferencesFlow: Flow<LedgerPreferences> = preferencesManager.preferencesFlow

  fun backupFolderDisplayPath(): String = backupManager.displayFolderPath()

  private fun toDomain(entity: PurchaseEntryEntity): PurchaseEntry {
    val items = runCatching {
      backupManager.itemsAdapter.fromJson(entity.itemsJson).orEmpty()
    }.getOrDefault(emptyList())
    val expenses = runCatching {
      backupManager.expensesAdapter.fromJson(entity.expensesJson).orEmpty()
    }.getOrDefault(emptyList())
    return PurchaseEntry(
      id = entity.id,
      number = entity.number,
      supplier = entity.supplier,
      dateMillis = entity.dateMillis,
      discount = entity.discount,
      hasRestoredDot = entity.hasRestoredDot,
      isTrashed = entity.isTrashed,
      items = items,
      expenses = expenses,
      updatedAtMillis = entity.updatedAtMillis,
    )
  }

  private fun toEntity(entry: PurchaseEntry): PurchaseEntryEntity = PurchaseEntryEntity(
    id = entry.id,
    number = entry.number,
    supplier = entry.supplier.trim(),
    dateMillis = entry.dateMillis,
    discount = entry.discount.coerceAtLeast(0.0),
    hasRestoredDot = entry.hasRestoredDot,
    isTrashed = entry.isTrashed,
    itemsJson = backupManager.itemsAdapter.toJson(entry.items),
    expensesJson = backupManager.expensesAdapter.toJson(entry.expenses),
    updatedAtMillis = entry.updatedAtMillis,
  )

  private fun toBackupDto(entry: PurchaseEntry): PurchaseEntryBackupDto = PurchaseEntryBackupDto(
    id = entry.id,
    number = entry.number,
    supplier = entry.supplier,
    dateMillis = entry.dateMillis,
    dateLabel = entry.formattedDate,
    discount = entry.discount,
    hasRestoredDot = entry.hasRestoredDot,
    isTrashed = entry.isTrashed,
    items = entry.items,
    expenses = entry.expenses,
    updatedAtMillis = entry.updatedAtMillis,
  )

  suspend fun createNewEntry(supplierHint: String = ""): PurchaseEntry {
    val all = dao.getAllEntries()
    val maxActiveNumber = all.filter { !it.isTrashed }.maxOfOrNull { it.number } ?: 0
    val nextId = (all.maxOfOrNull { it.id } ?: 0L) + 1L
    val now = System.currentTimeMillis()
    val newEntry = PurchaseEntry(
      id = nextId,
      number = maxActiveNumber + 1,
      supplier = supplierHint.trim(),
      dateMillis = now,
      discount = 0.0,
      hasRestoredDot = false,
      isTrashed = false,
      items = QUICK_ITEM_PRESETS.map { LineItem(name = it) },
      expenses = DEFAULT_EXPENSE_PRESETS.map { ExpenseItem(name = it) },
      updatedAtMillis = now,
    )
    dao.upsert(toEntity(newEntry))
    maybeAutoBackup()
    return newEntry
  }

  suspend fun duplicateEntry(source: PurchaseEntry): PurchaseEntry {
    val all = dao.getAllEntries()
    val maxActiveNumber = all.filter { !it.isTrashed }.maxOfOrNull { it.number } ?: 0
    val nextId = (all.maxOfOrNull { it.id } ?: 0L) + 1L
    val now = System.currentTimeMillis()
    val copy = source.copy(
      id = nextId,
      number = maxActiveNumber + 1,
      dateMillis = now,
      hasRestoredDot = false,
      isTrashed = false,
      items = source.items.map { it.copy() },
      expenses = source.expenses.map { it.copy() },
      updatedAtMillis = now,
    )
    dao.upsert(toEntity(copy))
    maybeAutoBackup()
    return copy
  }

  suspend fun saveEntry(entry: PurchaseEntry) {
    val cleanedItems = entry.items.ifEmpty { QUICK_ITEM_PRESETS.map { LineItem(name = it) } }
    val cleanedExpenses = entry.expenses.ifEmpty { DEFAULT_EXPENSE_PRESETS.map { ExpenseItem(name = it) } }
    dao.upsert(
      toEntity(
        entry.copy(
          supplier = entry.supplier.trim(),
          discount = entry.discount.coerceAtLeast(0.0),
          items = cleanedItems,
          expenses = cleanedExpenses,
          updatedAtMillis = System.currentTimeMillis(),
        ),
      ),
    )
    maybeAutoBackup()
  }

  suspend fun moveToTrash(ids: Collection<Long>) {
    if (ids.isEmpty()) return
    val now = System.currentTimeMillis()
    val updated = ids.mapNotNull { id ->
      dao.getById(id)?.copy(isTrashed = true, hasRestoredDot = false, updatedAtMillis = now)
    }
    if (updated.isNotEmpty()) {
      dao.upsertAll(updated)
      maybeAutoBackup()
    }
  }

  suspend fun restoreFromTrash(ids: Collection<Long>): Int {
    if (ids.isEmpty()) return 0
    val all = dao.getAllEntries()
    val activeNumbers = all.filter { !it.isTrashed }.map { it.number }.toMutableSet()
    val now = System.currentTimeMillis()
    val targets = all.filter { it.isTrashed && it.id in ids }.sortedBy { it.number }
    val restored = targets.map { entity ->
      var assignedNumber = entity.number
      if (assignedNumber <= 0 || assignedNumber in activeNumbers) {
        assignedNumber = (activeNumbers.maxOrNull() ?: 0) + 1
      }
      activeNumbers.add(assignedNumber)
      entity.copy(
        number = assignedNumber,
        isTrashed = false,
        hasRestoredDot = true,
        updatedAtMillis = now,
      )
    }
    if (restored.isNotEmpty()) {
      dao.upsertAll(restored)
      maybeAutoBackup()
    }
    return restored.size
  }

  suspend fun deletePermanently(ids: Collection<Long>) {
    if (ids.isEmpty()) return
    dao.deleteByIds(ids.toList())
    maybeAutoBackup()
  }

  suspend fun clearAllTrash() {
    val trashedIds = dao.getAllEntries().filter { it.isTrashed }.map { it.id }
    if (trashedIds.isNotEmpty()) {
      dao.deleteByIds(trashedIds)
      maybeAutoBackup()
    }
  }

  suspend fun buildBackupPayload(): StockLedgerBackupPayload {
    val prefs = preferencesManager.preferencesFlow.first()
    val allEntries = dao.getAllEntries().map(::toDomain)
    return StockLedgerBackupPayload(
      appName = "StockLedger",
      packageName = "com.stock.ledger",
      schemaVersion = 1,
      exportedAtMillis = System.currentTimeMillis(),
      currencySymbol = prefs.currencySymbol,
      businessName = prefs.businessName,
      entries = allEntries.map(::toBackupDto),
    )
  }

  private suspend fun maybeAutoBackup() {
    val prefs = preferencesManager.preferencesFlow.first()
    if (!prefs.autoJsonBackup) return
    val payload = buildBackupPayload()
    backupManager.saveBackup(payload, createTimestampedCopy = false).onSuccess { saved ->
      preferencesManager.recordBackup(saved.modifiedMillis, saved.fileName)
    }
  }

  suspend fun saveJsonBackup(createTimestampedCopy: Boolean): Result<SavedBackupFile> {
    val payload = buildBackupPayload()
    return backupManager.saveBackup(payload, createTimestampedCopy).onSuccess { saved ->
      preferencesManager.recordBackup(saved.modifiedMillis, saved.fileName)
    }
  }

  suspend fun listSavedBackups(): List<SavedBackupFile> = backupManager.listSavedBackups()

  suspend fun importBackupFromUri(uri: Uri, replaceExisting: Boolean): Result<Int> {
    return backupManager.importFromUri(uri).mapCatching { payload ->
      val now = System.currentTimeMillis()
      val existing = dao.getAllEntries()
      if (replaceExisting) {
        dao.deleteAll()
        val entities = payload.entries.mapIndexed { idx, dto ->
          PurchaseEntryEntity(
            id = if (dto.id > 0L) dto.id else (idx + 1L),
            number = if (dto.number > 0) dto.number else (idx + 1),
            supplier = dto.supplier.trim(),
            dateMillis = if (dto.dateMillis > 0L) dto.dateMillis else now,
            discount = dto.discount.coerceAtLeast(0.0),
            hasRestoredDot = dto.hasRestoredDot,
            isTrashed = dto.isTrashed,
            itemsJson = backupManager.itemsAdapter.toJson(dto.items),
            expensesJson = backupManager.expensesAdapter.toJson(dto.expenses),
            updatedAtMillis = if (dto.updatedAtMillis > 0L) dto.updatedAtMillis else now,
          )
        }
        if (entities.isNotEmpty()) dao.upsertAll(entities)
        if (payload.currencySymbol.isNotBlank()) {
          preferencesManager.setCurrencySymbol(payload.currencySymbol)
        }
        if (payload.businessName.isNotBlank()) {
          preferencesManager.setBusinessName(payload.businessName)
        }
        entities.size
      } else {
        var nextId = (existing.maxOfOrNull { it.id } ?: 0L) + 1L
        val activeNums = existing.filter { !it.isTrashed }.map { it.number }.toMutableSet()
        val merged = payload.entries.map { dto ->
          val num = if (!dto.isTrashed && (dto.number <= 0 || dto.number in activeNums)) {
            ((activeNums.maxOrNull() ?: 0) + 1).also { activeNums.add(it) }
          } else {
            if (!dto.isTrashed) activeNums.add(dto.number)
            dto.number.coerceAtLeast(1)
          }
          PurchaseEntryEntity(
            id = nextId++,
            number = num,
            supplier = dto.supplier.trim(),
            dateMillis = if (dto.dateMillis > 0L) dto.dateMillis else now,
            discount = dto.discount.coerceAtLeast(0.0),
            hasRestoredDot = false,
            isTrashed = dto.isTrashed,
            itemsJson = backupManager.itemsAdapter.toJson(dto.items),
            expensesJson = backupManager.expensesAdapter.toJson(dto.expenses),
            updatedAtMillis = now,
          )
        }
        if (merged.isNotEmpty()) dao.upsertAll(merged)
        merged.size
      }
    }.onSuccess {
      maybeAutoBackup()
    }
  }

  suspend fun exportCopyToUri(uri: Uri): Result<Unit> {
    val payload = buildBackupPayload()
    return backupManager.exportCopyToUri(uri, payload)
  }

  suspend fun prepareShareIntent(): Result<Intent> {
    val payload = buildBackupPayload()
    return backupManager.prepareShareIntent(payload)
  }

  suspend fun setDarkTheme(enabled: Boolean) = preferencesManager.setDarkTheme(enabled)
  suspend fun setAccentKey(key: String) = preferencesManager.setAccentKey(key)
  suspend fun setCompactDensity(enabled: Boolean) = preferencesManager.setCompactDensity(enabled)
  suspend fun setAutoJsonBackup(enabled: Boolean) = preferencesManager.setAutoJsonBackup(enabled)
  suspend fun setCurrencySymbol(symbol: String) = preferencesManager.setCurrencySymbol(symbol)
  suspend fun setBusinessName(name: String) = preferencesManager.setBusinessName(name)
}
