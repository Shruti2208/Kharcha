package com.example.kharcha.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {
    @Insert
    suspend fun insertExpense(ingredient: ExpenseEntity)

    @Query("SELECT * FROM expenses ORDER BY expenseEpochDay DESC, createdAtEpochMillis DESC, id DESC")
    fun observeExpenses(): Flow<List<ExpenseEntity>>

    @Query("DELETE FROM expenses WHERE id = :id")
    suspend fun deleteExpense(id: Int)
}
