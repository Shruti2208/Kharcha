package com.example.kharcha.ui.addexpense

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kharcha.data.repository.ExpenseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import javax.inject.Inject

internal enum class ExpenseSaveState {
    Idle, Saving, Saved, Failed,
}

@HiltViewModel
class AddExpenseViewModel @Inject constructor(
    private val repository: ExpenseRepository,
) : ViewModel() {
    private val _saveState = MutableStateFlow(ExpenseSaveState.Idle)
    internal val saveState = _saveState.asStateFlow()

    internal fun saveExpense(
        title: String,
        amountInPaise: Long,
        categoryKey: String,
        selectedDateUtcMillis: Long,
    ) {
        val current = _saveState.value
        if (current == ExpenseSaveState.Saving || current == ExpenseSaveState.Saved) return
        // Claim the save before starting the coroutine so rapid taps can't launch two inserts.
        if (!_saveState.compareAndSet(current, ExpenseSaveState.Saving)) return

        viewModelScope.launch {
            try {
                repository.addExpense(
                    title = title.trim(),
                    amountInPaise = amountInPaise,
                    categoryKey = categoryKey,
                    // The date picker gives us UTC midnight for the chosen calendar day.
                    expenseEpochDay = TimeUnit.MILLISECONDS.toDays(selectedDateUtcMillis),
                )
                _saveState.value = ExpenseSaveState.Saved
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (_: Exception) {
                _saveState.value = ExpenseSaveState.Failed
            }
        }
    }
}
