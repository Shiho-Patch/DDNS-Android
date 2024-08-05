package xyz.philei.ddnsupdater.ui.common

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import xyz.philei.ddnsupdater.navigation.BottomNavigationItem
import xyz.philei.ddnsupdater.navigation.Screens
import xyz.philei.ddnsupdater.ui.home.AddEditHostScreen
import xyz.philei.ddnsupdater.ui.home.HomeScreen
import xyz.philei.ddnsupdater.ui.home.MainViewModel
import xyz.philei.ddnsupdater.ui.settings.SettingsScreen
import xyz.philei.ddnsupdater.ui.tools.HostsScreen

@Composable
fun BottomNavigationBar(
    mainViewModel: MainViewModel,
    darkTheme: Boolean,
    appVersion: String,
    dynamicColor: Boolean?,
) {
    /**
     * by using the rememberNavController()
     * we can get the instance of the navController
     */
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

// scaffold to hold our bottom navigation Bar
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar {
                // getting the list of bottom navigation items for our data class
                BottomNavigationItem().bottomNavigationItems().forEach { navigationItem ->
                    // iterating all items with their respective indexes
                    NavigationBarItem(
                        selected = currentRoute == navigationItem.route, // Use currentRoute for selection
                        label = {
                            Text(navigationItem.label)
                        },
                        icon = {
                            Icon(
                                imageVector =
                                    if (currentRoute == navigationItem.route) {
                                        navigationItem.filledIcon // Filled icon if selected
                                    } else {
                                        navigationItem.outlinedIcon // Outlined icon if not selected
                                    },
                                contentDescription = navigationItem.label
                            )
                        },
                        onClick = {
                            navController.navigate(navigationItem.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = Screens.Home.route,
            modifier = Modifier.padding(paddingValues = paddingValues)
        ) {
            composable(Screens.Home.route) {
                HomeScreen(navController = navController, mainViewModel = mainViewModel, darkTheme = darkTheme, dynamicColor = dynamicColor)
            }
            composable(Screens.Hosts.route) {
                HostsScreen(
                    navController = navController,
                    mainViewModel = mainViewModel,
                    darkTheme = darkTheme,
                    dynamicColor = dynamicColor
                )
            }
            composable(Screens.Settings.route) {
                SettingsScreen(
                    navController = navController,
                    mainViewModel = mainViewModel,
                    darkTheme = darkTheme,
                    appVersion = appVersion,
                    dynamicColor = dynamicColor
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
        }
    }
}
