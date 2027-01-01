package com.example.data.local

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.core.content.FileProvider
import com.squareup.moshi.Moshi
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class LocalBackupManager(private val context: Context) {
  private val moshi: Moshi = Moshi.Builder().build()
  private val adapter = moshi.adapter(KroyKhataBackupPayload::class.java).indent("  ")

  private val backupDir: File
    get() = File(context.filesDir, "backups").apply { if (!exists()) mkdirs() }

  val autoBackupFile: File
    get() = File(backupDir, "kroykhata_auto_backup.json")

  fun deviceLabel(): String {
    val manufacturer = Build.MANUFACTURER.orEmpty().trim()
    val model = Build.MODEL.orEmpty().trim()
    val label = if (model.startsWith(manufacturer, ignoreCase = true)) {
      model
    } else {
      "$manufacturer $model".trim()
    }
    return label.ifBlank { "Android Device" }.take(80)
  }

  fun suggestedBackupFileName(): String {
    val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
    return "kroykhata_backup_$stamp.json"
  }

  suspend fun writeAutoSnapshot(payload: KroyKhataBackupPayload): Result<File> =
    withContext(Dispatchers.IO) {
      runCatching {
        val json = adapter.toJson(payload)
        autoBackupFile.writeText(json, Charsets.UTF_8)
        autoBackupFile
      }
    }

  suspend fun readAutoSnapshot(): Result<KroyKhataBackupPayload> =
    withContext(Dispatchers.IO) {
      runCatching {
        require(autoBackupFile.exists()) { "No local backup file found on this phone yet." }
        val json = autoBackupFile.readText(Charsets.UTF_8)
        adapter.fromJson(json) ?: error("Backup file could not be parsed.")
      }
    }

  suspend fun exportToUri(uri: Uri, payload: KroyKhataBackupPayload): Result<Unit> =
    withContext(Dispatchers.IO) {
      runCatching {
        val json = adapter.toJson(payload)
        context.contentResolver.openOutputStream(uri)?.use { stream ->
          stream.write(json.toByteArray(Charsets.UTF_8))
          stream.flush()
        } ?: error("Unable to open destination file.")
        // Also refresh the internal snapshot copy
        autoBackupFile.writeText(json, Charsets.UTF_8)
      }
    }

  suspend fun importFromUri(uri: Uri): Result<KroyKhataBackupPayload> =
    withContext(Dispatchers.IO) {
      runCatching {
        val json = context.contentResolver.openInputStream(uri)?.use { stream ->
          stream.bufferedReader(Charsets.UTF_8).readText()
        } ?: error("Unable to read selected backup file.")
        val parsed = adapter.fromJson(json) ?: error("Invalid KroyKhata backup JSON format.")
        require(parsed.appName.equals("KroyKhata", ignoreCase = true) || parsed.suppliers.isNotEmpty() || parsed.orders.isNotEmpty()) {
          "Selected file does not look like a KroyKhata backup."
        }
        parsed
      }
    }

  fun getLocalBackupSizeKb(): Long {
    return if (autoBackupFile.exists()) {
      ((autoBackupFile.length() + 1023L) / 1024L).coerceAtLeast(1L)
    } else {
      0L
    }
  }

  fun buildShareIntent(file: File): Intent {
    val contentUri = FileProvider.getUriForFile(
      context,
      "${context.packageName}.fileprovider",
      file,
    )
    return Intent(Intent.ACTION_SEND).apply {
      type = "application/json"
      putExtra(Intent.EXTRA_STREAM, contentUri)
      putExtra(Intent.EXTRA_SUBJECT, "KroyKhata Backup (${suggestedBackupFileName()})")
      addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
  }
}
