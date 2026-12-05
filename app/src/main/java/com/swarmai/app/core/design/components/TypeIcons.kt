package com.swarmai.app.core.design.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Slideshow
import androidx.compose.material.icons.outlined.TravelExplore
import androidx.compose.ui.graphics.vector.ImageVector
import com.swarmai.app.core.common.model.TaskType

/** Icon đại diện cho từng loại nhiệm vụ — dùng nhất quán trong toàn app. */
fun taskTypeIcon(type: TaskType): ImageVector = when (type) {
    TaskType.Presentation -> Icons.Outlined.Slideshow
    TaskType.Document -> Icons.Outlined.Description
    TaskType.Image -> Icons.Outlined.Image
    TaskType.Code -> Icons.Outlined.Code
    TaskType.Research -> Icons.Outlined.TravelExplore
}

/** Nhãn mô tả ngắn cho thao tác nhanh trên Home. */
fun taskTypeShortLabel(type: TaskType): String = when (type) {
    TaskType.Presentation -> "Tạo bài thuyết trình"
    TaskType.Document -> "Soạn tài liệu"
    TaskType.Image -> "Tạo hình ảnh"
    TaskType.Code -> "Lập trình"
    TaskType.Research -> "Nghiên cứu"
}