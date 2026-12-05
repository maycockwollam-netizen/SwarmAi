package com.swarmai.app.core.data.repository

import com.swarmai.app.core.common.model.AgentActivityEvent
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

/**
 * Kênh sự kiện hoạt động của Agent.
 *
 * Đây là nguồn sự kiện DUY NHẤT để Workspace hiển thị con trỏ và dòng thời gian.
 * Không được phát sự kiện ngẫu nhiên/trang trí; chỉ phát khi Agent thực sự làm việc.
 * Phase 4 — Agent Runtime sẽ đẩy sự kiện thật (từ backend SSE) vào kênh này.
 */
class AgentEventBus {
    private val _events = MutableSharedFlow<AgentActivityEvent>(extraBufferCapacity = 128)
    val events: SharedFlow<AgentActivityEvent> = _events.asSharedFlow()

    fun emit(event: AgentActivityEvent) {
        _events.tryEmit(event)
    }
}