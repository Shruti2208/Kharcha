package com.example.kharcha.ui.transactions

import java.text.DateFormatSymbols
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.GregorianCalendar
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit

data class TransactionMonth(val year: Int, val month: Int)

internal fun Calendar.toTransactionMonth() = TransactionMonth(get(Calendar.YEAR), get(Calendar.MONTH) + 1)

internal fun TransactionMonth.shift(months: Int): TransactionMonth =
    GregorianCalendar(year, month - 1, 1).apply { add(Calendar.MONTH, months) }.toTransactionMonth()

internal class TransactionDateLabels(locale: Locale) {
    private val monthNames = DateFormatSymbols.getInstance(locale)
    val shortMonths: Array<String> = monthNames.shortMonths
    val fullMonths: Array<String> = monthNames.months
    private val dayFormat = SimpleDateFormat("EEE, dd MMM yyyy", locale).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }

    fun monthLabel(month: TransactionMonth): String = "${shortMonths[month.month - 1]} ${month.year}"

    fun fullMonthLabel(month: TransactionMonth): String = "${fullMonths[month.month - 1]} ${month.year}"

    fun dayLabel(day: Long): String = dayFormat.format(Date(TimeUnit.DAYS.toMillis(day)))
}
