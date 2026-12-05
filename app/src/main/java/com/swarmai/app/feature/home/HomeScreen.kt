package com.swarmai.app.feature.home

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.outlined.AttachFile
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.swarmai.app.core.common.model.Task
import com.swarmai.app.core.common.model.TaskType
import com.swarmai.app.core.common.util.TimeFormatter
import com.swarmai.app.core.design.components.AppCard
import com.swarmai.app.core.design.components.EmptyState
import com.swarmai.app.core.design.components.SectionHeader
import com.swarmai.app.core.design.components.SwarmLogo
import com.swarmai.app.core.design.components.TaskStatusBadge
import com.swarmai.app.core.design.components.taskTypeIcon
import com.swarmai.app.core.design.components.taskTypeShortLabel
import com.swarmai.app.core.design.theme.Dimens
import com.swarmai.app.core.design.theme.SuccessColor
import com.swarmai.app.core.design.theme.WarningColor
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onOpenSettings: () -> Unit,
    onOpenWorkspace: () -> Unit,
) {
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    val hasProvider by viewModel.hasProviderConfigured.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        viewModel.messages.collect { message -> snackbarHostState.showSnackbar(message) }
    }

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = Dimens.PagePadding, end = Dimens.PagePadding, top = 12.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                HomeTopBar(
                    connected = hasProvider,
                    onOpenSettings = onOpenSettings,
                )
            }
            item { GreetingHeader() }
            item {
                PromptCard(
                    prompt = viewModel.prompt,
                    onPromptChange = viewModel::onPromptChange,
                    onSubmit = { viewModel.submitPrompt() },
                    onAttach = {
                        scope.launch {
                            snackbarHostState.showSnackbar("Đính kèm tệp sẽ có trong Phase 7 — Artifact Engine.")
                        }
                    },
                )
            }
            item { QuickActions(onAction = viewModel::quickAction) }
            item { SectionHeader("Nhiệm vụ gần đây") }

            if (tasks.isEmpty()) {
                item {
                    EmptyState(
                        icon = Icons.Outlined.Inbox,
                        title = "Chưa có nhiệm vụ nào",
                        description = "Nhập yêu cầu phía trên hoặc chọn một thao tác nhanh. " +
                            "Nhiệm vụ của bạn sẽ xuất hiện tại đây và được đội ngũ Agent xử lý.",
                    )
                }
            } else {
                items(tasks, key = { task -> task.id }) { task ->
                    TaskRow(task = task, onClick = onOpenWorkspace)
                }
            }
            item { Spacer(Modifier.height(8.dp)) }
        }
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }
}

@Composable
private fun HomeTopBar(connected: Boolean, onOpenSettings: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SwarmLogo(size = 26.dp)
        Spacer(Modifier.width(9.dp))
        Text(
            text = "SWARM AI",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.weight(1f))
        ConnectionStatus(connected = connected)
        Spacer(Modifier.width(4.dp))
        IconButton(onClick = onOpenSettings) {
            Icon(
                imageVector = Icons.Outlined.Settings,
                contentDescription = "Cài đặt",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ConnectionStatus(connected: Boolean) {
    val color = if (connected) SuccessColor else WarningColor
    val label = if (connected) "Đã kết nối AI" else "Chưa kết nối AI"
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(7.dp)
                .background(color, CircleShape),
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun GreetingHeader() {
    Column {
        Text(
            text = remember { TimeFormatter.greeting() },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = "Hôm nay bạn muốn xây dựng điều gì?",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun PromptCard(
    prompt: String,
    onPromptChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onAttach: () -> Unit,
) {
    AppCard(contentPadding = PaddingValues(12.dp), shape = 18.dp) {
        Row(
            verticalAlignment = Alignment.Bottom,
        ) {
            OutlinedTextField(
                value = prompt,
                onValueChange = onPromptChange,
                modifier = Modifier.weight(1f),
                placeholder = {
                    Text(
                        text = "Mô tả nhiệm vụ hoặc yêu cầu của bạn…",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    )
                },
                shape = RoundedCornerShape(14.dp),
                maxLines = 4,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                ),
            )
            Spacer(Modifier.width(4.dp))
            IconButton(onClick = onAttach) {
                Icon(
                    imageVector = Icons.Outlined.AttachFile,
                    contentDescription = "Đính kèm tệp",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(
                onClick = onSubmit,
                enabled = prompt.isNotBlank(),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Gửi",
                    tint = if (prompt.isNotBlank()) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                    },
                )
            }
        }
    }
}

@Composable
private fun QuickActions(onAction: (TaskType) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionHeader("Thao tác nhanh")
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(TaskType.entries) { type ->
                QuickActionItem(type = type, onClick = { onAction(type) })
            }
        }
    }
}

@Composable
private fun QuickActionItem(type: TaskType, onClick: () -> Unit) {
    val container = MaterialTheme.colorScheme.surface
    Row(
        modifier = Modifier
            .clickable(onClick = onClick)
            .background(container, RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = taskTypeIcon(type),
            contentDescription = null,
            modifier = Modifier.size(18.dp),
            tint = MaterialTheme.colorScheme.primary,
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = taskTypeShortLabel(type),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun TaskRow(task: Task, onClick: () -> Unit) {
    AppCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .background(
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                        RoundedCornerShape(11.dp),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = taskTypeIcon(task.type),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "${task.type.label} · ${TimeFormatter.relativeTime(task.updatedAt)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.width(10.dp))
            TaskStatusBadge(task.status)
        }
    }
}