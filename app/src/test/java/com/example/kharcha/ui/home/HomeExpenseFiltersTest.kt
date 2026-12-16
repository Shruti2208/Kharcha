package com.example.kharcha.ui.home

import com.example.kharcha.data.model.ExpenseCategory
import com.example.kharcha.money.ExpenseCurrency
import com.example.kharcha.ui.transactions.TransactionExpense
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

class HomeExpenseFiltersTest {
    private val personal = ExpenseCategory.Personal
    private val meals = listOf(
        TransactionExpense(1, "Coffee", personal, 500, 2, hasPhoto = true),
        TransactionExpense(2, "COFFEE beans", personal, 1000, 2, hasPhoto = true),
        TransactionExpense(3, "Coffee", personal, 499, 2, hasPhoto = true),
        TransactionExpense(4, "Coffee", personal, 1001, 2, hasPhoto = true),
        TransactionExpense(5, "Coffee", personal, 700, 2),
        TransactionExpense(6, "Tea", personal, 700, 2, hasPhoto = true),
        TransactionExpense(7, "Coffee", ExpenseCategory.Maika, 700, 2, hasPhoto = true),
    )

    @Test
    fun intersectsCategoryAndTitleWithInclusiveAmountBoundsAndPhotoPresence() {
        val matches = meals.matchingHomeFilters(
            category = personal.storageKey,
            titleQuery = "  coffee ",
            filters = HomeExpenseFilters(500, 1000, onlyWithPhoto = true),
        )

        assertEquals(listOf(1, 2), matches.map { it.id })
    }

    @Test
    fun eachAmountBoundCanBeUsedOnItsOwn() {
        val minimumOnly = meals.matchingHomeFilters(null, "", HomeExpenseFilters(minimumInPaise = 1000))
        val maximumOnly = meals.matchingHomeFilters(null, "", HomeExpenseFilters(maximumInPaise = 500))

        assertEquals(listOf(2, 4), minimumOnly.map { it.id })
        assertEquals(listOf(1, 3), maximumOnly.map { it.id })
        assertEquals(meals, meals.matchingHomeFilters(null, "", HomeExpenseFilters()))
    }

    @Test
    fun dateRangeIncludesBothDaysAndCanCrossIntoJanuary() {
        val december31 = 20_818L
        val january1 = december31 + 1
        val range = HomeExpenseFilters(startEpochDay = december31, endEpochDay = january1)

        assertFalse(range.includesDate(december31 - 1))
        assertTrue(range.includesDate(december31))
        assertTrue(range.includesDate(january1))
        assertFalse(range.includesDate(january1 + 1))
        assertTrue(HomeExpenseFilters(startEpochDay = january1).includesDate(january1 + 10))
        assertTrue(HomeExpenseFilters(endEpochDay = december31).includesDate(december31 - 10))
    }

    @Test
    fun zeroIsAValidFilterBoundAndAmountsUseTheLocaleDecimalSeparator() {
        val currency = ExpenseCurrency.Default

        assertEquals(0L, currency.parseNonnegativeMinorUnits("0", Locale.US))
        assertEquals(1_234L, currency.parseNonnegativeMinorUnits("12,34", Locale.GERMANY))
        assertNull(currency.parseNonnegativeMinorUnits("-1", Locale.US))
        assertNull(currency.parseNonnegativeMinorUnits("12.345", Locale.US))
        assertNull(currency.parsePositiveMinorUnits("0", Locale.US))
    }
}
