package com.example.kharcha.ui.analytics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kharcha.data.model.CategoryTotal
import com.example.kharcha.data.model.MonthlyTotal
import com.example.kharcha.data.model.SavedExpense
import com.example.kharcha.data.repository.ExpenseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import java.math.BigInteger
import java.util.Calendar
import java.util.GregorianCalendar
import java.util.TimeZone
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@HiltViewModel
class AnalyticsViewModel @Inject constructor(repository: ExpenseRepository) : ViewModel() {
    internal val uiState: StateFlow<AnalyticsUiState> =
        combine(repository.observeExpenses(), repository.observeCategories()) { expenses, categories ->
            val currentMonth = GregorianCalendar().toAnalyticsMonth()
            val loaded: AnalyticsUiState = summarizeAnalytics(expenses, currentMonth.year, currentMonth.month)
                .copy(categories = categories)
            loaded
        }
        .onStart { emit(AnalyticsUiState.Loading) }
        .catch { emit(AnalyticsUiState.LoadFailed) }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AnalyticsUiState.Loading)
}

private data class AnalyticsMonth(val year: Int, val month: Int)

private fun Calendar.toAnalyticsMonth() = AnalyticsMonth(get(Calendar.YEAR), get(Calendar.MONTH) + 1)

internal fun summarizeAnalytics(
    expenses: List<SavedExpense>,
    reportingYear: Int,
    reportingMonth: Int,
): AnalyticsUiState.Loaded {
    val calendar = GregorianCalendar(TimeZone.getTimeZone("UTC"))
    calendar.clear()
    calendar.set(reportingYear, reportingMonth - 1, 1)
    calendar.add(Calendar.MONTH, -5)

    // Build the month entries first so gaps in Room still produce zero-height bars.
    val trendMonths = List(6) {
        val month = calendar.toAnalyticsMonth()
        calendar.add(Calendar.MONTH, 1)
        month
    }

    // Expense dates are stored as UTC calendar days. Grouping in UTC preserves those dates.
    val expensesByMonth = expenses.groupBy { expense ->
        calendar.timeInMillis = TimeUnit.DAYS.toMillis(expense.expenseEpochDay)
        calendar.toAnalyticsMonth()
    }
    val categoryTotals = expensesByMonth[trendMonths.last()].orEmpty()
        .groupBy { it.categoryKey }
        .toSortedMap()
        .map { (category, entries) -> CategoryTotal(category, entries.totalInPaise()) }

    val monthlyTrend = trendMonths.map { month ->
        MonthlyTotal(
            year = month.year.toLong(),
            month = month.month,
            totalInPaise = expensesByMonth[month].orEmpty().totalInPaise(),
        )
    }

    return AnalyticsUiState.Loaded(categoryTotals = categoryTotals, monthlyTrend = monthlyTrend)
}

private fun List<SavedExpense>.totalInPaise(): BigInteger =
    fold(BigInteger.ZERO) { total, expense -> total + BigInteger.valueOf(expense.amountInPaise) }
