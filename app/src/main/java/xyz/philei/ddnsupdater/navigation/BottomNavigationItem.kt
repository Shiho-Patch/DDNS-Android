package xyz.philei.ddnsupdater.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector

data class BottomNavigationItem(
    val label: String = "",
    val icon: ImageVector = Icons.Default.Home,
    val route: String = "",
) {
    fun bottomNavigationItems(): List<BottomNavigationItem> {
        return listOf(
            BottomNavigationItem(
                label = "Home",
                icon = Icons.Default.Home,
                route = Screens.Home.route
            ),
            BottomNavigationItem(
                label = "Tools",
                icon = Icons.Default.Build,
                route = Screens.Hosts.route
            ),
            BottomNavigationItem(
                label = "Settings",
                icon = Icons.Default.Settings,
                route = Screens.Settings.route
            )
        )
    }
}
