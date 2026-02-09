package com.example.mydscumi.ui.screens

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.mydscumi.ui.navigation.Screen
import com.example.mydscumi.ui.screens.identity.CommunityMembershipScreen
import com.example.mydscumi.ui.screens.identity.CrossDeviceRecognitionScreen
import com.example.mydscumi.ui.screens.identity.IdentityDashboardScreen
import com.example.mydscumi.ui.screens.identity.IdentityScanScreen
import com.example.mydscumi.ui.screens.identity.WalletInputScreen

sealed class BottomNavItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    object Dashboard : BottomNavItem(
        Screen.Dashboard,
        "Dashboard",
        Icons.Filled.Dashboard,
        Icons.Outlined.Dashboard
    )
    object Scan : BottomNavItem(
        Screen.Scan,
        "Scan",
        Icons.Filled.Fingerprint,
        Icons.Outlined.Fingerprint
    )
    object Identity : BottomNavItem(
        Screen.Community,
        "Identity",
        Icons.Filled.Security,
        Icons.Outlined.Security
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val bottomNavItems = listOf(BottomNavItem.Dashboard, BottomNavItem.Scan, BottomNavItem.Identity)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
            ) {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination

                bottomNavItems.forEach { screen ->
                    val selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true
                    NavigationBarItem(
                        icon = {
                            Icon(
                                imageVector = if (selected) screen.selectedIcon else screen.unselectedIcon,
                                contentDescription = screen.label
                            )
                        },
                        label = { Text(screen.label, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal) },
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
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            selectedTextColor = MaterialTheme.colorScheme.onSurface,
                            indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Dashboard,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Dashboard) {
                IdentityDashboardScreen(navController = navController)
            }
            composable(Screen.Scan) {
                IdentityScanScreen(navController = navController)
            }
            composable(Screen.Community) {
                CommunityMembershipScreen()
            }
            composable(Screen.CrossDevice) {
                CrossDeviceRecognitionScreen()
            }
            composable(Screen.WalletInput) {
                WalletInputScreen(navController = navController)
            }
            // Keep these as reachable destinations if needed, or they will be managed by Scan screen
            composable(Screen.Register) {
                // This might not be needed directly if Scan handles it, but good for deep links or direct nav
                 IdentityScanScreen(navController = navController, initialTab = 0)
            }
            composable(Screen.Verify) {
                 IdentityScanScreen(navController = navController, initialTab = 1)
            }
        }
    }
}
