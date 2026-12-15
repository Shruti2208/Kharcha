package com.example.kharcha.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.kharcha.data.model.ExpenseCategory
import com.example.kharcha.money.ExpenseCurrency
import com.example.kharcha.ui.theme.DeepRose
import kotlinx.coroutines.launch
import java.util.GregorianCalendar

@Composable
internal fun HomeScreen(
    uiState: HomeUiState,
    deleteState: ExpenseDeleteState,
    onAddExpense: () -> Unit,
    onRetry: () -> Unit,
    onDeleteExpense: (Int) -> Unit,
    onClearDeleteResult: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val initialMonth = remember { GregorianCalendar().toHomeMonth() }
    var year by rememberSaveable { mutableStateOf(initialMonth.year) }
    var month by rememberSaveable { mutableStateOf(initialMonth.month) }
    var activeCategory by rememberSaveable { mutableStateOf<ExpenseCategory?>(null) }
    var showMonthPicker by rememberSaveable { mutableStateOf(false) }
    var showCategoryPicker by rememberSaveable { mutableStateOf(false) }
    var selectedExpenseId by rememberSaveable { mutableStateOf<Int?>(null) }
    var pendingDeleteId by rememberSaveable { mutableStateOf<Int?>(null) }

    LaunchedEffect(deleteState) {
        if (deleteState == ExpenseDeleteState.Deleted) {
            pendingDeleteId = null
            onClearDeleteResult()
        }
    }

    val selectedMonth = HomeMonth(year, month)
    val locale = LocalConfiguration.current.locales[0]
    val dateLabels = remember(locale) { HomeDateLabels(locale) }
    val currencyFormat = ExpenseCurrency.Default
    val monthLabel = dateLabels.monthLabel(selectedMonth)
    val monthExpenses = (uiState as? HomeUiState.Loaded)?.expensesByMonth?.get(selectedMonth).orEmpty()
    val monthlyTotal = remember(monthExpenses) { monthExpenses.totalInPaise() }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val colors = MaterialTheme.colorScheme
    val selectMonth: (HomeMonth) -> Unit = { choice ->
        year = choice.year
        month = choice.month
    }
    val showMessage: (String) -> Unit = { message ->
        scope.launch { snackbar.showSnackbar(message) }
    }

    Column(
        modifier = modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(colors.surfaceContainer, colors.background, colors.surfaceContainer)),
        ),
    ) {
        HomeHeader(
            onChooseCategory = { showCategoryPicker = true },
            onNotifications = { showMessage("No notifications") },
        )
        HomeMonthSelector(
            monthLabel = monthLabel,
            onPreviousMonth = { selectMonth(selectedMonth.shift(-1)) },
            onNextMonth = { selectMonth(selectedMonth.shift(1)) },
            onChooseMonth = { showMonthPicker = true },
        )
        CategoryChips(activeCategory, onSelect = { activeCategory = it })

        Box(Modifier.weight(1f).fillMaxWidth()) {
            when (uiState) {
                HomeUiState.Loading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                HomeUiState.LoadFailed -> Column(
                    modifier = Modifier.align(Alignment.Center).padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text("Couldn’t load expenses.", color = colors.onBackground)
                    TextButton(onClick = onRetry) { Text("Retry") }
                }
                is HomeUiState.Loaded -> HomeExpenseList(
                    month = selectedMonth,
                    expenses = monthExpenses,
                    category = activeCategory,
                    dateLabels = dateLabels,
                    currencyFormat = currencyFormat,
                    onExpenseClick = { selectedExpenseId = it.id },
                )
            }
            FloatingActionButton(
                onClick = onAddExpense,
                modifier = Modifier.align(Alignment.BottomEnd).padding(end = 16.dp, bottom = 8.dp)
                    .semantics { contentDescription = "Add expense" },
                shape = CircleShape,
                containerColor = DeepRose,
                contentColor = Color.White,
            ) {
                HomeIcon(HomeGlyph.Plus, Color.White, Modifier.size(26.dp))
            }
            SnackbarHost(
                hostState = snackbar,
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 64.dp),
            )
        }

        if (uiState is HomeUiState.Loaded) {
            MonthlyTotal(monthLabel, currencyFormat.format(monthlyTotal))
        }
        HomeNavigation { destination ->
            if (destination != HomeDestination.Home) {
                showMessage("${destination.label} will open here when that screen is ready.")
            }
        }
    }

    if (showMonthPicker) {
        MonthPickerDialog(
            selected = selectedMonth,
            monthNames = dateLabels.shortMonths,
            onDismiss = { showMonthPicker = false },
            onSelect = {
                selectMonth(it)
                showMonthPicker = false
            },
        )
    }

    if (showCategoryPicker) {
        CategoryFilterSheet(
            activeCategory = activeCategory,
            onDismiss = { showCategoryPicker = false },
            onSelect = {
                activeCategory = it
                showCategoryPicker = false
            },
        )
    }

    val selectedExpense = monthExpenses.firstOrNull { it.id == selectedExpenseId }
    if (selectedExpense != null) {
        ExpenseOptionsSheet(
            onDismiss = { selectedExpenseId = null },
            onEdit = {
                selectedExpenseId = null
                showMessage("Edit Expense will open here when the form is ready.")
            },
            onDelete = {
                onClearDeleteResult()
                pendingDeleteId = selectedExpense.id
            },
        )
    }

    val pendingExpense = monthExpenses.firstOrNull { it.id == pendingDeleteId }
    if (pendingExpense != null) {
        DeleteExpenseDialog(
            expenseTitle = pendingExpense.title,
            state = deleteState,
            onConfirm = { onDeleteExpense(pendingExpense.id) },
            onDismiss = {
                onClearDeleteResult()
            },
        )
    }
}
