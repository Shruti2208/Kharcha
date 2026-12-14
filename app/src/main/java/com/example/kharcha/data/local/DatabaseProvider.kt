package com.example.kharcha.data.local

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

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
        ).build().also {
                database = it
            }
    }
}
