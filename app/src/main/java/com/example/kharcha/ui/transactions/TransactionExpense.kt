package com.example.kharcha.ui.transactions

import com.example.kharcha.data.model.ExpenseCategory

data class TransactionExpense(
    val id: Int,
    val title: String,
    val category: ExpenseCategory?,
    val amountInPaise: Long,
    val expenseEpochDay: Long,
    val hasPhoto: Boolean = false,
)
