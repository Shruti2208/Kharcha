package com.example.kharcha.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kharcha.data.model.ExpenseCategory
import com.example.kharcha.data.model.SavedExpense
import com.example.kharcha.data.repository.ExpenseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import java.util.Calendar
import java.util.GregorianCalendar
import java.util.TimeZone
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(repository: ExpenseRepository) : ViewModel() {
    private val loadAttempt = MutableStateFlow(0)

    @OptIn(ExperimentalCoroutinesApi::class)
    internal val uiState = loadAttempt.flatMapLatest {
        repository.observeExpenses()
            .map<List<SavedExpense>, HomeUiState> { HomeUiState.Loaded(it.toHomeExpensesByMonth()) }
            .onStart { emit(HomeUiState.Loading) }
            .catch { emit(HomeUiState.LoadFailed) }
    }.flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState.Loading)

    internal fun retry() {
        loadAttempt.update { it + 1 }
    }
}

private fun List<SavedExpense>.toHomeExpensesByMonth(): Map<HomeMonth, List<HomeExpense>> {
    // Read the stored calendar day in UTC so the device time zone cannot shift it.
    val date = GregorianCalendar(TimeZone.getTimeZone("UTC"))
    val categories = ExpenseCategory.entries.associateBy { it.storageKey }
    val expensesByMonth = mutableMapOf<HomeMonth, MutableList<HomeExpense>>()

    for (expense in this) {
        date.timeInMillis = TimeUnit.DAYS.toMillis(expense.expenseEpochDay)
        expensesByMonth.getOrPut(date.toHomeMonth()) { mutableListOf() }.add(
            HomeExpense(
                id = expense.id.toString(),
                title = expense.title,
                category = categories[expense.categoryKey],
                amountInPaise = expense.amountInPaise,
                dayOfMonth = date.get(Calendar.DAY_OF_MONTH),
            ),
        )
    }
    return expensesByMonth
}
