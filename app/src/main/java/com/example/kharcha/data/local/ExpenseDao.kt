package com.example.kharcha.data.local

import androidx.room.Dao
import androidx.room.Embedded
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

// Read attachment presence without loading the stored image bytes.
private const val EXPENSES_WITH_PHOTO = """
    SELECT expenses.*, expense_photos.expenseId IS NOT NULL AS hasPhoto
    FROM expenses LEFT JOIN expense_photos ON expense_photos.expenseId = expenses.id
"""

data class ExpenseWithPhoto(@Embedded val expense: ExpenseEntity, val hasPhoto: Boolean)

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

    @Query(
        EXPENSES_WITH_PHOTO + "ORDER BY expenses.expenseEpochDay DESC, expenses.createdAtEpochMillis DESC, expenses.id DESC",
    )
    fun observeExpenses(): Flow<List<ExpenseWithPhoto>>

    @Query(EXPENSES_WITH_PHOTO + "WHERE expenses.id = :id")
    suspend fun getExpense(id: Int): ExpenseWithPhoto?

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
