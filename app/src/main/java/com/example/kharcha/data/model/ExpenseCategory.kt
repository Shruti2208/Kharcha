package com.example.kharcha.data.model

data class ExpenseCategory(val storageKey: String, val name: String) {
    companion object {
        val Sasural = ExpenseCategory("sasural", "Sasural")
        val Maika = ExpenseCategory("maika", "Maika")
        val HusbandWife = ExpenseCategory("husband_wife", "Husband Wife")
        val Personal = ExpenseCategory("personal", "Personal")

        val defaults = listOf(Sasural, Maika, HusbandWife, Personal)
    }
}

internal const val MAX_CATEGORY_NAME_LENGTH = 40
