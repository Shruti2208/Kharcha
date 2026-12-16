package com.example.kharcha.data.local

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.kharcha.data.repository.ExpenseRepositoryImpl
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CategoryManagementTest {
    @Test
    fun unusedCategoriesCanBeDeletedAndArchivedCategoriesKeepTheirExpenses() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val database = Room.inMemoryDatabaseBuilder(context, ExpenseDatabase::class.java).build()
        try {
            val repository = ExpenseRepositoryImpl(database.expenseDao(), database.customCategoryDao(), database)
            val unused = requireNotNull(repository.addCategory("Gym"))
            val used = requireNotNull(repository.addCategory("Travel"))
            repository.addExpense("Train", 1_200, used.storageKey, 20_000)

            assertTrue(repository.deleteUnusedCategory(unused.storageKey))
            assertFalse(repository.deleteUnusedCategory(used.storageKey))
            assertTrue(repository.archiveUsedCategory(used.storageKey))

            val managed = repository.observeManagedCategories().first().single()
            assertTrue(managed.category.archived)
            assertTrue(managed.hasExpenses)
            val label = repository.observeCategories().first().first { it.storageKey == used.storageKey }
            assertEquals("Travel", label.name)

            val expense = repository.observeExpenses().first().single()
            assertEquals(used.storageKey, expense.categoryKey)
            assertTrue(repository.updateExpense(expense.copy(title = "Return train"), photo = null))
            val newExpense = runCatching {
                repository.addExpense("Taxi", 900, used.storageKey, 20_000)
            }
            assertTrue(newExpense.exceptionOrNull() is IllegalStateException)
            assertEquals(1, repository.observeExpenses().first().size)
        } finally {
            database.close()
        }
    }
}
