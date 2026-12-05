package com.swarmai.app.feature.workspace

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.swarmai.app.core.common.model.Agent
import com.swarmai.app.core.common.model.AgentActivityEvent
import com.swarmai.app.core.common.model.AgentCursor
import com.swarmai.app.core.common.model.AgentEventType
import com.swarmai.app.core.common.model.AgentRole
import com.swarmai.app.core.common.model.AgentStatus
import com.swarmai.app.core.common.model.Task
import com.swarmai.app.core.common.model.TaskStatus
import com.swarmai.app.core.common.model.TaskType
import com.swarmai.app.core.common.model.TimelineEntry
import com.swarmai.app.core.data.repository.AgentEventBus
import com.swarmai.app.core.data.repository.AgentRepository
import com.swarmai.app.core.data.repository.SettingsRepository
import com.swarmai.app.core.data.repository.TaskRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class WorkspaceMode(val label: String) {
    Canvas("Canvas"),
    Split("Chia đôi"),
    Preview("Preview"),
}

data class WorkspaceUiState(
    val mode: WorkspaceMode = WorkspaceMode.Canvas,
    val activeTask: Task? = null,
    val cursors: List<AgentCursor> = emptyList(),
    val timeline: List<TimelineEntry> = emptyList(),
    val agents: List<Agent> = emptyList(),
    val cursorEffectsEnabled: Boolean = true,
    val previewRunning: Boolean = false,
)

/**
 * Workspace hiển thị hoạt động CHỈ theo sự kiện thực đến từ [AgentEventBus].
 * - Không nhiệm vụ → không con trỏ, không chuyển động.
 * - Nhiệm vụ hoàn thành → xóa toàn bộ con trỏ.
 *
 * [startPreview] phát một kịch bản sự kiện qua cùng kênh [AgentEventBus]
 * (được dán nhãn rõ "mô phỏng giao diện") để kiểm tra bộ render đa con trỏ
 * trước khi Agent Runtime thật xuất hiện ở Phase 4.
 */
class WorkspaceViewModel(
    private val taskRepository: TaskRepository,
    private val agentRepository: AgentRepository,
    private val eventBus: AgentEventBus,
    settingsRepository: SettingsRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(WorkspaceUiState())
    val uiState: StateFlow<WorkspaceUiState> = _uiState.asStateFlow()

    private var previewJob: Job? = null

    init {
        viewModelScope.launch {
            taskRepository.tasks.collect { tasks ->
                _uiState.update {
                    val active = tasks.firstOrNull { task -> !task.status.isFinal } ?: tasks.firstOrNull()
                    // Khi không còn nhiệm vụ đang chạy, đảm bảo không còn con trỏ.
                    it.copy(activeTask = active, cursors = if (active == null) emptyList() else it.cursors)
                }
            }
        }
        viewModelScope.launch {
            agentRepository.agents.collect { agents ->
                _uiState.update { it.copy(agents = agents) }
            }
        }
        viewModelScope.launch {
            settingsRepository.cursorEffects.collect { enabled ->
                _uiState.update { it.copy(cursorEffectsEnabled = enabled) }
            }
        }
        _uiState.update {
            it.copy(mode = if (settingsRepository.preferSplitView.value) WorkspaceMode.Split else WorkspaceMode.Canvas)
        }
        viewModelScope.launch {
            eventBus.events.collect { event -> handleEvent(event) }
        }
    }

    fun setMode(mode: WorkspaceMode) {
        _uiState.update { it.copy(mode = mode) }
    }

    /** Chọn chế độ hiển thị. Preview tự khởi động bản mô phỏng UI nếu chưa có nhiệm vụ thật. */
    fun selectMode(mode: WorkspaceMode) {
        if (mode == WorkspaceMode.Preview &&
            _uiState.value.activeTask == null &&
            !_uiState.value.previewRunning
        ) {
            startPreview()
        }
        setMode(mode)
    }

    /** Chạy kịch bản mô phỏng UI (được dán nhãn rõ ràng, không phải hoạt động thật). */
    fun startPreview() {
        if (_uiState.value.previewRunning) return
        previewJob?.cancel()
        _uiState.update { it.copy(previewRunning = true) }
        previewJob = viewModelScope.launch {
            val previewTask = Task(
                id = "preview",
                title = "Xem trước giao diện Workspace",
                type = TaskType.Presentation,
                status = TaskStatus.Queued,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis(),
            )
            _uiState.update { it.copy(activeTask = previewTask) }
            emitEvent(AgentEventType.TaskCreated, null, "Nhiệm vụ được tạo (mô phỏng)", null, null)
            delay(700)

            emitEvent(
                AgentEventType.PlanningStarted,
                AgentRole.Planner, "Planner đang lập kế hoạch",
                posX = 0.18f, posY = 0.22f,
            )
            delay(500)

            emitEvent(
                AgentEventType.AgentAssigned,
                AgentRole.Researcher, "Researcher thu thập tài liệu",
                posX = 0.42f, posY = 0.30f,
            )
            delay(700)
            emitEvent(
                AgentEventType.AgentAssigned,
                AgentRole.Researcher, "Đang tổng hợp thông tin",
                posX = 0.60f, posY = 0.38f,
            )
            delay(700)
            emitEvent(
                AgentEventType.ResearchCompleted,
                AgentRole.Researcher, "Hoàn thành nghiên cứu",
                posX = 0.52f, posY = 0.24f,
            )
            delay(400)

            emitEvent(
                AgentEventType.AgentAssigned,
                AgentRole.Designer, "Designer phác thảo bố cục",
                posX = 0.78f, posY = 0.55f,
            )
            delay(600)

            emitEvent(
                AgentEventType.AgentAssigned,
                AgentRole.Builder, "Builder đang tạo tệp",
                posX = 0.30f, posY = 0.68f,
            )
            delay(800)
            emitEvent(
                AgentEventType.ArtifactStarted,
                AgentRole.Builder, "Đang dựng tệp thuyết trình",
                posX = 0.44f, posY = 0.72f,
            )
            delay(600)

            emitEvent(
                AgentEventType.AgentAssigned,
                AgentRole.Reviewer, "Reviewer kiểm tra kết quả",
                posX = 0.70f, posY = 0.80f,
            )
            delay(600)
            emitEvent(
                AgentEventType.ReviewCompleted,
                AgentRole.Reviewer, "Hoàn thành kiểm tra",
                posX = 0.62f, posY = 0.64f,
            )
            delay(500)

            taskRepository.updateStatus(previewTask.id, TaskStatus.Completed)
            emitEvent(AgentEventType.TaskCompleted, null, "Nhiệm vụ hoàn thành (mô phỏng)", null, null)
            resetAgentsToIdle()
            delay(900)
            _uiState.update { it.copy(previewRunning = false, activeTask = null) }
        }
    }

    /** Hủy nhiệm vụ thật đang chạy (không áp dụng cho bản mô phỏng). */
    fun cancelActiveTask() {
        val task = _uiState.value.activeTask ?: return
        if (task.id == "preview") {
            stopPreview()
            return
        }
        taskRepository.updateStatus(task.id, TaskStatus.Canceled)
        resetAgentsToIdle()
        _uiState.update { it.copy(cursors = emptyList(), activeTask = null) }
    }

    fun stopPreview() {
        previewJob?.cancel()
        previewJob = null
        resetAgentsToIdle()
        _uiState.update {
            it.copy(
                previewRunning = false,
                activeTask = null,
                cursors = emptyList(),
                timeline = it.timeline + TimelineEntry(
                    id = "stop-${System.currentTimeMillis()}",
                    message = "Đã dừng bản xem trước",
                ),
            )
        }
    }

    /** Phát một sự kiện vào bus — đường dẫn y hệt sự kiện thật từ backend. */
    private fun emitEvent(
        type: AgentEventType,
        role: AgentRole?,
        label: String?,
        posX: Float?,
        posY: Float?,
    ) {
        eventBus.emit(
            AgentActivityEvent(
                taskId = _uiState.value.activeTask?.id ?: "preview",
                type = type,
                agentRole = role,
                label = label,
                posX = posX,
                posY = posY,
            ),
        )
    }

    /** Xử lý sự kiện từ bus: cập nhật timeline, con trỏ, trạng thái Agent. */
    private fun handleEvent(event: AgentActivityEvent) {
        when (event.type) {
            AgentEventType.TaskCompleted,
            AgentEventType.TaskFailed,
            -> {
                _uiState.update { state ->
                    state.copy(
                        cursors = emptyList(),
                        timeline = (state.timeline + timelineEntry(event)).takeLast(60),
                    )
                }
            }

            else -> {
                _uiState.update { state ->
                    val cursors = applyCursor(state, event)
                    state.copy(
                        cursors = cursors,
                        timeline = (state.timeline + timelineEntry(event)).takeLast(60),
                    )
                }
                updateAgentStatusFor(event)
                if (event.type == AgentEventType.TaskCreated) {
                    taskRepository.updateStatus(event.taskId, TaskStatus.Running)
                }
            }
        }
    }

    private fun applyCursor(state: WorkspaceUiState, event: AgentActivityEvent): List<AgentCursor> {
        val role = event.agentRole ?: return state.cursors
        val x = event.posX ?: return state.cursors
        val y = event.posY ?: return state.cursors
        // Cursor chỉ hiện khi người dùng bật hiệu ứng và nhiệm vụ đang chạy.
        if (!state.cursorEffectsEnabled || state.activeTask == null) return state.cursors
        val withoutRole = state.cursors.filterNot { it.agentRole == role }
        return withoutRole + AgentCursor(
            agentRole = role,
            x = x.coerceIn(0f, 1f),
            y = y.coerceIn(0f, 1f),
            label = event.label ?: event.type.label,
        )
    }

    private fun timelineEntry(event: AgentActivityEvent): TimelineEntry {
        val prefix = event.agentRole?.let { "[${it.displayName}] " }.orEmpty()
        val message = prefix + (event.label ?: event.type.label)
        return TimelineEntry(
            id = "${event.timestamp}-${System.nanoTime()}-${event.type.name}",
            message = message,
            agentRole = event.agentRole,
            timestamp = event.timestamp,
        )
    }

    private fun updateAgentStatusFor(event: AgentActivityEvent) {
        when (event.type) {
            AgentEventType.PlanningStarted -> event.agentRole?.let {
                agentRepository.setStatus(it.id, AgentStatus.Planning)
            }

            AgentEventType.AgentAssigned,
            AgentEventType.ArtifactStarted,
            -> event.agentRole?.let { agentRepository.setStatus(it.id, AgentStatus.Working) }

            AgentEventType.ResearchCompleted,
            AgentEventType.ReviewCompleted,
            -> event.agentRole?.let { agentRepository.setStatus(it.id, AgentStatus.Completed) }

            else -> Unit
        }
    }

    private fun resetAgentsToIdle() {
        AgentRole.entries.forEach { role -> agentRepository.setStatus(role.id, AgentStatus.Idle) }
    }
}