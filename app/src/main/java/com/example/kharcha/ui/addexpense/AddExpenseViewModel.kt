package com.example.kharcha.ui.addexpense

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kharcha.data.model.SavedExpense
import com.example.kharcha.data.repository.ExpenseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import javax.inject.Inject

internal const val EXPENSE_ID_ARG = "expenseId"

internal enum class ExpenseSaveState {
    Idle, Saving, Saved, Failed,
}

internal sealed interface ExpenseFormState {
    data object Loading : ExpenseFormState
    data object Unavailable : ExpenseFormState
    data class Ready(val expense: SavedExpense?) : ExpenseFormState
}

@HiltViewModel
class AddExpenseViewModel @Inject constructor(
    private val repository: ExpenseRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {
    private val expenseId = savedStateHandle.get<Int>(EXPENSE_ID_ARG)
    internal val isEditing = expenseId != null
    private val _formState = MutableStateFlow<ExpenseFormState>(
        if (isEditing) ExpenseFormState.Loading else ExpenseFormState.Ready(null),
    )
    internal val formState = _formState.asStateFlow()
    private val _saveState = MutableStateFlow(ExpenseSaveState.Idle)
    internal val saveState = _saveState.asStateFlow()

    init {
        if (expenseId != null) {
            viewModelScope.launch {
                _formState.value = try {
                    val expense = repository.getExpense(expenseId)
                    if (expense == null) ExpenseFormState.Unavailable else ExpenseFormState.Ready(expense)
                } catch (cancellation: CancellationException) {
                    throw cancellation
                } catch (_: Exception) {
                    ExpenseFormState.Unavailable
                }
            }
        }
    }

    internal fun saveExpense(
        title: String,
        amountInPaise: Long,
        categoryKey: String,
        selectedDateUtcMillis: Long,
    ) {
        val form = _formState.value as? ExpenseFormState.Ready ?: return
        val current = _saveState.value
        if (current == ExpenseSaveState.Saving || current == ExpenseSaveState.Saved) return
        // Claim the save before starting the coroutine so rapid taps can't launch two inserts.
        if (!_saveState.compareAndSet(current, ExpenseSaveState.Saving)) return

        viewModelScope.launch {
            try {
                val expenseEpochDay = TimeUnit.MILLISECONDS.toDays(selectedDateUtcMillis)
                val original = form.expense
                if (original == null) {
                    repository.addExpense(title.trim(), amountInPaise, categoryKey, expenseEpochDay)
                    _saveState.value = ExpenseSaveState.Saved
                } else {
                    val updated = repository.updateExpense(
                        original.copy(
                            title = title.trim(),
                            amountInPaise = amountInPaise,
                            categoryKey = categoryKey,
                            expenseEpochDay = expenseEpochDay,
                        ),
                    )
                    _saveState.value = if (updated) ExpenseSaveState.Saved else ExpenseSaveState.Failed
                }
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (_: Exception) {
                _saveState.value = ExpenseSaveState.Failed
            }
        }
    }
}
