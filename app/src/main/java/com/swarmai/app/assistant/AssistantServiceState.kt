package com.swarmai.app.assistant

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Trạng thái vòng đời của Floating Assistant (không phải Boolean giả). */
enum class AssistantState {
    STOPPED,
    STARTING,
    RUNNING,
    STOPPING,
    ERROR,
}

/**
 * Trạng thái singleton dùng chung giữa Main App và FloatingAssistantService.
 *
 * CHỈ chuyển sang RUNNING khi Service đã startForeground VÀ overlay đã được
 * WindowManager.addView thành công. Nếu khởi tạo lỗi → ERROR kèm thông báo.
 */
object AssistantServiceState {
    private val _state = MutableStateFlow(AssistantState.STOPPED)
    val state: StateFlow<AssistantState> = _state.asStateFlow()

    private val _isRunning = MutableStateFlow(false)
    val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

    private val _lastError = MutableStateFlow<String?>(null)
    val lastError: StateFlow<String?> = _lastError.asStateFlow()

    fun update(newState: AssistantState) {
        _state.value = newState
        _isRunning.value = when (newState) {
            AssistantState.RUNNING,
            AssistantState.STARTING,
            AssistantState.STOPPING,
            -> true

            AssistantState.STOPPED,
            AssistantState.ERROR,
            -> false
        }
    }

    fun setError(message: String) {
        _lastError.value = message
    }

    fun clearError() {
        _lastError.value = null
    }
}
