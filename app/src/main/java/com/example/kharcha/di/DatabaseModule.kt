package com.example.kharcha.di

import android.content.Context
import com.example.kharcha.data.local.CustomCategoryDao
import com.example.kharcha.data.local.DatabaseProvider
import com.example.kharcha.data.local.ExpenseDao
import com.example.kharcha.data.local.ExpenseDatabase

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    // Hilt delegates creation to DatabaseProvider, which builds the file-backed Room database.
    @Provides
    @Singleton fun provideDatabase(@ApplicationContext context: Context): ExpenseDatabase =
        DatabaseProvider.getDatabase(context)

    // Reuse the database that Hilt already provides to obtain its DAO.
    @Provides
    fun provideExpenseDao(database: ExpenseDatabase): ExpenseDao = database.expenseDao()

    @Provides
    fun provideCustomCategoryDao(database: ExpenseDatabase): CustomCategoryDao = database.customCategoryDao()
}
