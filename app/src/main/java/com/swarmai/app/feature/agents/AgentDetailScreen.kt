@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.swarmai.app.feature.agents

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Lightbulb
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
import com.swarmai.app.core.design.components.AgentAvatar
import com.swarmai.app.core.design.components.AgentStatusBadge
import com.swarmai.app.core.design.components.AppCard
import com.swarmai.app.core.design.components.SettingsDivider
import com.swarmai.app.core.design.components.SwitchRow
import com.swarmai.app.core.design.theme.Dimens
import com.swarmai.app.core.common.model.Agent

@Composable
fun AgentDetailScreen(
    agentId: String,
    viewModel: AgentsViewModel,
    onBack: () -> Unit,
) {
    val agents by viewModel.agents.collectAsStateWithLifecycle()
    val models by viewModel.availableModels.collectAsStateWithLifecycle()
    val agent = agents.firstOrNull { it.id == agentId }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Dimens.PagePadding),
    ) {
        Spacer(Modifier.height(6.dp))
        IconButton(onClick = onBack) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                contentDescription = "Quay lại",
                tint = MaterialTheme.colorScheme.onSurface,
            )
        }
        Spacer(Modifier.height(12.dp))

        if (agent == null) {
            Text(
                text = "Không tìm thấy Agent.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            return@Column
        }

        AgentDetailContent(
            agent = agent,
            availableModels = models,
            onSetModel = { model -> viewModel.setModel(agent.id, model) },
            onToggleEnabled = { enabled -> viewModel.setEnabled(agent.id, enabled) },
        )
        Spacer(Modifier.height(32.dp))
    }
}

@Composable
private fun AgentDetailContent(
    agent: Agent,
    availableModels: List<String>,
    onSetModel: (String) -> Unit,
    onToggleEnabled: (Boolean) -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth(),
    ) {
        AgentAvatar(role = agent.role, size = 72.dp)
        Spacer(Modifier.height(12.dp))
        Text(
            text = agent.role.displayName,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = agent.role.description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(10.dp))
        AgentStatusBadge(agent.status)
    }

    Spacer(Modifier.height(28.dp))

    AppCard(shape = 14.dp) {
        ModelSelector(
            agent = agent,
            availableModels = availableModels,
            onSetModel = onSetModel,
        )
        SettingsDivider()
        SwitchRow(
            icon = Icons.Outlined.Lightbulb,
            title = "Bật Agent này",
            subtitle = "Tắt để bộ điều phối không phân công việc cho Agent này.",
            checked = agent.enabled,
            onCheckedChange = onToggleEnabled,
        )
    }

    Spacer(Modifier.height(16.dp))

    AppCard(shape = 14.dp) {
        Column(Modifier.padding(16.dp)) {
            Text(
                text = "Nhiệm vụ hiện tại",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = agent.currentTask ?: "Đang chờ phân công",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }

    Spacer(Modifier.height(16.dp))

    Text(
        text = "Bộ điều phối chỉ phân công Agent này khi cần thiết cho nhiệm vụ. " +
            "Không phải mọi nhiệm vụ đều sử dụng toàn bộ đội ngũ.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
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

    Column(Modifier.padding(16.dp)) {
        Text(
            text = "Mô hình AI",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(8.dp))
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