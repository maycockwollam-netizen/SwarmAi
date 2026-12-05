package com.swarmai.app.core.design.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Logo SWARM AI — một cụm chấm hình tổ ong, tối giản.
 * Vẽ bằng Canvas để tô màu theo theme mà không cần thêm resource.
 */
@Composable
fun SwarmLogo(
    size: Dp = 28.dp,
    color: Color = MaterialTheme.colorScheme.primary,
    modifier: Modifier = Modifier,
) {
    // Tọa độ chuẩn hóa (0..1) của các chấm tạo kiểu "bầy đàn".
    val dots = listOf(
        Offset(0.5f, 0.10f),
        Offset(0.18f, 0.34f),
        Offset(0.82f, 0.34f),
        Offset(0.34f, 0.42f),
        Offset(0.66f, 0.42f),
        Offset(0.5f, 0.58f),
        Offset(0.34f, 0.74f),
        Offset(0.66f, 0.74f),
        Offset(0.5f, 0.90f),
    )
    Canvas(modifier = modifier.size(size)) {
        val logoSize = this.size
        val radius = logoSize.minDimension * 0.055f
        dots.forEachIndexed { index, dot ->
            val alpha = when (index) {
                0 -> 1f
                1, 2 -> 0.9f
                3, 4, 5 -> 0.6f
                else -> 0.9f
            }
            drawCircle(
                color = color.copy(alpha = alpha),
                radius = radius,
                center = Offset(dot.x * logoSize.width, dot.y * logoSize.height),
            )
        }
    }
}