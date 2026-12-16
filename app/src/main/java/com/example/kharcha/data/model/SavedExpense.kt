package com.example.kharcha.data.model

data class SavedExpense(
    val id: Int,
    val title: String,
    val amountInPaise: Long,
    val categoryKey: String,
    val expenseEpochDay: Long,
    val hasPhoto: Boolean = false,
)
