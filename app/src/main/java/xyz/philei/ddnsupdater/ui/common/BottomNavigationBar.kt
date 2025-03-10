package xyz.philei.ddnsupdater.ui.common

import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import xyz.philei.ddnsupdater.navigation.BottomNavigationItem

/**
 * BottomNavigationBar is a composable that displays a bottom navigation bar.
 * @param navController The navigation controller for the app.
 */
@Composable
fun BottomNavigationBar(navController: NavController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar {
        BottomNavigationItem().bottomNavigationItems().forEach { navigationItem ->
            NavigationBarItem(
                selected = currentRoute == navigationItem.route,
                label = {
                    Text(navigationItem.label)
                },
                icon = {
                    Icon(
                        imageVector =
                            if (currentRoute == navigationItem.route) {
                                navigationItem.filledIcon
                            } else {
                                navigationItem.outlinedIcon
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
