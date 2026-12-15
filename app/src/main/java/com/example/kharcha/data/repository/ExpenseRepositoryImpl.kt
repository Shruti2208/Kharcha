package com.example.kharcha.data.repository

import com.example.kharcha.data.local.ExpenseDao
import com.example.kharcha.data.local.ExpenseEntity
import com.example.kharcha.data.model.SavedExpense
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class ExpenseRepositoryImpl @Inject constructor(
    private val expenseDao: ExpenseDao,
) : ExpenseRepository {
    override fun observeExpenses(): Flow<List<SavedExpense>> = expenseDao.observeExpenses().map { entities ->
        entities.map(ExpenseEntity::toSavedExpense)
    }

    override suspend fun getExpense(id: Int): SavedExpense? = expenseDao.getExpense(id)?.toSavedExpense()

    override suspend fun addExpense(
        title: String,
        amountInPaise: Long,
        categoryKey: String,
        expenseEpochDay: Long,
    ) {
        val expense = ExpenseEntity(
            title = title,
            amountInPaise = amountInPaise,
            categoryKey = categoryKey,
            expenseEpochDay = expenseEpochDay,
            // Record when the user saved the expense, even for a backdated entry.
            createdAtEpochMillis = System.currentTimeMillis(),
        )
        expenseDao.insertExpense(expense)
    }

    override suspend fun deleteExpense(id: Int) {
        expenseDao.deleteExpense(id)
    }

    override suspend fun updateExpense(expense: SavedExpense): Boolean = expenseDao.updateExpense(
        id = expense.id,
        title = expense.title,
        amountInPaise = expense.amountInPaise,
        categoryKey = expense.categoryKey,
        expenseEpochDay = expense.expenseEpochDay,
    ) == 1
}

private fun ExpenseEntity.toSavedExpense() = SavedExpense(id, title, amountInPaise, categoryKey, expenseEpochDay)
