package com.swarmai.app.core.data.repository

import com.swarmai.app.core.common.model.Task
import com.swarmai.app.core.common.model.TaskStatus
import com.swarmai.app.core.common.model.TaskType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

interface TaskRepository {
    val tasks: StateFlow<List<Task>>
    fun getTask(id: String): Task?
    fun createTask(title: String, type: TaskType): Task
    fun updateStatus(id: String, status: TaskStatus)
}

/**
 * Kho nhiệm vụ tại chỗ cho Phase 1. Nhiệm vụ được lưu trong bộ nhớ và
 * trạng thái "Chờ xử lý" cho đến khi Agent Runtime (Phase 4) tiếp quản.
 */
class InMemoryTaskRepository : TaskRepository {

    private val _tasks = MutableStateFlow<List<Task>>(emptyList())
    private var nextId = 1

    override val tasks: StateFlow<List<Task>> = _tasks.asStateFlow()

    override fun getTask(id: String): Task? = _tasks.value.firstOrNull { it.id == id }

    override fun createTask(title: String, type: TaskType): Task {
        val now = System.currentTimeMillis()
        val task = Task(
            id = "task_${nextId++}",
            title = title.trim().ifEmpty { "Nhiệm vụ mới" },
            type = type,
            status = TaskStatus.Queued,
            createdAt = now,
            updatedAt = now,
        )
        _tasks.update { existing -> listOf(task) + existing }
        return task
    }

    override fun updateStatus(id: String, status: TaskStatus) {
        _tasks.update { list ->
            list.map { task ->
                if (task.id == id) task.copy(status = status, updatedAt = System.currentTimeMillis()) else task
            }
        }
    }
}