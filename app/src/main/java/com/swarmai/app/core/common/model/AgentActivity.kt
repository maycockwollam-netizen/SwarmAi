package com.swarmai.app.core.common.model

/**
 * Các sự kiện có ý nghĩa trong vòng đời một nhiệm vụ.
 * Workspace dùng những sự kiện này để hiển thị con trỏ Agent và dòng thời gian.
 */
enum class AgentEventType(val label: String) {
    TaskCreated("Nhiệm vụ được tạo"),
    PlanningStarted("Bắt đầu lập kế hoạch"),
    AgentAssigned("Agent được phân công"),
    ResearchCompleted("Hoàn thành nghiên cứu"),
    ArtifactStarted("Bắt đầu tạo sản phẩm"),
    ReviewCompleted("Hoàn thành kiểm tra"),
    TaskCompleted("Nhiệm vụ hoàn thành"),
    TaskFailed("Nhiệm vụ thất bại"),
}

/**
 * Sự kiện hoạt động của Agent — nguồn duy nhất để hiển thị con trỏ.
 * Position là tọa độ chuẩn hóa (0..1) theo chiều rộng/cao của canvas.
 */
data class AgentActivityEvent(
    val taskId: String,
    val type: AgentEventType,
    val agentRole: AgentRole? = null,
    val label: String? = null,
    val posX: Float? = null,
    val posY: Float? = null,
    val timestamp: Long = System.currentTimeMillis(),
)

/** Trạng thái con trỏ của một Agent trên canvas. */
data class AgentCursor(
    val agentRole: AgentRole,
    val x: Float,
    val y: Float,
    val label: String,
    val lastUpdated: Long = System.currentTimeMillis(),
)

/** Một dòng sự kiện trong dòng thời gian hoạt động. */
data class TimelineEntry(
    val id: String,
    val message: String,
    val agentRole: AgentRole? = null,
    val timestamp: Long = System.currentTimeMillis(),
)