package com.example.kharcha.ui

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Density
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.kharcha.data.model.ExpenseCategory
import com.example.kharcha.data.model.MonthlyTotal
import com.example.kharcha.money.ExpenseCurrency
import com.example.kharcha.ui.addexpense.ExpenseTextField
import com.example.kharcha.ui.analytics.MonthlySpendingChart
import com.example.kharcha.ui.home.CategoryChips
import com.example.kharcha.ui.home.HomeNavigation
import com.example.kharcha.ui.theme.KharchaTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.math.BigInteger
import java.text.DateFormatSymbols
import java.util.Locale

@RunWith(AndroidJUnit4::class)
class AccessibilitySemanticsTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun selectedCategoryHasARadioButtonRoleAndClickAction() {
        compose.setContent {
            KharchaTheme {
                CategoryChips(ExpenseCategory.defaults, activeCategory = null, onSelect = {})
            }
        }

        compose.onNode(hasText("All") and SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton))
            .assertIsSelected()
            .assertHasClickAction()
    }

    @Test
    fun anInvalidTextFieldExposesTheSpecificError() {
        compose.setContent {
            KharchaTheme {
                ExpenseTextField(
                    label = "Title (required)",
                    value = "",
                    onValueChange = {},
                    placeholder = "",
                    errorMessage = "Enter a title.",
                )
            }
        }

        compose.onNode(hasSetTextAction())
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Error, "Enter a title."))
    }

    @Test
    fun allHomeTabsRemainActionableWithLargeText() {
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale = 2f)) {
                KharchaTheme {
                    HomeNavigation(onChoose = {})
                }
            }
        }

        for (label in listOf("Home", "Analytics", "History", "Settings")) {
            compose.onNode(hasText(label) and SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab))
                .assertIsDisplayed()
                .assertHasClickAction()
        }
    }

    @Test
    fun monthlyTotalsExposeMonthAndExactAmountTogether() {
        val month = MonthlyTotal(year = 2026, month = 12, totalInPaise = BigInteger.valueOf(12_345))
        val months = (7..11).map { MonthlyTotal(2026, it, BigInteger.ZERO) } + month
        compose.setContent {
            KharchaTheme {
                MonthlySpendingChart(months, DateFormatSymbols.getInstance(Locale.ENGLISH))
            }
        }

        compose.onNodeWithText("Show monthly totals").performClick()
        compose.onNode(hasText("December 2026") and hasText(ExpenseCurrency.Default.format(month.totalInPaise)))
            .assertExists()
    }
}
