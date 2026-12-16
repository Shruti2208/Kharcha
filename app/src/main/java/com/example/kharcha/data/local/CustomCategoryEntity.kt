package com.example.kharcha.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "custom_categories", indices = [Index(value = ["normalizedName"], unique = true)])
data class CustomCategoryEntity(
    @PrimaryKey val storageKey: String,
    val name: String,
    val normalizedName: String,
    @ColumnInfo(defaultValue = "0") val archived: Boolean = false,
)
