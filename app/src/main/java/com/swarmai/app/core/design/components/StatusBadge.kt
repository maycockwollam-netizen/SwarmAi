package com.swarmai.app.core.design.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.swarmai.app.core.common.model.AgentStatus
import com.swarmai.app.core.common.model.TaskStatus
import com.swarmai.app.core.design.theme.ErrorColor
import com.swarmai.app.core.design.theme.InfoColor
import com.swarmai.app.core.design.theme.SuccessColor
import com.swarmai.app.core.design.theme.WarningColor

/** Chấm trạng thái có màu, kèm nhãn — dùng cho trạng thái Agent và nhiệm vụ. */
@Composable
fun StatusBadge(
    label: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    val badgeColor = color.copy(alpha = 0.14f)
    val textColor = color
    Row(
        modifier = modifier
            .background(badgeColor, RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        androidx.compose.foundation.layout.Box(
            Modifier.size(6.dp).background(textColor, CircleShape),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = textColor,
        )
    }
}

@Composable
fun AgentStatusBadge(status: AgentStatus, modifier: Modifier = Modifier) {
    StatusBadge(label = status.label, color = agentStatusColor(status), modifier = modifier)
}

@Composable
fun TaskStatusBadge(status: TaskStatus, modifier: Modifier = Modifier) {
    StatusBadge(label = status.label, color = taskStatusColor(status), modifier = modifier)
}

@Composable
private fun agentStatusColor(status: AgentStatus): Color = when (status) {
    AgentStatus.Idle -> MaterialTheme.colorScheme.onSurfaceVariant
    AgentStatus.Planning -> InfoColor
    AgentStatus.Working -> MaterialTheme.colorScheme.primary
    AgentStatus.Waiting -> WarningColor
    AgentStatus.Completed -> SuccessColor
    AgentStatus.Failed -> ErrorColor
}

@Composable
private fun taskStatusColor(status: TaskStatus): Color = when (status) {
    TaskStatus.Queued -> MaterialTheme.colorScheme.onSurfaceVariant
    TaskStatus.Running -> InfoColor
    TaskStatus.Completed -> SuccessColor
    TaskStatus.Failed -> ErrorColor
    TaskStatus.Canceled -> MaterialTheme.colorScheme.onSurfaceVariant
}