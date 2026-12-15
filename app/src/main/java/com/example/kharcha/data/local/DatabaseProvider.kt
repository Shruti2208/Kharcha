package com.example.kharcha.data.local

import android.content.Context
import androidx.room.Room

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
            .build()
            .also { database = it }
    }
}
