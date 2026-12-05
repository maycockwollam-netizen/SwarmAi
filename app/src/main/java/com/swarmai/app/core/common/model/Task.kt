package com.swarmai.app.core.common.model

/** Loại nhiệm vụ mà người dùng có thể tạo. */
enum class TaskType(val label: String) {
    Presentation("Bài thuyết trình"),
    Document("Tài liệu"),
    Image("Hình ảnh"),
    Code("Lập trình"),
    Research("Nghiên cứu"),
}

/** Trạng thái nhiệm vụ. */
enum class TaskStatus(val label: String, val isFinal: Boolean = false) {
    Queued("Chờ xử lý"),
    Running("Đang chạy"),
    Completed("Đã hoàn thành", isFinal = true),
    Failed("Thất bại", isFinal = true),
    Canceled("Đã hủy", isFinal = true),
}

/** Một nhiệm vụ do người dùng tạo, chờ đội ngũ Agent xử lý. */
data class Task(
    val id: String,
    val title: String,
    val type: TaskType,
    val status: TaskStatus,
    val createdAt: Long,
    val updatedAt: Long,
)