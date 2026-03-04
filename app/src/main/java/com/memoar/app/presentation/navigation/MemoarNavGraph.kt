package com.memoar.app.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.memoar.app.presentation.screens.calendar.CalendarScreen
import com.memoar.app.presentation.screens.entry.EntryFlowScreen
import com.memoar.app.presentation.screens.home.HomeScreen
import com.memoar.app.presentation.screens.insights.InsightsScreen
import com.memoar.app.presentation.screens.settings.SettingsScreen

object MemoarRoutes {
    const val HOME         = "home"
    const val ENTRY_FLOW   = "entry_flow"
    const val ENTRY_DETAIL = "entry_detail/{entryId}"
    const val SETTINGS     = "settings"
    const val CALENDAR     = "calendar"
    const val INSIGHTS     = "insights"

    fun entryDetail(entryId: Long) = "entry_detail/$entryId"
}

@Composable
fun MemoarNavGraph() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = MemoarRoutes.HOME) {

        composable(MemoarRoutes.HOME) {
            HomeScreen(
                onNavigateToEntry    = { navController.navigate(MemoarRoutes.ENTRY_FLOW) },
                onNavigateToSettings = { navController.navigate(MemoarRoutes.SETTINGS) },
                onNavigateToDetail   = { entryId -> navController.navigate(MemoarRoutes.entryDetail(entryId)) },
                onNavigateToCalendar = { navController.navigate(MemoarRoutes.CALENDAR) },
                onNavigateToInsights = { navController.navigate(MemoarRoutes.INSIGHTS) }
            )
        }

        composable(MemoarRoutes.ENTRY_FLOW) {
            EntryFlowScreen(onNavigateBack = { navController.popBackStack() })
        }

        composable(
            route = MemoarRoutes.ENTRY_DETAIL,
            arguments = listOf(navArgument("entryId") { type = NavType.LongType })
        ) { backStackEntry ->
            val entryId = backStackEntry.arguments?.getLong("entryId") ?: 0L
            EntryDetailScreen(entryId = entryId, onNavigateBack = { navController.popBackStack() })
        }

        composable(MemoarRoutes.SETTINGS) {
            SettingsScreen(onNavigateBack = { navController.popBackStack() })
        }

        composable(MemoarRoutes.CALENDAR) {
            CalendarScreen(onNavigateBack = { navController.popBackStack() })
        }

        composable(MemoarRoutes.INSIGHTS) {
            InsightsScreen(onNavigateBack = { navController.popBackStack() })
        }
    }
}
