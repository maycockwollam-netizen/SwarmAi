package com.swarmai.app.feature.workspace.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.swarmai.app.core.common.model.AgentCursor
import com.swarmai.app.core.design.theme.accentColorFor
import kotlin.math.roundToInt

/**
 * Canvas Workspace: nền chấm nhẹ + các con trỏ Agent.
 * Con trỏ được hiển thị HOÀN TOÀN theo [AgentCursor] đến từ event thực.
 */
@Composable
fun AgentCanvas(
    cursors: List<AgentCursor>,
    modifier: Modifier = Modifier,
    cursorEffectsEnabled: Boolean = true,
) {
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.16f)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface)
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
        if (cursorEffectsEnabled && cursors.isNotEmpty()) {
            AgentCursorLayer(cursors = cursors, canvasSize = canvasSize, modifier = Modifier.fillMaxSize())
        }
    }
}

/** Vẽ một lớp con trỏ; chỉ render khi có dữ liệu cursor thực. */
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
    val animatedX by animateFloatAsState(
        targetValue = targetX,
        animationSpec = tween(durationMillis = 480),
        label = "cursorX",
    )
    val animatedY by animateFloatAsState(
        targetValue = targetY,
        animationSpec = tween(durationMillis = 480),
        label = "cursorY",
    )
    val accent = accentColorFor(cursor.agentRole)

    Box(
        modifier = Modifier.offset {
            IntOffset(animatedX.roundToInt(), animatedY.roundToInt())
        },
    ) {
        MousePointer(accent = accent, modifier = Modifier.size(24.dp))
        // Nhãn tên Agent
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
        // Nhãn hoạt động ngắn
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
 * Con trỏ chuột — vẽ bằng Path theo glyph "mouse-pointer" (Feather icons),
 * đổ màu nhấn của Agent với viền tương phản.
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

        val outline = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.92f)
        val shadow = androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.25f)

        withTransform({
            translate(origin.x, origin.y)
            scale(scale, scale)
        }) {
            // Bóng đổ nhẹ
            drawPath(path, color = shadow, style = Stroke(width = 3.4f))
            // Viền trắng
            drawPath(path, color = outline, style = Stroke(width = 2.2f))
            // Thân con trỏ
            drawPath(path, color = accent, style = Fill)
            // Đường chéo tạo phong cách
            drawLine(
                color = outline,
                start = Offset(13f, 13f),
                end = Offset(18.5f, 18.5f),
                strokeWidth = 1.6f,
            )
            drawLine(
                color = accent,
                start = Offset(13.6f, 13.6f),
                end = Offset(17.4f, 17.4f),
                strokeWidth = 0.8f,
            )
        }
    }
}