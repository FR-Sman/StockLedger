package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.squareup.moshi.JsonClass
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

val QUICK_ITEM_PRESETS = listOf("টুকরা", "ইনটেক", "পেড", "ডালাই")
val DEFAULT_EXPENSE_PRESETS = listOf("গাড়ি ভাড়া", "লেবার ভাড়া", "অন্যান্য খরচ")

@JsonClass(generateAdapter = true)
data class LineItem(
  val name: String = "",
  val amount: Double? = null, // QTY
  val price: Double? = null,  // Rate (দর)
) {
  val total: Double
    get() {
      val q = amount ?: 0.0
      val p = price ?: 0.0
      return if (q > 0.0 && p > 0.0) q * p else 0.0
    }
}

@JsonClass(generateAdapter = true)
data class ExpenseItem(
  val name: String = "",
  val price: Double? = null,
)

@JsonClass(generateAdapter = true)
data class PurchaseEntryBackupDto(
  val id: Long,
  val number: Int,
  val supplier: String = "",
  val dateMillis: Long = System.currentTimeMillis(),
  val dateLabel: String = "",
  val discount: Double = 0.0,
  val hasRestoredDot: Boolean = false,
  val isTrashed: Boolean = false,
  val items: List<LineItem> = emptyList(),
  val expenses: List<ExpenseItem> = emptyList(),
  val updatedAtMillis: Long = System.currentTimeMillis(),
)

@JsonClass(generateAdapter = true)
data class StockLedgerBackupPayload(
  val appName: String = "StockLedger",
  val packageName: String = "com.stock.ledger",
  val schemaVersion: Int = 1,
  val exportedAtMillis: Long = System.currentTimeMillis(),
  val currencySymbol: String = "৳",
  val businessName: String = "",
  val entries: List<PurchaseEntryBackupDto> = emptyList(),
)

@Entity(tableName = "purchase_entries")
data class PurchaseEntryEntity(
  @PrimaryKey val id: Long,
  val number: Int,
  val supplier: String = "",
  val dateMillis: Long = System.currentTimeMillis(),
  val discount: Double = 0.0,
  val hasRestoredDot: Boolean = false,
  val isTrashed: Boolean = false,
  val itemsJson: String = "[]",
  val expensesJson: String = "[]",
  val updatedAtMillis: Long = System.currentTimeMillis(),
)

data class PurchaseEntryStats(
  val totalQty: Double,
  val itemsTotal: Double,
  val avgPrice: Double,
  val totalExpenses: Double,
  val discount: Double,
  val grossTotal: Double,
  val finalTotal: Double,
)

data class PurchaseEntry(
  val id: Long,
  val number: Int,
  val supplier: String,
  val dateMillis: Long,
  val discount: Double,
  val hasRestoredDot: Boolean,
  val isTrashed: Boolean,
  val items: List<LineItem>,
  val expenses: List<ExpenseItem>,
  val updatedAtMillis: Long,
) {
  val receiptCode: String
    get() = "#" + number.toString().padStart(3, '0')

  val formattedDate: String
    get() = SimpleDateFormat("dd MMMM yyyy", Locale.ENGLISH).format(Date(dateMillis))

  val stats: PurchaseEntryStats
    get() {
      val qty = items.sumOf { it.amount ?: 0.0 }
      val itemsTotal = items.sumOf { it.total }
      val avg = if (qty > 0.0) itemsTotal / qty else 0.0
      val exp = expenses.sumOf { it.price ?: 0.0 }
      val disc = discount.coerceAtLeast(0.0)
      val gross = itemsTotal + exp
      val net = gross - disc
      return PurchaseEntryStats(
        totalQty = qty,
        itemsTotal = itemsTotal,
        avgPrice = avg,
        totalExpenses = exp,
        discount = disc,
        grossTotal = gross,
        finalTotal = net,
      )
    }
}

data class SavedBackupFile(
  val fileName: String,
  val sizeBytes: Long,
  val modifiedMillis: Long,
  val uriString: String,
  val isPublicDocuments: Boolean,
)

fun normalizeLedgerDigits(raw: String): String {
  val sb = StringBuilder(raw.length)
  for (ch in raw) {
    sb.append(
      when (ch) {
        in '০'..'৯' -> ('0' + (ch - '০'))
        else -> ch
      },
    )
  }
  return sb.toString()
}

fun parseLedgerNumber(raw: String): Double? {
  val normalized = normalizeLedgerDigits(raw).trim()
  if (normalized.isEmpty()) return null
  return normalized.toDoubleOrNull()?.takeIf { it.isFinite() }
}

fun formatMoney(amount: Double, symbol: String = "৳"): String {
  val safe = if (amount.isFinite()) amount else 0.0
  val abs = kotlin.math.abs(safe)
  val rounded = kotlin.math.round(abs * 100.0) / 100.0
  val df = if (rounded % 1.0 == 0.0) DecimalFormat("#,##0") else DecimalFormat("#,##0.##")
  df.roundingMode = java.math.RoundingMode.HALF_UP
  return if (safe < -0.004) "−$symbol ${df.format(rounded)}" else "$symbol ${df.format(rounded)}"
}

fun formatNumber(value: Double?): String {
  if (value == null || !value.isFinite()) return ""
  val rounded = kotlin.math.round(value * 100.0) / 100.0
  return if (rounded % 1.0 == 0.0) {
    rounded.toLong().toString()
  } else {
    val df = DecimalFormat("0.##")
    df.roundingMode = java.math.RoundingMode.HALF_UP
    df.format(rounded)
  }
}

fun formatDateShort(millis: Long): String =
  SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH).format(Date(millis))

fun formatDateTime(millis: Long): String {
  if (millis <= 0L) return "Not saved yet"
  return SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.ENGLISH).format(Date(millis))
}
