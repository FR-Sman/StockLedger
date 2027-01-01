package com.example.data.remote

import android.util.Log
import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import kotlinx.coroutines.CancellationException
import org.json.JSONArray
import org.json.JSONObject

enum class OperationType(val value: String) {
  CREATE("create"),
  UPDATE("update"),
  DELETE("delete"),
  LIST("list"),
  GET("get"),
  WRITE("write"),
}

fun handleFirestoreError(
  exception: Throwable,
  operationType: OperationType,
  path: String?,
): String {
  val causes = generateSequence(exception) { it.cause }
  val rootError = causes.firstOrNull { it is FirebaseFirestoreException }
    ?: causes.firstOrNull { it !is CancellationException }
    ?: exception

  val currentUser = try {
    FirebaseAuth.getInstance().currentUser
  } catch (_: Exception) {
    null
  }

  val providerInfoList = currentUser?.providerData?.map { provider ->
    JSONObject().apply {
      put("providerId", provider.providerId)
      put("email", provider.email)
    }
  } ?: emptyList()

  val authInfoJson = JSONObject().apply {
    put("userId", currentUser?.uid)
    put("email", currentUser?.email)
    put("emailVerified", currentUser?.isEmailVerified)
    put("tenantId", currentUser?.tenantId)
    put("providerInfo", JSONArray(providerInfoList))
  }

  val errorInfoJson = JSONObject().apply {
    put("error", rootError.message ?: rootError.toString())
    put("operationType", operationType.value)
    put("path", path)
    put("authInfo", authInfoJson)
  }

  val jsonString = errorInfoJson.toString()
  Log.e("FirestoreError", "Firestore Error: $jsonString")
  return jsonString
}

@Keep
@IgnoreExtraProperties
data class SupplierRemote(
  @DocumentId val id: String = "",
  val userId: String = "",
  val name: String = "",
  val phone: String = "",
  val address: String = "",
  val category: String = "General",
  val notes: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class PurchaseOrderRemote(
  @DocumentId val id: String = "",
  val userId: String = "",
  val supplierId: String = "",
  val supplierName: String = "",
  val invoiceNo: String = "",
  val itemSummary: String = "",
  val quantity: Long = 1L,
  val totalAmount: Double = 0.0,
  val paidAmount: Double = 0.0,
  val status: String = "DUE",
  val orderDateMillis: Long = 0L,
  val notes: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class PaymentRemote(
  @DocumentId val id: String = "",
  val userId: String = "",
  val supplierId: String = "",
  val supplierName: String = "",
  val orderId: String = "",
  val amount: Double = 0.0,
  val method: String = "CASH",
  val reference: String = "",
  val paymentDateMillis: Long = 0L,
  val notes: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class BackupMetaRemote(
  @DocumentId val id: String = "",
  val userId: String = "",
  val deviceLabel: String = "",
  val supplierCount: Long = 0L,
  val orderCount: Long = 0L,
  val paymentCount: Long = 0L,
  val totalVolume: Double = 0.0,
  val backupType: String = "AUTO_CLOUD",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

data class CloudSnapshot(
  val suppliers: List<SupplierRemote>,
  val orders: List<PurchaseOrderRemote>,
  val payments: List<PaymentRemote>,
  val backups: List<BackupMetaRemote>,
)
