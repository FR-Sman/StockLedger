package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PurchaseEntryDao {
  @Query("SELECT * FROM purchase_entries WHERE isTrashed = 0 ORDER BY number DESC")
  fun observeActiveEntries(): Flow<List<PurchaseEntryEntity>>

  @Query("SELECT * FROM purchase_entries WHERE isTrashed = 1 ORDER BY updatedAtMillis DESC")
  fun observeTrashedEntries(): Flow<List<PurchaseEntryEntity>>

  @Query("SELECT * FROM purchase_entries ORDER BY number ASC")
  suspend fun getAllEntries(): List<PurchaseEntryEntity>

  @Query("SELECT COALESCE(MAX(id), 0) FROM purchase_entries")
  suspend fun getMaxId(): Long

  @Query("SELECT * FROM purchase_entries WHERE id = :id LIMIT 1")
  suspend fun getById(id: Long): PurchaseEntryEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(entry: PurchaseEntryEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertAll(entries: List<PurchaseEntryEntity>)

  @Query("DELETE FROM purchase_entries WHERE id = :id")
  suspend fun deleteById(id: Long)

  @Query("DELETE FROM purchase_entries WHERE id IN (:ids)")
  suspend fun deleteByIds(ids: List<Long>)

  @Query("DELETE FROM purchase_entries")
  suspend fun deleteAll()
}
