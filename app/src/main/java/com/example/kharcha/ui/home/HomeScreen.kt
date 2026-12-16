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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.kharcha.R
import com.example.kharcha.data.model.ExpenseCategory
import com.example.kharcha.money.ExpenseCurrency
import com.example.kharcha.ui.common.LabeledProgressIndicator
import com.example.kharcha.ui.common.announceChanges
import com.example.kharcha.ui.common.expenseDateLabel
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
import java.util.concurrent.TimeUnit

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
    filters: HomeExpenseFilters,
    onOpenFilters: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val initialMonth = remember { GregorianCalendar().toTransactionMonth() }
    var year by rememberSaveable { mutableStateOf(initialMonth.year) }
    var month by rememberSaveable { mutableStateOf(initialMonth.month) }
    var activeCategory by rememberSaveable { mutableStateOf<String?>(null) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var showMonthPicker by rememberSaveable { mutableStateOf(false) }
    var pendingDeleteId by rememberSaveable { mutableStateOf<Int?>(null) }

    val selectedMonth = TransactionMonth(year, month)
    val configuration = LocalConfiguration.current
    val locale = configuration.locales[0]
    val dateLabels = remember(locale) { TransactionDateLabels(locale) }
    val currencyFormat = ExpenseCurrency.Default
    val monthLabel = dateLabels.monthLabel(selectedMonth)
    val start = filters.startEpochDay?.let { expenseDateLabel(TimeUnit.DAYS.toMillis(it), locale) }
    val end = filters.endEpochDay?.let { expenseDateLabel(TimeUnit.DAYS.toMillis(it), locale) }
    val periodLabel = when {
        start != null && end != null -> stringResource(R.string.home_filter_date_between, start, end)
        start != null -> stringResource(R.string.home_filter_date_from, start)
        end != null -> stringResource(R.string.home_filter_date_until, end)
        else -> monthLabel
    }
    val loaded = uiState as? HomeUiState.Loaded
    val categories = loaded?.categories ?: ExpenseCategory.defaults
    val expensesByMonth = loaded?.expensesByMonth
    val periodExpenses = remember(expensesByMonth, selectedMonth, filters.startEpochDay, filters.endEpochDay) {
        if (filters.hasDateRange) {
            expensesByMonth?.values.orEmpty().flatten().filter { filters.includesDate(it.expenseEpochDay) }
        } else {
            expensesByMonth?.get(selectedMonth).orEmpty()
        }
    }
    val matchingExpenses = remember(periodExpenses, activeCategory, searchQuery, filters) {
        periodExpenses.matchingHomeFilters(activeCategory, searchQuery, filters)
    }
    val emptyMessage = when {
        periodExpenses.isEmpty() && !filters.hasDateRange -> R.string.transactions_no_month_expenses
        filters.isActive -> R.string.home_no_filter_results
        searchQuery.isNotBlank() -> R.string.home_no_search_results
        else -> R.string.home_no_category_expenses
    }
    val periodTotal = remember(periodExpenses) { periodExpenses.totalInPaise() }
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(deleteErrors) {
        deleteErrors.collect { snackbar.showSnackbar("Couldn’t delete the expense. Try again.") }
    }
    val scope = rememberCoroutineScope()
    val colors = MaterialTheme.colorScheme
    val density = LocalDensity.current
    val focusManager = LocalFocusManager.current
    val keyboardVisible = WindowInsets.ime.getBottom(density) > 0
    val scrollControls = density.fontScale >= 1.3f || configuration.screenHeightDp < 520
    val selectMonth: (TransactionMonth) -> Unit = { choice ->
        year = choice.year
        month = choice.month
    }
    val showMessage: (String) -> Unit = { message ->
        scope.launch { snackbar.showSnackbar(message) }
    }

    val controls: @Composable () -> Unit = {
        Column {
            HomeHeader(
                filtersActive = filters.isActive,
                onOpenFilters = {
                    focusManager.clearFocus()
                    onOpenFilters()
                },
                onNotifications = { showMessage("No notifications") },
            )
            if (filters.hasDateRange) {
                OutlinedButton(
                    onClick = onOpenFilters,
                    modifier = Modifier.align(Alignment.CenterHorizontally).padding(horizontal = 14.dp),
                ) {
                    Text(periodLabel)
                }
            } else {
                HomeMonthSelector(
                    monthLabel = monthLabel,
                    fullMonthLabel = dateLabels.fullMonthLabel(selectedMonth),
                    onPreviousMonth = { selectMonth(selectedMonth.shift(-1)) },
                    onNextMonth = { selectMonth(selectedMonth.shift(1)) },
                    onChooseMonth = { showMonthPicker = true },
                )
            }
            HomeSearchBar(query = searchQuery, onQueryChange = { searchQuery = it })
            CategoryChips(categories, activeCategory, onSelect = { activeCategory = it })
        }
    }
    Column(
        modifier = modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(colors.surfaceContainer, colors.background, colors.surfaceContainer)),
        ).imePadding(),
    ) {
        if (!scrollControls) controls()

        Box(Modifier.weight(1f).fillMaxWidth()) {
            when {
                uiState is HomeUiState.Loaded -> ExpenseList(
                    expenses = matchingExpenses,
                    dateLabels = dateLabels,
                    currencyFormat = currencyFormat,
                    onEditExpense = onEditExpense,
                    onDeleteExpense = { pendingDeleteId = it },
                    emptyMessage = emptyMessage,
                    showMatchCount = periodExpenses.isNotEmpty() && (searchQuery.isNotBlank() || filters.isActive),
                    bottomContentPadding = if (keyboardVisible) 16.dp else 68.dp,
                    header = if (scrollControls) controls else null,
                )
                scrollControls -> Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                    controls()
                    HomeStatus(
                        loading = uiState == HomeUiState.Loading,
                        onRetry = onRetry,
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                    )
                }
                else -> HomeStatus(
                    loading = uiState == HomeUiState.Loading,
                    onRetry = onRetry,
                    modifier = Modifier.align(Alignment.Center),
                )
            }
            if (!keyboardVisible) {
                val addExpenseLabel = stringResource(R.string.accessibility_add_expense)
                FloatingActionButton(
                    onClick = onAddExpense,
                    modifier = Modifier.align(Alignment.BottomEnd).padding(end = 16.dp, bottom = 8.dp)
                        .semantics { contentDescription = addExpenseLabel },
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
                MonthlyTotal(periodLabel, currencyFormat.format(periodTotal))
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
            dateLabels = dateLabels,
            onDismiss = { showMonthPicker = false },
            onSelect = {
                selectMonth(it)
                showMonthPicker = false
            },
        )
    }

    val expenseToDelete = periodExpenses.firstOrNull { it.id == pendingDeleteId }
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

@Composable
private fun HomeStatus(loading: Boolean, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    if (loading) {
        LabeledProgressIndicator(stringResource(R.string.accessibility_loading_expenses), modifier.padding(20.dp))
    } else {
        Column(modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Couldn’t load expenses.", modifier = Modifier.announceChanges())
            TextButton(onClick = onRetry) { Text("Retry") }
        }
    }
}
