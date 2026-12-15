package com.example.kharcha.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Upsert

@Dao
interface ExpensePhotoDao {
    @Query("SELECT jpeg FROM expense_photos WHERE expenseId = :expenseId")
    suspend fun getPhoto(expenseId: Int): ByteArray?

    @Upsert
    suspend fun setPhoto(photo: ExpensePhotoEntity)

    @Query("DELETE FROM expense_photos WHERE expenseId = :expenseId")
    suspend fun deletePhoto(expenseId: Int)

    @Query("SELECT * FROM expense_photos ORDER BY expenseId")
    suspend fun getAllForBackup(): List<ExpensePhotoEntity>

    @Insert
    suspend fun insertAll(photos: List<ExpensePhotoEntity>)
}
