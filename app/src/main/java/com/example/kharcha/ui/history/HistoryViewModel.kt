package com.example.kharcha.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kharcha.data.model.MonthSummary
import com.example.kharcha.data.model.SavedExpense
import com.example.kharcha.data.repository.ExpenseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import java.math.BigInteger
import java.util.Calendar
import java.util.GregorianCalendar
import java.util.TimeZone
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@HiltViewModel
class HistoryViewModel @Inject constructor(repository: ExpenseRepository) : ViewModel() {
    internal val uiState: StateFlow<HistoryUiState> = repository.observeExpenses()
        // Room emits the full expense list after a change. The type arguments describe one input and output.
        .map<List<SavedExpense>, HistoryUiState> { expenses ->
            HistoryUiState.Loaded(expenses.toMonthSummaries())
        }
        // These operators turn the start of collection and upstream errors into states the screen can render.
        .onStart { emit(HistoryUiState.Loading) }
        .catch { emit(HistoryUiState.LoadFailed) }
        // Run the upstream grouping off the main thread.
        .flowOn(Dispatchers.Default)
        // Keep the latest state and wait five seconds after the last collector leaves before stopping the query.
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HistoryUiState.Loading)
}

private data class HistoryMonth(val year: Int, val month: Int)

// Calendar uses zero-based months. The summary uses January = 1.
private fun Calendar.toHistoryMonth() = HistoryMonth(get(Calendar.YEAR), get(Calendar.MONTH) + 1)

// This extension lets us call expenses.toMonthSummaries(). Inside it, this is the expense list.
private fun List<SavedExpense>.toMonthSummaries(): List<MonthSummary> {
    val currentMonth = GregorianCalendar().toHistoryMonth()
    // Interpret stored expense days in UTC so the month stays the one the user selected.
    val date = GregorianCalendar(TimeZone.getTimeZone("UTC"))
    val chronological = compareBy<HistoryMonth> { it.year }.thenBy { it.month }

    // The lambda returns a year-and-month key for each group. A negative comparison means an earlier month.
    return groupBy { expense ->
        date.timeInMillis = TimeUnit.DAYS.toMillis(expense.expenseEpochDay)
        date.toHistoryMonth()
    }.filterKeys { month -> chronological.compare(month, currentMonth) < 0 }
        .toSortedMap(chronological.reversed())
        // Destructure each map entry into the month key and its list of expenses.
        .map { (month, expenses) ->
            MonthSummary(
                year = month.year.toString(),
                month = month.month.toString(),
                // Fold starts at zero and passes the running total into each addition.
                totalInPaise = expenses.fold(BigInteger.ZERO) { total, expense ->
                    total + BigInteger.valueOf(expense.amountInPaise)
                },
                expenseCount = expenses.size,
            )
        }
}
