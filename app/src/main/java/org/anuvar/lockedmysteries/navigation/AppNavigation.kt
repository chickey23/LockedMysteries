package org.anuvar.lockedmysteries.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import org.anuvar.lockedmysteries.ui.screens.TestScreenHub
import org.anuvar.lockedmysteries.ui.screens.test.TimeSystemTestScreen

/**
 * Main app navigation
 */
@Composable
fun AppNavigation(
    navController: NavHostController,
    startDestination: String = NavigationRoutes.TEST_HUB
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(NavigationRoutes.TEST_HUB) {
            TestScreenHub(
                onNavigate = { route ->
                    navController.navigate(route)
                },
                onLaunchPlayMode = {
                    navController.navigate(NavigationRoutes.PLAY_MODE)
                }
            )
        }
        
        composable(NavigationRoutes.PLAY_MODE) {
            // TODO: Implement play mode
            TestScreenHub(
                onNavigate = { route ->
                    navController.navigate(route)
                },
                onLaunchPlayMode = {
                    navController.navigate(NavigationRoutes.PLAY_MODE)
                }
            )
        }
        
        // Foundation test screens
        composable(NavigationRoutes.TIME_SYSTEM_TEST) {
            TimeSystemTestScreen(
                onBack = { navController.popBackStack() }
            )
        }
        
        composable(NavigationRoutes.INPUT_SYSTEM_TEST) {
            // TODO: Implement Input System Test Screen
            TestScreenHub(
                onNavigate = { route ->
                    navController.navigate(route)
                },
                onLaunchPlayMode = {
                    navController.navigate(NavigationRoutes.PLAY_MODE)
                }
            )
        }
        
        composable(NavigationRoutes.REAL_WORLD_LOCATION_TEST) {
            // TODO: Implement Real-World Location Test Screen
            TestScreenHub(
                onNavigate = { route ->
                    navController.navigate(route)
                },
                onLaunchPlayMode = {
                    navController.navigate(NavigationRoutes.PLAY_MODE)
                }
            )
        }
        
        composable(NavigationRoutes.GAME_LOCATION_TEST) {
            // TODO: Implement Game Location Test Screen
            TestScreenHub(
                onNavigate = { route ->
                    navController.navigate(route)
                },
                onLaunchPlayMode = {
                    navController.navigate(NavigationRoutes.PLAY_MODE)
                }
            )
        }
        
        composable(NavigationRoutes.TIME_INPUT_INTEGRATION_TEST) {
            // TODO: Implement Time + Input Integration Test Screen
            TestScreenHub(
                onNavigate = { route ->
                    navController.navigate(route)
                },
                onLaunchPlayMode = {
                    navController.navigate(NavigationRoutes.PLAY_MODE)
                }
            )
        }
    }
}
