package com.example.mydscumi.ui.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.example.mydscumi.ui.screens.identity.IdentityDashboardScreen
import com.example.mydscumi.ui.screens.identity.IdentityRegistrationScreen
import com.example.mydscumi.ui.screens.identity.IdentityVerificationScreen

// Navigation extension functions using the Screen object
fun NavGraphBuilder.dashboardScreen(navController: NavController) {
    composable(Screen.Dashboard) {
        IdentityDashboardScreen(navController = navController)
    }
}

fun NavGraphBuilder.registerScreen(navController: NavController) {
    composable(Screen.Register) {
        IdentityRegistrationScreen(navController = navController)
    }
}

fun NavGraphBuilder.verifyScreen(navController: NavController) {
    composable(Screen.Verify) {
        IdentityVerificationScreen(navController = navController)
    }
}