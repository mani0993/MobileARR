package dev.mobilearr.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.DownloadForOffline
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import dev.mobilearr.app.model.ServiceId
import dev.mobilearr.app.ui.screens.DashboardScreen
import dev.mobilearr.app.ui.screens.LogsScreen
import dev.mobilearr.app.ui.screens.RuntimesScreen
import dev.mobilearr.app.ui.screens.SurvivalScreen
import dev.mobilearr.app.ui.screens.ToolsScreen
import dev.mobilearr.app.ui.screens.WebConsoleScreen

private enum class TopTab(
    val route: String,
    val label: String,
    val icon: ImageVector,
) {
    DASHBOARD("dashboard", "Stack", Icons.Rounded.Dashboard),
    RUNTIMES("runtimes", "Runtimes", Icons.Rounded.DownloadForOffline),
    TOOLS("tools", "Tools", Icons.Rounded.Build),
    LOGS("logs", "Logs", Icons.Rounded.Terminal),
    SURVIVAL("survival", "KeepAlive", Icons.Rounded.Shield),
}

@Composable
fun MobileArrNavHost(viewModel: MainViewModel) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route
    val isWebRoute = currentRoute?.startsWith("web/") == true
    val snackbarHostState = remember { SnackbarHostState() }
    val toast by viewModel.toastMessage.collectAsStateWithLifecycle()

    LaunchedEffect(toast) {
        val msg = toast ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearToast()
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (!isWebRoute) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                ) {
                    TopTab.entries.forEach { tab ->
                        val selected = currentRoute == tab.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label, maxLines = 1) },
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            NavHost(
                navController = navController,
                startDestination = TopTab.DASHBOARD.route,
            ) {
                composable(TopTab.DASHBOARD.route) {
                    DashboardScreen(
                        viewModel = viewModel,
                        onOpenWeb = { service -> navController.navigate("web/${service.id}") },
                        onOpenRuntimes = { navController.navigate(TopTab.RUNTIMES.route) },
                        onOpenLogs = { navController.navigate(TopTab.LOGS.route) },
                    )
                }
                composable(TopTab.RUNTIMES.route) {
                    RuntimesScreen(viewModel = viewModel)
                }
                composable(TopTab.TOOLS.route) {
                    ToolsScreen(viewModel = viewModel)
                }
                composable(TopTab.LOGS.route) {
                    LogsScreen(viewModel = viewModel)
                }
                composable(TopTab.SURVIVAL.route) {
                    SurvivalScreen(viewModel = viewModel)
                }
                composable(
                    route = "web/{serviceId}",
                    arguments = listOf(navArgument("serviceId") { type = NavType.StringType }),
                ) { entry ->
                    val serviceId = ServiceId.fromId(entry.arguments?.getString("serviceId"))
                        ?: ServiceId.JELLYFIN
                    val states by viewModel.services.collectAsStateWithLifecycle()
                    val snapshot = states[serviceId]
                    WebConsoleScreen(
                        service = serviceId,
                        url = snapshot?.localUrl() ?: "http://127.0.0.1:${serviceId.defaultPort}",
                        onBack = { navController.popBackStack() },
                    )
                }
            }
        }
    }
}
