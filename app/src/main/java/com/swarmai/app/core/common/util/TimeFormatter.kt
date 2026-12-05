package com.swarmai.app.core.common.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/** Định dạng thời gian tương đối và giờ trong ngày dùng chung. */
object TimeFormatter {

    fun relativeTime(timestamp: Long, now: Long = System.currentTimeMillis()): String {
        val diff = now - timestamp
        if (diff < 60_000L) return "vừa xong"
        val minutes = diff / 60_000L
        if (minutes < 60) return "$minutes phút trước"
        val hours = minutes / 60
        if (hours < 24) return "$hours giờ trước"
        val days = hours / 24
        if (days == 1L) return "hôm qua"
        if (days < 7) return "$days ngày trước"
        return date(timestamp)
    }

    fun date(timestamp: Long): String =
        SimpleDateFormat("d MMM yyyy", Locale.getDefault()).format(Date(timestamp))

    fun clockTime(timestamp: Long): String =
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(timestamp))

    fun dayLabel(timestamp: Long): String =
        SimpleDateFormat("EEEE", Locale.getDefault()).format(Date(timestamp))

    /** Lời chào theo khung giờ trong ngày. */
    fun greeting(now: Long = System.currentTimeMillis()): String {
        val hour = Calendar.getInstance().apply { timeInMillis = now }.get(Calendar.HOUR_OF_DAY)
        return when (hour) {
            in 5..11 -> "Chào buổi sáng"
            in 12..17 -> "Chào buổi chiều"
            else -> "Chào buổi tối"
        }
    }
}