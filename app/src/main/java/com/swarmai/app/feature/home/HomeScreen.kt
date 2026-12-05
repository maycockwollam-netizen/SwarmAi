package com.swarmai.app.feature.home

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import com.swarmai.app.assistant.AssistantServiceState
import com.swarmai.app.assistant.FloatingAssistantController
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.outlined.AttachFile
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import com.swarmai.app.core.common.model.Task
import com.swarmai.app.core.common.model.TaskStatus
import com.swarmai.app.core.common.model.TaskType
import com.swarmai.app.core.common.util.TimeFormatter
import com.swarmai.app.core.design.components.EmptyState
import com.swarmai.app.core.design.components.SectionHeader
import com.swarmai.app.core.design.components.SwarmButton
import com.swarmai.app.core.design.components.SwarmButtonSize
import com.swarmai.app.core.design.components.SwarmButtonStyle
import com.swarmai.app.core.design.components.SwarmInputField
import com.swarmai.app.core.design.components.SwarmLogo
import com.swarmai.app.core.design.components.TaskStatusBadge
import com.swarmai.app.core.design.components.taskTypeIcon
import com.swarmai.app.core.design.components.taskTypeShortLabel
import com.swarmai.app.core.design.theme.Dimens
import com.swarmai.app.core.design.theme.SuccessColor
import com.swarmai.app.core.design.theme.WarningColor

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onOpenSettings: () -> Unit,
    onOpenWorkspace: () -> Unit,
) {
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    val hasProvider by viewModel.hasProviderConfigured.collectAsStateWithLifecycle()
    val snackbarHostState = androidx.compose.runtime.remember { SnackbarHostState() }
    val scope = androidx.compose.runtime.rememberCoroutineScope()

    LaunchedEffect(Unit) {
        viewModel.messages.collect { message -> snackbarHostState.showSnackbar(message) }
    }

    Box(Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = Dimens.PagePadding, end = Dimens.PagePadding, top = 8.dp, bottom = 24.dp),
        ) {
            HomeHeader(
                connected = hasProvider,
                onOpenSettings = onOpenSettings,
            )
            Spacer(Modifier.height(Dimens.SpaceMd))
            FloatingAssistantCard()
            Spacer(Modifier.height(Dimens.SpaceLg))

            GreetingSection()
            Spacer(Modifier.height(Dimens.SpaceMd))

            PromptComposer(
                prompt = viewModel.prompt,
                onPromptChange = viewModel::onPromptChange,
                onSubmit = { viewModel.submitPrompt() },
                onAttach = {
                    scope.launch {
                        snackbarHostState.showSnackbar("Đính kèm tệp sẽ có trong Phase 7 — Artifact Engine.")
                    }
                },
            )
            Spacer(Modifier.height(Dimens.SpaceXl))

            QuickActions(onAction = viewModel::quickAction)
            Spacer(Modifier.height(Dimens.SpaceXl))

            SectionHeader("Nhiệm vụ gần đây")
            Spacer(Modifier.height(Dimens.SpaceSm))

            if (tasks.isEmpty()) {
                EmptyState(
                    icon = Icons.Outlined.Inbox,
                    title = "Chưa có nhiệm vụ nào",
                    description = "Nhập yêu cầu phía trên hoặc chọn một thao tác nhanh để bắt đầu.",
                )
            } else {
                tasks.forEach { task ->
                    RecentTaskRow(task = task, onClick = onOpenWorkspace)
                    Spacer(Modifier.height(Dimens.SpaceSm))
                }
            }
        }
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }
}

@Composable
private fun HomeHeader(connected: Boolean, onOpenSettings: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SwarmLogo(size = 22.dp)
        Spacer(Modifier.width(8.dp))
        Text(
            text = "SWARM AI",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.weight(1f))
        ConnectionPill(connected = connected)
        Spacer(Modifier.width(2.dp))
        IconButton(onClick = onOpenSettings, modifier = Modifier.size(36.dp)) {
            Icon(
                imageVector = Icons.Outlined.Settings,
                contentDescription = "Cài đặt",
                modifier = Modifier.size(18.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ConnectionPill(connected: Boolean) {
    val color = if (connected) SuccessColor else WarningColor
    val label = if (connected) "Đã kết nối AI" else "Chưa kết nối AI"
    Row(
        modifier = Modifier
            .background(color.copy(alpha = 0.12f), RoundedCornerShape(50))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(6.dp)
                .background(color, CircleShape),
        )
        Spacer(Modifier.width(5.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = color,
        )
    }
}

@Composable
private fun GreetingSection() {
    Column {
        Text(
            text = TimeFormatter.greeting(),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = "Bạn muốn thực hiện điều gì hôm nay?",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun PromptComposer(
    prompt: String,
    onPromptChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onAttach: () -> Unit,
) {
    Column(Modifier.fillMaxWidth()) {
        SwarmInputField(
            value = prompt,
            onValueChange = onPromptChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = "Mô tả công việc bạn muốn SWARM thực hiện…",
            minLines = 2,
            maxLines = 6,
            singleLine = false,
        )
        Spacer(Modifier.height(Dimens.SpaceSm))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            androidx.compose.material3.TextButton(onClick = onAttach) {
                Icon(
                    imageVector = Icons.Outlined.AttachFile,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "Đính kèm",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.weight(1f))
            SwarmButton(
                text = "Gửi yêu cầu",
                onClick = onSubmit,
                enabled = prompt.isNotBlank(),
                icon = Icons.AutoMirrored.Filled.Send,
                style = SwarmButtonStyle.Primary,
                size = com.swarmai.app.core.design.components.SwarmButtonSize.Compact,
            )
        }
    }
}

@Composable
private fun QuickActions(onAction: (TaskType) -> Unit) {
    SectionHeader("Thao tác nhanh")
    Spacer(Modifier.height(Dimens.SpaceSm))
    val types = TaskType.entries
    val rows = listOf(types.take(3), types.drop(3))
    rows.forEach { rowItems ->
        Row(horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceSm), modifier = Modifier.fillMaxWidth()) {
            rowItems.forEach { type ->
                ActionTile(type = type, onClick = { onAction(type) }, modifier = Modifier.weight(1f))
            }
        }
        Spacer(Modifier.height(Dimens.SpaceSm))
    }
}

@Composable
private fun ActionTile(
    type: TaskType,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
            .padding(vertical = 12.dp)
            .then(Modifier.clickable(onClick = onClick)),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.11f), RoundedCornerShape(9.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = taskTypeIcon(type),
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = MaterialTheme.colorScheme.primary,
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = taskTypeShortLabel(type),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun RecentTaskRow(task: Task, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.10f), RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = taskTypeIcon(task.type),
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = MaterialTheme.colorScheme.primary,
            )
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    modifier = Modifier.weight(1f, fill = false),
                )
                Spacer(Modifier.width(6.dp))
                TaskStatusBadge(task.status)
            }
            Spacer(Modifier.height(2.dp))
            Text(
                text = "${task.type.label} · ${TimeFormatter.relativeTime(task.updatedAt)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (task.status == TaskStatus.Running) {
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { 0.35f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.outlineVariant,
                )
            }
        }
    }
}


@Composable
private fun FloatingAssistantCard() {
    val context = LocalContext.current
    val isRunning by AssistantServiceState.isRunning.collectAsStateWithLifecycle()
    val overlayGranted = remember(context) { FloatingAssistantController.canDrawOverlays(context) }
    val notifLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(14.dp))
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
            .padding(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Floating Assistant",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            val pillColor = if (isRunning) SuccessColor else MaterialTheme.colorScheme.onSurfaceVariant
            Row(
                modifier = Modifier
                    .background(pillColor.copy(alpha = 0.12f), RoundedCornerShape(50))
                    .padding(horizontal = 8.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.size(6.dp).background(pillColor, CircleShape))
                Spacer(Modifier.width(5.dp))
                Text(
                    text = if (isRunning) "Đang chạy" else "Đã tắt",
                    style = MaterialTheme.typography.labelSmall,
                    color = pillColor,
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = if (overlayGranted)
                "Overlay: đã cấp quyền hiển thị trên ứng dụng khác."
            else "Cần quyền hiển thị trên ứng dụng khác để chạy assistant.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (isRunning) {
                SwarmButton(
                    text = "Dừng assistant",
                    onClick = { FloatingAssistantController.stop(context) },
                    style = SwarmButtonStyle.Secondary,
                    size = SwarmButtonSize.Compact,
                )
            } else {
                SwarmButton(
                    text = "Bật assistant",
                    onClick = {
                        if (!overlayGranted) {
                            context.startActivity(
                                Intent(
                                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                    Uri.parse("package:${context.packageName}"),
                                ),
                            )
                        } else {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                            FloatingAssistantController.start(context)
                        }
                    },
                    enabled = true,
                    size = SwarmButtonSize.Compact,
                )
            }
            Spacer(Modifier.weight(1f))
            if (!overlayGranted) {
                androidx.compose.material3.TextButton(onClick = {
                    context.startActivity(
                        Intent(
                            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                            Uri.parse("package:${context.packageName}"),
                        ),
                    )
                }) {
                    Text("Cấp quyền", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}
