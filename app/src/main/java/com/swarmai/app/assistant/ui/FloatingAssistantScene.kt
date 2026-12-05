package com.swarmai.app.assistant.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.swarmai.app.core.common.AppContainer
import com.swarmai.app.core.design.components.SwarmLogo
import kotlin.math.roundToInt

/** Cầu nối giữa Compose overlay và WindowManager trong service. */
interface FloatingAssistantSceneHost {
    fun move(xPx: Int, yPx: Int)
    fun currentPosition(): Pair<Int, Int>
    fun onContentSize(widthPx: Int, heightPx: Int)
    fun setFocusable(focusable: Boolean)
    fun snapToNearestEdge()
}

/**
 * Giao diện Floating Assistant: bong bóng (kéo thả, bám cạnh, nhấn mở)
 * và panel mở rộng. Trạng thái Agent đọc từ [AppContainer] — chia sẻ với
 * Main App, không có runtime giả.
 */
@Composable
fun FloatingAssistantScene(
    host: FloatingAssistantSceneHost,
    container: AppContainer,
) {
    var expanded by remember { mutableStateOf(false) }
    val tasks by container.taskRepository.tasks.collectAsStateWithLifecycle()
    val working = tasks.any { !it.status.isFinal }
    val density = LocalDensity.current.density

    Box(
        Modifier.onGloballyPositioned { host.onContentSize(it.size.width, it.size.height) },
    ) {
        if (expanded) {
            AssistantPanel(
                container = container,
                onCollapse = {
                    expanded = false
                    host.setFocusable(false)
                },
            )
        } else {
            FloatingBubble(
                working = working,
                density = density,
                dragAndTapHandler = { tap ->
                    if (tap) {
                        expanded = true
                        host.setFocusable(true)
                    } else {
                        host.snapToNearestEdge()
                    }
                },
                host = host,
            )
        }
    }
}

/**
 * Bong bóng nhỏ gọn — một gesture handler phân biệt tap (mở panel)
 * và drag (di chuyển), tránh xung đột pointerInput.
 */
@Composable
private fun FloatingBubble(
    working: Boolean,
    density: Float,
    dragAndTapHandler: (tap: Boolean) -> Unit,
    host: FloatingAssistantSceneHost,
) {
    val bubbleSize = 58.dp
    val dotColor = if (working) MaterialTheme.colorScheme.primary else Color.Transparent

    Box(
        modifier = Modifier
            .padding(8.dp)
            .size(bubbleSize)
            .background(MaterialTheme.colorScheme.surface, CircleShape)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown()
                    var base = host.currentPosition()
                    var total = Offset.Zero
                    var dragged = false
                    drag(down.id) { change ->
                        change.consume()
                        val delta = change.position - change.previousPosition
                        total += delta
                        if (total.getDistance() > viewConfiguration.touchSlop) dragged = true
                        if (dragged) {
                            host.move(
                                base.first + total.x.roundToInt(),
                                base.second + total.y.roundToInt(),
                            )
                        }
                    }
                    if (dragged) {
                        host.snapToNearestEdge()
                        dragAndTapHandler(false)
                    } else {
                        dragAndTapHandler(true)
                    }
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        SwarmLogo(size = 30.dp)
        // Chấm trạng thái thật (task đang chạy) — không phải hiệu ứng giả.
        Box(
            Modifier
                .align(Alignment.TopEnd)
                .offset(x = (6 * density).dp, y = (-2 * density).dp)
                .size(14.dp)
                .background(MaterialTheme.colorScheme.background, CircleShape)
                .border(2.dp, MaterialTheme.colorScheme.surface, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                Modifier
                    .size(8.dp)
                    .background(dotColor, CircleShape),
            )
        }
    }
}
