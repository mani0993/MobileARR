package dev.mobilearr.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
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
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import dev.mobilearr.app.ui.icons.Build
import dev.mobilearr.app.ui.icons.BuildFilled
import dev.mobilearr.app.ui.icons.Dashboard
import dev.mobilearr.app.ui.icons.DashboardFilled
import dev.mobilearr.app.ui.icons.DownloadForOffline
import dev.mobilearr.app.ui.icons.DownloadForOfflineFilled
import dev.mobilearr.app.ui.icons.MobileArrIcons
import dev.mobilearr.app.ui.icons.Shield
import dev.mobilearr.app.ui.icons.ShieldFilled
import dev.mobilearr.app.ui.icons.Terminal
import dev.mobilearr.app.ui.icons.TerminalFilled
import dev.mobilearr.app.ui.screens.DashboardScreen
import dev.mobilearr.app.ui.screens.LogsScreen
import dev.mobilearr.app.ui.screens.RuntimesScreen
import dev.mobilearr.app.ui.screens.SurvivalScreen
import dev.mobilearr.app.ui.screens.ToolsScreen

private enum class TopTab(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector,
) {
    DASHBOARD("dashboard", "Stack", MobileArrIcons.Dashboard, MobileArrIcons.DashboardFilled),
    RUNTIMES("runtimes", "Runtimes", MobileArrIcons.DownloadForOffline, MobileArrIcons.DownloadForOfflineFilled),
    TOOLS("tools", "Tools", MobileArrIcons.Build, MobileArrIcons.BuildFilled),
    LOGS("logs", "Logs", MobileArrIcons.Terminal, MobileArrIcons.TerminalFilled),
    SURVIVAL("survival", "KeepAlive", MobileArrIcons.Shield, MobileArrIcons.ShieldFilled),
}

@Composable
fun MobileArrNavHost(viewModel: MainViewModel) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route
    val snackbarHostState = remember { SnackbarHostState() }
    val toast by viewModel.toastMessage.collectAsStateWithLifecycle()

    LaunchedEffect(toast) {
        val msg = toast ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearToast()
    }

    val navigateToTab: (TopTab) -> Unit = { tab ->
        if (currentRoute != tab.route) {
            navController.navigate(tab.route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            ) {
                TopTab.entries.forEach { tab ->
                    val selected = currentRoute == tab.route
                    NavigationBarItem(
                        selected = selected,
                        onClick = { navigateToTab(tab) },
                        icon = {
                            Icon(
                                imageVector = if (selected) tab.selectedIcon else tab.icon,
                                contentDescription = tab.label,
                            )
                        },
                        label = { Text(tab.label, maxLines = 1) },
                    )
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
                        onOpenRuntimes = { navigateToTab(TopTab.RUNTIMES) },
                        onOpenLogs = { navigateToTab(TopTab.LOGS) },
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
            }
        }
    }
}
