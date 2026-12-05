package com.swarmai.app.assistant

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.util.Log
import androidx.core.content.ContextCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

private const val TAG = "SwarmAssistant"

/** Hành động quyết định khi người dùng tương tác nút assistant. */
enum class AssistantAction { OpenOverlaySettings, Start, Stop }

/**
 * Logic thuần — không phụ thuộc Android, dễ kiểm thử.
 * Dựa trên trạng thái THỰC của hệ thống (không dùng trạng thái cache).
 */
fun decideAssistantAction(overlayGranted: Boolean, isRunning: Boolean): AssistantAction = when {
    !overlayGranted -> AssistantAction.OpenOverlaySettings
    isRunning -> AssistantAction.Stop
    else -> AssistantAction.Start
}

/**
 * Quyền Notification (Android 13+) tách biệt với quyền Overlay.
 * Chỉ cần xin thông báo khi API >= 33 và chưa được cấp.
 */
fun shouldRequestNotificationPermission(apiLevel: Int, notifGranted: Boolean): Boolean =
    apiLevel >= Build.VERSION_CODES.TIRAMISU && !notifGranted

/**
 * Điều khiển khởi động / dừng Floating Assistant từ Main App.
 *
 * - Không "giả lập" trạng thái service: trạng thái running do service báo
 *   qua [AssistantServiceState]; controller chỉ ghi error khi khởi động thất bại.
 * - Mỗi lần gọi đều kiểm tra quyền Overlay THỰC tế (không cache).
 */
object FloatingAssistantController {

    val isRunning: StateFlow<Boolean> = AssistantServiceState.isRunning
    val state: StateFlow<AssistantState> = AssistantServiceState.state

    fun clearLastError() {
        AssistantServiceState.clearError()
    }

    fun canDrawOverlays(context: Context): Boolean =
        Settings.canDrawOverlays(context.applicationContext)

    fun canPostNotifications(context: Context): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context.applicationContext,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }

    /**
     * Mở đúng trang cài đặt quyền hiển thị trên ứng dụng khác của ứng dụng này.
     * Dou và bọc ngoại lệ để không tạo vòng lặp / crash.
     */
    fun openOverlaySettings(context: Context) {
        val appContext = context.applicationContext
        Log.d(TAG, "OVERLAY_PERMISSION_MISSING -> open settings")
        runCatching {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:${appContext.packageName}"),
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            appContext.startActivity(intent)
        }.onFailure { e ->
            Log.e(TAG, "OPEN_OVERLAY_SETTINGS_FAILED -> ${e.message}")
            AssistantServiceState.setError("Không thể mở cài đặt quyền hiển thị nổi.")
        }
    }

    /**
     * Khởi động FloatingAssistantService. Trả về false nếu thiếu quyền hoặc
     * service không khởi động được; lưu lỗi vào [lastError] để UI hiển thị.
     */
    fun start(context: Context): Boolean {
        val appContext = context.applicationContext
        Log.d(TAG, "SERVICE_START_REQUESTED")
        if (!canDrawOverlays(appContext)) {
            Log.e(TAG, "SERVICE_START_FAILED -> overlay permission missing")
            AssistantServiceState.setError("Chưa có quyền hiển thị trên ứng dụng khác.")
            AssistantServiceState.update(AssistantState.ERROR)
            return false
        }
        Log.d(TAG, "OVERLAY_PERMISSION_CHECKED (granted) — starting service (api=${Build.VERSION.SDK_INT})")
        return try {
            ContextCompat.startForegroundService(
                appContext,
                Intent(appContext, FloatingAssistantService::class.java),
            )
            true
        } catch (e: Exception) {
            Log.e(TAG, "SERVICE_START_FAILED -> ${e.message}", e)
            AssistantServiceState.setError("Không thể khởi động Floating Assistant: ${e.message}")
            AssistantServiceState.update(AssistantState.ERROR)
            false
        }
    }

    fun stop(context: Context) {
        Log.d(TAG, "STOP_REQUESTED")
        AssistantServiceState.update(AssistantState.STOPPING)
        context.applicationContext.stopService(
            Intent(context.applicationContext, FloatingAssistantService::class.java),
        )
        // Service onDestroy sẽ đưa về STOPPED sau khi clean overlay.
    }
}
