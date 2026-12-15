package com.example.kharcha.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CustomCategoryDao {
    @Query("SELECT * FROM custom_categories ORDER BY normalizedName")
    fun observeCategories(): Flow<List<CustomCategoryEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(category: CustomCategoryEntity): Long

    @Insert
    suspend fun insertAll(categories: List<CustomCategoryEntity>)

    @Query("SELECT * FROM custom_categories ORDER BY normalizedName")
    suspend fun getAllForBackup(): List<CustomCategoryEntity>

    @Query("DELETE FROM custom_categories")
    suspend fun deleteAll()
}
