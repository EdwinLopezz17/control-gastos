package com.edwin.controltarjetas.ui.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.edwin.controltarjetas.notifications.AlertScheduler
import com.edwin.controltarjetas.ui.analytics.AnalyticsScreen
import com.edwin.controltarjetas.ui.carddetail.CardDetailScreen
import com.edwin.controltarjetas.ui.cardform.CardFormScreen
import com.edwin.controltarjetas.ui.cards.CardsScreen
import com.edwin.controltarjetas.ui.expenseform.ExpenseFormScreen
import com.edwin.controltarjetas.ui.expenses.ExpensesScreen
import com.edwin.controltarjetas.ui.summary.SummaryScreen
import com.edwin.controltarjetas.update.UpdateDialog
import com.edwin.controltarjetas.update.UpdateState
import com.edwin.controltarjetas.update.UpdateViewModel

private enum class Tab(val route: String, val label: String, val icon: ImageVector) {
    Cards(Routes.CARDS, "Tarjetas", Icons.Outlined.CreditCard),
    Expenses(Routes.EXPENSES, "Gastos", Icons.AutoMirrored.Outlined.ReceiptLong),
    Analytics(Routes.ANALYTICS, "Análisis", Icons.Outlined.Insights),
    Summary(Routes.SUMMARY, "Resumen", Icons.Outlined.Savings),
}

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = Tab.entries.any { it.route == currentRoute }
    val updateViewModel: UpdateViewModel = viewModel(factory = UpdateViewModel.Factory)
    val updateState by updateViewModel.state.collectAsStateWithLifecycle()

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        bottomBar = { if (showBottomBar) BottomBar(navController, currentRoute) },
    ) { innerPadding ->
        val bottomPadding = PaddingValues(bottom = innerPadding.calculateBottomPadding())
        NavHost(
            navController = navController,
            startDestination = Routes.CARDS,
            modifier = Modifier.padding(bottomPadding).consumeWindowInsets(bottomPadding),
        ) {
            composable(Routes.CARDS) {
                CardsScreen(
                    onAddCard = { navController.navigate(Routes.cardForm()) },
                    onOpenCard = { navController.navigate(Routes.cardDetail(it)) },
                    onCheckAlerts = { AlertScheduler.runNow(context) },
                    updateAvailable = updateState is UpdateState.Available,
                    onCheckUpdates = { updateViewModel.check() },
                )
            }
            composable(Routes.EXPENSES) {
                ExpensesScreen(
                    onAddExpense = { navController.navigate(Routes.newExpense()) },
                    onOpenExpense = { navController.navigate(Routes.editExpense(it)) },
                )
            }
            composable(Routes.ANALYTICS) { AnalyticsScreen() }
            composable(Routes.SUMMARY) { SummaryScreen() }
            composable(
                Routes.CARD_FORM,
                arguments = listOf(navArgument(Routes.ARG_CARD_ID) { type = NavType.StringType }),
            ) {
                CardFormScreen(onDone = { navController.popBackStack() })
            }
            composable(
                Routes.CARD_DETAIL,
                arguments = listOf(navArgument(Routes.ARG_CARD_ID) { type = NavType.StringType }),
            ) {
                CardDetailScreen(
                    onBack = { navController.popBackStack() },
                    onEdit = { navController.navigate(Routes.cardForm(it)) },
                    onAddExpense = { navController.navigate(Routes.newExpense(it)) },
                    onOpenExpense = { navController.navigate(Routes.editExpense(it)) },
                )
            }
            composable(
                Routes.EXPENSE_FORM,
                arguments = listOf(
                    navArgument(Routes.ARG_CARD_ID) { type = NavType.StringType; defaultValue = Routes.NONE },
                    navArgument(Routes.ARG_EXPENSE_ID) { type = NavType.StringType; defaultValue = Routes.NONE },
                ),
            ) {
                ExpenseFormScreen(onDone = { navController.popBackStack() })
            }
        }
    }

    UpdateDialog(
        state = updateState,
        currentVersion = updateViewModel.currentVersion,
        onDownload = updateViewModel::download,
        onInstall = updateViewModel::install,
        onDismiss = updateViewModel::dismiss,
    )
}

@Composable
private fun BottomBar(navController: NavHostController, currentRoute: String?) {
    NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainerLow) {
        Tab.entries.forEach { tab ->
            NavigationBarItem(
                selected = currentRoute == tab.route,
                onClick = {
                    navController.navigate(tab.route) {
                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = { Icon(tab.icon, contentDescription = null) },
                label = { Text(tab.label, style = MaterialTheme.typography.labelMedium) },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                    selectedIconColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    selectedTextColor = MaterialTheme.colorScheme.onSurface,
                ),
            )
        }
    }
}
