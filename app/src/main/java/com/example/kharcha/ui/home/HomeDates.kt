package com.example.kharcha.ui.home

import java.text.DateFormatSymbols
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.GregorianCalendar
import java.util.Locale

data class HomeMonth(val year: Int, val month: Int)

internal fun Calendar.toHomeMonth() = HomeMonth(get(Calendar.YEAR), get(Calendar.MONTH) + 1)

internal fun HomeMonth.shift(months: Int): HomeMonth =
    GregorianCalendar(year, month - 1, 1).apply { add(Calendar.MONTH, months) }.toHomeMonth()

internal class HomeDateLabels(locale: Locale) {
    val shortMonths: Array<String> = DateFormatSymbols.getInstance(locale).shortMonths
    private val dayFormat = SimpleDateFormat("EEE, dd MMM yyyy", locale)

    fun monthLabel(month: HomeMonth): String = "${shortMonths[month.month - 1]} ${month.year}"

    fun dayLabel(month: HomeMonth, day: Int): String =
        dayFormat.format(GregorianCalendar(month.year, month.month - 1, day).time)
}
