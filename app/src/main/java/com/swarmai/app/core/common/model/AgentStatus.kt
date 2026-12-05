package com.swarmai.app.core.common.model

/** Trạng thái hoạt động của một Agent. */
enum class AgentStatus(val label: String) {
    Idle("Đang chờ"),
    Planning("Đang lập kế hoạch"),
    Working("Đang làm việc"),
    Waiting("Đang chờ"),
    Completed("Đã hoàn thành"),
    Failed("Thất bại"),
}