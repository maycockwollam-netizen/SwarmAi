@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.swarmai.app.feature.agents

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.swarmai.app.core.common.model.Agent
import com.swarmai.app.core.common.model.TimelineEntry
import com.swarmai.app.core.common.util.TimeFormatter
import com.swarmai.app.core.design.components.AgentAvatar
import com.swarmai.app.core.design.components.AgentStatusBadge
import com.swarmai.app.core.design.components.SectionHeader
import com.swarmai.app.core.design.theme.Dimens
import com.swarmai.app.core.design.theme.accentColorFor

@Composable
fun AgentDetailScreen(
    agentId: String,
    viewModel: AgentsViewModel,
    onBack: () -> Unit,
) {
    val agents by viewModel.agents.collectAsStateWithLifecycle()
    val models by viewModel.availableModels.collectAsStateWithLifecycle()
    val recent by viewModel.recentActivity.collectAsStateWithLifecycle()
    val agent = agents.firstOrNull { it.id == agentId }
    val activity = recent[agentId].orEmpty()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Dimens.PagePadding),
    ) {
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = "Quay lại",
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }
            Spacer(Modifier.width(4.dp))
            Text(
                text = "Chi tiết Agent",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
        Spacer(Modifier.height(8.dp))

        if (agent == null) {
            Text(
                text = "Không tìm thấy Agent.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            return@Column
        }

        AgentHero(agent = agent)
        Spacer(Modifier.height(Dimens.SpaceXl))

        ModelConfigCard(
            agent = agent,
            availableModels = models,
            onSetModel = { model -> viewModel.setModel(agent.id, model) },
            onToggleEnabled = { enabled -> viewModel.setEnabled(agent.id, enabled) },
        )
        Spacer(Modifier.height(Dimens.SpaceLg))

        InfoCard(agent = agent)
        Spacer(Modifier.height(Dimens.SpaceLg))

        SectionHeader("Hoạt động gần đây")
        Spacer(Modifier.height(Dimens.SpaceSm))
        if (activity.isEmpty()) {
            Text(
                text = "Chưa có hoạt động gần đây.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            activity.forEach { entry ->
                ActivityRow(entry = entry)
            }
        }
        Spacer(Modifier.height(32.dp))
    }
}

@Composable
private fun AgentHero(agent: Agent) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        AgentAvatar(role = agent.role, size = 64.dp)
        Spacer(Modifier.height(10.dp))
        Text(
            text = agent.role.displayName,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = agent.role.description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(8.dp))
        AgentStatusBadge(agent.status)
    }
}

@Composable
private fun ModelConfigCard(
    agent: Agent,
    availableModels: List<String>,
    onSetModel: (String) -> Unit,
    onToggleEnabled: (Boolean) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(14.dp))
            .padding(16.dp),
    ) {
        Text(
            text = "Cấu hình",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(12.dp))
        ModelSelector(agent = agent, availableModels = availableModels, onSetModel = onSetModel)
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Outlined.History,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = "Bật Agent này",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "Tắt để bộ điều phối không phân công việc cho Agent này.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(checked = agent.enabled, onCheckedChange = onToggleEnabled)
        }
    }
}

@Composable
private fun InfoCard(agent: Agent) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(14.dp))
            .padding(16.dp),
    ) {
        Text(
            text = "Thông tin",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(12.dp))
        InfoLine(label = "Mô hình", value = agent.model)
        Spacer(Modifier.height(8.dp))
        InfoLine(label = "Vai trò", value = agent.role.description)
        Spacer(Modifier.height(8.dp))
        InfoLine(label = "Nhiệm vụ hiện tại", value = agent.currentTask ?: "Đang chờ phân công")
    }
}

@Composable
private fun InfoLine(label: String, value: String) {
    Row(verticalAlignment = Alignment.Top) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(120.dp),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun ActivityRow(entry: TimelineEntry) {
    val accent = entry.agentRole?.let { accentColorFor(it) }
        ?: MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            Modifier
                .padding(top = 4.dp)
                .size(8.dp)
                .background(accent.copy(alpha = 0.85f), RoundedCornerShape(50)),
        )
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = entry.message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = TimeFormatter.clockTime(entry.timestamp),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ModelSelector(
    agent: Agent,
    availableModels: List<String>,
    onSetModel: (String) -> Unit,
) {
    val options = listOf(Agent.DEFAULT_MODEL_LABEL) + availableModels
    var expanded by remember { mutableStateOf(false) }
    var selected by remember(agent.id, agent.model) { mutableStateOf(agent.model) }

    LaunchedEffect(agent.model) { selected = agent.model }

    Column {
        Text(
            text = "Mô hình AI",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(6.dp))
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded },
        ) {
            OutlinedTextField(
                value = selected,
                onValueChange = {},
                readOnly = true,
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                modifier = Modifier
                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    .fillMaxWidth(),
                shape = MaterialTheme.shapes.small,
                colors = materialThemeFieldColors(),
            )
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
            ) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option) },
                        onClick = {
                            selected = option
                            onSetModel(option)
                            expanded = false
                        },
                        contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding,
                    )
                }
            }
        }
    }
}

@Composable
private fun materialThemeFieldColors() =
    androidx.compose.material3.OutlinedTextFieldDefaults.colors(
        focusedBorderColor = MaterialTheme.colorScheme.primary,
        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
    )
