package xyz.philei.ddnsupdater.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.ui.graphics.vector.ImageVector

data class BottomNavigationItem(
    val label: String = "",
    val filledIcon: ImageVector = Icons.Default.Home,
    val outlinedIcon: ImageVector = Icons.Outlined.Home,
    val route: String = "",
) {
    fun bottomNavigationItems(): List<BottomNavigationItem> {
        return listOf(
            BottomNavigationItem(
                label = "Home",
                filledIcon = Icons.Default.Home,
                outlinedIcon = Icons.Outlined.Home,
                route = Screens.Home.route
            ),
            BottomNavigationItem(
                label = "Tools",
                filledIcon = Icons.Default.Build,
                outlinedIcon = Icons.Outlined.Build,
                route = Screens.Hosts.route
            ),
            BottomNavigationItem(
                label = "Settings",
                filledIcon = Icons.Default.Settings,
                outlinedIcon = Icons.Outlined.Settings,
                route = Screens.Settings.route
            )
        )
    }
}
