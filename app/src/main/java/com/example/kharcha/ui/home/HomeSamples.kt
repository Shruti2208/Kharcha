package com.example.kharcha.ui.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.tooling.preview.Preview
import com.example.kharcha.data.model.ExpenseCategory
import com.example.kharcha.ui.theme.KharchaTheme
import kotlinx.coroutines.flow.emptyFlow
import java.util.GregorianCalendar

private fun sampleHomeExpenses(): Map<HomeMonth, List<HomeExpense>> {
    val currentMonth = GregorianCalendar().toHomeMonth()
    return mapOf(
        currentMonth to listOf(
            HomeExpense(1, "Gift for Mom", ExpenseCategory.Sasural, 150_000, 15),
            HomeExpense(2, "Dinner Date", ExpenseCategory.HusbandWife, 85_000, 15),
            HomeExpense(3, "Groceries", ExpenseCategory.Personal, 120_000, 14),
            HomeExpense(4, "Medicines", ExpenseCategory.Maika, 50_000, 11),
            HomeExpense(5, "House Help", ExpenseCategory.Personal, 100_000, 9),
        ),
        currentMonth.shift(-1) to listOf(
            HomeExpense(6, "Housewarming Gift", ExpenseCategory.Sasural, 180_000, 19),
            HomeExpense(7, "Coffee", ExpenseCategory.Personal, 30_000, 8),
        ),
    )
}

@Preview(showBackground = true, widthDp = 390, heightDp = 820)
@Composable
private fun HomeScreenPreview() {
    val sampleExpenses = remember { sampleHomeExpenses() }
    KharchaTheme {
        HomeScreen(
            uiState = HomeUiState.Loaded(sampleExpenses),
            deleteErrors = emptyFlow(),
            onAddExpense = {},
            onOpenHistory = {},
            onOpenAnalytics = {},
            onOpenSettings = {},
            onRetry = {},
            onDeleteExpense = {},
            onEditExpense = {},
        )
    }
}
