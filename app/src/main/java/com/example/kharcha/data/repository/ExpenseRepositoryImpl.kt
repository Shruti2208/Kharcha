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
        entities.map { entity ->
            SavedExpense(
                id = entity.id,
                title = entity.title,
                amountInPaise = entity.amountInPaise,
                categoryKey = entity.categoryKey,
                expenseEpochDay = entity.expenseEpochDay,
            )
        }
    }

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
}
