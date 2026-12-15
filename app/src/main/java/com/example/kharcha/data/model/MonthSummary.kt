package com.example.kharcha.data.model

import java.math.BigInteger

data class MonthSummary(
    val year : String,
    val month : String,
    val totalInPaise : BigInteger,
    val expenseCount: Int
)
