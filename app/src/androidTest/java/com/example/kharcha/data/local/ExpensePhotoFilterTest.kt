package com.example.kharcha.data.local

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ExpensePhotoFilterTest {
    @Test
    fun observingExpensesRefreshesWhenAPhotoIsAddedOrRemoved() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val database = Room.inMemoryDatabaseBuilder(context, ExpenseDatabase::class.java).build()
        try {
            val expenseDao = database.expenseDao()
            val photoDao = database.expensePhotoDao()
            val id = expenseDao.insertExpense(
                ExpenseEntity(
                    title = "Coffee",
                    amountInPaise = 500,
                    categoryKey = "personal",
                    expenseEpochDay = 20_000,
                    createdAtEpochMillis = 1,
                ),
            ).toInt()
            val flags = Channel<Boolean>(Channel.UNLIMITED)
            val observer = launch {
                expenseDao.observeExpenses()
                    .map { it.single().hasPhoto }
                    .distinctUntilChanged()
                    .collect { flags.send(it) }
            }
            try {
                assertFalse(withTimeout(5_000) { flags.receive() })
                photoDao.setPhoto(ExpensePhotoEntity(id, byteArrayOf(1)))
                assertTrue(withTimeout(5_000) { flags.receive() })
                photoDao.deletePhoto(id)
                assertFalse(withTimeout(5_000) { flags.receive() })
            } finally {
                observer.cancelAndJoin()
                flags.close()
            }
        } finally {
            database.close()
        }
    }
}
