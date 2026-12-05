package com.swarmai.app.feature.home

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.swarmai.app.core.common.model.AgentActivityEvent
import com.swarmai.app.core.common.model.AgentEventType
import com.swarmai.app.core.common.model.Task
import com.swarmai.app.core.common.model.TaskType
import com.swarmai.app.core.common.model.AiProvider
import com.swarmai.app.core.common.util.TimeFormatter
import com.swarmai.app.core.data.repository.AgentEventBus
import com.swarmai.app.core.data.repository.ProviderRepository
import com.swarmai.app.core.data.repository.TaskRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HomeViewModel(
    private val taskRepository: TaskRepository,
    private val eventBus: AgentEventBus,
    providerRepository: ProviderRepository,
) : ViewModel() {

    val tasks: StateFlow<List<Task>> = taskRepository.tasks

    /** Có ít nhất một nhà cung cấp AI đã cấu hình đủ (có API key) hay không. */
    val hasProviderConfigured: StateFlow<Boolean> = providerRepository.providers
        .map { providers -> providers.any(AiProvider::isConfigured) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val greetingText: String get() = TimeFormatter.greeting()

    var prompt by mutableStateOf("")
        private set

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    fun onPromptChange(value: String) {
        prompt = value
    }

    /** Gửi yêu cầu: tạo nhiệm vụ trong kho và phát sự kiện để Workspace nhận. */
    fun submitPrompt(type: TaskType? = null) {
        val text = prompt.trim()
        if (text.isEmpty()) return
        createTask(title = text, type = type ?: inferType(text))
    }

    /** Thao tác nhanh: tạo nhiệm vụ với tiêu đề gợi ý theo loại. */
    fun quickAction(type: TaskType) {
        val placeholder = when (type) {
            TaskType.Presentation -> "Tạo bài thuyết trình mới"
            TaskType.Document -> "Soạn tài liệu mới"
            TaskType.Image -> "Tạo hình ảnh mới"
            TaskType.Code -> "Lập trình ứng dụng mới"
            TaskType.Research -> "Nghiên cứu chủ đề mới"
        }
        createTask(title = placeholder, type = type)
        prompt = ""
    }

    private fun createTask(title: String, type: TaskType) {
        val task = taskRepository.createTask(title, type)
        eventBus.emit(
            AgentActivityEvent(
                taskId = task.id,
                type = AgentEventType.TaskCreated,
                label = "Nhiệm vụ được tạo: ${task.title}",
            ),
        )
        viewModelScope.launch {
            _messages.emit(
                "Đã tạo nhiệm vụ và xếp vào hàng chờ. " +
                    "Việc xử lý bởi đội ngũ Agent cần kết nối AI (Phase 4).",
            )
        }
        prompt = ""
    }

    companion object {
        /** Suy luận loại nhiệm vụ từ ngôn ngữ tự nhiên của yêu cầu. */
        fun inferType(query: String): TaskType {
            val text = query.lowercase()
            return when {
                listOf("chiếu", "slide", "thuyết trình", "presentation", "pitch", "pitchdeck")
                    .any { text.contains(it) } -> TaskType.Presentation

                listOf("hình", "ảnh", "image", "logo", "minh họa", "vẽ", "poster", "banner")
                    .any { text.contains(it) } -> TaskType.Image

                listOf("code", "lập trình", "script", "hàm", "chương trình", "app", "api", "bug")
                    .any { text.contains(it) } -> TaskType.Code

                listOf("nghiên cứu", "research", "tổng hợp", "tìm hiểu", "khảo sát", "thống kê")
                    .any { text.contains(it) } -> TaskType.Research

                listOf("tài liệu", "doc", "word", "báo cáo", "soạn", "kế hoạch", "dự thảo")
                    .any { text.contains(it) } -> TaskType.Document

                else -> TaskType.Document
            }
        }
    }
}