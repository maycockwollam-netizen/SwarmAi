package com.swarmai.app.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Workspaces
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SmartToy
import androidx.compose.material.icons.outlined.Workspaces
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
            enterTransition = { fadeIn(tween(220)) },
            exitTransition = { fadeOut(tween(160)) },
            popEnterTransition = { fadeIn(tween(220)) },
            popExitTransition = { fadeOut(tween(160)) },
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
                    AgentsViewModel(container.agentRepository, container.settingsRepository, container.providerRepository, container.taskRepository, container.eventBus)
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
                    AgentsViewModel(container.agentRepository, container.settingsRepository, container.providerRepository, container.taskRepository, container.eventBus)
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

/** Bottom bar SWARM AI — indicator nhỏ, tinh tế, tôn trọng safe insets. */
@Composable
private fun SwarmBottomBar(
    currentRoute: String?,
    onNavigate: (String) -> Unit,
) {
    Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 0.dp) {
        Column(Modifier.navigationBarsPadding()) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 0.5.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp),
            ) {
                bottomNavItems.forEach { item ->
                    val selected = currentRoute == item.route
                    val tint = if (selected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable(onClick = { onNavigate(item.route) }),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                            contentDescription = item.label,
                            modifier = Modifier.size(22.dp),
                            tint = tint,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = tint,
                        )
                        Spacer(Modifier.height(5.dp))
                        Box(
                            modifier = Modifier
                                .size(width = 20.dp, height = 3.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(
                                    if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                ),
                        )
                    }
                }
            }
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
