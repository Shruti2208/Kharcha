package com.example.kharcha.ui.home

import com.example.kharcha.data.model.ExpenseCategory

internal sealed interface HomeUiState {
    data object Loading : HomeUiState
    data class Loaded(val expensesByMonth: Map<HomeMonth, List<HomeExpense>>) : HomeUiState
    data object LoadFailed : HomeUiState
}

data class HomeExpense(
    val id: String,
    val title: String,
    val category: ExpenseCategory?,
    val amountInPaise: Long,
    val dayOfMonth: Int,
)
