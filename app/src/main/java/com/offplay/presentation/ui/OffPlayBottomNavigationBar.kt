package com.offplay.presentation.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import com.offplay.R
import com.offplay.utils.AppColors

@Composable
fun OffPlayBottomNavigationBar(navController: NavController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val bottomNavItems = listOf(
        Screen.Home to R.string.nav_home,
        Screen.Search to R.string.nav_search,
        Screen.Library to R.string.nav_library
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar(
                containerColor = AppColors.Surface,
                contentColor = AppColors.OnSurface
            ) {
                bottomNavItems.forEach { (screen, titleRes) ->
                    val selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true
                    NavigationBarItem(
                        icon = {
                            Icon(
                                imageVector = when (screen) {
                                    is Screen.Home -> androidx.compose.material.icons.Icons.Filled.Home
                                    is Screen.Search -> androidx.compose.material.icons.Icons.Filled.Search
                                    is Screen.Library -> androidx.compose.material.icons.Icons.Filled.LibraryMusic
                                },
                                contentDescription = null,
                                tint = if (selected) AppColors.Primary else AppColors.IconInactive
                            )
                        },
                        label = {
                            Text(
                                text = androidx.compose.ui.res.stringResource(titleRes),
                                color = if (selected) AppColors.TextPrimary else AppColors.TextSecondary
                            )
                        },
                        selected = selected,
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        colors = androidx.compose.material3.NavigationBarItemDefaults.colors(
                            indicatorColor = AppColors.ElevatedGray
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        OffPlayNavGraph(modifier = Modifier.padding(innerPadding), navController = navController)
    }
}
