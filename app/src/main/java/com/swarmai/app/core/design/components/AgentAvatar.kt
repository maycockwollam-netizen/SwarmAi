package com.swarmai.app.core.design.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.swarmai.app.core.common.model.AgentRole
import com.swarmai.app.core.design.theme.accentColorFor

/** Avatar của Agent — bo nhẹ, mang biểu tượng vai trò riêng, không phải chữ cái. */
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
            .clip(RoundedCornerShape(size / 3.2f))
            .background(accent.copy(alpha = alpha)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = agentRoleIcon(role),
            contentDescription = role.displayName,
            modifier = Modifier.size(size * 0.52f),
            tint = accent,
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