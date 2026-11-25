package com.jobtracker.pro.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.jobtracker.pro.presentation.screen.addedit.AddEditApplicationScreen
import com.jobtracker.pro.presentation.screen.applications.ApplicationsScreen
import com.jobtracker.pro.presentation.screen.contacts.ContactsScreen
import com.jobtracker.pro.presentation.screen.dashboard.DashboardScreen
import com.jobtracker.pro.presentation.screen.detail.ApplicationDetailScreen
import com.jobtracker.pro.presentation.screen.interviews.InterviewsScreen

/**
 * Top-level navigation graph wiring every screen destination.
 */
@Composable
fun NavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Dashboard.route,
        modifier = modifier
    ) {
        // ── Bottom-nav tabs ──
        composable(Screen.Dashboard.route) {
            DashboardScreen(
                onApplicationClick = { id ->
                    navController.navigate(Screen.ApplicationDetail.createRoute(id))
                },
                onSearchClick = {
                    navController.navigate(Screen.Applications.route) {
                        popUpTo(Screen.Dashboard.route) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                onAddClick = {
                    navController.navigate(Screen.AddEditApplication.createRoute())
                }
            )
        }

        composable(Screen.Applications.route) {
            ApplicationsScreen(
                onApplicationClick = { id ->
                    navController.navigate(Screen.ApplicationDetail.createRoute(id))
                },
                onAddClick = {
                    navController.navigate(Screen.AddEditApplication.createRoute())
                }
            )
        }

        composable(Screen.Interviews.route) {
            InterviewsScreen()
        }

        composable(Screen.Contacts.route) {
            ContactsScreen()
        }

        // ── Detail screen ──
        composable(
            route = Screen.ApplicationDetail.route,
            arguments = listOf(
                navArgument("applicationId") { type = NavType.LongType }
            )
        ) {
            ApplicationDetailScreen(
                onBack = { navController.popBackStack() },
                onEdit = { id ->
                    navController.navigate(Screen.AddEditApplication.createRoute(id))
                }
            )
        }

        // ── Add / Edit screen ──
        composable(
            route = Screen.AddEditApplication.route,
            arguments = listOf(
                navArgument("applicationId") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) {
            AddEditApplicationScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}
