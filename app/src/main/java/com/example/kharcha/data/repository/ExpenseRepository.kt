package com.example.kharcha.data.repository

import com.example.kharcha.data.model.SavedExpense
import kotlinx.coroutines.flow.Flow

/** Reads and writes saved expenses. Room entities belong to the implementation. */
interface ExpenseRepository {
    fun observeExpenses(): Flow<List<SavedExpense>>

    suspend fun getExpense(id: Int): SavedExpense?

    suspend fun addExpense(
        title: String,
        amountInPaise: Long,
        categoryKey: String,
        expenseEpochDay: Long,
    )

    suspend fun deleteExpense(id: Int)

    suspend fun updateExpense(expense: SavedExpense): Boolean
}
