package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "aether_prefs")

const val DEFAULT_GEMINI_MODEL = "gemini-2.5-flash"

data class AppPreferencesState(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val fontScaleMultiplier: Float = 1.0f,
    val reducedMotion: Boolean = false,
    val focusModeEnabled: Boolean = false,
    val aiProactivityHigh: Boolean = true,
    val lastActiveNotionId: String? = null,
    val lastActiveSectionIndex: Int = 0,
    val streakDays: Int = 0,
    val lastStudyEpochDay: Long = 0L,
    val totalMinutesStudied: Int = 0,
    val geminiApiKey: String = "",
    val geminiModelId: String = DEFAULT_GEMINI_MODEL
) {
    val hasGeminiApiKey: Boolean get() = geminiApiKey.isNotBlank()
    val maskedApiKey: String get() = ApiKeyCipher.maskApiKey(geminiApiKey)
}

class AppPreferences(private val context: Context) {
    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val FONT_SCALE = floatPreferencesKey("font_scale")
        val REDUCED_MOTION = booleanPreferencesKey("reduced_motion")
        val FOCUS_MODE = booleanPreferencesKey("focus_mode")
        val AI_PROACTIVITY = booleanPreferencesKey("ai_proactivity")
        val LAST_NOTION_ID = stringPreferencesKey("last_notion_id")
        val LAST_SECTION_IDX = intPreferencesKey("last_section_idx")
        val STREAK_DAYS = intPreferencesKey("streak_days")
        val LAST_STUDY_DAY = longPreferencesKey("last_study_day")
        val TOTAL_MINUTES = intPreferencesKey("total_minutes")
        val GEMINI_API_KEY = stringPreferencesKey("gemini_api_key_enc")
        val GEMINI_MODEL_ID = stringPreferencesKey("gemini_model_id")
    }

    val state: Flow<AppPreferencesState> = context.dataStore.data.map { prefs ->
        val themeStr = prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name
        val storedKey = prefs[Keys.GEMINI_API_KEY].orEmpty()
        AppPreferencesState(
            themeMode = ThemeMode.entries.firstOrNull { it.name == themeStr } ?: ThemeMode.SYSTEM,
            fontScaleMultiplier = prefs[Keys.FONT_SCALE] ?: 1.0f,
            reducedMotion = prefs[Keys.REDUCED_MOTION] ?: false,
            focusModeEnabled = prefs[Keys.FOCUS_MODE] ?: false,
            aiProactivityHigh = prefs[Keys.AI_PROACTIVITY] ?: true,
            lastActiveNotionId = prefs[Keys.LAST_NOTION_ID],
            lastActiveSectionIndex = prefs[Keys.LAST_SECTION_IDX] ?: 0,
            streakDays = prefs[Keys.STREAK_DAYS] ?: 0,
            lastStudyEpochDay = prefs[Keys.LAST_STUDY_DAY] ?: 0L,
            totalMinutesStudied = prefs[Keys.TOTAL_MINUTES] ?: 0,
            geminiApiKey = ApiKeyCipher.decrypt(storedKey),
            geminiModelId = prefs[Keys.GEMINI_MODEL_ID]?.takeIf { it.isNotBlank() } ?: DEFAULT_GEMINI_MODEL
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setFontScaleMultiplier(scale: Float) {
        context.dataStore.edit { it[Keys.FONT_SCALE] = scale.coerceIn(0.85f, 1.4f) }
    }

    suspend fun setReducedMotion(enabled: Boolean) {
        context.dataStore.edit { it[Keys.REDUCED_MOTION] = enabled }
    }

    suspend fun setFocusMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.FOCUS_MODE] = enabled }
    }

    suspend fun setAiProactivityHigh(high: Boolean) {
        context.dataStore.edit { it[Keys.AI_PROACTIVITY] = high }
    }

    suspend fun setGeminiApiKey(rawKey: String) {
        val trimmed = rawKey.trim()
        context.dataStore.edit { prefs ->
            if (trimmed.isEmpty()) {
                prefs.remove(Keys.GEMINI_API_KEY)
            } else {
                prefs[Keys.GEMINI_API_KEY] = ApiKeyCipher.encrypt(trimmed)
            }
        }
    }

    suspend fun clearGeminiApiKey() {
        context.dataStore.edit { it.remove(Keys.GEMINI_API_KEY) }
    }

    suspend fun setGeminiModelId(modelId: String) {
        val trimmed = modelId.trim().ifEmpty { DEFAULT_GEMINI_MODEL }
        context.dataStore.edit { it[Keys.GEMINI_MODEL_ID] = trimmed }
    }

    suspend fun saveLastPosition(notionId: String, sectionIndex: Int) {
        context.dataStore.edit {
            it[Keys.LAST_NOTION_ID] = notionId
            it[Keys.LAST_SECTION_IDX] = sectionIndex
        }
    }

    suspend fun recordStudyActivity(minutesDelta: Int, epochDay: Long) {
        context.dataStore.edit { prefs ->
            val lastDay = prefs[Keys.LAST_STUDY_DAY] ?: 0L
            val currentStreak = prefs[Keys.STREAK_DAYS] ?: 0
            val newStreak = when {
                lastDay == 0L -> 1
                epochDay == lastDay -> currentStreak.coerceAtLeast(1)
                epochDay == lastDay + 1L -> currentStreak + 1
                else -> 1
            }
            prefs[Keys.LAST_STUDY_DAY] = epochDay
            prefs[Keys.STREAK_DAYS] = newStreak
            prefs[Keys.TOTAL_MINUTES] = (prefs[Keys.TOTAL_MINUTES] ?: 0) + minutesDelta.coerceAtLeast(0)
        }
    }

    suspend fun resetAll() {
        context.dataStore.edit { it.clear() }
    }
}
