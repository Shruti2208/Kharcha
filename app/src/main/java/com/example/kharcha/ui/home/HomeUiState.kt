package com.example.kharcha.ui.home

import com.example.kharcha.data.model.ExpenseCategory

internal sealed interface HomeUiState {
    data object Loading : HomeUiState
    data class Loaded(
        val expensesByMonth: Map<HomeMonth, List<HomeExpense>>,
        val categories: List<ExpenseCategory> = ExpenseCategory.defaults,
    ) : HomeUiState
    data object LoadFailed : HomeUiState
}

data class HomeExpense(
    val id: Int,
    val title: String,
    val category: ExpenseCategory?,
    val amountInPaise: Long,
    val dayOfMonth: Int,
)
