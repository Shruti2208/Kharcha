package com.example.kharcha.ui.navigation

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.kharcha.ui.addexpense.AddExpenseScreen
import com.example.kharcha.ui.addexpense.AddExpenseViewModel
import com.example.kharcha.ui.home.HomeScreen
import com.example.kharcha.ui.home.HomeViewModel

private const val HOME_ROUTE = "home"
private const val ADD_EXPENSE_ROUTE = "add_expense"

@Composable
internal fun KharchaApp() {
    val navController = rememberNavController()

    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = HOME_ROUTE,
            modifier = Modifier.padding(innerPadding).consumeWindowInsets(innerPadding),
        ) {
            composable(HOME_ROUTE) { entry ->
                val viewModel: HomeViewModel = hiltViewModel(entry)
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                val deleteState by viewModel.deleteState.collectAsStateWithLifecycle()
                HomeScreen(
                    uiState = uiState,
                    deleteState = deleteState,
                    onDeleteExpense = viewModel::deleteExpense,
                    onClearDeleteResult = viewModel::clearDeleteResult,
                    onRetry = viewModel::retry,
                    onAddExpense = {
                        navController.navigate(ADD_EXPENSE_ROUTE) { launchSingleTop = true }
                    },
                )
            }
            composable(ADD_EXPENSE_ROUTE) { entry ->
                // This ViewModel belongs to this visit to Add Expense and survives rotation.
                val viewModel: AddExpenseViewModel = hiltViewModel(entry)
                AddExpenseScreen(
                    viewModel = viewModel,
                    onBack = {
                        if (navController.currentBackStackEntry == entry) {
                            navController.popBackStack()
                        }
                    },
                )
            }
        }
    }
}
