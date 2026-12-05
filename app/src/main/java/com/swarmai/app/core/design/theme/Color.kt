package com.swarmai.app.core.design.theme

import androidx.compose.ui.graphics.Color

// ── Bảng màu SWARM AI — Chế độ tối ─────────────────────────────
val DarkBackground = Color(0xFF111318)
val DarkSurface = Color(0xFF1A1D24)
val DarkSurfaceVariant = Color(0xFF222630)
val DarkOnSurface = Color(0xFFF5F5F7)
val DarkOnSurfaceVariant = Color(0xFF969BA8)
val DarkPrimary = Color(0xFFA78BFA)
val DarkOutline = Color(0xFF303440)

// ── Bảng màu SWARM AI — Chế độ sáng ───────────────────────────
val LightBackground = Color(0xFFF7F7F9)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFF0F0F4)
val LightOnSurface = Color(0xFF191A20)
val LightOnSurfaceVariant = Color(0xFF777985)
val LightPrimary = Color(0xFF8060CF)
val LightOutline = Color(0xFFE3E3EA)

// ── Màu con trỏ theo vai trò Agent ────────────────────────────
val PlannerColor = Color(0xFFA78BFA)
val ResearcherColor = Color(0xFF60A5FA)
val DesignerColor = Color(0xFFFB923C)
val BuilderColor = Color(0xFF4ADE80)
val ReviewerColor = Color(0xFFF472B6)

// ── Màu ngữ nghĩa ─────────────────────────────────────────────
val SuccessColor = Color(0xFF4ADE80)
val ErrorColor = Color(0xFFF87171)
val WarningColor = Color(0xFFFBBF24)
val InfoColor = Color(0xFF60A5FA)

/** Trả về màu nhấn của một vai trò Agent. */
fun accentColorFor(role: com.swarmai.app.core.common.model.AgentRole): Color = when (role) {
    com.swarmai.app.core.common.model.AgentRole.Planner -> PlannerColor
    com.swarmai.app.core.common.model.AgentRole.Researcher -> ResearcherColor
    com.swarmai.app.core.common.model.AgentRole.Designer -> DesignerColor
    com.swarmai.app.core.common.model.AgentRole.Builder -> BuilderColor
    com.swarmai.app.core.common.model.AgentRole.Reviewer -> ReviewerColor
}