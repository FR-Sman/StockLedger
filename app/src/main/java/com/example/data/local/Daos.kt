package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SupplierDao {
  @Query("SELECT * FROM suppliers ORDER BY name COLLATE NOCASE ASC")
  fun observeAll(): Flow<List<SupplierEntity>>

  @Query("SELECT * FROM suppliers ORDER BY name COLLATE NOCASE ASC")
  suspend fun getAll(): List<SupplierEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(item: SupplierEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertAll(items: List<SupplierEntity>)

  @Query("DELETE FROM suppliers WHERE id = :id")
  suspend fun deleteById(id: String)

  @Query("DELETE FROM suppliers")
  suspend fun deleteAll()
}

@Dao
interface PurchaseOrderDao {
  @Query("SELECT * FROM purchase_orders ORDER BY orderDateMillis DESC, updatedAtMillis DESC")
  fun observeAll(): Flow<List<PurchaseOrderEntity>>

  @Query("SELECT * FROM purchase_orders ORDER BY orderDateMillis DESC")
  suspend fun getAll(): List<PurchaseOrderEntity>

  @Query("SELECT * FROM purchase_orders WHERE id = :id LIMIT 1")
  suspend fun getById(id: String): PurchaseOrderEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(item: PurchaseOrderEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertAll(items: List<PurchaseOrderEntity>)

  @Query("DELETE FROM purchase_orders WHERE id = :id")
  suspend fun deleteById(id: String)

  @Query("DELETE FROM purchase_orders WHERE supplierId = :supplierId")
  suspend fun deleteBySupplierId(supplierId: String)

  @Query("DELETE FROM purchase_orders")
  suspend fun deleteAll()
}

@Dao
interface PaymentDao {
  @Query("SELECT * FROM payments ORDER BY paymentDateMillis DESC, updatedAtMillis DESC")
  fun observeAll(): Flow<List<PaymentEntity>>

  @Query("SELECT * FROM payments ORDER BY paymentDateMillis DESC")
  suspend fun getAll(): List<PaymentEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(item: PaymentEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertAll(items: List<PaymentEntity>)

  @Query("DELETE FROM payments WHERE id = :id")
  suspend fun deleteById(id: String)

  @Query("DELETE FROM payments WHERE supplierId = :supplierId")
  suspend fun deleteBySupplierId(supplierId: String)

  @Query("DELETE FROM payments")
  suspend fun deleteAll()
}

@Dao
interface BackupLogDao {
  @Query("SELECT * FROM backup_logs ORDER BY timestampMillis DESC LIMIT 40")
  fun observeAll(): Flow<List<BackupLogEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(log: BackupLogEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAll(logs: List<BackupLogEntity>)

  @Query("DELETE FROM backup_logs")
  suspend fun deleteAll()
}
