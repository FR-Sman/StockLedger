package com.example.data.local

import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Offline JSON backup manager that saves directly into the phone's
 * Documents/StockLedger/ folder (using MediaStore.Files on Android 10+ with zero
 * storage permission required, and public Documents fallback on older Android).
 */
class DocumentsJsonBackupManager(private val context: Context) {
  companion object {
    const val FOLDER_NAME = "StockLedger"
    const val LATEST_FILE_NAME = "stockledger_latest.json"
  }

  private val moshi: Moshi = Moshi.Builder().build()
  private val payloadAdapter = moshi.adapter(StockLedgerBackupPayload::class.java).indent("  ")
  private val itemsListType = Types.newParameterizedType(List::class.java, LineItem::class.java)
  private val expensesListType = Types.newParameterizedType(List::class.java, ExpenseItem::class.java)
  val itemsAdapter = moshi.adapter<List<LineItem>>(itemsListType)
  val expensesAdapter = moshi.adapter<List<ExpenseItem>>(expensesListType)

  private val privateBackupDir: File
    get() = File(context.filesDir, "backups").apply { if (!exists()) mkdirs() }

  val privateLatestFile: File
    get() = File(privateBackupDir, LATEST_FILE_NAME)

  fun timestampedFileName(): String {
    val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
    return "stockledger_backup_$stamp.json"
  }

  fun displayFolderPath(): String = "Documents/$FOLDER_NAME/"

  private fun legacyPublicDir(): File {
    @Suppress("DEPRECATION")
    val docs = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS)
    return File(docs, FOLDER_NAME)
  }

  suspend fun saveBackup(
    payload: StockLedgerBackupPayload,
    createTimestampedCopy: Boolean,
  ): Result<SavedBackupFile> = withContext(Dispatchers.IO) {
    runCatching {
      val json = payloadAdapter.toJson(payload)
      val bytes = json.toByteArray(Charsets.UTF_8)
      val targetName = if (createTimestampedCopy) timestampedFileName() else LATEST_FILE_NAME

      // Always keep an internal mirror for instant FileProvider sharing
      privateLatestFile.writeBytes(bytes)

      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        val resolver = context.contentResolver
        val relPath = "${Environment.DIRECTORY_DOCUMENTS}/$FOLDER_NAME/"
        val collection = MediaStore.Files.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)

        // Update/replace latest snapshot in Documents/StockLedger/
        val latestUri = writeMediaStoreJson(resolver, collection, relPath, LATEST_FILE_NAME, bytes)
        val savedUri = if (createTimestampedCopy) {
          writeMediaStoreJson(resolver, collection, relPath, targetName, bytes)
        } else {
          latestUri
        }
        SavedBackupFile(
          fileName = targetName,
          sizeBytes = bytes.size.toLong(),
          modifiedMillis = System.currentTimeMillis(),
          uriString = savedUri.toString(),
          isPublicDocuments = true,
        )
      } else {
        val dir = try {
          legacyPublicDir().apply { if (!exists()) mkdirs() }
        } catch (_: Exception) {
          privateBackupDir
        }
        val canWritePublic = try {
          dir.exists() && dir.canWrite()
        } catch (_: Exception) {
          false
        }
        val targetDir = if (canWritePublic) dir else privateBackupDir
        val latestFile = File(targetDir, LATEST_FILE_NAME)
        latestFile.writeBytes(bytes)
        val targetFile = if (createTimestampedCopy) {
          File(targetDir, targetName).also { it.writeBytes(bytes) }
        } else {
          latestFile
        }
        SavedBackupFile(
          fileName = targetFile.name,
          sizeBytes = targetFile.length(),
          modifiedMillis = targetFile.lastModified(),
          uriString = Uri.fromFile(targetFile).toString(),
          isPublicDocuments = targetDir == dir,
        )
      }
    }
  }

  private fun writeMediaStoreJson(
    resolver: android.content.ContentResolver,
    collection: Uri,
    relPath: String,
    fileName: String,
    bytes: ByteArray,
  ): Uri {
    // Look up existing file with same display name in Documents/StockLedger/
    val existingUri = findMediaStoreFile(resolver, collection, relPath, fileName)
    if (existingUri != null) {
      val overwritten = runCatching {
        resolver.openOutputStream(existingUri, "wt")?.use { out ->
          out.write(bytes)
          out.flush()
        } != null
      }.getOrDefault(false)
      if (overwritten) {
        return existingUri
      }
      // If an older reinstall owns it, delete if permitted or fall through to create a new copy
      runCatching { resolver.delete(existingUri, null, null) }
    }

    val values = ContentValues().apply {
      put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
      put(MediaStore.MediaColumns.MIME_TYPE, "application/json")
      put(MediaStore.MediaColumns.RELATIVE_PATH, relPath)
      put(MediaStore.MediaColumns.IS_PENDING, 1)
    }
    val inserted = resolver.insert(collection, values)
      ?: error("Could not create file in $relPath")
    resolver.openOutputStream(inserted, "w")?.use { out ->
      out.write(bytes)
      out.flush()
    } ?: error("Could not write backup JSON to $relPath")
    values.clear()
    values.put(MediaStore.MediaColumns.IS_PENDING, 0)
    resolver.update(inserted, values, null, null)
    return inserted
  }

  private fun findMediaStoreFile(
    resolver: android.content.ContentResolver,
    collection: Uri,
    relPath: String,
    fileName: String,
  ): Uri? {
    val projection = arrayOf(MediaStore.MediaColumns._ID)
    val selection = "${MediaStore.MediaColumns.DISPLAY_NAME} = ? AND ${MediaStore.MediaColumns.RELATIVE_PATH} = ?"
    val args = arrayOf(fileName, relPath)
    resolver.query(collection, projection, selection, args, null)?.use { cursor ->
      if (cursor.moveToFirst()) {
        val id = cursor.getLong(0)
        return ContentUris.withAppendedId(collection, id)
      }
    }
    return null
  }

  suspend fun listSavedBackups(): List<SavedBackupFile> = withContext(Dispatchers.IO) {
    val results = mutableListOf<SavedBackupFile>()
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
      val resolver = context.contentResolver
      val collection = MediaStore.Files.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
      val relPath = "${Environment.DIRECTORY_DOCUMENTS}/$FOLDER_NAME/"
      val relPathNoSlash = "${Environment.DIRECTORY_DOCUMENTS}/$FOLDER_NAME"
      val projection = arrayOf(
        MediaStore.MediaColumns._ID,
        MediaStore.MediaColumns.DISPLAY_NAME,
        MediaStore.MediaColumns.SIZE,
        MediaStore.MediaColumns.DATE_MODIFIED,
      )
      val selection = "${MediaStore.MediaColumns.RELATIVE_PATH} = ? OR ${MediaStore.MediaColumns.RELATIVE_PATH} = ?"
      val sortOrder = "${MediaStore.MediaColumns.DATE_MODIFIED} DESC"
      runCatching {
        resolver.query(collection, projection, selection, arrayOf(relPath, relPathNoSlash), sortOrder)?.use { cursor ->
          while (cursor.moveToNext()) {
            val id = cursor.getLong(0)
            val name = cursor.getString(1) ?: continue
            if (!name.endsWith(".json", ignoreCase = true)) continue
            val size = cursor.getLong(2)
            val modSec = cursor.getLong(3)
            results.add(
              SavedBackupFile(
                fileName = name,
                sizeBytes = size,
                modifiedMillis = modSec * 1000L,
                uriString = ContentUris.withAppendedId(collection, id).toString(),
                isPublicDocuments = true,
              ),
            )
          }
        }
      }
    } else {
      val dirs = listOf(legacyPublicDir(), privateBackupDir)
      dirs.forEach { dir ->
        runCatching {
          dir.listFiles { f -> f.isFile && f.name.endsWith(".json", ignoreCase = true) }?.forEach { file ->
            results.add(
              SavedBackupFile(
                fileName = file.name,
                sizeBytes = file.length(),
                modifiedMillis = file.lastModified(),
                uriString = Uri.fromFile(file).toString(),
                isPublicDocuments = dir != privateBackupDir,
              ),
            )
          }
        }
      }
    }
    results.distinctBy { it.fileName }.sortedByDescending { it.modifiedMillis }
  }

  suspend fun importFromUri(uri: Uri): Result<StockLedgerBackupPayload> = withContext(Dispatchers.IO) {
    runCatching {
      val json = context.contentResolver.openInputStream(uri)?.use { stream ->
        stream.bufferedReader(Charsets.UTF_8).readText()
      } ?: error("Could not read selected JSON file.")
      val parsed = payloadAdapter.fromJson(json)
        ?: error("Invalid StockLedger JSON backup file.")
      parsed
    }
  }

  suspend fun exportCopyToUri(uri: Uri, payload: StockLedgerBackupPayload): Result<Unit> =
    withContext(Dispatchers.IO) {
      runCatching {
        val json = payloadAdapter.toJson(payload)
        context.contentResolver.openOutputStream(uri)?.use { stream ->
          stream.write(json.toByteArray(Charsets.UTF_8))
          stream.flush()
        } ?: error("Could not open destination file.")
      }
    }

  suspend fun prepareShareIntent(payload: StockLedgerBackupPayload): Result<Intent> =
    withContext(Dispatchers.IO) {
      runCatching {
        val json = payloadAdapter.toJson(payload)
        privateLatestFile.writeText(json, Charsets.UTF_8)
        val contentUri = FileProvider.getUriForFile(
          context,
          "${context.packageName}.fileprovider",
          privateLatestFile,
        )
        Intent(Intent.ACTION_SEND).apply {
          type = "application/json"
          putExtra(Intent.EXTRA_STREAM, contentUri)
          putExtra(Intent.EXTRA_SUBJECT, "StockLedger Backup (${timestampedFileName()})")
          addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
      }
    }
}
