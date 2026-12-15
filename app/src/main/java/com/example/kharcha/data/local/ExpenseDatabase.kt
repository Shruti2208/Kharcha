package com.example.kharcha.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [ExpenseEntity::class, CustomCategoryEntity::class, ExpensePhotoEntity::class],
    version = 3,
    exportSchema = true,
)
abstract class ExpenseDatabase : RoomDatabase() {
    abstract fun expenseDao(): ExpenseDao
    abstract fun customCategoryDao(): CustomCategoryDao
    abstract fun expensePhotoDao(): ExpensePhotoDao
}
