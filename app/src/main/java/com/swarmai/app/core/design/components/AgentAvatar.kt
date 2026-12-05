package com.swarmai.app.core.design.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.swarmai.app.core.common.model.AgentRole
import com.swarmai.app.core.design.theme.accentColorFor

/** Avatar tối giản của Agent — vòng tròn màu nhấn kèm ký hiệu vai trò. */
@Composable
fun AgentAvatar(
    role: AgentRole,
    size: Dp = 40.dp,
    modifier: Modifier = Modifier,
    alpha: Float = 0.14f,
) {
    val accent = accentColorFor(role)
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(accent.copy(alpha = alpha)),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = role.glyph,
            style = MaterialTheme.typography.labelMedium,
            color = accent.copy(alpha = alpha + 0.6f),
        )
    }
}

/** Viền viền nhỏ theo trạng thái, đặt ở góc avatar. */
@Composable
fun AgentStatusDot(
    color: Color,
    size: Dp = 10.dp,
    borderColor: Color = MaterialTheme.colorScheme.background,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(borderColor)
            .padding(2.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(color),
        )
    }
}