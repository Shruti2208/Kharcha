package com.example.kharcha.ui.home

import com.example.kharcha.data.model.ExpenseCategory
import com.example.kharcha.ui.transactions.TransactionExpense
import com.example.kharcha.ui.transactions.TransactionMonth

internal sealed interface HomeUiState {
    data object Loading : HomeUiState
    data class Loaded(
        val expensesByMonth: Map<TransactionMonth, List<TransactionExpense>>,
        val categories: List<ExpenseCategory> = ExpenseCategory.defaults,
    ) : HomeUiState
    data object LoadFailed : HomeUiState
}
