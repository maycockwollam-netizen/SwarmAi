package com.swarmai.app.assistant

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Trạng thái tiến trình của Floating Assistant — singleton dùng chung
 * giữa Main App và Overlay Service (cùng tiến trình) để không có
 * hai runtime/trạng thái độc lập.
 */
object AssistantServiceState {
    private val _isRunning = MutableStateFlow(false)
    val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

    fun setRunning(running: Boolean) {
        _isRunning.value = running
    }
}