package com.swarmai.app.core.common.model

/** Một Agent trong đội ngũ SWARM AI. */
data class Agent(
    val id: String,
    val role: AgentRole,
    val model: String = DEFAULT_MODEL_LABEL,
    val status: AgentStatus = AgentStatus.Idle,
    val enabled: Boolean = true,
    val currentTask: String? = null,
) {
    companion object {
        /** Nhãn hiển thị khi chưa kết nối nhà cung cấp AI nào. */
        const val DEFAULT_MODEL_LABEL = "Tự động"
    }
}