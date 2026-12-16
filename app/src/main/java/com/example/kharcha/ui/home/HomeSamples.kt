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
import java.util.TimeZone
import java.util.concurrent.TimeUnit

private fun sampleHomeExpenses(): Map<TransactionMonth, List<TransactionExpense>> {
    val currentMonth = GregorianCalendar().toTransactionMonth()
    val previousMonth = currentMonth.shift(-1)
    return mapOf(
        currentMonth to listOf(
            TransactionExpense(1, "Gift for Mom", ExpenseCategory.Sasural, 150_000, sampleEpochDay(currentMonth, 15)),
            TransactionExpense(2, "Dinner Date", ExpenseCategory.HusbandWife, 85_000, sampleEpochDay(currentMonth, 15)),
            TransactionExpense(3, "Groceries", ExpenseCategory.Personal, 120_000, sampleEpochDay(currentMonth, 14)),
            TransactionExpense(4, "Medicines", ExpenseCategory.Maika, 50_000, sampleEpochDay(currentMonth, 11)),
            TransactionExpense(5, "House Help", ExpenseCategory.Personal, 100_000, sampleEpochDay(currentMonth, 9)),
        ),
        previousMonth to listOf(
            TransactionExpense(6, "Housewarming Gift", ExpenseCategory.Sasural, 180_000, sampleEpochDay(previousMonth, 19)),
            TransactionExpense(7, "Coffee", ExpenseCategory.Personal, 30_000, sampleEpochDay(previousMonth, 8)),
        ),
    )
}

private fun sampleEpochDay(month: TransactionMonth, day: Int): Long {
    val date = GregorianCalendar(TimeZone.getTimeZone("UTC")).apply {
        clear()
        set(month.year, month.month - 1, day)
    }
    return TimeUnit.MILLISECONDS.toDays(date.timeInMillis)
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
            filters = HomeExpenseFilters(),
            onOpenFilters = {},
            onRetry = {},
            onDeleteExpense = {},
            onEditExpense = {},
        )
    }
}
