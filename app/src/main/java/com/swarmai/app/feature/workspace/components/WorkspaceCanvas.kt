package com.swarmai.app.feature.workspace.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.swarmai.app.core.common.model.Agent
import com.swarmai.app.core.common.model.AgentCursor
import com.swarmai.app.core.common.model.AgentRole
import com.swarmai.app.core.common.model.AgentStatus
import com.swarmai.app.core.design.theme.accentColorFor
import com.swarmai.app.core.design.theme.rememberReduceMotion
import kotlin.math.roundToInt

/**
 * Canvas Workspace: nền chấm nhẹ + workflow nodes (đội ngũ Agent) +
 * con trỏ Agent. Con trỏ hiển thị HOÀN TOÀN theo [AgentCursor] từ event thực.
 */
@Composable
fun AgentCanvas(
    cursors: List<AgentCursor>,
    agents: List<Agent>,
    modifier: Modifier = Modifier,
    cursorEffectsEnabled: Boolean = true,
    showNodes: Boolean = true,
) {
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.14f)
    val background = MaterialTheme.colorScheme.surface

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(background)
            .onSizeChanged { canvasSize = it },
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val gap = 30.dp.toPx()
            val dot = 1.dp.toPx()
            var x = 0f
            while (x < size.width) {
                var y = 0f
                while (y < size.height) {
                    drawCircle(color = gridColor, radius = dot, center = Offset(x, y))
                    y += gap
                }
                x += gap
            }
        }
        if (showNodes && agents.isNotEmpty() && canvasSize.width > 0) {
            WorkflowNodesLayer(agents = agents, canvasSize = canvasSize, modifier = Modifier.fillMaxSize())
        }
        val reduceMotion = rememberReduceMotion()
        AnimatedVisibility(
            visible = cursorEffectsEnabled && cursors.isNotEmpty(),
            modifier = Modifier.fillMaxSize(),
            enter = fadeIn(tween(if (reduceMotion) 0 else 220)) +
                scaleIn(initialScale = 0.96f, animationSpec = tween(if (reduceMotion) 0 else 220)),
            exit = fadeOut(tween(if (reduceMotion) 0 else 160)),
        ) {
            AgentCursorLayer(cursors = cursors, canvasSize = canvasSize, modifier = Modifier.fillMaxSize())
        }
    }
}

// ── Workflow nodes ──────────────────────────────────────────────
private val workflowOrder = listOf(
    AgentRole.Planner,
    AgentRole.Researcher,
    AgentRole.Designer,
    AgentRole.Builder,
    AgentRole.Reviewer,
)

private fun NodePositions(): Map<AgentRole, Offset> = mapOf(
    AgentRole.Planner to Offset(0.5f, 0.14f),
    AgentRole.Researcher to Offset(0.22f, 0.44f),
    AgentRole.Designer to Offset(0.78f, 0.44f),
    AgentRole.Builder to Offset(0.26f, 0.78f),
    AgentRole.Reviewer to Offset(0.74f, 0.78f),
)

private val nodeWidthPx = 116f
private val nodeHeightPx = 58f

@Composable
private fun WorkflowNodesLayer(
    agents: List<Agent>,
    canvasSize: IntSize,
    modifier: Modifier = Modifier,
) {
    val positions = NodePositions()
    val idleLine = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)

    Box(modifier) {
        // Đường kết nối trực tiếp (quan hệ công việc) — vẽ phía dưới node.
        Canvas(Modifier.fillMaxSize()) {
            val lineWidth = 2.dp.toPx() * 0.6f
            workflowOrder.zipWithNext().forEach { (from, to) ->
                val start = nodeCenter(positions.getValue(from), canvasSize)
                val end = nodeCenter(positions.getValue(to), canvasSize)
                val toAgent = agents.firstOrNull { it.role == to }
                val active = toAgent != null && toAgent.status != AgentStatus.Idle
                val color = if (active) accentColorFor(to).copy(alpha = 0.7f) else idleLine
                drawLine(color = color, start = start, end = end, strokeWidth = lineWidth)
            }
        }

        agents.forEach { agent ->
            NodeChip(agent = agent, center = positions.getValue(agent.role), canvasSize = canvasSize)
        }
    }
}

private fun nodeCenter(pos: Offset, canvas: IntSize): Offset =
    Offset(pos.x * canvas.width, pos.y * canvas.height)

@Composable
private fun NodeChip(
    agent: Agent,
    center: Offset,
    canvasSize: IntSize,
) {
    val accent = accentColorFor(agent.role)
    val active = agent.status != AgentStatus.Idle
    val border = if (active) accent.copy(alpha = 0.9f) else MaterialTheme.colorScheme.outlineVariant
    val fill = if (active) accent.copy(alpha = 0.08f) else Color.Transparent

    val maxX = (canvasSize.width - nodeWidthPx).coerceAtLeast(0f)
    val maxY = (canvasSize.height - nodeHeightPx).coerceAtLeast(0f)
    val left = (center.x - nodeWidthPx / 2f).coerceIn(0f, maxX)
    val top = (center.y - nodeHeightPx / 2f).coerceIn(0f, maxY)

    Row(
        modifier = Modifier
            .offset { IntOffset(left.roundToInt(), top.roundToInt()) }
            .width(nodeWidthPx.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(fill)
            .then(
                Modifier.border(
                    width = 1.dp,
                    color = border,
                    shape = RoundedCornerShape(12.dp),
                ),
            )
            .padding(horizontal = 8.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AgentMiniAvatar(role = agent.role, active = active)
        SpacerW(6)
        Column {
            Text(
                text = agent.role.displayName,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = agent.status.label,
                style = MaterialTheme.typography.labelSmall,
                color = accent,
                textAlign = TextAlign.Start,
            )
        }
    }
}

@Composable
private fun AgentMiniAvatar(role: AgentRole, active: Boolean) {
    val accent = accentColorFor(role)
    Box(
        modifier = Modifier
            .size(30.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(accent.copy(alpha = if (active) 0.30f else 0.14f)),
        contentAlignment = Alignment.Center,
    ) {
        androidx.compose.material3.Icon(
            imageVector = com.swarmai.app.core.design.components.agentRoleIcon(role),
            contentDescription = role.displayName,
            modifier = Modifier.size(18.dp),
            tint = accent,
        )
    }
}

@Composable
private fun SpacerW(width: Int) {
    androidx.compose.foundation.layout.Spacer(Modifier.width(width.dp))
}

// ── Cursor layer ────────────────────────────────────────────────
@Composable
private fun AgentCursorLayer(
    cursors: List<AgentCursor>,
    canvasSize: IntSize,
    modifier: Modifier = Modifier,
) {
    when {
        canvasSize.width == 0 || canvasSize.height == 0 -> Unit
        else -> Box(modifier) {
            cursors.forEach { cursor ->
                AgentCursorItem(cursor = cursor, canvasSize = canvasSize)
            }
        }
    }
}

@Composable
private fun AgentCursorItem(
    cursor: AgentCursor,
    canvasSize: IntSize,
) {
    val targetX = cursor.x * canvasSize.width
    val targetY = cursor.y * canvasSize.height
    val reduceMotion = rememberReduceMotion()
    val dur = if (reduceMotion) 0 else 480
    val animatedX by animateFloatAsState(
        targetValue = targetX,
        animationSpec = tween(durationMillis = dur),
        label = "cursorX",
    )
    val animatedY by animateFloatAsState(
        targetValue = targetY,
        animationSpec = tween(durationMillis = dur),
        label = "cursorY",
    )
    val accent = accentColorFor(cursor.agentRole)

    Box(
        modifier = Modifier.offset {
            IntOffset(animatedX.roundToInt(), animatedY.roundToInt())
        },
    ) {
        MousePointer(accent = accent, modifier = Modifier.size(24.dp))
        Box(
            modifier = Modifier
                .offset(x = 18.dp, y = (-14).dp)
                .clip(RoundedCornerShape(6.dp))
                .background(accent)
                .padding(horizontal = 7.dp, vertical = 3.dp),
        ) {
            Text(
                text = cursor.agentRole.displayName,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
            )
        }
        if (cursor.label.isNotBlank() && cursor.label != cursor.agentRole.displayName) {
            Box(
                modifier = Modifier
                    .offset(x = 18.dp, y = 8.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.82f))
                    .padding(horizontal = 7.dp, vertical = 3.dp),
            ) {
                Text(
                    text = cursor.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.background,
                )
            }
        }
    }
}

/**
 * Con trỏ chuột — glyph "mouse-pointer" (Feather icons), màu nhấn Agent,
 * viền tương phản, không phóng to quá mức.
 */
@Composable
fun MousePointer(
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val padding = this.size.minDimension * 0.06f
        val scale = (this.size.minDimension - padding * 2f) / 24f
        val origin = Offset(padding, padding)

        val path = Path().apply {
            moveTo(3f, 3f)
            lineTo(10.07f, 19.97f)
            lineTo(12.58f, 12.58f)
            lineTo(19.97f, 10.07f)
            close()
        }

        val outline = Color.White.copy(alpha = 0.92f)
        val shadow = Color.Black.copy(alpha = 0.25f)

        withTransform({
            translate(origin.x, origin.y)
            scale(scale, scale)
        }) {
            drawPath(path, color = shadow, style = Stroke(width = 3.4f))
            drawPath(path, color = outline, style = Stroke(width = 2.2f))
            drawPath(path, color = accent, style = Fill)
            drawLine(color = outline, start = Offset(13f, 13f), end = Offset(18.5f, 18.5f), strokeWidth = 1.6f)
            drawLine(color = accent, start = Offset(13.6f, 13.6f), end = Offset(17.4f, 17.4f), strokeWidth = 0.8f)
        }
    }
}
