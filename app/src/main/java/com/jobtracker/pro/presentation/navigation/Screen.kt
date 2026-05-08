package com.jobtracker.pro.presentation.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.WorkOutline
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Contacts
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Sealed class representing every destination in the navigation graph.
 */
sealed class Screen(val route: String) {

    // ── Bottom-nav destinations ──
    data object Dashboard : Screen("dashboard")
    data object Applications : Screen("applications")
    data object Interviews : Screen("interviews")
    data object Contacts : Screen("contacts")

    // ── Detail / form destinations ──
    data object ApplicationDetail : Screen("application/{applicationId}") {
        fun createRoute(applicationId: Long) = "application/$applicationId"
    }

    data object AddEditApplication : Screen("application/edit?applicationId={applicationId}") {
        fun createRoute(applicationId: Long? = null) =
            if (applicationId != null) "application/edit?applicationId=$applicationId"
            else "application/edit"
    }
}

/**
 * Metadata for bottom navigation items.
 */
data class BottomNavItem(
    val screen: Screen,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

val bottomNavItems = listOf(
    BottomNavItem(Screen.Dashboard, "Dashboard", Icons.Filled.Dashboard, Icons.Outlined.Dashboard),
    BottomNavItem(Screen.Applications, "Jobs", Icons.Filled.WorkOutline, Icons.Outlined.WorkOutline),
    BottomNavItem(Screen.Interviews, "Interviews", Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth),
    BottomNavItem(Screen.Contacts, "Contacts", Icons.Filled.Contacts, Icons.Outlined.Contacts)
)
