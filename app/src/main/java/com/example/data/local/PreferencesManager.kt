package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.stockLedgerPrefs by preferencesDataStore(name = "stockledger_prefs")

data class LedgerPreferences(
  val darkTheme: Boolean = false,
  val accentKey: String = "cobalt",
  val compactDensity: Boolean = false,
  val autoJsonBackup: Boolean = true,
  val currencySymbol: String = "৳",
  val businessName: String = "",
  val lastBackupMillis: Long = 0L,
  val lastBackupFileName: String = "",
)

class PreferencesManager(private val context: Context) {
  private object Keys {
    val DARK_THEME = booleanPreferencesKey("dark_theme")
    val ACCENT_KEY = stringPreferencesKey("accent_key")
    val COMPACT_DENSITY = booleanPreferencesKey("compact_density")
    val AUTO_JSON_BACKUP = booleanPreferencesKey("auto_json_backup")
    val CURRENCY_SYMBOL = stringPreferencesKey("currency_symbol")
    val BUSINESS_NAME = stringPreferencesKey("business_name")
    val LAST_BACKUP_MILLIS = longPreferencesKey("last_backup_millis")
    val LAST_BACKUP_NAME = stringPreferencesKey("last_backup_name")
  }

  val preferencesFlow: Flow<LedgerPreferences> = context.stockLedgerPrefs.data.map { prefs ->
    LedgerPreferences(
      darkTheme = prefs[Keys.DARK_THEME] ?: false,
      accentKey = prefs[Keys.ACCENT_KEY] ?: "cobalt",
      compactDensity = prefs[Keys.COMPACT_DENSITY] ?: false,
      autoJsonBackup = prefs[Keys.AUTO_JSON_BACKUP] ?: true,
      currencySymbol = prefs[Keys.CURRENCY_SYMBOL] ?: "৳",
      businessName = prefs[Keys.BUSINESS_NAME] ?: "",
      lastBackupMillis = prefs[Keys.LAST_BACKUP_MILLIS] ?: 0L,
      lastBackupFileName = prefs[Keys.LAST_BACKUP_NAME] ?: "",
    )
  }

  suspend fun setDarkTheme(enabled: Boolean) {
    context.stockLedgerPrefs.edit { it[Keys.DARK_THEME] = enabled }
  }

  suspend fun setAccentKey(key: String) {
    context.stockLedgerPrefs.edit { it[Keys.ACCENT_KEY] = key }
  }

  suspend fun setCompactDensity(enabled: Boolean) {
    context.stockLedgerPrefs.edit { it[Keys.COMPACT_DENSITY] = enabled }
  }

  suspend fun setAutoJsonBackup(enabled: Boolean) {
    context.stockLedgerPrefs.edit { it[Keys.AUTO_JSON_BACKUP] = enabled }
  }

  suspend fun setCurrencySymbol(symbol: String) {
    context.stockLedgerPrefs.edit { it[Keys.CURRENCY_SYMBOL] = symbol }
  }

  suspend fun setBusinessName(name: String) {
    context.stockLedgerPrefs.edit { it[Keys.BUSINESS_NAME] = name.trim().take(60) }
  }

  suspend fun recordBackup(millis: Long, fileName: String) {
    context.stockLedgerPrefs.edit {
      it[Keys.LAST_BACKUP_MILLIS] = millis
      it[Keys.LAST_BACKUP_NAME] = fileName
    }
  }
}
