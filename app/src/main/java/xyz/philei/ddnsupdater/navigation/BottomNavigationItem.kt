package xyz.philei.ddnsupdater.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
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
                label = "Providers",
                icon = Icons.Default.Edit,
                route = Screens.Providers.route
            ),
            BottomNavigationItem(
                label = "Settings",
                icon = Icons.Default.Settings,
                route = Screens.Settings.route
            ),
        )
    }
}