package com.sky.calendarreflect.ui.navigation

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Overview : Screen("overview")
    object Weekly : Screen("weekly")
    object Monthly : Screen("monthly")
    object Settings : Screen("settings")
}
