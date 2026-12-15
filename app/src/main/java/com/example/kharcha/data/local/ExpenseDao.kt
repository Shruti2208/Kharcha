package com.example.kharcha.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {
    @Insert
    suspend fun insertExpense(expense: ExpenseEntity): Long

    @Insert
    suspend fun insertAll(expenses: List<ExpenseEntity>)

    @Query("SELECT * FROM expenses ORDER BY id")
    suspend fun getAllForBackup(): List<ExpenseEntity>

    @Query("DELETE FROM expenses")
    suspend fun deleteAll()

    @Query("SELECT * FROM expenses ORDER BY expenseEpochDay DESC, createdAtEpochMillis DESC, id DESC")
    fun observeExpenses(): Flow<List<ExpenseEntity>>

    @Query("SELECT * FROM expenses WHERE id = :id")
    suspend fun getExpense(id: Int): ExpenseEntity?

    @Query("""
        UPDATE expenses SET title = :title, amountInPaise = :amountInPaise,
            categoryKey = :categoryKey, expenseEpochDay = :expenseEpochDay
        WHERE id = :id
    """)
    suspend fun updateExpense(
        id: Int,
        title: String,
        amountInPaise: Long,
        categoryKey: String,
        expenseEpochDay: Long,
    ): Int

    @Query("DELETE FROM expenses WHERE id = :id")
    suspend fun deleteExpense(id: Int)
}
