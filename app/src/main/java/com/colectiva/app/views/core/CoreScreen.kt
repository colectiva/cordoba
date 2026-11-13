package com.colectiva.app.views.core

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.colectiva.app.views.screens.BranchDetailScreen
import com.colectiva.app.views.screens.BranchScreen
import com.colectiva.app.views.screens.CompanyDetailScreen
import com.colectiva.app.views.screens.CompanyScreen
import com.colectiva.app.ui.dockSelectionResultKey
import com.colectiva.app.views.screens.DockDetailScreen
import com.colectiva.app.views.screens.DockPickerScreen
import com.colectiva.app.views.screens.DocksScreen
import com.colectiva.app.views.screens.HomeScreen
import com.colectiva.app.views.screens.RouteDetailScreen
import com.colectiva.app.views.screens.RouteScreen
import com.colectiva.app.views.screens.ViaDetailScreen
import com.colectiva.app.views.screens.ViasScreen
import com.colectiva.app.views.screens.docks.TripQueryScreen
import com.colectiva.app.views.screens.docks.TripScreen
import kotlinx.coroutines.launch

@Composable
fun CoreScreen() {
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val showBookmarkMessage: (String) -> Unit = { message ->
        coroutineScope.launch { snackbarHostState.showSnackbar(message) }
    }
    val navController = rememberNavController()
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            NavHost(navController = navController, startDestination = Screen.Map.route) {
                composable(Screen.Map.route) {
                    MainMapScreen(
                        onNavigateToTripQuery = {
                            navController.navigate(Screen.TripQuery.route)
                        },
                        onNavigateToTrip = { destination, origin, date, time ->
                            if (origin != null) {
                                navController.navigate(
                                    Screen.Trip(
                                        originId = origin.id,
                                        destinationId = destination.id,
                                        date = date.toString(),
                                        time = time.toString()
                                    ).route
                                )
                            } else {
                                navController.navigate(
                                    Screen.TripQueryWithDestination(destination.id).route
                                )
                            }
                        }
                    )
                }
                composable(Screen.TripQuery.route) {
                    TripQueryScreen(
                        onBack = { navController.popBackStack() },
                        onContinue = { originId, destinationId, date, time ->
                            navController.navigate(
                                Screen.Trip(
                                    originId = originId,
                                    destinationId = destinationId,
                                    date = date.toString(),
                                    time = time.toString()
                                ).route
                            )
                        },
                        onOpenDockPicker = { key ->
                            navController.navigate(Screen.DockPicker(key).route)
                        }
                    )
                }
                composable(Screen.Home.route) {
                    HomeScreen(
                        onNavigateRequired = { screen -> navController.navigate(screen.route) }
                    )
                }
                composable(
                    route = Screen.TripQueryWithDestination.routePattern,
                    arguments = listOf(
                        navArgument("destinationId") {
                            type = NavType.IntType
                            defaultValue = -1
                        }
                    )
                ) { entry ->
                    TripQueryScreen(
                        initialDestinationId = entry.arguments
                            ?.getInt("destinationId")
                            ?.takeIf { it >= 0 },
                        onBack = { navController.popBackStack() },
                        onContinue = { originId, destinationId, date, time ->
                            navController.navigate(
                                Screen.Trip(
                                    originId = originId,
                                    destinationId = destinationId,
                                    date = date.toString(),
                                    time = time.toString()
                                ).route
                            )
                        },
                        onOpenDockPicker = { key ->
                            navController.navigate(Screen.DockPicker(key).route)
                        }
                    )
                }
                composable(
                    route = Screen.Trip.routePattern,
                    arguments = listOf(
                        navArgument("originId") { type = NavType.IntType },
                        navArgument("destinationId") { type = NavType.IntType },
                        navArgument("date") { type = NavType.StringType },
                        navArgument("time") { type = NavType.StringType }
                    )
                ) {
                    TripScreen(
                        onOpenDockPicker = { key ->
                            navController.navigate(Screen.DockPicker(key).route)
                        }
                    )
                }
                composable(Screen.Vias.route) {
                    ViasScreen(
                        onNavigateRequired = { screen -> navController.navigate(screen.route) },
                        onViaClick = { via -> navController.navigate(Screen.ViaDetail(via.id).route) }
                    )
                }
                composable(Screen.Docks.route) {
                    DocksScreen(
                        onDockClick = { dock ->
                            navController.navigate(Screen.DockDetail(dock.id).route)
                        },
                        onBookmarkMessage = showBookmarkMessage
                    )
                }
                composable(
                    route = Screen.DockPicker.routePattern,
                    arguments = listOf(navArgument("selectorKey") { type = NavType.StringType })
                ) { entry ->
                    val selectorKey = entry.arguments?.getString("selectorKey").orEmpty()
                    DockPickerScreen(
                        onBack = { navController.popBackStack() },
                        onDockPicked = { dock ->
                            navController.previousBackStackEntry?.savedStateHandle
                                ?.set(dockSelectionResultKey(selectorKey), dock.id)
                            navController.popBackStack()
                        }
                    )
                }
                composable(Screen.Companies.route) {
                    CompanyScreen(onCompanyClick = {
                        navController.navigate(Screen.CompanyDetail(it.id).route)
                    })
                }
                composable(Screen.Routes.route) {
                    RouteScreen(onRouteClick = {
                        navController.navigate(Screen.RouteDetail(it.id).route)
                    })
                }
                composable(Screen.Branches.route) {
                    BranchScreen(onBranchClick = {
                        navController.navigate(Screen.BranchDetail(it.id).route)
                    })
                }
                composable(
                    route = Screen.ViaDetail.routePattern,
                    arguments = listOf(
                        navArgument(Screen.ViaDetail.argumentName) {
                            type = NavType.IntType
                        }
                    )
                ) {
                    ViaDetailScreen(onBack = { navController.popBackStack() })
                }
                composable(
                    route = Screen.DockDetail.routePattern,
                    arguments = listOf(
                        navArgument(Screen.DockDetail.argumentName) {
                            type = NavType.IntType
                        }
                    )
                ) {
                    DockDetailScreen(
                        onBack = { navController.popBackStack() },
                        onBookmarkMessage = showBookmarkMessage
                    )
                }
                composable(
                    route = Screen.CompanyDetail.routePattern,
                    arguments = listOf(navArgument(Screen.CompanyDetail.argumentName) {
                        type = NavType.IntType
                    })
                ) {
                    CompanyDetailScreen(
                        onBack = { navController.popBackStack() },
                        onDeleted = { navController.popBackStack() }
                    )
                }
                composable(
                    route = Screen.RouteDetail.routePattern,
                    arguments = listOf(navArgument(Screen.RouteDetail.argumentName) {
                        type = NavType.IntType
                    })
                ) {
                    RouteDetailScreen(
                        onBack = { navController.popBackStack() },
                        onDeleted = { navController.popBackStack() }
                    )
                }
                composable(
                    route = Screen.BranchDetail.routePattern,
                    arguments = listOf(navArgument(Screen.BranchDetail.argumentName) {
                        type = NavType.IntType
                    })
                ) {
                    BranchDetailScreen(
                        onBack = { navController.popBackStack() },
                        onDeleted = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}