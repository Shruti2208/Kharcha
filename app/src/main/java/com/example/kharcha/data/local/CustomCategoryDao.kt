package com.example.kharcha.data.local

import androidx.room.Dao
import androidx.room.Embedded
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

data class CustomCategoryUsage(@Embedded val category: CustomCategoryEntity, val hasExpenses: Boolean)

@Dao
interface CustomCategoryDao {
    @Query("SELECT * FROM custom_categories ORDER BY normalizedName")
    fun observeCategories(): Flow<List<CustomCategoryEntity>>

    @Query("""
        SELECT custom_categories.*, EXISTS(
            SELECT 1 FROM expenses WHERE expenses.categoryKey = custom_categories.storageKey
        ) AS hasExpenses
        FROM custom_categories
        ORDER BY archived, normalizedName
    """)
    fun observeCategoryUsage(): Flow<List<CustomCategoryUsage>>

    @Query("SELECT EXISTS(SELECT 1 FROM custom_categories WHERE storageKey = :key AND archived = 0)")
    suspend fun isActive(key: String): Boolean

    @Query("""
        DELETE FROM custom_categories
        WHERE storageKey = :key AND NOT EXISTS(SELECT 1 FROM expenses WHERE categoryKey = :key)
    """)
    suspend fun deleteUnused(key: String): Int

    @Query("""
        UPDATE custom_categories SET archived = 1
        WHERE storageKey = :key AND archived = 0 AND EXISTS(SELECT 1 FROM expenses WHERE categoryKey = :key)
    """)
    suspend fun archiveUsed(key: String): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(category: CustomCategoryEntity): Long

    @Insert
    suspend fun insertAll(categories: List<CustomCategoryEntity>)

    @Query("SELECT * FROM custom_categories ORDER BY normalizedName")
    suspend fun getAllForBackup(): List<CustomCategoryEntity>

    @Query("DELETE FROM custom_categories")
    suspend fun deleteAll()
}
