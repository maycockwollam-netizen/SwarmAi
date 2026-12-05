package com.swarmai.app.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Workspaces
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SmartToy
import androidx.compose.material.icons.outlined.Workspaces
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.swarmai.app.feature.agents.AgentDetailScreen
import com.swarmai.app.feature.agents.AgentsScreen
import com.swarmai.app.feature.agents.AgentsViewModel
import com.swarmai.app.feature.home.HomeScreen
import com.swarmai.app.feature.home.HomeViewModel
import com.swarmai.app.feature.settings.AiConnectionsScreen
import com.swarmai.app.feature.settings.SettingsScreen
import com.swarmai.app.feature.settings.SettingsViewModel
import com.swarmai.app.feature.workspace.WorkspaceScreen
import com.swarmai.app.feature.workspace.WorkspaceViewModel

object Routes {
    const val HOME = "home"
    const val AGENTS = "agents"
    const val AGENT_DETAIL = "agents/{agentId}"
    const val WORKSPACE = "workspace"
    const val SETTINGS = "settings"
    const val AI_CONNECTIONS = "connections"

    fun agentDetail(agentId: String) = "agents/$agentId"
}

private data class BottomNavItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

private val topLevelDestinations = setOf(Routes.HOME, Routes.AGENTS, Routes.WORKSPACE, Routes.SETTINGS)

private val bottomNavItems = listOf(
    BottomNavItem(Routes.HOME, "Trang chủ", Icons.Filled.Home, Icons.Outlined.Home),
    BottomNavItem(Routes.AGENTS, "Agents", Icons.Filled.SmartToy, Icons.Outlined.SmartToy),
    BottomNavItem(Routes.WORKSPACE, "Workspace", Icons.Filled.Workspaces, Icons.Outlined.Workspaces),
    BottomNavItem(Routes.SETTINGS, "Cài đặt", Icons.Filled.Settings, Icons.Outlined.Settings),
)

@Composable
fun SwarmApp(
    settingsViewModel: SettingsViewModel,
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (currentRoute in topLevelDestinations) {
                SwarmBottomBar(
                    currentRoute = currentRoute,
                    onNavigate = { route -> navController.navigateTopLevel(route) },
                )
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable(Routes.HOME) {
                val homeViewModel: HomeViewModel = viewModel(factory = appViewModel { container ->
                    HomeViewModel(container.taskRepository, container.eventBus, container.providerRepository)
                })
                HomeScreen(
                    viewModel = homeViewModel,
                    onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                    onOpenWorkspace = { navController.navigateTopLevel(Routes.WORKSPACE) },
                )
            }
            composable(Routes.AGENTS) {
                val agentsViewModel: AgentsViewModel = viewModel(factory = appViewModel { container ->
                    AgentsViewModel(container.agentRepository, container.settingsRepository, container.providerRepository)
                })
                AgentsScreen(
                    viewModel = agentsViewModel,
                    onOpenAgent = { agentId -> navController.navigate(Routes.agentDetail(agentId)) },
                )
            }
            composable(
                route = Routes.AGENT_DETAIL,
                arguments = listOf(navArgument("agentId") { type = NavType.StringType }),
            ) { entry ->
                val agentId = entry.arguments?.getString("agentId").orEmpty()
                val agentsViewModel: AgentsViewModel = viewModel(factory = appViewModel { container ->
                    AgentsViewModel(container.agentRepository, container.settingsRepository, container.providerRepository)
                })
                AgentDetailScreen(
                    agentId = agentId,
                    viewModel = agentsViewModel,
                    onBack = { navController.popBackStack() },
                )
            }
            composable(Routes.WORKSPACE) {
                val workspaceViewModel: WorkspaceViewModel = viewModel(factory = appViewModel { container ->
                    WorkspaceViewModel(container.taskRepository, container.agentRepository, container.eventBus, container.settingsRepository)
                })
                WorkspaceScreen(workspaceViewModel)
            }
            composable(Routes.SETTINGS) {
                SettingsScreen(
                    viewModel = settingsViewModel,
                    onOpenConnections = { navController.navigate(Routes.AI_CONNECTIONS) },
                    onOpenAgents = { navController.navigateTopLevel(Routes.AGENTS) },
                )
            }
            composable(Routes.AI_CONNECTIONS) {
                AiConnectionsScreen(
                    viewModel = settingsViewModel,
                    onBack = { navController.popBackStack() },
                )
            }
        }
    }
}

@Composable
private fun SwarmBottomBar(
    currentRoute: String?,
    onNavigate: (String) -> Unit,
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
    ) {
        bottomNavItems.forEach { item ->
            val selected = currentRoute == item.route
            NavigationBarItem(
                selected = selected,
                onClick = { onNavigate(item.route) },
                icon = {
                    Icon(
                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                        contentDescription = item.label,
                    )
                },
                label = { Text(item.label) },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
            )
        }
    }
}

fun NavHostController.navigateTopLevel(route: String) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}