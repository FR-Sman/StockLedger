package com.example.data.remote

import android.content.Context
import com.example.R
import com.example.data.local.BackupLogEntity
import com.example.data.local.OrderStatus
import com.example.data.local.PaymentEntity
import com.example.data.local.PaymentMethod
import com.example.data.local.PurchaseOrderEntity
import com.example.data.local.SupplierEntity
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class FirestoreBackupRepository(private val db: FirebaseFirestore) {
  constructor(context: Context) : this(
    FirebaseFirestore.getInstance(
      context.applicationContext.getString(R.string.firestore_database_id),
    ),
  )

  private val auth = Firebase.auth

  private fun requireUserId(): String {
    val uid = auth.currentUser?.uid
    require(!uid.isNullOrBlank()) {
      "User must be signed in with Google before accessing cloud backup."
    }
    return uid
  }

  private fun userRoot(uid: String) = db.collection("users").document(uid)

  fun observeBackups(): Flow<List<BackupMetaRemote>> = flow {
    val uid = requireUserId()
    val path = "users/$uid/backups"
    emitAll(
      userRoot(uid).collection("backups")
        .snapshots()
        .map { snapshot ->
          snapshot.toObjects(
            BackupMetaRemote::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          ).sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
        }
        .catch { error ->
          val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val toLog = firestoreError ?: (error as? Exception)
          if (toLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(toLog, OperationType.LIST, path)
          }
          throw error
        },
    )
  }

  suspend fun upsertSupplier(entity: SupplierEntity): Result<Unit> {
    var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/suppliers/${entity.id}"
    return try {
      val uid = requireUserId()
      val docRef = userRoot(uid).collection("suppliers").document(entity.id)
      docPath = docRef.path
      val existing = docRef.get().await()
      if (existing.exists()) {
        docRef.update(
          mapOf(
            "name" to entity.name.trim().take(80),
            "phone" to entity.phone.trim().take(30),
            "address" to entity.address.trim().take(160),
            "category" to entity.category.trim().ifBlank { "General" }.take(40),
            "notes" to entity.notes.trim().take(300),
            "updatedAt" to FieldValue.serverTimestamp(),
          ),
        ).await()
      } else {
        docRef.set(
          mapOf(
            "userId" to uid,
            "name" to entity.name.trim().take(80),
            "phone" to entity.phone.trim().take(30),
            "address" to entity.address.trim().take(160),
            "category" to entity.category.trim().ifBlank { "General" }.take(40),
            "notes" to entity.notes.trim().take(300),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
          ),
        ).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docPath)
      Result.failure(e)
    }
  }

  suspend fun upsertOrder(entity: PurchaseOrderEntity): Result<Unit> {
    var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/orders/${entity.id}"
    return try {
      val uid = requireUserId()
      val docRef = userRoot(uid).collection("orders").document(entity.id)
      docPath = docRef.path
      val safeTotal = entity.totalAmount.coerceIn(0.0, 1_000_000_000.0)
      val safePaid = entity.paidAmount.coerceIn(0.0, safeTotal)
      val safeStatus = OrderStatus.derive(safeTotal, safePaid).name
      val safeQty = entity.quantity.coerceIn(1L, 1_000_000L)
      val existing = docRef.get().await()
      if (existing.exists()) {
        docRef.update(
          mapOf(
            "supplierId" to entity.supplierId,
            "supplierName" to entity.supplierName.trim().take(80),
            "invoiceNo" to entity.invoiceNo.trim().take(40),
            "itemSummary" to entity.itemSummary.trim().take(200),
            "quantity" to safeQty,
            "totalAmount" to safeTotal,
            "paidAmount" to safePaid,
            "status" to safeStatus,
            "orderDateMillis" to entity.orderDateMillis.coerceAtLeast(1L),
            "notes" to entity.notes.trim().take(300),
            "updatedAt" to FieldValue.serverTimestamp(),
          ),
        ).await()
      } else {
        docRef.set(
          mapOf(
            "userId" to uid,
            "supplierId" to entity.supplierId,
            "supplierName" to entity.supplierName.trim().take(80),
            "invoiceNo" to entity.invoiceNo.trim().take(40),
            "itemSummary" to entity.itemSummary.trim().take(200),
            "quantity" to safeQty,
            "totalAmount" to safeTotal,
            "paidAmount" to safePaid,
            "status" to safeStatus,
            "orderDateMillis" to entity.orderDateMillis.coerceAtLeast(1L),
            "notes" to entity.notes.trim().take(300),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
          ),
        ).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docPath)
      Result.failure(e)
    }
  }

  suspend fun upsertPayment(entity: PaymentEntity): Result<Unit> {
    var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/payments/${entity.id}"
    return try {
      val uid = requireUserId()
      val docRef = userRoot(uid).collection("payments").document(entity.id)
      docPath = docRef.path
      val safeAmount = entity.amount.coerceIn(0.01, 1_000_000_000.0)
      val safeMethod = PaymentMethod.fromRaw(entity.method).name
      val existing = docRef.get().await()
      if (existing.exists()) {
        docRef.update(
          mapOf(
            "supplierId" to entity.supplierId,
            "supplierName" to entity.supplierName.trim().take(80),
            "orderId" to entity.orderId.trim().take(128),
            "amount" to safeAmount,
            "method" to safeMethod,
            "reference" to entity.reference.trim().take(80),
            "paymentDateMillis" to entity.paymentDateMillis.coerceAtLeast(1L),
            "notes" to entity.notes.trim().take(300),
            "updatedAt" to FieldValue.serverTimestamp(),
          ),
        ).await()
      } else {
        docRef.set(
          mapOf(
            "userId" to uid,
            "supplierId" to entity.supplierId,
            "supplierName" to entity.supplierName.trim().take(80),
            "orderId" to entity.orderId.trim().take(128),
            "amount" to safeAmount,
            "method" to safeMethod,
            "reference" to entity.reference.trim().take(80),
            "paymentDateMillis" to entity.paymentDateMillis.coerceAtLeast(1L),
            "notes" to entity.notes.trim().take(300),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
          ),
        ).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docPath)
      Result.failure(e)
    }
  }

  suspend fun deleteDoc(collectionName: String, docId: String): Result<Unit> {
    var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/$collectionName/$docId"
    return try {
      val uid = requireUserId()
      val docRef = userRoot(uid).collection(collectionName).document(docId)
      docPath = docRef.path
      docRef.delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, docPath)
      Result.failure(e)
    }
  }

  suspend fun recordBackupLog(log: BackupLogEntity): Result<Unit> {
    var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/backups/${log.id}"
    return try {
      val uid = requireUserId()
      val allowedType = when (log.backupType) {
        "AUTO_CLOUD", "MANUAL_CLOUD", "LOCAL_EXPORT" -> log.backupType
        else -> "MANUAL_CLOUD"
      }
      val docRef = userRoot(uid).collection("backups").document(log.id)
      docPath = docRef.path
      docRef.set(
        mapOf(
          "userId" to uid,
          "deviceLabel" to log.deviceLabel.trim().ifBlank { "Android Device" }.take(80),
          "supplierCount" to log.supplierCount.coerceAtLeast(0L),
          "orderCount" to log.orderCount.coerceAtLeast(0L),
          "paymentCount" to log.paymentCount.coerceAtLeast(0L),
          "totalVolume" to log.totalVolume.coerceAtLeast(0.0),
          "backupType" to allowedType,
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp(),
        ),
      ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun fetchFullSnapshot(): Result<CloudSnapshot> {
    var currentPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
    return try {
      val uid = requireUserId()
      val root = userRoot(uid)
      val est = DocumentSnapshot.ServerTimestampBehavior.ESTIMATE

      currentPath = "users/$uid/suppliers"
      val suppliers = root.collection("suppliers").get().await()
        .toObjects(SupplierRemote::class.java, est)

      currentPath = "users/$uid/orders"
      val orders = root.collection("orders").get().await()
        .toObjects(PurchaseOrderRemote::class.java, est)

      currentPath = "users/$uid/payments"
      val payments = root.collection("payments").get().await()
        .toObjects(PaymentRemote::class.java, est)

      currentPath = "users/$uid/backups"
      val backups = root.collection("backups").get().await()
        .toObjects(BackupMetaRemote::class.java, est)

      Result.success(CloudSnapshot(suppliers, orders, payments, backups))
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.GET, currentPath)
      Result.failure(e)
    }
  }

  suspend fun pushFullSnapshot(
    suppliers: List<SupplierEntity>,
    orders: List<PurchaseOrderEntity>,
    payments: List<PaymentEntity>,
    log: BackupLogEntity,
  ): Result<Unit> {
    for (supplier in suppliers) {
      upsertSupplier(supplier).onFailure { return Result.failure(it) }
    }
    for (order in orders) {
      upsertOrder(order).onFailure { return Result.failure(it) }
    }
    for (payment in payments) {
      upsertPayment(payment).onFailure { return Result.failure(it) }
    }
    return recordBackupLog(log)
  }
}
