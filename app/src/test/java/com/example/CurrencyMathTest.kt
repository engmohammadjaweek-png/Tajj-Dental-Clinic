package com.example

import com.example.converter.CurrencyField
import com.example.converter.CurrencyMath
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal

class CurrencyMathTest {

    @Test
    fun convertFromUsd_withDefaultRate_returnsExactNewAndOldSyp() {
        val result = CurrencyMath.convert(
            source = CurrencyField.USD,
            sourceRawText = "10",
            oldSypPerUsd = BigDecimal("15000"),
        )
        assertEquals("10", result.usd)
        assertEquals("1500", result.newSyp)
        assertEquals("150000", result.oldSyp)
    }

    @Test
    fun convertFromNewSyp_withDefaultRate_returnsExactUsdAndOldSyp() {
        val result = CurrencyMath.convert(
            source = CurrencyField.NEW_SYP,
            sourceRawText = "300",
            oldSypPerUsd = BigDecimal("15000"),
        )
        assertEquals("2", result.usd)
        assertEquals("300", result.newSyp)
        assertEquals("30000", result.oldSyp)
    }

    @Test
    fun convertFromOldSyp_withDefaultRate_returnsExactUsdAndNewSyp() {
        val result = CurrencyMath.convert(
            source = CurrencyField.OLD_SYP,
            sourceRawText = "7500",
            oldSypPerUsd = BigDecimal("15000"),
        )
        assertEquals("0.5", result.usd)
        assertEquals("75", result.newSyp)
        assertEquals("7500", result.oldSyp)
    }

    @Test
    fun convertFromSource_preservesTrailingDecimalPointWithoutOverwritingUserInput() {
        val result = CurrencyMath.convert(
            source = CurrencyField.USD,
            sourceRawText = "12.",
            oldSypPerUsd = BigDecimal("15000"),
        )
        assertEquals("12.", result.usd)
        assertEquals("1800", result.newSyp)
        assertEquals("180000", result.oldSyp)
    }

    @Test
    fun convertWithEmptyOrZeroRate_neverProducesNaNOrInfinity() {
        val emptyInput = CurrencyMath.convert(
            source = CurrencyField.USD,
            sourceRawText = "",
            oldSypPerUsd = BigDecimal("15000"),
        )
        assertEquals("", emptyInput.usd)
        assertEquals("", emptyInput.newSyp)
        assertEquals("", emptyInput.oldSyp)

        val zeroRate = CurrencyMath.convert(
            source = CurrencyField.USD,
            sourceRawText = "100",
            oldSypPerUsd = BigDecimal.ZERO,
        )
        assertEquals("100", zeroRate.usd)
        assertEquals("", zeroRate.newSyp)
        assertEquals("", zeroRate.oldSyp)
        assertNull(CurrencyMath.parsePositiveRate("0"))
    }

    @Test
    fun convertFromNewSyp_withInvalidRate_stillConvertsToOldSyp() {
        val result = CurrencyMath.convert(
            source = CurrencyField.NEW_SYP,
            sourceRawText = "5",
            oldSypPerUsd = null,
        )
        assertEquals("", result.usd)
        assertEquals("5", result.newSyp)
        assertEquals("500", result.oldSyp)
    }

    @Test
    fun sanitizeNumericInput_normalizesArabicDigitsAndDecimalSeparator() {
        assertEquals("12500.5", CurrencyMath.sanitizeNumericInput("١٢,٥٠٠٫٥"))
        assertEquals("0.75", CurrencyMath.sanitizeNumericInput(".75"))
        assertEquals("100.2599", CurrencyMath.sanitizeNumericInput("100.25.99"))
    }

    @Test
    fun formatWithThousands_addsCommasAndPreservesDecimals() {
        assertEquals("", CurrencyMath.formatWithThousands(""))
        assertEquals("150", CurrencyMath.formatWithThousands("150"))
        assertEquals("15,000", CurrencyMath.formatWithThousands("15000"))
        assertEquals("1,500,000.75", CurrencyMath.formatWithThousands("1500000.75"))
        assertEquals("15,000.", CurrencyMath.formatWithThousands("15000."))
    }

    @Test
    fun rateHelpers_detectDefaultAndConvertBidirectionally() {
        assertTrue(CurrencyMath.isDefaultOldRate(BigDecimal("15000")))
        assertFalse(CurrencyMath.isDefaultOldRate(BigDecimal("14000")))
        assertEquals("150", CurrencyMath.oldRateToNewRateText(BigDecimal("15000")))
        assertEquals("145.5", CurrencyMath.oldRateToNewRateText(BigDecimal("14550")))
        assertEquals("14550", CurrencyMath.newRateToOldRateText(BigDecimal("145.5")))
    }
}
