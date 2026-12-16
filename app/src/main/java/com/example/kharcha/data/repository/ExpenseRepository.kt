package com.example.kharcha.data.repository

import com.example.kharcha.data.model.ExpenseCategory
import com.example.kharcha.data.model.ManagedCategory
import com.example.kharcha.data.model.SavedExpense
import kotlinx.coroutines.flow.Flow

/** Reads and writes saved expenses. Room entities belong to the implementation. */
interface ExpenseRepository {
    fun observeExpenses(): Flow<List<SavedExpense>>

    fun observeCategories(): Flow<List<ExpenseCategory>>

    fun observeManagedCategories(): Flow<List<ManagedCategory>>

    suspend fun addCategory(name: String): ExpenseCategory?

    suspend fun deleteUnusedCategory(key: String): Boolean

    suspend fun archiveUsedCategory(key: String): Boolean

    suspend fun getExpense(id: Int): SavedExpense?

    suspend fun getExpensePhoto(id: Int): ByteArray?

    suspend fun addExpense(
        title: String,
        amountInPaise: Long,
        categoryKey: String,
        expenseEpochDay: Long,
        photo: ByteArray? = null,
    )

    suspend fun deleteExpense(id: Int)

    suspend fun updateExpense(expense: SavedExpense, photo: ByteArray?): Boolean
}
