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
import androidx.navigation.NamedNavArgument
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.kharcha.ui.addexpense.AddExpenseScreen
import com.example.kharcha.ui.addexpense.AddExpenseViewModel
import com.example.kharcha.ui.addexpense.EXPENSE_ID_ARG
import com.example.kharcha.ui.home.HomeScreen
import com.example.kharcha.ui.home.HomeViewModel

private const val HOME_ROUTE = "home"
private const val ADD_EXPENSE_ROUTE = "add_expense"
private const val EDIT_EXPENSE_ROUTE = "edit_expense"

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
                HomeScreen(
                    uiState = uiState,
                    deleteErrors = viewModel.deleteErrors,
                    onDeleteExpense = viewModel::deleteExpense,
                    onRetry = viewModel::retry,
                    onAddExpense = {
                        navController.navigate(ADD_EXPENSE_ROUTE) { launchSingleTop = true }
                    },
                    onEditExpense = { id ->
                        navController.navigate("$EDIT_EXPENSE_ROUTE/$id") { launchSingleTop = true }
                    },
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
