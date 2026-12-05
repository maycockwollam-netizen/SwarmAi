package com.swarmai.app.core.design.theme

import androidx.compose.ui.graphics.Color
import com.swarmai.app.core.common.model.AgentRole

// Bảng màu SWARM AI · Chế độ tối (charcoal phân cấp rõ)
val DarkBackground = Color(0xFF0E1013)          // nền chính, gần đen
val DarkSurface = Color(0xFF16181D)             // bề mặt cơ bản
val DarkSurfaceElevated = Color(0xFF1C1F26)     // bề mặt nổi (inputs, elevated)
val DarkSurfaceVariant = Color(0xFF20242C)      // bề mặt phụ (chips, tags)
val DarkOnSurface = Color(0xFFE9EBEE)           // chữ chính, trắng dịu
val DarkOnSurfaceVariant = Color(0xFF9AA0AC)    // chữ phụ, xám trung tính
val DarkPrimary = Color(0xFFA78BFA)             // accent lavender
val DarkOutline = Color(0xFF2B2F38)             // viền
val DarkOutlineSubtle = Color(0xFF23262E)       // viền nhạt

// Bảng màu SWARM AI · Chế độ sáng
val LightBackground = Color(0xFFF5F6F8)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceElevated = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFECEEF2)
val LightOnSurface = Color(0xFF1B1C1F)
val LightOnSurfaceVariant = Color(0xFF767A86)
val LightPrimary = Color(0xFF6E55C6)
val LightOutline = Color(0xFFE1E3E9)
val LightOutlineSubtle = Color(0xFFE9EBF0)

// Màu trạng thái (gam dịu, đọc tốt cả 2 theme)
val SuccessColor = Color(0xFF3FCF8E)
val WarningColor = Color(0xFFE6A23C)
val ErrorColor = Color(0xFFEE6A60)
val InfoColor = Color(0xFF5B9DF6)

// Màu nhận diện Agent (cursor, avatar, node)
val PlannerColor = Color(0xFFA78BFA)
val ResearcherColor = Color(0xFF5B9DF6)
val DesignerColor = Color(0xFFF09B54)
val BuilderColor = Color(0xFF3FCF8E)
val ReviewerColor = Color(0xFFEF7FB2)

/** Màu nhấn của một vai trò Agent. */
fun accentColorFor(role: AgentRole): Color = when (role) {
    AgentRole.Planner -> PlannerColor
    AgentRole.Researcher -> ResearcherColor
    AgentRole.Designer -> DesignerColor
    AgentRole.Builder -> BuilderColor
    AgentRole.Reviewer -> ReviewerColor
}
