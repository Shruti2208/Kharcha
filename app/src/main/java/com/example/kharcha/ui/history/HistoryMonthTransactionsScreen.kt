package com.example.kharcha.ui.history

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.kharcha.R
import com.example.kharcha.money.ExpenseCurrency
import com.example.kharcha.ui.common.ExpensePageHeader
import com.example.kharcha.ui.common.LabeledProgressIndicator
import com.example.kharcha.ui.common.announceChanges
import com.example.kharcha.ui.home.HomeUiState
import com.example.kharcha.ui.transactions.DeleteExpenseDialog
import com.example.kharcha.ui.transactions.ExpenseList
import com.example.kharcha.ui.transactions.MonthlyTotal
import com.example.kharcha.ui.transactions.TransactionDateLabels
import com.example.kharcha.ui.transactions.TransactionMonth
import com.example.kharcha.ui.transactions.totalInPaise
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collect

@Composable
internal fun HistoryMonthTransactionsScreen(
    month: TransactionMonth,
    uiState: HomeUiState,
    deleteErrors: Flow<Unit>,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onEditExpense: (Int) -> Unit,
    onDeleteExpense: (Int) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val locale = LocalConfiguration.current.locales[0]
    val dateLabels = remember(locale) { TransactionDateLabels(locale) }
    val monthLabel = dateLabels.monthLabel(month)
    val currency = ExpenseCurrency.Default
    val expenses = (uiState as? HomeUiState.Loaded)?.expensesByMonth?.get(month).orEmpty()
    val total = remember(expenses) { expenses.totalInPaise() }
    var pendingDeleteId by rememberSaveable(month.year, month.month) { mutableStateOf<Int?>(null) }
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(deleteErrors) {
        deleteErrors.collect { snackbar.showSnackbar("Couldn’t delete the expense. Try again.") }
    }

    Column(
        Modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(colors.secondaryContainer, colors.background)),
        ),
    ) {
        ExpensePageHeader(title = monthLabel, onBack = onBack)
        Box(Modifier.weight(1f).fillMaxWidth()) {
            when (uiState) {
                HomeUiState.Loading -> LabeledProgressIndicator(
                    stringResource(R.string.accessibility_loading_expenses),
                    Modifier.align(Alignment.Center),
                )
                HomeUiState.LoadFailed -> Column(
                    modifier = Modifier.align(Alignment.Center).padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text("Couldn’t load expenses.", modifier = Modifier.announceChanges(), color = colors.onBackground)
                    TextButton(onClick = onRetry) { Text("Retry") }
                }
                is HomeUiState.Loaded -> ExpenseList(
                    expenses = expenses,
                    dateLabels = dateLabels,
                    currencyFormat = currency,
                    onEditExpense = onEditExpense,
                    onDeleteExpense = { pendingDeleteId = it },
                    bottomContentPadding = 16.dp,
                )
            }
            SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter))
        }
        if (uiState is HomeUiState.Loaded) {
            MonthlyTotal(monthLabel, currency.format(total))
        }
    }

    val expenseToDelete = expenses.firstOrNull { it.id == pendingDeleteId }
    if (expenseToDelete != null) {
        DeleteExpenseDialog(
            expenseTitle = expenseToDelete.title,
            onCancel = { pendingDeleteId = null },
            onConfirm = {
                pendingDeleteId = null
                onDeleteExpense(expenseToDelete.id)
            },
        )
    }
}
