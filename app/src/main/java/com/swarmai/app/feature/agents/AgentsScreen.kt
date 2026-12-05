package com.swarmai.app.feature.agents

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.swarmai.app.core.common.model.Agent
import com.swarmai.app.core.common.util.TimeFormatter
import com.swarmai.app.core.design.components.AgentAvatar
import com.swarmai.app.core.design.components.AgentStatusBadge
import com.swarmai.app.core.design.components.AppCard
import com.swarmai.app.core.design.theme.Dimens

@Composable
fun AgentsScreen(
    viewModel: AgentsViewModel,
    onOpenAgent: (String) -> Unit,
) {
    val agents by viewModel.agents.collectAsStateWithLifecycle()

    Column(Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = Dimens.PagePadding, end = Dimens.PagePadding, top = 20.dp, bottom = 8.dp),
        ) {
            Text(
                text = "Đội ngũ AI",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = teamSummary(agents),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = Dimens.PagePadding, end = Dimens.PagePadding, top = 8.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(agents, key = { agent -> agent.id }) { agent ->
                AgentCard(agent = agent, onToggle = { viewModel.setEnabled(agent.id, it) }) {
                    onOpenAgent(agent.id)
                }
            }
        }
    }
}

private fun teamSummary(agents: List<Agent>): String {
    val enabled = agents.count { it.enabled }
    return "${agents.size} agent · $enabled đang bật · Bộ điều phối tự quyết định agent cần thiết cho từng nhiệm vụ"
}

@Composable
private fun AgentCard(
    agent: Agent,
    onToggle: (Boolean) -> Unit,
    onClick: () -> Unit,
) {
    AppCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AgentAvatar(role = agent.role)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = agent.role.displayName,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = agent.role.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    AgentModelLabel(agent.model)
                    AgentStatusBadge(agent.status)
                }
                if (!agent.currentTask.isNullOrBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Đang làm: ${agent.currentTask}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            Switch(
                checked = agent.enabled,
                onCheckedChange = onToggle,
            )
        }
    }
}

@Composable
private fun AgentModelLabel(model: String) {
    Text(
        text = "Mô hình: $model",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}