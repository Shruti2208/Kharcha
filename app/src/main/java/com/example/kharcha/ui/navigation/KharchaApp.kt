package com.example.kharcha.ui.navigation

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NamedNavArgument
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.kharcha.data.model.ThemeMode
import com.example.kharcha.ui.addexpense.AddExpenseScreen
import com.example.kharcha.ui.addexpense.AddExpenseViewModel
import com.example.kharcha.ui.addexpense.EXPENSE_ID_ARG
import com.example.kharcha.ui.analytics.AnalyticsScreen
import com.example.kharcha.ui.analytics.AnalyticsViewModel
import com.example.kharcha.ui.history.HistoryMonthTransactionsScreen
import com.example.kharcha.ui.history.HistoryScreen
import com.example.kharcha.ui.history.HistoryViewModel
import com.example.kharcha.ui.home.HomeScreen
import com.example.kharcha.ui.home.HomeExpenseFilters
import com.example.kharcha.ui.home.HomeFiltersScreen
import com.example.kharcha.ui.home.HomeViewModel
import com.example.kharcha.ui.privacy.AppLockState
import com.example.kharcha.ui.settings.BackupViewModel
import com.example.kharcha.ui.settings.SettingsScreen
import com.example.kharcha.ui.settings.categories.ManageCategoriesScreen
import com.example.kharcha.ui.settings.categories.ManageCategoriesViewModel
import com.example.kharcha.ui.transactions.TransactionMonth

private const val HOME_ROUTE = "home"
private const val HOME_FILTERS_ROUTE = "home/filters"
private const val CATEGORIES_ROUTE = "settings/categories"
private const val ANALYTICS_ROUTE = "analytics"
private const val SETTINGS_ROUTE = "settings"
private const val HISTORY_ROUTE = "history"
private const val HISTORY_MONTH_ROUTE = "history/month"
private const val HISTORY_YEAR_ARG = "year"
private const val HISTORY_MONTH_ARG = "month"
private const val ADD_EXPENSE_ROUTE = "add_expense"
private const val EDIT_EXPENSE_ROUTE = "edit_expense"

@Composable
internal fun KharchaApp(
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
    lockState: AppLockState,
    onLockEnabledChange: (Boolean) -> Unit,
) {
    val navController = rememberNavController()
    val filters = rememberSaveable(stateSaver = HomeExpenseFilters.Saver) {
        mutableStateOf(HomeExpenseFilters())
    }
    val currentThemeMode = rememberUpdatedState(themeMode)
    val currentLockState = rememberUpdatedState(lockState)

    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = HOME_ROUTE,
            modifier = Modifier.padding(innerPadding).consumeWindowInsets(innerPadding),
        ) {
            composable(HOME_ROUTE) { entry ->
                val viewModel: HomeViewModel = hiltViewModel(entry)
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                HomeScreen(
                    uiState = uiState,
                    deleteErrors = viewModel.deleteErrors,
                    onDeleteExpense = viewModel::deleteExpense,
                    onRetry = viewModel::retry,
                    filters = filters.value,
                    onOpenFilters = {
                        navController.navigate(HOME_FILTERS_ROUTE) { launchSingleTop = true }
                    },
                    onAddExpense = {
                        navController.navigate(ADD_EXPENSE_ROUTE) { launchSingleTop = true }
                    },
                    onOpenHistory = {
                        navController.navigate(HISTORY_ROUTE) { launchSingleTop = true }
                    },
                    onOpenAnalytics = {
                        navController.navigate(ANALYTICS_ROUTE) { launchSingleTop = true }
                    },
                    onOpenSettings = {
                        navController.navigate(SETTINGS_ROUTE) { launchSingleTop = true }
                    },
                    onEditExpense = { id ->
                        navController.navigate("$EDIT_EXPENSE_ROUTE/$id") { launchSingleTop = true }
                    },
                )
            }
            composable(HOME_FILTERS_ROUTE) { entry ->
                val applyFilters: (HomeExpenseFilters) -> Unit = { applied ->
                    if (navController.currentBackStackEntry == entry) {
                        filters.value = applied
                        navController.popBackStack()
                    }
                }
                HomeFiltersScreen(
                    filters = filters.value,
                    onApply = applyFilters,
                    onReset = { applyFilters(HomeExpenseFilters()) },
                    onBack = {
                        if (navController.currentBackStackEntry == entry) navController.popBackStack()
                    },
                    onOpenCategories = {
                        navController.navigate(CATEGORIES_ROUTE) { launchSingleTop = true }
                    },
                )
            }
            composable(SETTINGS_ROUTE) { entry ->
                val backupViewModel: BackupViewModel = hiltViewModel(entry)
                SettingsScreen(
                    selectedMode = currentThemeMode.value,
                    onSelectMode = onThemeModeChange,
                    backupViewModel = backupViewModel,
                    lockState = currentLockState.value,
                    onLockEnabledChange = onLockEnabledChange,
                    onOpenCategories = {
                        navController.navigate(CATEGORIES_ROUTE) { launchSingleTop = true }
                    },
                    onBack = {
                        if (navController.currentBackStackEntry == entry) navController.popBackStack()
                    },
                )
            }
            composable(CATEGORIES_ROUTE) { entry ->
                val viewModel: ManageCategoriesViewModel = hiltViewModel(entry)
                ManageCategoriesScreen(
                    viewModel = viewModel,
                    onBack = {
                        if (navController.currentBackStackEntry == entry) navController.popBackStack()
                    },
                )
            }
            composable(ANALYTICS_ROUTE) { entry ->
                val viewModel: AnalyticsViewModel = hiltViewModel(entry)
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                AnalyticsScreen(
                    uiState = uiState,
                    onBack = {
                        if (navController.currentBackStackEntry == entry) navController.popBackStack()
                    },
                )
            }
            composable(HISTORY_ROUTE) { entry ->
                val viewModel: HistoryViewModel = hiltViewModel(entry)
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                HistoryScreen(
                    uiState = uiState,
                    onBack = {
                        if (navController.currentBackStackEntry == entry) navController.popBackStack()
                    },
                    onOpenMonth = { summary ->
                        navController.navigate("$HISTORY_MONTH_ROUTE/${summary.year}/${summary.month}") {
                            launchSingleTop = true
                        }
                    },
                )
            }
            composable(
                route = "$HISTORY_MONTH_ROUTE/{$HISTORY_YEAR_ARG}/{$HISTORY_MONTH_ARG}",
                arguments = listOf(
                    navArgument(HISTORY_YEAR_ARG) { type = NavType.IntType },
                    navArgument(HISTORY_MONTH_ARG) { type = NavType.IntType },
                ),
            ) { entry ->
                val year = entry.arguments?.getInt(HISTORY_YEAR_ARG) ?: return@composable
                val month = entry.arguments?.getInt(HISTORY_MONTH_ARG)?.takeIf { it in 1..12 }
                    ?: return@composable
                val viewModel: HomeViewModel = hiltViewModel(entry)
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                HistoryMonthTransactionsScreen(
                    month = TransactionMonth(year, month),
                    uiState = uiState,
                    deleteErrors = viewModel.deleteErrors,
                    onBack = {
                        if (navController.currentBackStackEntry == entry) navController.popBackStack()
                    },
                    onRetry = viewModel::retry,
                    onEditExpense = { id ->
                        navController.navigate("$EDIT_EXPENSE_ROUTE/$id") { launchSingleTop = true }
                    },
                    onDeleteExpense = viewModel::deleteExpense,
                )
            }
            expenseFormDestination(navController, ADD_EXPENSE_ROUTE)
            expenseFormDestination(
                navController = navController,
                route = "$EDIT_EXPENSE_ROUTE/{$EXPENSE_ID_ARG}",
                arguments = listOf(navArgument(EXPENSE_ID_ARG) { type = NavType.IntType }),
            )
        }
    }
}

private fun NavGraphBuilder.expenseFormDestination(
    navController: NavHostController,
    route: String,
    arguments: List<NamedNavArgument> = emptyList(),
) {
    composable(route, arguments = arguments) { entry ->
        val viewModel: AddExpenseViewModel = hiltViewModel(entry)
        AddExpenseScreen(
            viewModel = viewModel,
            onBack = {
                if (navController.currentBackStackEntry == entry) navController.popBackStack()
            },
        )
    }
}
