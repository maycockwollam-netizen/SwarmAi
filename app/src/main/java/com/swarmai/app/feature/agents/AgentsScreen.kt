package com.swarmai.app.feature.agents

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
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
import com.swarmai.app.core.design.components.AgentAvatar
import com.swarmai.app.core.design.components.AgentStatusBadge
import com.swarmai.app.core.design.components.SwarmChip
import com.swarmai.app.core.design.theme.Dimens

@Composable
fun AgentsScreen(
    viewModel: AgentsViewModel,
    onOpenAgent: (String) -> Unit,
) {
    val agents by viewModel.agents.collectAsStateWithLifecycle()
    val activeCount by viewModel.activeAgentCount.collectAsStateWithLifecycle()
    val processingCount by viewModel.processingTaskCount.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = Dimens.PagePadding, end = Dimens.PagePadding, top = 20.dp, bottom = 24.dp),
    ) {
        item {
            Text(
                text = "Agents",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "Đội ngũ AI thực hiện nhiệm vụ của bạn.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(Dimens.SpaceLg))
            TeamOverview(
                total = agents.size,
                active = activeCount,
                processing = processingCount,
            )
            Spacer(Modifier.height(Dimens.SpaceXl))
        }

        val enabled = agents.filter { it.enabled }
        val disabled = agents.filterNot { it.enabled }

        if (enabled.isNotEmpty()) {
            item { SectionLabel("Đang bật") }
            items(enabled, key = { it.id }) { agent ->
                AgentRow(agent = agent, onToggle = { viewModel.setEnabled(agent.id, it) }) {
                    onOpenAgent(agent.id)
                }
                Spacer(Modifier.height(Dimens.SpaceSm))
            }
        }
        if (disabled.isNotEmpty()) {
            item { SectionLabel("Đã tắt") }
            items(disabled, key = { it.id }) { agent ->
                AgentRow(agent = agent, onToggle = { viewModel.setEnabled(agent.id, it) }) {
                    onOpenAgent(agent.id)
                }
                Spacer(Modifier.height(Dimens.SpaceSm))
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 2.dp, bottom = 8.dp),
    )
}

@Composable
private fun TeamOverview(total: Int, active: Int, processing: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        StatItem(value = "$total", label = "Agent", modifier = Modifier.weight(1f))
        Box(
            Modifier
                .height(28.dp)
                .width(1.dp)
                .background(MaterialTheme.colorScheme.outlineVariant),
        )
        StatItem(value = "$active", label = "Đang hoạt động", modifier = Modifier.weight(1f))
        Box(
            Modifier
                .height(28.dp)
                .width(1.dp)
                .background(MaterialTheme.colorScheme.outlineVariant),
        )
        StatItem(value = "$processing", label = "Nhiệm vụ xử lý", modifier = Modifier.weight(1f))
    }
}

@Composable
private fun StatItem(value: String, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun AgentRow(
    agent: Agent,
    onToggle: (Boolean) -> Unit,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AgentAvatar(role = agent.role, size = 38.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = agent.role.displayName,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.width(8.dp))
                AgentStatusBadge(agent.status)
            }
            Spacer(Modifier.height(3.dp))
            Text(
                text = agent.role.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SwarmChip(text = agent.model)
            }
        }
        Spacer(Modifier.width(8.dp))
        Switch(checked = agent.enabled, onCheckedChange = onToggle)
    }
}
