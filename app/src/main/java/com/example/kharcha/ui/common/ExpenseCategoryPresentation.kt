package com.example.kharcha.ui.common

import androidx.compose.ui.graphics.Color
import com.example.kharcha.data.model.ExpenseCategory
import com.example.kharcha.ui.theme.HusbandWifeBackground
import com.example.kharcha.ui.theme.MaikaBackground
import com.example.kharcha.ui.theme.PersonalBackground
import com.example.kharcha.ui.theme.SasuralBackground

internal data class ExpenseCategoryPresentation(val label: String, val backgroundColor: Color)

private val categoryPresentations = mapOf(
    ExpenseCategory.Sasural to ExpenseCategoryPresentation("Sasural", SasuralBackground),
    ExpenseCategory.Maika to ExpenseCategoryPresentation("Maika", MaikaBackground),
    ExpenseCategory.HusbandWife to ExpenseCategoryPresentation("Husband Wife", HusbandWifeBackground),
    ExpenseCategory.Personal to ExpenseCategoryPresentation("Personal", PersonalBackground),
)

internal val ExpenseCategory.presentation: ExpenseCategoryPresentation
    get() = categoryPresentations.getValue(this)
