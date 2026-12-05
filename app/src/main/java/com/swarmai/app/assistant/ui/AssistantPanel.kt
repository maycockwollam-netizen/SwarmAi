package com.swarmai.app.assistant.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.swarmai.app.core.common.AppContainer
import com.swarmai.app.core.common.model.AgentActivityEvent
import com.swarmai.app.core.common.model.AgentEventType
import com.swarmai.app.core.common.model.TaskType
import com.swarmai.app.core.common.util.TimeFormatter
import com.swarmai.app.core.design.components.SwarmButton
import com.swarmai.app.core.design.components.SwarmButtonSize
import com.swarmai.app.core.design.components.SwarmInputField
import com.swarmai.app.core.design.components.SwarmLogo
import com.swarmai.app.core.design.theme.accentColorFor
import kotlinx.coroutines.launch

/**
 * Panel mở rộng của Floating Assistant — gọn, vừa màn hình điện thoại.
 * Agent status & đọc từ [AppContainer] (Cùng Core Runtime với Main App).
 */
@Composable
fun AssistantPanel(
    container: AppContainer,
    onCollapse: () -> Unit,
) {
    val agents by container.agentRepository.agents.collectAsStateWithLifecycle()
    var prompt by remember { mutableStateOf("") }
    var activity by remember { mutableStateOf<List<AgentActivityEvent>>(emptyList()) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        container.eventBus.events.collect { event ->
            activity = (listOf(event) + activity).take(8)
        }
    }

    Column(
        modifier = Modifier
            .width(320.dp)
            .height(440.dp)
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(20.dp))
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp)),
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 4.dp, top = 12.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SwarmLogo(size = 20.dp)
            Spacer(Modifier.width(8.dp))
            Text(
                text = "SWARM AI",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            IconButton(onClick = onCollapse) {
                Icon(
                    imageVector = Icons.Outlined.KeyboardArrowDown,
                    contentDescription = "Thu gọn",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Agent status
        LazyRow(
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(agents) { agent ->
                val accent = accentColorFor(agent.role)
                Row(
                    modifier = Modifier
                        .background(accent.copy(alpha = 0.12f), RoundedCornerShape(50))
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
                        text = agent.status.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }

        // Activity
        Text(
            text = "Hoạt động Agent",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 4.dp),
        )
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp),
        ) {
            if (activity.isEmpty()) {
                item {
                    Text(
                        text = "Chưa có hoạt động.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            items(activity, key = { it.timestamp.toString() + it.type.name + it.agentRole?.id }) { event ->
                ActivityRow(event)
            }
        }

        // Prompt + send
        Column(
            Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SwarmInputField(
                value = prompt,
                onValueChange = { prompt = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = "Giao việc cho SWARM…",
                singleLine = false,
                minLines = 1,
                maxLines = 4,
            )
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End,
            ) {
                SwarmButton(
                    text = "Gửi",
                    onClick = {
                        val text = prompt.trim()
                        if (text.isEmpty()) return@SwarmButton
                        val type = inferType(text)
                        val task = container.taskRepository.createTask(text, type)
                        container.eventBus.emit(
                            AgentActivityEvent(
                                taskId = task.id,
                                type = AgentEventType.TaskCreated,
                                label = "Nhiệm vụ được tạo: ${task.title}",
                            ),
                        )
                        prompt = ""
                    },
                    enabled = prompt.isNotBlank(),
                    icon = Icons.AutoMirrored.Filled.Send,
                    size = SwarmButtonSize.Compact,
                )
            }
        }
    }
}

@Composable
private fun ActivityRow(event: AgentActivityEvent) {
    val accent = event.agentRole?.let { accentColorFor(it) }
        ?: MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            Modifier
                .padding(top = 3.dp)
                .size(7.dp)
                .background(accent.copy(alpha = 0.85f), CircleShape),
        )
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = event.label ?: event.type.label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = TimeFormatter.clockTime(event.timestamp),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private fun inferType(query: String): TaskType {
    val text = query.lowercase()
    return when {
        listOf("chiếu", "slide", "thuyết trình", "presentation").any { text.contains(it) } -> TaskType.Presentation
        listOf("hình", "ảnh", "image", "logo", "vẽ", "poster").any { text.contains(it) } -> TaskType.Image
        listOf("code", "lập trình", "script", "app", "api", "bug").any { text.contains(it) } -> TaskType.Code
        listOf("nghiên cứu", "research", "tổng hợp", "tìm hiểu").any { text.contains(it) } -> TaskType.Research
        else -> TaskType.Document
    }
}