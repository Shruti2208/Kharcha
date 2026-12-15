package com.example.kharcha.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.kharcha.data.model.ExpenseCategory
import com.example.kharcha.money.ExpenseCurrency
import com.example.kharcha.ui.theme.DeepRose
import com.example.kharcha.ui.transactions.DeleteExpenseDialog
import com.example.kharcha.ui.transactions.ExpenseList
import com.example.kharcha.ui.transactions.MonthlyTotal
import com.example.kharcha.ui.transactions.TransactionDateLabels
import com.example.kharcha.ui.transactions.TransactionMonth
import com.example.kharcha.ui.transactions.shift
import com.example.kharcha.ui.transactions.toTransactionMonth
import com.example.kharcha.ui.transactions.totalInPaise
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import java.util.GregorianCalendar

@Composable
internal fun HomeScreen(
    uiState: HomeUiState,
    deleteErrors: Flow<Unit>,
    onAddExpense: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenAnalytics: () -> Unit,
    onOpenSettings: () -> Unit,
    onRetry: () -> Unit,
    onDeleteExpense: (Int) -> Unit,
    onEditExpense: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val initialMonth = remember { GregorianCalendar().toTransactionMonth() }
    var year by rememberSaveable { mutableStateOf(initialMonth.year) }
    var month by rememberSaveable { mutableStateOf(initialMonth.month) }
    var activeCategory by rememberSaveable { mutableStateOf<String?>(null) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var showMonthPicker by rememberSaveable { mutableStateOf(false) }
    var showCategoryPicker by rememberSaveable { mutableStateOf(false) }
    var pendingDeleteId by rememberSaveable { mutableStateOf<Int?>(null) }

    val selectedMonth = TransactionMonth(year, month)
    val locale = LocalConfiguration.current.locales[0]
    val dateLabels = remember(locale) { TransactionDateLabels(locale) }
    val currencyFormat = ExpenseCurrency.Default
    val monthLabel = dateLabels.monthLabel(selectedMonth)
    val loaded = uiState as? HomeUiState.Loaded
    val categories = loaded?.categories ?: ExpenseCategory.defaults
    val monthExpenses = loaded?.expensesByMonth?.get(selectedMonth).orEmpty()
    val monthlyTotal = remember(monthExpenses) { monthExpenses.totalInPaise() }
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(deleteErrors) {
        deleteErrors.collect { snackbar.showSnackbar("Couldn’t delete the expense. Try again.") }
    }
    val scope = rememberCoroutineScope()
    val colors = MaterialTheme.colorScheme
    val keyboardVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0
    val selectMonth: (TransactionMonth) -> Unit = { choice ->
        year = choice.year
        month = choice.month
    }
    val showMessage: (String) -> Unit = { message ->
        scope.launch { snackbar.showSnackbar(message) }
    }

    Column(
        modifier = modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(colors.surfaceContainer, colors.background, colors.surfaceContainer)),
        ).imePadding(),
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
        HomeSearchBar(query = searchQuery, onQueryChange = { searchQuery = it })
        CategoryChips(categories, activeCategory, onSelect = { activeCategory = it })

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
                is HomeUiState.Loaded -> ExpenseList(
                    month = selectedMonth,
                    expenses = monthExpenses,
                    category = activeCategory,
                    dateLabels = dateLabels,
                    currencyFormat = currencyFormat,
                    onEditExpense = onEditExpense,
                    onDeleteExpense = { pendingDeleteId = it },
                    titleQuery = searchQuery,
                    bottomContentPadding = if (keyboardVisible) 16.dp else 68.dp,
                )
            }
            if (!keyboardVisible) {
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
            }
            SnackbarHost(
                hostState = snackbar,
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 64.dp),
            )
        }

        if (!keyboardVisible) {
            if (uiState is HomeUiState.Loaded) {
                MonthlyTotal(monthLabel, currencyFormat.format(monthlyTotal))
            }
            HomeNavigation { destination ->
                when (destination) {
                    HomeDestination.Home -> Unit
                    HomeDestination.History -> onOpenHistory()
                    HomeDestination.Analytics -> onOpenAnalytics()
                    HomeDestination.Settings -> onOpenSettings()
                }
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
            categories = categories,
            activeCategory = activeCategory,
            onDismiss = { showCategoryPicker = false },
            onSelect = {
                activeCategory = it
                showCategoryPicker = false
            },
        )
    }

    val expenseToDelete = monthExpenses.firstOrNull { it.id == pendingDeleteId }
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
