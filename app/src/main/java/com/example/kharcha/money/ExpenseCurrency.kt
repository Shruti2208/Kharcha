package com.example.kharcha.money

import java.math.BigDecimal
import java.math.BigInteger
import java.text.DecimalFormatSymbols
import java.text.NumberFormat
import java.util.Currency
import java.util.Locale

internal class ExpenseCurrency(currencyCode: String, displayLocale: Locale) {
    private val currency = Currency.getInstance(currencyCode)
    val fractionDigits = currency.defaultFractionDigits.also {
        require(it >= 0) { "$currencyCode has no defined minor unit" }
    }
    val symbol: String = currency.getSymbol(displayLocale)

    private val formatter = NumberFormat.getCurrencyInstance(displayLocale).apply {
        this.currency = this@ExpenseCurrency.currency
        minimumFractionDigits = 0
        maximumFractionDigits = fractionDigits
    }
    private val amountPattern = if (fractionDigits == 0) {
        Regex("[0-9]+")
    } else {
        Regex("(?:[0-9]+(?:[.][0-9]{0,$fractionDigits})?|[.][0-9]{1,$fractionDigits})")
    }

    @Synchronized
    fun format(minorUnits: Long): String = formatter.format(BigDecimal.valueOf(minorUnits, fractionDigits))

    @Synchronized
    fun format(minorUnits: BigInteger): String = formatter.format(BigDecimal(minorUnits, fractionDigits))

    fun formatForInput(minorUnits: Long, inputLocale: Locale): String {
        val separator = DecimalFormatSymbols.getInstance(inputLocale).decimalSeparator
        return BigDecimal.valueOf(minorUnits, fractionDigits).toPlainString().replace('.', separator)
    }

    fun parsePositiveMinorUnits(input: String, inputLocale: Locale): Long? =
        parseNonnegativeMinorUnits(input, inputLocale)?.takeIf { it > 0 }

    fun parseNonnegativeMinorUnits(input: String, inputLocale: Locale): Long? {
        val separator = DecimalFormatSymbols.getInstance(inputLocale).decimalSeparator
        val normalized = input.trim().replace(separator, '.')
        if (!amountPattern.matches(normalized)) return null

        return try {
            normalized.toBigDecimal().movePointRight(fractionDigits).longValueExact()
        } catch (_: ArithmeticException) {
            null
        }
    }

    companion object {
        val Default = ExpenseCurrency("INR", Locale.forLanguageTag("en-IN"))
    }
}
