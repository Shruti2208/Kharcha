package com.example.kharcha.ui.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.tooling.preview.Preview
import com.example.kharcha.data.model.ExpenseCategory
import com.example.kharcha.ui.theme.KharchaTheme
import com.example.kharcha.ui.transactions.TransactionExpense
import com.example.kharcha.ui.transactions.TransactionMonth
import com.example.kharcha.ui.transactions.shift
import com.example.kharcha.ui.transactions.toTransactionMonth
import kotlinx.coroutines.flow.emptyFlow
import java.util.GregorianCalendar

private fun sampleHomeExpenses(): Map<TransactionMonth, List<TransactionExpense>> {
    val currentMonth = GregorianCalendar().toTransactionMonth()
    return mapOf(
        currentMonth to listOf(
            TransactionExpense(1, "Gift for Mom", ExpenseCategory.Sasural, 150_000, 15),
            TransactionExpense(2, "Dinner Date", ExpenseCategory.HusbandWife, 85_000, 15),
            TransactionExpense(3, "Groceries", ExpenseCategory.Personal, 120_000, 14),
            TransactionExpense(4, "Medicines", ExpenseCategory.Maika, 50_000, 11),
            TransactionExpense(5, "House Help", ExpenseCategory.Personal, 100_000, 9),
        ),
        currentMonth.shift(-1) to listOf(
            TransactionExpense(6, "Housewarming Gift", ExpenseCategory.Sasural, 180_000, 19),
            TransactionExpense(7, "Coffee", ExpenseCategory.Personal, 30_000, 8),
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
