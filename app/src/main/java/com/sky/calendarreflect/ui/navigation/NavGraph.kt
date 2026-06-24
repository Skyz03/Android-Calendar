package com.sky.calendarreflect.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.sky.calendarreflect.data.repository.AuthRepository
import com.sky.calendarreflect.ui.screens.login.LoginScreen
import com.sky.calendarreflect.ui.screens.monthly.MonthlyScreen
import com.sky.calendarreflect.ui.screens.overview.OverviewScreen
import com.sky.calendarreflect.ui.screens.settings.SettingsScreen
import com.sky.calendarreflect.ui.screens.weekly.WeeklyScreen

@Composable
fun NavGraph(authRepository: AuthRepository) {
    val navController = rememberNavController()
    val startDestination = if (authRepository.isLoggedIn()) Screen.Overview.route else Screen.Login.route

    val bottomNavScreens = listOf(Screen.Overview, Screen.Weekly, Screen.Monthly, Screen.Settings)
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val showBottomBar = bottomNavScreens.any { it.route == currentDestination?.route }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomNavScreens.forEach { screen ->
                        NavigationBarItem(
                            icon = {
                                Icon(
                                    imageVector = when (screen) {
                                        Screen.Overview -> Icons.Default.Home
                                        Screen.Weekly -> Icons.Default.DateRange
                                        Screen.Monthly -> Icons.Default.DateRange
                                        Screen.Settings -> Icons.Default.Settings
                                        else -> Icons.Default.Home
                                    },
                                    contentDescription = screen.route
                                )
                            },
                            label = {
                                Text(
                                    text = when (screen) {
                                        Screen.Overview -> "Overview"
                                        Screen.Weekly -> "Weekly"
                                        Screen.Monthly -> "Monthly"
                                        Screen.Settings -> "Settings"
                                        else -> ""
                                    }
                                )
                            },
                            selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                            onClick = {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Login.route) {
                LoginScreen(onLoginSuccess = {
                    navController.navigate(Screen.Overview.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                })
            }
            composable(Screen.Overview.route) { OverviewScreen() }
            composable(Screen.Weekly.route) { WeeklyScreen() }
            composable(Screen.Monthly.route) { MonthlyScreen() }
            composable(Screen.Settings.route) {
                SettingsScreen(onSignOut = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                })
            }
        }
    }
}
