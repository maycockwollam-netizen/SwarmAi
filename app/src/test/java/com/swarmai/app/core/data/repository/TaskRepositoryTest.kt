package com.swarmai.app.core.data.repository

import com.swarmai.app.core.common.model.TaskStatus
import com.swarmai.app.core.common.model.TaskType
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TaskRepositoryTest {

    private val repository = InMemoryTaskRepository()

    @Test
    fun `createTask creates a queued task`() {
        val task = repository.createTask("Làm slide giới thiệu sản phẩm", TaskType.Presentation)

        assertEquals("Làm slide giới thiệu sản phẩm", task.title)
        assertEquals(TaskType.Presentation, task.type)
        assertEquals(TaskStatus.Queued, task.status)
        assertEquals(1, repository.tasks.value.size)
    }

    @Test
    fun `newest task comes first`() {
        repository.createTask("Nhiệm vụ cũ", TaskType.Document)
        val newer = repository.createTask("Nhiệm vụ mới", TaskType.Research)

        assertEquals(newer.id, repository.tasks.value.first().id)
        assertEquals(2, repository.tasks.value.size)
    }

    @Test
    fun `updateStatus marks final state`() {
        val task = repository.createTask("Nhiệm vụ", TaskType.Code)
        repository.updateStatus(task.id, TaskStatus.Completed)

        assertTrue(repository.getTask(task.id)?.status == TaskStatus.Completed)
    }
}