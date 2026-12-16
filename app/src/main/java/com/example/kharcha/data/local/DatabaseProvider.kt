package com.example.kharcha.data.local

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

private val addExpensePhotos = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS expense_photos (
                expenseId INTEGER NOT NULL PRIMARY KEY,
                jpeg BLOB NOT NULL,
                FOREIGN KEY(expenseId) REFERENCES expenses(id) ON UPDATE NO ACTION ON DELETE CASCADE
            )
            """.trimIndent(),
        )
    }
}

private val addCategoryArchive = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE custom_categories ADD COLUMN archived INTEGER NOT NULL DEFAULT 0")
    }
}

/** Creates and shares one Room database per app process. */
object DatabaseProvider {
    private var database: ExpenseDatabase? = null

    // Synchronize first access so two callers cannot create separate instances.
    @Synchronized
    fun getDatabase(context: Context): ExpenseDatabase {
        return database ?: Room.databaseBuilder(
            context.applicationContext,
            ExpenseDatabase::class.java,
            "kharcha.db",
        )
            // Recreate databases from the original development schema.
            .fallbackToDestructiveMigrationFrom(true, 1)
            .addMigrations(addExpensePhotos, addCategoryArchive)
            .build()
            .also { database = it }
    }
}
