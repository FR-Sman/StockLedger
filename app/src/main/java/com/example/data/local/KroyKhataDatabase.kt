package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
  entities = [
    SupplierEntity::class,
    PurchaseOrderEntity::class,
    PaymentEntity::class,
    BackupLogEntity::class,
  ],
  version = 1,
  exportSchema = false,
)
abstract class KroyKhataDatabase : RoomDatabase() {
  abstract fun supplierDao(): SupplierDao
  abstract fun purchaseOrderDao(): PurchaseOrderDao
  abstract fun paymentDao(): PaymentDao
  abstract fun backupLogDao(): BackupLogDao

  companion object {
    @Volatile
    private var INSTANCE: KroyKhataDatabase? = null

    fun getInstance(context: Context): KroyKhataDatabase {
      return INSTANCE ?: synchronized(this) {
        INSTANCE ?: Room.databaseBuilder(
          context.applicationContext,
          KroyKhataDatabase::class.java,
          "kroykhata_local.db",
        ).build().also { INSTANCE = it }
      }
    }
  }
}
