package xyz.philei.ddnsupdater.navigation

sealed class Screens(val route : String) {
    object Home : Screens("home_route")
    object Providers : Screens("providers_route")
    object Settings : Screens("settings_route")
}