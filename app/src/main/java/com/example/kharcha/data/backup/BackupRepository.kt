package com.example.kharcha.data.backup

import android.content.Context
import android.net.Uri
import androidx.room.withTransaction
import com.example.kharcha.data.local.CustomCategoryEntity
import com.example.kharcha.data.local.ExpenseDatabase
import com.example.kharcha.data.local.ExpenseEntity
import com.example.kharcha.data.local.ExpensePhotoEntity
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import javax.inject.Inject

internal data class BackupSnapshot(
    val expenses: List<ExpenseEntity>,
    val customCategories: List<CustomCategoryEntity>,
    val photos: List<ExpensePhotoEntity> = emptyList(),
)

class BackupRepository @Inject constructor(
    private val database: ExpenseDatabase,
    @ApplicationContext context: Context,
) {
    private val resolver = context.contentResolver
    private val expenses = database.expenseDao()
    private val categories = database.customCategoryDao()
    private val photos = database.expensePhotoDao()

    internal suspend fun exportTo(uri: Uri) {
        // Capture expenses, categories, and photos from the same database snapshot.
        val snapshot = database.withTransaction {
            BackupSnapshot(expenses.getAllForBackup(), categories.getAllForBackup(), photos.getAllForBackup())
        }
        withContext(Dispatchers.IO) {
            val stream = resolver.openOutputStream(uri, "wt") ?: throw IOException("Cannot open backup for writing")
            stream.bufferedWriter(Charsets.UTF_8).use { BackupJson.write(it, snapshot) }
        }
    }

    internal suspend fun readFrom(uri: Uri): BackupSnapshot = withContext(Dispatchers.IO) {
        val stream = resolver.openInputStream(uri) ?: throw IOException("Cannot open backup for reading")
        stream.bufferedReader(Charsets.UTF_8).use { BackupJson.read(it) }
    }

    internal suspend fun restore(snapshot: BackupSnapshot) = database.withTransaction {
        // Deleting expenses also clears their photos. A failed insert rolls back the entire restore.
        expenses.deleteAll()
        categories.deleteAll()
        categories.insertAll(snapshot.customCategories)
        expenses.insertAll(snapshot.expenses)
        photos.insertAll(snapshot.photos)
    }
}
