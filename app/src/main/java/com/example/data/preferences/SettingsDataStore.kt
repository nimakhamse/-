package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.core.model.AppLanguage
import com.example.core.model.AppThemeMode
import com.example.core.model.UnitSystem
import com.example.domain.model.AppSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "mypantry_settings")

class SettingsDataStore(private val context: Context) {
  private val themeKey = stringPreferencesKey("theme_mode")
  private val languageKey = stringPreferencesKey("language")
  private val unitSystemKey = stringPreferencesKey("unit_system")

  val settingsFlow: Flow<AppSettings> = context.dataStore.data.map { prefs ->
    AppSettings(
      themeMode = AppThemeMode.fromKey(prefs[themeKey] ?: AppThemeMode.SYSTEM.key),
      language = AppLanguage.fromKey(prefs[languageKey] ?: AppLanguage.PERSIAN.key),
      unitSystem = UnitSystem.fromKey(prefs[unitSystemKey] ?: UnitSystem.METRIC.key),
    )
  }

  suspend fun setThemeMode(mode: AppThemeMode) {
    context.dataStore.edit { it[themeKey] = mode.key }
  }

  suspend fun setLanguage(language: AppLanguage) {
    context.dataStore.edit { it[languageKey] = language.key }
  }

  suspend fun setUnitSystem(unitSystem: UnitSystem) {
    context.dataStore.edit { it[unitSystemKey] = unitSystem.key }
  }
}
