package xyz.philei.ddnsupdater.navigation

sealed class Screens(val route: String) {
    object Home : Screens("home_route")

    object Hosts : Screens("hosts_route")

    object Settings : Screens("settings_route")

    object AddHost : Screens("addhost_route")
}
