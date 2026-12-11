package com.app.crudandroidNative

import com.app.crudandroidNative.data.InMemoryTaskStorage
import com.app.crudandroidNative.data.Task
import com.app.crudandroidNative.data.TaskCategory
import com.app.crudandroidNative.data.TaskPriority
import com.app.crudandroidNative.ui.tasks.TaskFilter
import com.app.crudandroidNative.ui.tasks.TaskSort
import com.app.crudandroidNative.ui.tasks.TasksViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TasksViewModelTest {

    private fun createViewModel(initialTasks: List<Task> = emptyList()): TasksViewModel {
        return TasksViewModel(InMemoryTaskStorage(initialTasks))
    }

    @Test
    fun createTask_rejectsBlankTitle() {
        val viewModel = createViewModel()
        viewModel.openCreateEditor()

        val saved = viewModel.saveTask(
            title = "   ",
            description = "Details",
            priority = TaskPriority.HIGH,
            category = TaskCategory.WORK
        )

        assertFalse(saved)
        assertTrue(viewModel.uiState.value.tasks.isEmpty())
        assertTrue(viewModel.uiState.value.isEditorOpen)
    }

    @Test
    fun createUpdateDeleteAndRestoreTask_fullCrudFlow() {
        val viewModel = createViewModel()

        // Create
        viewModel.openCreateEditor()
        val created = viewModel.saveTask(
            title = "  Write Tests  ",
            description = "  Cover CRUD operations  ",
            priority = TaskPriority.HIGH,
            category = TaskCategory.STUDY
        )
        assertTrue(created)
        assertFalse(viewModel.uiState.value.isEditorOpen)
        assertEquals(1, viewModel.uiState.value.totalCount)
        val task = viewModel.uiState.value.tasks.first()
        assertEquals("Write Tests", task.title)
        assertEquals("Cover CRUD operations", task.description)

        // Update
        viewModel.openEditEditor(task)
        val updated = viewModel.saveTask(
            title = "Write Unit Tests",
            description = "Updated description",
            priority = TaskPriority.LOW,
            category = TaskCategory.WORK
        )
        assertTrue(updated)
        val editedTask = viewModel.uiState.value.tasks.first()
        assertEquals(task.id, editedTask.id)
        assertEquals("Write Unit Tests", editedTask.title)
        assertEquals(TaskPriority.LOW, editedTask.priority)
        assertEquals(TaskCategory.WORK, editedTask.category)

        // Toggle Complete
        viewModel.toggleTaskCompletion(editedTask.id)
        assertTrue(viewModel.uiState.value.tasks.first().isCompleted)
        assertEquals(1, viewModel.uiState.value.completedCount)
        assertEquals(0, viewModel.uiState.value.activeCount)

        // Delete & Undo Restore
        val deleted = viewModel.deleteTask(editedTask.id)
        assertNotNull(deleted)
        assertEquals(0, viewModel.uiState.value.totalCount)

        viewModel.restoreTask(deleted!!)
        assertEquals(1, viewModel.uiState.value.totalCount)
        assertEquals(editedTask.id, viewModel.uiState.value.tasks.first().id)
    }

    @Test
    fun filterSearchAndSort_workCorrectly() {
        val tasks = listOf(
            Task(
                id = "1",
                title = "Beta task",
                priority = TaskPriority.LOW,
                category = TaskCategory.PERSONAL,
                isCompleted = false,
                createdAt = 100L
            ),
            Task(
                id = "2",
                title = "Alpha task",
                priority = TaskPriority.HIGH,
                category = TaskCategory.WORK,
                isCompleted = false,
                createdAt = 200L
            ),
            Task(
                id = "3",
                title = "Completed item",
                priority = TaskPriority.HIGH,
                category = TaskCategory.STUDY,
                isCompleted = true,
                createdAt = 300L
            )
        )
        val viewModel = createViewModel(tasks)

        // Filter active
        viewModel.onFilterSelected(TaskFilter.ACTIVE)
        assertEquals(2, viewModel.uiState.value.filteredTasks.size)

        // Sort by priority
        viewModel.onSortSelected(TaskSort.PRIORITY)
        assertEquals("2", viewModel.uiState.value.filteredTasks.first().id)

        // Search by category
        viewModel.onFilterSelected(TaskFilter.ALL)
        viewModel.onSearchQueryChange("Study")
        assertEquals(listOf("3"), viewModel.uiState.value.filteredTasks.map { it.id })

        // Clear completed + undo
        val cleared = viewModel.clearCompletedTasks()
        assertEquals(1, cleared.size)
        assertEquals(2, viewModel.uiState.value.totalCount)
        viewModel.restoreTasks(cleared)
        assertEquals(3, viewModel.uiState.value.totalCount)
    }

    @Test
    fun deleteUnknownTask_returnsNull() {
        val viewModel = createViewModel()
        assertNull(viewModel.deleteTask("missing-id"))
    }
}
