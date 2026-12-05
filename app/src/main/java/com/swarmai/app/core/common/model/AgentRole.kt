package com.swarmai.app.core.common.model

/**
 * Vai trò của một Agent trong đội ngũ SWARM AI.
 * Mỗi vai trò có màu con trỏ riêng, hiển thị trong Workspace khi Agent đang hoạt động.
 */
enum class AgentRole(
    val id: String,
    val displayName: String,
    val description: String,
    val accentArgb: Long,
    val glyph: String,
) {
    Planner(
        id = "planner",
        displayName = "Planner",
        description = "Phân tích yêu cầu và lập kế hoạch thực hiện.",
        accentArgb = 0xFFA78BFA,
        glyph = "Pl",
    ),
    Researcher(
        id = "researcher",
        displayName = "Researcher",
        description = "Thu thập và sắp xếp thông tin.",
        accentArgb = 0xFF60A5FA,
        glyph = "Rs",
    ),
    Designer(
        id = "designer",
        displayName = "Designer",
        description = "Phụ trách thiết kế hình ảnh và sáng tạo.",
        accentArgb = 0xFFFB923C,
        glyph = "Ds",
    ),
    Builder(
        id = "builder",
        displayName = "Builder",
        description = "Xây dựng sản phẩm và tạo tệp đầu ra.",
        accentArgb = 0xFF4ADE80,
        glyph = "Bd",
    ),
    Reviewer(
        id = "reviewer",
        displayName = "Reviewer",
        description = "Kiểm tra kết quả và phát hiện lỗi.",
        accentArgb = 0xFFF472B6,
        glyph = "Rv",
    ),
}