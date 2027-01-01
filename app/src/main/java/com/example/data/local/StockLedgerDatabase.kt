package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
  entities = [PurchaseEntryEntity::class],
  version = 1,
  exportSchema = false,
)
abstract class StockLedgerDatabase : RoomDatabase() {
  abstract fun purchaseEntryDao(): PurchaseEntryDao

  companion object {
    @Volatile
    private var INSTANCE: StockLedgerDatabase? = null

    fun getInstance(context: Context): StockLedgerDatabase {
      return INSTANCE ?: synchronized(this) {
        INSTANCE ?: Room.databaseBuilder(
          context.applicationContext,
          StockLedgerDatabase::class.java,
          "stockledger_offline.db",
        ).build().also { INSTANCE = it }
      }
    }
  }
}
