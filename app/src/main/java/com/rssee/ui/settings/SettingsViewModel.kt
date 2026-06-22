package com.rssee.ui.settings

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rssee.ui.theme.ThemeMode
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

private val Context.settingsDataStore by preferencesDataStore(name = "settings")

data class SettingsUiState(
    val apiKey: String = "",
    val modelName: String = "hunyuan-lite",
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val fontSize: Float = 16f,
    val cacheArticleCount: Int = 0
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    companion object {
        private val API_KEY_KEY = stringPreferencesKey("api_key")
        private val MODEL_NAME_KEY = stringPreferencesKey("model_name")
        private val THEME_MODE_KEY = stringPreferencesKey("theme_mode")
        private val FONT_SIZE_KEY = floatPreferencesKey("font_size")
    }

    init {
        loadSettings()
    }

    private fun loadSettings() {
        viewModelScope.launch {
            context.settingsDataStore.data.collect { preferences ->
                _uiState.value = _uiState.value.copy(
                    apiKey = preferences[API_KEY_KEY] ?: "",
                    modelName = preferences[MODEL_NAME_KEY] ?: "hunyuan-lite",
                    themeMode = try {
                        val modeStr = preferences[THEME_MODE_KEY] ?: "SYSTEM"
                        ThemeMode.valueOf(modeStr)
                    } catch (_: Exception) {
                        ThemeMode.SYSTEM
                    },
                    fontSize = preferences[FONT_SIZE_KEY] ?: 16f
                )
            }
        }
    }

    fun saveApiKey(apiKey: String) {
        viewModelScope.launch {
            context.settingsDataStore.edit { prefs ->
                prefs[API_KEY_KEY] = apiKey
            }
        }
    }

    fun saveModelName(modelName: String) {
        viewModelScope.launch {
            context.settingsDataStore.edit { prefs ->
                prefs[MODEL_NAME_KEY] = modelName
            }
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            context.settingsDataStore.edit { prefs ->
                prefs[THEME_MODE_KEY] = mode.name
            }
        }
    }

    fun setFontSize(size: Float) {
        viewModelScope.launch {
            context.settingsDataStore.edit { prefs ->
                prefs[FONT_SIZE_KEY] = size
            }
        }
    }
}
