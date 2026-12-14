package com.example.kharcha.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val amountInPaise: Long,
    val categoryKey: String,
    val expenseEpochDay: Long,
    val createdAtEpochMillis: Long,
)
