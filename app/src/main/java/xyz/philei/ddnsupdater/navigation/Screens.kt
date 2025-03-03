package xyz.philei.ddnsupdater.navigation

sealed class Screens(
    val route: String,
    val title: String,
) {
    object Home : Screens("home_route", "Dynamic DNS Updater")

    object Tools : Screens("tools_route", "Tools")

    object Settings : Screens("settings_route", "Settings")

    object AddHost : Screens("addhost_route", "Add Host")

    object UpdateHost : Screens("updatehost_route", "Update Host")
}
