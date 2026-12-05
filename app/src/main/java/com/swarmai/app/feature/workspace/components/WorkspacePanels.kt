package com.swarmai.app.feature.workspace.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.swarmai.app.core.common.model.Agent
import com.swarmai.app.core.common.model.AgentStatus
import com.swarmai.app.core.common.model.Task
import com.swarmai.app.core.common.model.TaskStatus
import com.swarmai.app.core.common.model.TimelineEntry
import com.swarmai.app.core.common.util.TimeFormatter
import com.swarmai.app.core.design.components.EmptyState
import com.swarmai.app.core.design.components.SwarmButton
import com.swarmai.app.core.design.components.SwarmButtonStyle
import com.swarmai.app.core.design.components.TaskStatusBadge
import com.swarmai.app.core.design.components.taskTypeIcon
import com.swarmai.app.core.design.theme.accentColorFor

/** Thanh tiêu đề nhiệm vụ đang chạy trên đầu workspace. */
@Composable
fun TaskSummary(
    task: Task,
    previewRunning: Boolean,
    modifier: Modifier = Modifier,
    onStopPreview: () -> Unit,
    onCancel: () -> Unit,
) {
    var menuOpen by remember { mutableStateOf(false) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(14.dp))
            .padding(start = 14.dp, top = 10.dp, bottom = 10.dp, end = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f), RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = taskTypeIcon(task.type),
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = MaterialTheme.colorScheme.primary,
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = task.title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = if (previewRunning) "Bản mô phỏng giao diện — không phải hoạt động thật"
                else task.status.label,
                style = MaterialTheme.typography.bodySmall,
                color = if (previewRunning) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.width(8.dp))
        if (previewRunning) {
            TextButton(onClick = onStopPreview) {
                Icon(Icons.Filled.Stop, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Dừng", style = MaterialTheme.typography.labelMedium)
            }
        } else {
            if (!task.status.isFinal) {
                TaskStatusBadge(task.status)
                Spacer(Modifier.width(4.dp))
                Box {
                    IconButton(onClick = { menuOpen = true }, modifier = Modifier.size(36.dp)) {
                        Icon(
                            imageVector = Icons.Outlined.MoreVert,
                            contentDescription = "Tùy chọn",
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        DropdownMenuItem(
                            text = { Text("Hủy nhiệm vụ") },
                            leadingIcon = { Icon(Icons.Outlined.Close, contentDescription = null, modifier = Modifier.size(18.dp)) },
                            onClick = {
                                menuOpen = false
                                onCancel()
                            },
                        )
                    }
                }
            } else {
                TaskStatusBadge(task.status)
            }
        }
    }
}

/** Dải trạng thái nhanh của từng Agent. */
@Composable
fun AgentStatusStrip(
    agents: List<Agent>,
    modifier: Modifier = Modifier,
) {
    if (agents.isEmpty()) return
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(horizontal = 2.dp),
    ) {
        items(agents) { agent ->
            val accent = accentColorFor(agent.role)
            Row(
                modifier = Modifier
                    .background(
                        accent.copy(alpha = if (agent.status == AgentStatus.Idle) 0.08f else 0.16f),
                        RoundedCornerShape(50),
                    )
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier
                        .size(7.dp)
                        .background(accent, CircleShape),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = agent.role.displayName,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = agent.status.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** Dòng thời gian hoạt động của nhiệm vụ — gọn, dễ đọc. */
@Composable
fun ActivityTimeline(
    entries: List<TimelineEntry>,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(
            text = "Hoạt động",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 6.dp),
        )
        if (entries.isEmpty()) {
            Text(
                text = "Chưa có sự kiện nào.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(2.dp),
                contentPadding = PaddingValues(bottom = 8.dp),
            ) {
                items(entries, key = { entry -> entry.id }) { entry ->
                    TimelineRow(entry)
                }
            }
        }
    }
}

@Composable
private fun TimelineRow(entry: TimelineEntry) {
    val accent = entry.agentRole?.let { accentColorFor(it) }
        ?: MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            Modifier
                .padding(top = 4.dp)
                .size(8.dp)
                .background(accent.copy(alpha = 0.85f), CircleShape),
        )
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = entry.message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
            )
            Text(
                text = TimeFormatter.clockTime(entry.timestamp),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** Trạng thái trống của Workspace — hướng dẫn rõ ràng khi chưa có nhiệm vụ. */
@Composable
fun EmptyWorkspace(
    onStartPreview: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        EmptyState(
            icon = Icons.Outlined.GridView,
            title = "Workspace đang trống",
            description = "Tạo nhiệm vụ từ Home. Khi Agent thực sự làm việc, con trỏ của từng " +
                "Agent sẽ xuất hiện tại đây theo sự kiện thực tế.",
        )
        Spacer(Modifier.height(4.dp))
        SwarmButton(
            text = "Mở bản xem trước (mô phỏng UI)",
            onClick = onStartPreview,
            style = SwarmButtonStyle.Secondary,
            size = com.swarmai.app.core.design.components.SwarmButtonSize.Compact,
            modifier = Modifier.align(Alignment.CenterHorizontally),
        )
    }
}
