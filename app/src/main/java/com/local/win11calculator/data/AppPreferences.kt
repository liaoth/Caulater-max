package com.local.win11calculator.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.local.win11calculator.model.CalculatorMode
import com.local.win11calculator.model.HistoryEntry
import com.local.win11calculator.model.ThemePreference
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.math.BigDecimal
import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "calculator_settings")

class AppPreferences(context: Context) {
    private val store = context.dataStore

    val settings: Flow<PersistedSettings> = store.data.map { preferences ->
        PersistedSettings(
            themePreference = preferences[Keys.theme]?.let { runCatching { ThemePreference.valueOf(it) }.getOrNull() }
                ?: ThemePreference.System,
            lastMode = preferences[Keys.lastMode]?.let { runCatching { CalculatorMode.valueOf(it) }.getOrNull() }
                ?: CalculatorMode.Standard,
            memory = preferences[Keys.memory]?.toBigDecimalOrNull() ?: BigDecimal.ZERO,
            history = decodeHistory(preferences[Keys.history].orEmpty()),
            currencyRate = preferences[Keys.currencyRate] ?: "7.2"
        )
    }

    suspend fun saveTheme(themePreference: ThemePreference) {
        store.edit { it[Keys.theme] = themePreference.name }
    }

    suspend fun saveLastMode(mode: CalculatorMode) {
        store.edit { it[Keys.lastMode] = mode.name }
    }

    suspend fun saveMemory(memory: BigDecimal) {
        store.edit { it[Keys.memory] = memory.toPlainString() }
    }

    suspend fun saveHistory(history: List<HistoryEntry>) {
        store.edit { it[Keys.history] = encodeHistory(history.take(30)) }
    }

    suspend fun saveCurrencyRate(rate: String) {
        store.edit { it[Keys.currencyRate] = rate }
    }

    private fun encodeHistory(history: List<HistoryEntry>): String {
        return history.joinToString("\n") { entry ->
            "${entry.expression.urlEncode()}|${entry.result.urlEncode()}"
        }
    }

    private fun decodeHistory(raw: String): List<HistoryEntry> {
        return raw.lineSequence()
            .filter { it.contains("|") }
            .mapNotNull { line ->
                val parts = line.split("|", limit = 2)
                if (parts.size != 2) null else HistoryEntry(parts[0].urlDecode(), parts[1].urlDecode())
            }
            .toList()
    }

    private fun String.urlEncode(): String = URLEncoder.encode(this, StandardCharsets.UTF_8.name())
    private fun String.urlDecode(): String = URLDecoder.decode(this, StandardCharsets.UTF_8.name())

    private object Keys {
        val theme = stringPreferencesKey("theme")
        val lastMode = stringPreferencesKey("last_mode")
        val memory = stringPreferencesKey("memory")
        val history = stringPreferencesKey("history")
        val currencyRate = stringPreferencesKey("currency_rate")
    }
}

data class PersistedSettings(
    val themePreference: ThemePreference,
    val lastMode: CalculatorMode,
    val memory: BigDecimal,
    val history: List<HistoryEntry>,
    val currencyRate: String
)
