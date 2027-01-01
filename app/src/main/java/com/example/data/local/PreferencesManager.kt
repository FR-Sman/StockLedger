package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "kroykhata_prefs")

data class AppPreferences(
  val darkTheme: Boolean = true,
  val autoBackupEnabled: Boolean = true,
  val currencySymbol: String = "৳",
  val businessName: String = "",
  val lastLocalBackupMillis: Long = 0L,
  val lastCloudBackupMillis: Long = 0L,
)

class PreferencesManager(private val context: Context) {
  private object Keys {
    val DARK_THEME = booleanPreferencesKey("dark_theme")
    val AUTO_BACKUP = booleanPreferencesKey("auto_backup_enabled")
    val CURRENCY_SYMBOL = stringPreferencesKey("currency_symbol")
    val BUSINESS_NAME = stringPreferencesKey("business_name")
    val LAST_LOCAL_BACKUP = longPreferencesKey("last_local_backup_millis")
    val LAST_CLOUD_BACKUP = longPreferencesKey("last_cloud_backup_millis")
  }

  val preferencesFlow: Flow<AppPreferences> = context.dataStore.data.map { prefs ->
    AppPreferences(
      darkTheme = prefs[Keys.DARK_THEME] ?: true,
      autoBackupEnabled = prefs[Keys.AUTO_BACKUP] ?: true,
      currencySymbol = prefs[Keys.CURRENCY_SYMBOL] ?: "৳",
      businessName = prefs[Keys.BUSINESS_NAME] ?: "",
      lastLocalBackupMillis = prefs[Keys.LAST_LOCAL_BACKUP] ?: 0L,
      lastCloudBackupMillis = prefs[Keys.LAST_CLOUD_BACKUP] ?: 0L,
    )
  }

  suspend fun setDarkTheme(enabled: Boolean) {
    context.dataStore.edit { it[Keys.DARK_THEME] = enabled }
  }

  suspend fun setAutoBackupEnabled(enabled: Boolean) {
    context.dataStore.edit { it[Keys.AUTO_BACKUP] = enabled }
  }

  suspend fun setCurrencySymbol(symbol: String) {
    context.dataStore.edit { it[Keys.CURRENCY_SYMBOL] = symbol }
  }

  suspend fun setBusinessName(name: String) {
    context.dataStore.edit { it[Keys.BUSINESS_NAME] = name.trim().take(60) }
  }

  suspend fun setLastLocalBackupMillis(millis: Long) {
    context.dataStore.edit { it[Keys.LAST_LOCAL_BACKUP] = millis }
  }

  suspend fun setLastCloudBackupMillis(millis: Long) {
    context.dataStore.edit { it[Keys.LAST_CLOUD_BACKUP] = millis }
  }
}
