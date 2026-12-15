package com.example.kharcha.data.backup

import android.database.sqlite.SQLiteConstraintException
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.kharcha.data.local.CustomCategoryEntity
import com.example.kharcha.data.local.ExpenseDatabase
import com.example.kharcha.data.local.ExpenseEntity
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.fail
import org.junit.Test
import org.junit.runner.RunWith
import java.io.StringReader
import java.io.StringWriter

@RunWith(AndroidJUnit4::class)
class BackupTest {
    private val travel = CustomCategoryEntity("custom-travel", "Travel", "travel")
    private val train = ExpenseEntity(7, "Train to Köln", Long.MAX_VALUE, travel.storageKey, 20_802, 42)
    private val snapshot = BackupSnapshot(listOf(train), listOf(travel))

    @Test
    fun backupRoundTripPreservesExactAmountsAndCategoryKeys() {
        val json = StringWriter()
        BackupJson.write(json, snapshot)

        assertEquals(snapshot, BackupJson.read(StringReader(json.toString())))
    }

    @Test
    fun backupWithMissingCustomCategoryIsRejected() {
        val json = StringWriter()
        BackupJson.write(json, snapshot.copy(customCategories = emptyList()))

        assertThrows(IllegalArgumentException::class.java) {
            BackupJson.read(StringReader(json.toString()))
        }
    }

    @Test
    fun failedRestoreRollsBackBothTables() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val database = Room.inMemoryDatabaseBuilder(context, ExpenseDatabase::class.java).build()
        try {
            val repository = BackupRepository(database, context)
            repository.restore(snapshot)

            val replacement = CustomCategoryEntity("custom-food", "Food", "food")
            try {
                repository.restore(
                    BackupSnapshot(listOf(train, train), listOf(replacement)),
                )
                fail("Expected duplicate expense IDs to abort the restore")
            } catch (_: SQLiteConstraintException) {
                assertEquals(snapshot.expenses, database.expenseDao().getAllForBackup())
                assertEquals(snapshot.customCategories, database.customCategoryDao().getAllForBackup())
            }
        } finally {
            database.close()
        }
    }
}
