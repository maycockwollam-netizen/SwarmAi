package com.swarmai.app.assistant

import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.core.content.ContextCompat
import kotlinx.coroutines.flow.StateFlow

/**
 * Điều khiển khởi động / dừng Floating Assistant từ Main App.
 * Cùng runtime: chỉ bật/tắt [FloatingAssistantService]; panel và agent
 * đọc chung [AssistantServiceState] + AppContainer.
 */
object FloatingAssistantController {

    val isRunning: StateFlow<Boolean> = AssistantServiceState.isRunning

    /** Overlay permission đã được cấp trên Android hiện tại? */
    fun canDrawOverlays(context: Context): Boolean =
        Settings.canDrawOverlays(context.applicationContext)

    fun start(context: Context) {
        val appContext = context.applicationContext
        if (!canDrawOverlays(appContext)) return
        AssistantServiceState.setRunning(true)
        ContextCompat.startForegroundService(
            appContext,
            Intent(appContext, FloatingAssistantService::class.java),
        )
    }

    fun stop(context: Context) {
        context.applicationContext.stopService(
            Intent(context.applicationContext, FloatingAssistantService::class.java),
        )
        AssistantServiceState.setRunning(false)
    }
}