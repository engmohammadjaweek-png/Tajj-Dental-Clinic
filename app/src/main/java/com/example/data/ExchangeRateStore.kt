package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.converter.CurrencyMath
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import java.math.BigDecimal

private val Context.exchangeRateDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "syrian_converter_prefs"
)

class ExchangeRateStore(private val context: Context) {

    private object Keys {
        val OLD_SYP_PER_USD = stringPreferencesKey("old_syp_per_usd")
    }

    /**
     * Emits the last persisted valid exchange rate (Old SYP per 1 USD).
     * Defaults to 15,000 when no custom rate has been saved yet.
     */
    val savedOldRateFlow: Flow<BigDecimal> = context.exchangeRateDataStore.data
        .catch { error ->
            if (error is IOException) emit(androidx.datastore.preferences.core.emptyPreferences())
            else throw error
        }
        .map { prefs ->
            val raw = prefs[Keys.OLD_SYP_PER_USD]
            raw?.let { CurrencyMath.parsePositiveRate(it) } ?: CurrencyMath.DEFAULT_OLD_RATE_PER_USD
        }

    suspend fun saveOldRate(rate: BigDecimal) {
        if (rate.compareTo(BigDecimal.ZERO) <= 0) return
        val normalized = CurrencyMath.formatPlainResult(rate, maxDecimals = 4)
        context.exchangeRateDataStore.edit { prefs ->
            prefs[Keys.OLD_SYP_PER_USD] = normalized
        }
    }

    suspend fun resetToDefault() {
        saveOldRate(CurrencyMath.DEFAULT_OLD_RATE_PER_USD)
    }
}
