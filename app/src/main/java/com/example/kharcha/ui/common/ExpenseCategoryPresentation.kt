package com.example.kharcha.ui.common

import androidx.compose.ui.graphics.Color
import com.example.kharcha.data.model.ExpenseCategory
import com.example.kharcha.ui.theme.HusbandWifeBackground
import com.example.kharcha.ui.theme.HusbandWifeColor
import com.example.kharcha.ui.theme.MaikaBackground
import com.example.kharcha.ui.theme.MaikaColor
import com.example.kharcha.ui.theme.PaleMauve
import com.example.kharcha.ui.theme.PersonalBackground
import com.example.kharcha.ui.theme.PersonalColor
import com.example.kharcha.ui.theme.SasuralBackground
import com.example.kharcha.ui.theme.SasuralColor
import com.example.kharcha.ui.theme.SoftMauve
import com.example.kharcha.ui.theme.SoftPeach

internal data class ExpenseCategoryPresentation(val backgroundColor: Color, val chartColor: Color)

private val builtInColors = mapOf(
    ExpenseCategory.Sasural to ExpenseCategoryPresentation(SasuralBackground, SasuralColor),
    ExpenseCategory.Maika to ExpenseCategoryPresentation(MaikaBackground, MaikaColor),
    ExpenseCategory.HusbandWife to ExpenseCategoryPresentation(HusbandWifeBackground, HusbandWifeColor),
    ExpenseCategory.Personal to ExpenseCategoryPresentation(PersonalBackground, PersonalColor),
)

private val customChartColors = listOf(SoftMauve, SoftPeach, PersonalColor, HusbandWifeColor, MaikaColor)

internal val ExpenseCategory.presentation: ExpenseCategoryPresentation
    get() = builtInColors[this] ?: ExpenseCategoryPresentation(
        backgroundColor = PaleMauve,
        chartColor = customChartColors[Math.floorMod(storageKey.hashCode(), customChartColors.size)],
    )
