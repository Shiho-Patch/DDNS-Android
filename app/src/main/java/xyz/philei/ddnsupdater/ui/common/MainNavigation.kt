package xyz.philei.ddnsupdater.ui.common

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import xyz.philei.ddnsupdater.navigation.Screens
import xyz.philei.ddnsupdater.ui.home.AddEditHostScreen
import xyz.philei.ddnsupdater.ui.home.HomeScreen
import xyz.philei.ddnsupdater.ui.home.MainViewModel
import xyz.philei.ddnsupdater.ui.home.MultiFab
import xyz.philei.ddnsupdater.ui.settings.SettingsScreen
import xyz.philei.ddnsupdater.ui.tools.ToolsScreen

/**
 * MainNavigation is the main navigation for the app.
 * @param mainViewModel The main view model for the app.
 */
@Composable
fun MainNavigation(mainViewModel: MainViewModel) {
    val navController = rememberNavController()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val currentScreen =
        when {
            currentDestination?.hierarchy?.any { it.route == Screens.Home.route } == true -> Screens.Home
            currentDestination?.hierarchy?.any { it.route == Screens.Tools.route } == true -> Screens.Tools
            currentDestination?.hierarchy?.any { it.route == Screens.Settings.route } == true -> Screens.Settings
            currentDestination?.hierarchy?.any { it.route?.startsWith(Screens.AddHost.route) == true } == true -> Screens.AddHost
            currentDestination?.hierarchy?.any { it.route?.startsWith(Screens.UpdateHost.route) == true } == true -> Screens.UpdateHost
            else -> null
        }

    Scaffold(
        topBar = {
            AppBarView(
                title =
                    currentScreen?.title ?: "Dynamic DNS Updater",
                onBackNavClicked = { navController.navigateUp() }
            )
        },
        bottomBar = { BottomNavigationBar(navController) },
        floatingActionButton = {
            if (currentDestination?.route == Screens.Home.route) {
                MultiFab(
                    onUpdateAllHosts = { mainViewModel.updateAllHosts() },
                    onAddNewHost = { navController.navigate(Screens.AddHost.route + "/0") }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screens.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screens.Home.route) {
                HomeScreen(
                    navController = navController,
                    mainViewModel = mainViewModel
                )
            }
            composable(Screens.Tools.route) {
                ToolsScreen(
                    mainViewModel = mainViewModel
                )
            }
            composable(Screens.Settings.route) {
                SettingsScreen(
                    mainViewModel = mainViewModel
                )
            }
            composable(
                Screens.AddHost.route + "/{id}",
                arguments =
                    listOf(
                        navArgument("id") {
                            type = NavType.LongType
                            defaultValue = 0L
                            nullable = false
                        }
                    )
            ) { entry ->
                val id = if (entry.arguments != null) entry.arguments!!.getLong("id") else 0L
                AddEditHostScreen(id = id, navController = navController, viewModel = mainViewModel)
            }
            composable(
                Screens.UpdateHost.route + "/{id}",
                arguments =
                    listOf(
                        navArgument("id") {
                            type = NavType.LongType
                            defaultValue = 0L
                            nullable = false
                        }
                    )
            ) { entry ->
                val id = if (entry.arguments != null) entry.arguments!!.getLong("id") else 0L
                AddEditHostScreen(id = id, navController = navController, viewModel = mainViewModel)
            }
        }
    }
}

/**
 * AppBarView is the app bar for the app.
 * @param title The title of the app.
 * @param onBackNavClicked The callback to be invoked when the back navigation button is clicked.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppBarView(
    title: String,
    onBackNavClicked: () -> Unit = {},
) {
    val navigationIcon: (@Composable () -> Unit) =
        {
            if ((title.contains("Add") || title.contains("Update")) &&
                !title.contains("Updater")
            ) {
                IconButton(onClick = { onBackNavClicked() }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            } else {
                null
            }
        }

    TopAppBar(
        windowInsets =
            WindowInsets(
                top = 56.dp,
                bottom = 0.dp
            ),
        title = {
            Text(
                text = title,
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.headlineMedium
            )
        },
        navigationIcon = navigationIcon
    )
}
