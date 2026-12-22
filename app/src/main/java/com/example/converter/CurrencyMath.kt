package com.example.converter

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

enum class CurrencyField {
    USD,
    NEW_SYP,
    OLD_SYP,
}

enum class RateField {
    OLD_SYP_PER_USD,
    NEW_SYP_PER_USD,
}

data class ConversionOutput(
    val usd: String,
    val newSyp: String,
    val oldSyp: String,
)

object CurrencyMath {
    val NEW_TO_OLD_FACTOR: BigDecimal = BigDecimal("100")
    val DEFAULT_OLD_RATE_PER_USD: BigDecimal = BigDecimal("15000")
    val DEFAULT_NEW_RATE_PER_USD: BigDecimal = BigDecimal("150")

    private const val MAX_INTEGER_DIGITS = 15
    private const val MAX_DECIMAL_DIGITS = 4
    private const val RATE_MAX_INTEGER_DIGITS = 12
    private const val RATE_MAX_DECIMAL_DIGITS = 4

    /**
     * Normalizes Arabic/Persian numerals and separators, strips invalid characters,
     * and enforces safe numeric length bounds so BigDecimal never overflows or emits NaN/Infinity.
     */
    fun sanitizeNumericInput(
        raw: String,
        maxIntegerDigits: Int = MAX_INTEGER_DIGITS,
        maxDecimalDigits: Int = MAX_DECIMAL_DIGITS,
    ): String {
        val builder = StringBuilder(raw.length)
        var hasDecimal = false
        var intDigits = 0
        var decDigits = 0

        for (ch in raw) {
            val normalized = when (ch) {
                in '٠'..'٩' -> '0' + (ch - '٠')
                in '۰'..'۹' -> '0' + (ch - '۰')
                '٫', ',' -> if (ch == '٫') '.' else continue // skip ASCII comma, map Arabic decimal point
                '٬', ' ', '\u00A0', '_' -> continue
                else -> ch
            }

            when {
                normalized in '0'..'9' -> {
                    if (hasDecimal) {
                        if (decDigits < maxDecimalDigits) {
                            builder.append(normalized)
                            decDigits++
                        }
                    } else {
                        if (intDigits < maxIntegerDigits) {
                            builder.append(normalized)
                            intDigits++
                        }
                    }
                }
                normalized == '.' && !hasDecimal -> {
                    hasDecimal = true
                    if (builder.isEmpty()) {
                        builder.append('0')
                        intDigits = 1
                    }
                    builder.append('.')
                }
            }
        }
        return builder.toString()
    }

    fun sanitizeRateInput(raw: String): String =
        sanitizeNumericInput(
            raw = raw,
            maxIntegerDigits = RATE_MAX_INTEGER_DIGITS,
            maxDecimalDigits = RATE_MAX_DECIMAL_DIGITS,
        )

    /**
     * Safely parses a positive or zero BigDecimal from sanitized numeric text.
     * Returns null when empty, malformed, negative, or exceeding sanity limits.
     */
    fun parseNonNegative(raw: String): BigDecimal? {
        val cleaned = sanitizeNumericInput(raw)
        if (cleaned.isEmpty() || cleaned == ".") return null
        val candidate = if (cleaned.endsWith(".")) cleaned.dropLast(1) else cleaned
        if (candidate.isEmpty()) return null
        return runCatching {
            val value = BigDecimal(candidate)
            if (value.compareTo(BigDecimal.ZERO) < 0) null else value
        }.getOrNull()
    }

    fun parsePositiveRate(raw: String): BigDecimal? {
        val parsed = parseNonNegative(raw) ?: return null
        return if (parsed.compareTo(BigDecimal.ZERO) > 0) parsed else null
    }

    /**
     * Converts from [source] keeping [sourceRawText] untouched to eliminate feedback loops
     * and never overwrite what the user is actively typing.
     */
    fun convert(
        source: CurrencyField,
        sourceRawText: String,
        oldSypPerUsd: BigDecimal?,
    ): ConversionOutput {
        val sanitizedSource = sourceRawText
        if (sanitizedSource.isEmpty()) {
            return ConversionOutput(usd = "", newSyp = "", oldSyp = "")
        }

        val amount = parseNonNegative(sanitizedSource)
        if (amount == null) {
            return when (source) {
                CurrencyField.USD -> ConversionOutput(sanitizedSource, "", "")
                CurrencyField.NEW_SYP -> ConversionOutput("", sanitizedSource, "")
                CurrencyField.OLD_SYP -> ConversionOutput("", "", sanitizedSource)
            }
        }

        val validRate = oldSypPerUsd?.takeIf { it.compareTo(BigDecimal.ZERO) > 0 }

        return when (source) {
            CurrencyField.USD -> {
                if (validRate == null) {
                    ConversionOutput(usd = sanitizedSource, newSyp = "", oldSyp = "")
                } else {
                    val oldAmount = amount.multiply(validRate, MathContext.DECIMAL64)
                    val newAmount = oldAmount.divide(NEW_TO_OLD_FACTOR, 6, RoundingMode.HALF_UP)
                    ConversionOutput(
                        usd = sanitizedSource,
                        newSyp = formatPlainResult(newAmount, maxDecimals = 2),
                        oldSyp = formatPlainResult(oldAmount, maxDecimals = 2),
                    )
                }
            }
            CurrencyField.NEW_SYP -> {
                val oldAmount = amount.multiply(NEW_TO_OLD_FACTOR, MathContext.DECIMAL64)
                val usdText = if (validRate == null) {
                    ""
                } else {
                    val usdAmount = oldAmount.divide(validRate, 6, RoundingMode.HALF_UP)
                    formatUsdResult(usdAmount)
                }
                ConversionOutput(
                    usd = usdText,
                    newSyp = sanitizedSource,
                    oldSyp = formatPlainResult(oldAmount, maxDecimals = 2),
                )
            }
            CurrencyField.OLD_SYP -> {
                val newAmount = amount.divide(NEW_TO_OLD_FACTOR, 6, RoundingMode.HALF_UP)
                val usdText = if (validRate == null) {
                    ""
                } else {
                    val usdAmount = amount.divide(validRate, 6, RoundingMode.HALF_UP)
                    formatUsdResult(usdAmount)
                }
                ConversionOutput(
                    usd = usdText,
                    newSyp = formatPlainResult(newAmount, maxDecimals = 2),
                    oldSyp = sanitizedSource,
                )
            }
        }
    }

    fun formatUsdResult(value: BigDecimal): String {
        val absVal = value.abs()
        val decimals = when {
            absVal.compareTo(BigDecimal.ZERO) == 0 -> 0
            absVal < BigDecimal("0.01") -> 4
            else -> 2
        }
        return formatPlainResult(value, maxDecimals = decimals)
    }

    fun formatPlainResult(value: BigDecimal, maxDecimals: Int = 2): String {
        val rounded = value.setScale(maxDecimals, RoundingMode.HALF_UP).stripTrailingZeros()
        val normalized = if (rounded.compareTo(BigDecimal.ZERO) == 0) BigDecimal.ZERO else rounded
        return normalized.toPlainString()
    }

    fun oldRateToNewRateText(oldRate: BigDecimal): String =
        formatPlainResult(oldRate.divide(NEW_TO_OLD_FACTOR, 6, RoundingMode.HALF_UP), maxDecimals = 4)

    fun newRateToOldRateText(newRate: BigDecimal): String =
        formatPlainResult(newRate.multiply(NEW_TO_OLD_FACTOR, MathContext.DECIMAL64), maxDecimals = 2)

    /**
     * Inserts ASCII thousands commas into a plain numeric string without altering decimal precision
     * or stripping a trailing decimal point (e.g. "15000." -> "15,000.").
     */
    fun formatWithThousands(raw: String): String {
        if (raw.isEmpty()) return ""
        val dotIndex = raw.indexOf('.')
        val integerPart = if (dotIndex >= 0) raw.substring(0, dotIndex) else raw
        val decimalPart = if (dotIndex >= 0) raw.substring(dotIndex) else ""

        if (integerPart.isEmpty()) return decimalPart

        val formattedInt = StringBuilder(integerPart.length + integerPart.length / 3)
        val len = integerPart.length
        for (i in 0 until len) {
            formattedInt.append(integerPart[i])
            val remaining = len - i - 1
            if (remaining > 0 && remaining % 3 == 0 && integerPart[i] != '-') {
                formattedInt.append(',')
            }
        }
        return formattedInt.toString() + decimalPart
    }

    fun isDefaultOldRate(rate: BigDecimal?): Boolean =
        rate != null && rate.compareTo(DEFAULT_OLD_RATE_PER_USD) == 0
}
