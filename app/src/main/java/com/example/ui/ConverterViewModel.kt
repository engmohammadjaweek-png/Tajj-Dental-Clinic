package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.converter.CurrencyField
import com.example.converter.CurrencyMath
import com.example.converter.RateField
import com.example.data.ExchangeRateStore
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.math.MathContext

data class ConverterUiState(
    val usdText: String = "",
    val newSypText: String = "",
    val oldSypText: String = "",
    val activeField: CurrencyField? = CurrencyField.USD,
    val oldRateText: String = CurrencyMath.formatPlainResult(CurrencyMath.DEFAULT_OLD_RATE_PER_USD),
    val newRateText: String = CurrencyMath.formatPlainResult(CurrencyMath.DEFAULT_NEW_RATE_PER_USD),
    val activeRateField: RateField? = null,
    val currentValidOldRate: BigDecimal = CurrencyMath.DEFAULT_OLD_RATE_PER_USD,
    val isRateValid: Boolean = true,
    val isDefaultRate: Boolean = true,
    val isLoaded: Boolean = false,
) {
    val hasAnyAmount: Boolean
        get() = usdText.isNotEmpty() || newSypText.isNotEmpty() || oldSypText.isNotEmpty()

    val formattedNewRateSummary: String
        get() = CurrencyMath.formatWithThousands(
            CurrencyMath.oldRateToNewRateText(currentValidOldRate)
        )

    val formattedOldRateSummary: String
        get() = CurrencyMath.formatWithThousands(
            CurrencyMath.formatPlainResult(currentValidOldRate, maxDecimals = 2)
        )
}

class ConverterViewModel(
    private val rateStore: ExchangeRateStore,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ConverterUiState())
    val uiState: StateFlow<ConverterUiState> = _uiState.asStateFlow()

    private var persistJob: Job? = null

    init {
        viewModelScope.launch {
            val savedRate = rateStore.savedOldRateFlow.first()
            _uiState.update { current ->
                // Preserve user edits if they typed before DataStore finished loading.
                if (current.activeRateField != null) {
                    current.copy(isLoaded = true)
                } else {
                    val newRateStr = CurrencyMath.oldRateToNewRateText(savedRate)
                    val oldRateStr = CurrencyMath.formatPlainResult(savedRate, maxDecimals = 2)
                    val activeText = when (current.activeField) {
                        CurrencyField.USD -> current.usdText
                        CurrencyField.NEW_SYP -> current.newSypText
                        CurrencyField.OLD_SYP -> current.oldSypText
                        null -> ""
                    }
                    val converted = current.activeField?.let { field ->
                        CurrencyMath.convert(field, activeText, savedRate)
                    }
                    current.copy(
                        usdText = converted?.usd ?: current.usdText,
                        newSypText = converted?.newSyp ?: current.newSypText,
                        oldSypText = converted?.oldSyp ?: current.oldSypText,
                        oldRateText = oldRateStr,
                        newRateText = newRateStr,
                        currentValidOldRate = savedRate,
                        isRateValid = true,
                        isDefaultRate = CurrencyMath.isDefaultOldRate(savedRate),
                        isLoaded = true,
                    )
                }
            }
        }
    }

    fun onFieldFocused(field: CurrencyField) {
        _uiState.update { current ->
            if (current.activeField == field) current else current.copy(activeField = field)
        }
    }

    fun onRateFieldFocused(field: RateField) {
        _uiState.update { current ->
            if (current.activeRateField == field) current else current.copy(activeRateField = field)
        }
    }

    fun onAmountChanged(source: CurrencyField, rawInput: String) {
        val sanitized = CurrencyMath.sanitizeNumericInput(rawInput)
        _uiState.update { current ->
            val rateForCalc = if (current.isRateValid) current.currentValidOldRate else null
            val result = CurrencyMath.convert(
                source = source,
                sourceRawText = sanitized,
                oldSypPerUsd = rateForCalc,
            )
            current.copy(
                usdText = result.usd,
                newSypText = result.newSyp,
                oldSypText = result.oldSyp,
                activeField = source,
            )
        }
    }

    fun onQuickUsdSelected(amountText: String) {
        onAmountChanged(CurrencyField.USD, amountText)
    }

    fun onClearSingleField(field: CurrencyField) {
        onAmountChanged(field, "")
    }

    fun onClearAllAmounts() {
        _uiState.update { current ->
            current.copy(
                usdText = "",
                newSypText = "",
                oldSypText = "",
            )
        }
    }

    fun onOldRateChanged(rawInput: String) {
        val sanitized = CurrencyMath.sanitizeRateInput(rawInput)
        val parsedOldRate = CurrencyMath.parsePositiveRate(sanitized)

        _uiState.update { current ->
            if (parsedOldRate == null) {
                val active = current.activeField
                current.copy(
                    oldRateText = sanitized,
                    newRateText = "",
                    activeRateField = RateField.OLD_SYP_PER_USD,
                    isRateValid = false,
                    isDefaultRate = false,
                    usdText = if (active == CurrencyField.USD) current.usdText else "",
                    newSypText = if (active == CurrencyField.NEW_SYP) current.newSypText else "",
                    oldSypText = if (active == CurrencyField.OLD_SYP) current.oldSypText else "",
                )
            } else {
                val newRateDisplay = CurrencyMath.oldRateToNewRateText(parsedOldRate)
                val active = current.activeField ?: CurrencyField.USD
                val activeText = when (active) {
                    CurrencyField.USD -> current.usdText
                    CurrencyField.NEW_SYP -> current.newSypText
                    CurrencyField.OLD_SYP -> current.oldSypText
                }
                val converted = CurrencyMath.convert(active, activeText, parsedOldRate)
                current.copy(
                    oldRateText = sanitized,
                    newRateText = newRateDisplay,
                    activeRateField = RateField.OLD_SYP_PER_USD,
                    currentValidOldRate = parsedOldRate,
                    isRateValid = true,
                    isDefaultRate = CurrencyMath.isDefaultOldRate(parsedOldRate),
                    usdText = converted.usd,
                    newSypText = converted.newSyp,
                    oldSypText = converted.oldSyp,
                )
            }
        }

        if (parsedOldRate != null) {
            persistRate(parsedOldRate)
        }
    }

    fun onNewRateChanged(rawInput: String) {
        val sanitized = CurrencyMath.sanitizeRateInput(rawInput)
        val parsedNewRate = CurrencyMath.parsePositiveRate(sanitized)
        val derivedOldRate = parsedNewRate?.multiply(
            CurrencyMath.NEW_TO_OLD_FACTOR,
            MathContext.DECIMAL64,
        )

        _uiState.update { current ->
            if (derivedOldRate == null) {
                val active = current.activeField
                current.copy(
                    oldRateText = "",
                    newRateText = sanitized,
                    activeRateField = RateField.NEW_SYP_PER_USD,
                    isRateValid = false,
                    isDefaultRate = false,
                    usdText = if (active == CurrencyField.USD) current.usdText else "",
                    newSypText = if (active == CurrencyField.NEW_SYP) current.newSypText else "",
                    oldSypText = if (active == CurrencyField.OLD_SYP) current.oldSypText else "",
                )
            } else {
                val oldRateDisplay = CurrencyMath.newRateToOldRateText(parsedNewRate)
                val active = current.activeField ?: CurrencyField.USD
                val activeText = when (active) {
                    CurrencyField.USD -> current.usdText
                    CurrencyField.NEW_SYP -> current.newSypText
                    CurrencyField.OLD_SYP -> current.oldSypText
                }
                val converted = CurrencyMath.convert(active, activeText, derivedOldRate)
                current.copy(
                    oldRateText = oldRateDisplay,
                    newRateText = sanitized,
                    activeRateField = RateField.NEW_SYP_PER_USD,
                    currentValidOldRate = derivedOldRate,
                    isRateValid = true,
                    isDefaultRate = CurrencyMath.isDefaultOldRate(derivedOldRate),
                    usdText = converted.usd,
                    newSypText = converted.newSyp,
                    oldSypText = converted.oldSyp,
                )
            }
        }

        if (derivedOldRate != null) {
            persistRate(derivedOldRate)
        }
    }

    fun onResetRateToDefault() {
        val defaultOld = CurrencyMath.DEFAULT_OLD_RATE_PER_USD
        val defaultOldText = CurrencyMath.formatPlainResult(defaultOld)
        val defaultNewText = CurrencyMath.formatPlainResult(CurrencyMath.DEFAULT_NEW_RATE_PER_USD)

        _uiState.update { current ->
            val active = current.activeField ?: CurrencyField.USD
            val activeText = when (active) {
                CurrencyField.USD -> current.usdText
                CurrencyField.NEW_SYP -> current.newSypText
                CurrencyField.OLD_SYP -> current.oldSypText
            }
            val converted = CurrencyMath.convert(active, activeText, defaultOld)
            current.copy(
                oldRateText = defaultOldText,
                newRateText = defaultNewText,
                activeRateField = null,
                currentValidOldRate = defaultOld,
                isRateValid = true,
                isDefaultRate = true,
                usdText = converted.usd,
                newSypText = converted.newSyp,
                oldSypText = converted.oldSyp,
            )
        }

        persistRate(defaultOld)
    }

    private fun persistRate(rate: BigDecimal) {
        persistJob?.cancel()
        persistJob = viewModelScope.launch {
            rateStore.saveOldRate(rate)
        }
    }

    class Factory(private val rateStore: ExchangeRateStore) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ConverterViewModel(rateStore) as T
        }
    }
}
