package com.nammyantra.app.ui

sealed class Screen(val route: String) {
    object Login      : Screen("login")
    object Home       : Screen("home")
    object Detail     : Screen("detail/{machineId}") {
        fun createRoute(machineId: String) = "detail/$machineId"
    }
    object Bookings   : Screen("bookings")
    object AddMachine : Screen("add_machine")
    object Profile    : Screen("profile")
}
