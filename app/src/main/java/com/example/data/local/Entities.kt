package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.squareup.moshi.JsonClass

enum class OrderStatus(val label: String) {
  PAID("Paid"),
  PARTIAL("Partial"),
  DUE("Due");

  companion object {
    fun fromRaw(raw: String?): OrderStatus =
      entries.firstOrNull { it.name == raw } ?: DUE

    fun derive(totalAmount: Double, paidAmount: Double): OrderStatus = when {
      totalAmount <= 0.0 || paidAmount >= totalAmount -> PAID
      paidAmount > 0.0 -> PARTIAL
      else -> DUE
    }
  }
}

enum class PaymentMethod(val label: String) {
  CASH("Cash"),
  BKASH("bKash"),
  NAGAD("Nagad"),
  BANK("Bank"),
  CHEQUE("Cheque");

  companion object {
    fun fromRaw(raw: String?): PaymentMethod =
      entries.firstOrNull { it.name == raw } ?: CASH
  }
}

enum class BackupType(val label: String) {
  AUTO_CLOUD("Auto Cloud Sync"),
  MANUAL_CLOUD("Manual Cloud Backup"),
  LOCAL_EXPORT("Local JSON Export"),
  LOCAL_IMPORT("Local JSON Restore"),
  CLOUD_RESTORE("Cloud Restore");

  companion object {
    fun fromRaw(raw: String?): BackupType =
      entries.firstOrNull { it.name == raw } ?: AUTO_CLOUD
  }
}

@JsonClass(generateAdapter = true)
@Entity(tableName = "suppliers")
data class SupplierEntity(
  @PrimaryKey val id: String,
  val name: String,
  val phone: String = "",
  val address: String = "",
  val category: String = "General",
  val notes: String = "",
  val updatedAtMillis: Long = System.currentTimeMillis(),
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "purchase_orders")
data class PurchaseOrderEntity(
  @PrimaryKey val id: String,
  val supplierId: String,
  val supplierName: String,
  val invoiceNo: String,
  val itemSummary: String,
  val quantity: Long = 1L,
  val totalAmount: Double,
  val paidAmount: Double = 0.0,
  val status: String = OrderStatus.DUE.name,
  val orderDateMillis: Long = System.currentTimeMillis(),
  val notes: String = "",
  val updatedAtMillis: Long = System.currentTimeMillis(),
) {
  val dueAmount: Double
    get() = (totalAmount - paidAmount).coerceAtLeast(0.0)
}

@JsonClass(generateAdapter = true)
@Entity(tableName = "payments")
data class PaymentEntity(
  @PrimaryKey val id: String,
  val supplierId: String,
  val supplierName: String,
  val orderId: String = "",
  val amount: Double,
  val method: String = PaymentMethod.CASH.name,
  val reference: String = "",
  val paymentDateMillis: Long = System.currentTimeMillis(),
  val notes: String = "",
  val updatedAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "backup_logs")
data class BackupLogEntity(
  @PrimaryKey val id: String,
  val deviceLabel: String,
  val supplierCount: Long,
  val orderCount: Long,
  val paymentCount: Long,
  val totalVolume: Double,
  val backupType: String,
  val timestampMillis: Long = System.currentTimeMillis(),
)

@JsonClass(generateAdapter = true)
data class KroyKhataBackupPayload(
  val appName: String = "KroyKhata",
  val schemaVersion: Int = 1,
  val exportedAtMillis: Long = System.currentTimeMillis(),
  val deviceLabel: String = "Android",
  val currencySymbol: String = "৳",
  val businessName: String = "",
  val suppliers: List<SupplierEntity> = emptyList(),
  val orders: List<PurchaseOrderEntity> = emptyList(),
  val payments: List<PaymentEntity> = emptyList(),
)

data class SupplierSummary(
  val supplier: SupplierEntity,
  val orderCount: Int,
  val totalPurchased: Double,
  val totalPaid: Double,
) {
  val totalDue: Double
    get() = (totalPurchased - totalPaid).coerceAtLeast(0.0)
}
