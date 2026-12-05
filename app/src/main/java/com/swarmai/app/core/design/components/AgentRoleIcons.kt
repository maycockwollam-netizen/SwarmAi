package com.swarmai.app.core.design.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Route
import androidx.compose.material.icons.outlined.Search
import androidx.compose.ui.graphics.vector.ImageVector
import com.swarmai.app.core.common.model.AgentRole

/**
 * Mỗi vai trò Agent có một biểu tượng riêng — tránh avatar "chữ cái đơn điệu",
 * tạo nhận diện thị giác riêng cho từng Agent.
 */
fun agentRoleIcon(role: AgentRole): ImageVector = when (role) {
    AgentRole.Planner -> Icons.Outlined.Route
    AgentRole.Researcher -> Icons.Outlined.Search
    AgentRole.Designer -> Icons.Outlined.Palette
    AgentRole.Builder -> Icons.Outlined.Build
    AgentRole.Reviewer -> Icons.Outlined.CheckCircle
}