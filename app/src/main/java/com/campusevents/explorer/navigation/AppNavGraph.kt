package com.campusevents.explorer.navigation

import androidx.compose.animation.*
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.navigation.*
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import com.campusevents.explorer.ui.screens.*

data class BottomNavItem(
    val screen: Screen,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val bottomNavItems = listOf(
    BottomNavItem(Screen.Home,            "Explore",  Icons.Filled.Home,           Icons.Outlined.Home),
    BottomNavItem(Screen.Bookmarks,       "Saved",    Icons.Filled.Bookmark,       Icons.Outlined.BookmarkBorder),
    BottomNavItem(Screen.Recommendations, "AI Picks", Icons.Filled.AutoAwesome,    Icons.Outlined.AutoAwesome),
    BottomNavItem(Screen.TeamFinder,      "Teams",    Icons.Filled.Groups,         Icons.Outlined.Groups)
)

private val fullScreenRoutes = listOf(
    "event_detail", "add_event", "edit_event", "team_finder/"
)

@Composable
fun AppNavGraph() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: ""

    val showBottomBar = fullScreenRoutes.none { currentRoute.startsWith(it) }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomNavItems.forEach { item ->
                        val isSelected = navBackStackEntry?.destination
                            ?.hierarchy?.any { it.route == item.screen.route } == true
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = {
                                navController.navigate(item.screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(if (isSelected) item.selectedIcon else item.unselectedIcon,
                                    item.label)
                            },
                            label = {
                                Text(item.label,
                                    fontWeight = if (isSelected) FontWeight.SemiBold
                                                 else FontWeight.Normal)
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding),
            enterTransition = { slideInHorizontally { it / 4 } + fadeIn() },
            exitTransition = { slideOutHorizontally { -it / 4 } + fadeOut() },
            popEnterTransition = { slideInHorizontally { -it / 4 } + fadeIn() },
            popExitTransition = { slideOutHorizontally { it / 4 } + fadeOut() }
        ) {
            composable(Screen.Home.route) {
                HomeScreen(
                    onEventClick = { navController.navigate(Screen.EventDetail.createRoute(it)) },
                    onAddEvent = { navController.navigate(Screen.AddEvent.route) }
                )
            }
            composable(Screen.Bookmarks.route) {
                BookmarksScreen(
                    onEventClick = { navController.navigate(Screen.EventDetail.createRoute(it)) }
                )
            }
            composable(Screen.Recommendations.route) {
                RecommendationsScreen(
                    onEventClick = { navController.navigate(Screen.EventDetail.createRoute(it)) }
                )
            }
            composable(Screen.TeamFinder.route) {
                TeamFinderScreen(
                    eventId = -1,
                    eventTitle = "All Events",
                    onBack = { navController.popBackStack() }
                )
            }
            composable(
                Screen.EventDetail.route,
                arguments = listOf(navArgument(Screen.EventDetail.ARG_EVENT_ID) {
                    type = NavType.IntType })
            ) { back ->
                val eventId = back.arguments?.getInt(Screen.EventDetail.ARG_EVENT_ID) ?: -1
                EventDetailScreen(
                    eventId = eventId,
                    onBack = { navController.popBackStack() },
                    onEditEvent = { navController.navigate(Screen.EditEvent.createRoute(it)) },
                    onFindTeammates = { id, title ->
                        navController.navigate(Screen.TeamFinderForEvent.createRoute(id, title))
                    }
                )
            }
            composable(Screen.AddEvent.route) {
                AddEditEventScreen(null,
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() })
            }
            composable(Screen.EditEvent.route,
                arguments = listOf(navArgument(Screen.EditEvent.ARG_EVENT_ID) {
                    type = NavType.IntType })
            ) { back ->
                val eventId = back.arguments?.getInt(Screen.EditEvent.ARG_EVENT_ID) ?: -1
                AddEditEventScreen(eventId,
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() })
            }
            composable(
                Screen.TeamFinderForEvent.route,
                arguments = listOf(
                    navArgument(Screen.TeamFinderForEvent.ARG_EVENT_ID) { type = NavType.IntType },
                    navArgument(Screen.TeamFinderForEvent.ARG_EVENT_TITLE) { type = NavType.StringType }
                )
            ) { back ->
                val eventId = back.arguments?.getInt(Screen.TeamFinderForEvent.ARG_EVENT_ID) ?: -1
                val title = java.net.URLDecoder.decode(
                    back.arguments?.getString(Screen.TeamFinderForEvent.ARG_EVENT_TITLE) ?: "",
                    "UTF-8"
                )
                TeamFinderScreen(eventId = eventId, eventTitle = title,
                    onBack = { navController.popBackStack() })
            }
        }
    }
}
