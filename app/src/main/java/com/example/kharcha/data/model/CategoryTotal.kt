package com.example.kharcha.data.model

import java.math.BigInteger

data class CategoryTotal(
    val category : String,
    val totalInPaise: BigInteger,

)

data class MonthlyTotal(
    val year : Long,
    val month: Int,
    val totalInPaise : BigInteger
)
