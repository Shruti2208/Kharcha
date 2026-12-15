package com.example.kharcha.ui.transactions

import java.text.DateFormatSymbols
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.GregorianCalendar
import java.util.Locale

data class TransactionMonth(val year: Int, val month: Int)

internal fun Calendar.toTransactionMonth() = TransactionMonth(get(Calendar.YEAR), get(Calendar.MONTH) + 1)

internal fun TransactionMonth.shift(months: Int): TransactionMonth =
    GregorianCalendar(year, month - 1, 1).apply { add(Calendar.MONTH, months) }.toTransactionMonth()

internal class TransactionDateLabels(locale: Locale) {
    val shortMonths: Array<String> = DateFormatSymbols.getInstance(locale).shortMonths
    private val dayFormat = SimpleDateFormat("EEE, dd MMM yyyy", locale)

    fun monthLabel(month: TransactionMonth): String = "${shortMonths[month.month - 1]} ${month.year}"

    fun dayLabel(month: TransactionMonth, day: Int): String =
        dayFormat.format(GregorianCalendar(month.year, month.month - 1, day).time)
}
