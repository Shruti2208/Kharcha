package com.example.kharcha.di

import com.example.kharcha.data.repository.ExpenseRepository
import com.example.kharcha.data.repository.ExpenseRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    // When a class requests ExpenseRepository, Hilt supplies ExpenseRepositoryImpl.
    @Binds
    abstract fun bindExpenseRepository(implementation: ExpenseRepositoryImpl): ExpenseRepository
}
