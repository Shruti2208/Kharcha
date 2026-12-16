package com.example.kharcha.data.repository

import androidx.room.withTransaction
import com.example.kharcha.data.local.CustomCategoryDao
import com.example.kharcha.data.local.CustomCategoryEntity
import com.example.kharcha.data.local.ExpenseDao
import com.example.kharcha.data.local.ExpenseDatabase
import com.example.kharcha.data.local.ExpenseEntity
import com.example.kharcha.data.local.ExpensePhotoEntity
import com.example.kharcha.data.local.ExpenseWithPhoto
import com.example.kharcha.data.model.ExpenseCategory
import com.example.kharcha.data.model.MAX_CATEGORY_NAME_LENGTH
import com.example.kharcha.data.model.ManagedCategory
import com.example.kharcha.data.model.SavedExpense
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Locale
import java.util.UUID
import javax.inject.Inject

class ExpenseRepositoryImpl @Inject constructor(
    private val expenseDao: ExpenseDao,
    private val customCategoryDao: CustomCategoryDao,
    private val database: ExpenseDatabase,
) : ExpenseRepository {
    private val photoDao = database.expensePhotoDao()

    override fun observeExpenses(): Flow<List<SavedExpense>> = expenseDao.observeExpenses().map { rows ->
        rows.map(ExpenseWithPhoto::toSavedExpense)
    }

    override fun observeCategories(): Flow<List<ExpenseCategory>> = customCategoryDao.observeCategories().map { rows ->
        ExpenseCategory.defaults + rows.map(CustomCategoryEntity::toExpenseCategory)
    }

    override fun observeManagedCategories(): Flow<List<ManagedCategory>> =
        customCategoryDao.observeCategoryUsage().map { rows ->
            rows.map { ManagedCategory(it.category.toExpenseCategory(), it.hasExpenses) }
        }

    override suspend fun deleteUnusedCategory(key: String): Boolean = customCategoryDao.deleteUnused(key) == 1

    override suspend fun archiveUsedCategory(key: String): Boolean = customCategoryDao.archiveUsed(key) == 1

    override suspend fun addCategory(name: String): ExpenseCategory? {
        val trimmed = name.trim()
        require(trimmed.isNotEmpty() && trimmed.length <= MAX_CATEGORY_NAME_LENGTH)
        val normalized = trimmed.lowercase(Locale.ROOT)
        if (ExpenseCategory.defaults.any { it.name.lowercase(Locale.ROOT) == normalized }) return null

        val category = ExpenseCategory("custom-${UUID.randomUUID()}", trimmed)
        val row = CustomCategoryEntity(category.storageKey, category.name, normalized)
        return if (customCategoryDao.insert(row) == -1L) null else category
    }

    override suspend fun getExpense(id: Int): SavedExpense? = expenseDao.getExpense(id)?.toSavedExpense()

    override suspend fun getExpensePhoto(id: Int): ByteArray? = photoDao.getPhoto(id)

    override suspend fun addExpense(
        title: String,
        amountInPaise: Long,
        categoryKey: String,
        expenseEpochDay: Long,
        photo: ByteArray?,
    ) {
        val expense = ExpenseEntity(
            title = title,
            amountInPaise = amountInPaise,
            categoryKey = categoryKey,
            expenseEpochDay = expenseEpochDay,
            // Record when the user saved the expense, even for a backdated entry.
            createdAtEpochMillis = System.currentTimeMillis(),
        )
        database.withTransaction {
            check(isCategoryAssignable(categoryKey)) { "Category is unavailable" }
            val id = expenseDao.insertExpense(expense)
            if (photo != null) photoDao.setPhoto(ExpensePhotoEntity(id.toInt(), photo))
        }
    }

    override suspend fun deleteExpense(id: Int) {
        expenseDao.deleteExpense(id)
    }

    override suspend fun updateExpense(expense: SavedExpense, photo: ByteArray?): Boolean =
        database.withTransaction {
            // Existing transactions can keep their category after it is archived.
            val currentKey = expenseDao.getExpense(expense.id)?.expense?.categoryKey ?: return@withTransaction false
            if (currentKey != expense.categoryKey && !isCategoryAssignable(expense.categoryKey)) {
                return@withTransaction false
            }
            val updated = expenseDao.updateExpense(
                id = expense.id,
                title = expense.title,
                amountInPaise = expense.amountInPaise,
                categoryKey = expense.categoryKey,
                expenseEpochDay = expense.expenseEpochDay,
            ) == 1
            if (updated) {
                if (photo == null) photoDao.deletePhoto(expense.id)
                else photoDao.setPhoto(ExpensePhotoEntity(expense.id, photo))
            }
            updated
        }

    private suspend fun isCategoryAssignable(key: String): Boolean =
        ExpenseCategory.defaults.any { it.storageKey == key } || customCategoryDao.isActive(key)
}

private fun CustomCategoryEntity.toExpenseCategory() = ExpenseCategory(storageKey, name, archived)

private fun ExpenseWithPhoto.toSavedExpense() = SavedExpense(
    id = expense.id,
    title = expense.title,
    amountInPaise = expense.amountInPaise,
    categoryKey = expense.categoryKey,
    expenseEpochDay = expense.expenseEpochDay,
    hasPhoto = hasPhoto,
)
