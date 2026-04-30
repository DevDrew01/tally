package com.example.tally.core.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import com.example.tally.TallyApplication
import com.example.tally.core.ui.*
import com.example.tally.core.viewmodel.ExpenseViewModel
import com.example.tally.core.viewmodel.ExpenseViewModelFactory
import com.example.tally.ui.theme.*
import com.example.tally.data.ExpenseItem

object Routes {
    const val SPLASH     = "splash"
    const val MAIN_APP   = "main_app"
    const val HOME       = "home"
    const val EXPENSES   = "expenses"
    const val ADD        = "add"
    const val EDIT       = "edit"
    const val SUMMARY    = "summary"
    const val SETTINGS   = "settings"
}

data class BottomNavItem(
    val label: String,
    val route: String,
    val icon: ImageVector
)

val bottomNavItems = listOf(
    BottomNavItem("Home",     Routes.HOME,     Icons.Default.Home),
    BottomNavItem("Expenses", Routes.EXPENSES, Icons.Default.Category),
    BottomNavItem("Summary",  Routes.SUMMARY,  Icons.Default.PieChart),
    BottomNavItem("Settings", Routes.SETTINGS, Icons.Default.Settings),
)

@Composable
fun TallyApp() {
    val rootNavController = rememberNavController()

    NavHost(
        navController = rootNavController,
        startDestination = Routes.SPLASH
    ) {
        composable(Routes.SPLASH) {
            SplashScreen(onTimeout = {
                rootNavController.navigate(Routes.MAIN_APP) {
                    popUpTo(Routes.SPLASH) { inclusive = true }
                }
            })
        }

        composable(Routes.MAIN_APP) {
            MainAppScreen()
        }
    }
}

@Composable
fun MainAppScreen() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val context = LocalContext.current
    val app = context.applicationContext as TallyApplication
    val viewModel: ExpenseViewModel = viewModel(
        factory = ExpenseViewModelFactory(app.repository)
    )

    var editingExpense by remember { mutableStateOf<ExpenseItem?>(null) }

    val showBottomBar = currentRoute in listOf(
        Routes.HOME,
        Routes.EXPENSES,
        Routes.SUMMARY,
        Routes.SETTINGS
    )

    Scaffold(
        containerColor = BgLight,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = Color.White,
                    tonalElevation = 0.dp
                ) {
                    bottomNavItems.forEach { item ->
                        val isSelected = currentRoute == item.route

                        NavigationBarItem(
                            selected = isSelected,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor   = GreenPrimary,
                                selectedTextColor   = GreenPrimary,
                                indicatorColor      = GreenLight,
                                unselectedIconColor = TextSub,
                                unselectedTextColor = TextSub
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->

        NavHost(
            navController    = navController,
            startDestination = Routes.HOME,
            modifier         = Modifier.padding(innerPadding)
        ) {

            composable(Routes.HOME) {
                HomeScreen(
                    viewModel = viewModel,
                    onAddClick  = { navController.navigate(Routes.ADD) },
                    onEditClick = { expense ->
                        editingExpense = expense
                        navController.navigate(Routes.EDIT)
                    }
                )
            }

            composable(Routes.EXPENSES) {
                ExpensesScreen(
                    viewModel = viewModel,
                    onAddClick = { navController.navigate(Routes.ADD) },
                    onEditClick = { expense ->
                        editingExpense = expense
                        navController.navigate(Routes.EDIT)
                    }
                )
            }

            composable(Routes.SUMMARY) {
                SummaryScreen(viewModel = viewModel)
            }

            composable(Routes.SETTINGS) {
                SettingScreen(viewModel = viewModel)
            }

            composable(Routes.ADD) {
                AddExpense(
                    viewModel = viewModel,
                    isEditing   = false,
                    onBackClick = { navController.navigateUp() },
                    onSaveClick = { navController.navigateUp() }
                )
            }

            composable(Routes.EDIT) {
                AddExpense(
                    viewModel = viewModel,
                    isEditing   = true,
                    existingExpense = editingExpense,
                    onBackClick = {
                        editingExpense = null
                        navController.navigateUp()
                    },
                    onSaveClick = {
                        editingExpense = null
                        navController.navigateUp()
                    }
                )
            }
        }
    }
}
