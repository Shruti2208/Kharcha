package com.example.kharcha.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kharcha.data.model.ExpenseCategory
import com.example.kharcha.data.model.SavedExpense
import com.example.kharcha.data.repository.ExpenseRepository
import com.example.kharcha.ui.transactions.TransactionExpense
import com.example.kharcha.ui.transactions.TransactionMonth
import com.example.kharcha.ui.transactions.toTransactionMonth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.GregorianCalendar
import java.util.TimeZone
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(private val repository: ExpenseRepository) : ViewModel() {
    private val loadAttempt = MutableStateFlow(0)
    private val deletesInProgress = mutableSetOf<Int>()
    private val deleteErrorEvents = Channel<Unit>(Channel.BUFFERED)
    internal val deleteErrors = deleteErrorEvents.receiveAsFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    internal val uiState = loadAttempt.flatMapLatest {
        // Either Room Flow can refresh the category labels and filters.
        combine(repository.observeExpenses(), repository.observeCategories()) { expenses, categories ->
            val loaded: HomeUiState = HomeUiState.Loaded(expenses.toHomeExpensesByMonth(categories), categories)
            loaded
        }
            .onStart { emit(HomeUiState.Loading) }
            .catch { emit(HomeUiState.LoadFailed) }
    }.flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState.Loading)

    internal fun retry() {
        loadAttempt.update { it + 1 }
    }

    internal fun deleteExpense(id: Int) {
        if (!deletesInProgress.add(id)) return

        viewModelScope.launch {
            try {
                repository.deleteExpense(id)
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (_: Exception) {
                deleteErrorEvents.trySend(Unit)
            } finally {
                deletesInProgress.remove(id)
            }
        }
    }
}

private fun List<SavedExpense>.toHomeExpensesByMonth(
    categories: List<ExpenseCategory>,
): Map<TransactionMonth, List<TransactionExpense>> {
    // Read the stored calendar day in UTC so the device time zone cannot shift it.
    val date = GregorianCalendar(TimeZone.getTimeZone("UTC"))
    val categoriesByKey = categories.associateBy { it.storageKey }
    val expensesByMonth = mutableMapOf<TransactionMonth, MutableList<TransactionExpense>>()

    for (expense in this) {
        date.timeInMillis = TimeUnit.DAYS.toMillis(expense.expenseEpochDay)
        expensesByMonth.getOrPut(date.toTransactionMonth()) { mutableListOf() }.add(
            TransactionExpense(
                id = expense.id,
                title = expense.title,
                category = categoriesByKey[expense.categoryKey],
                amountInPaise = expense.amountInPaise,
                expenseEpochDay = expense.expenseEpochDay,
                hasPhoto = expense.hasPhoto,
            ),
        )
    }
    return expensesByMonth
}
