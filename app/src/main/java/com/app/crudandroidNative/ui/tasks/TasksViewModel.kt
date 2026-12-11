package com.app.crudandroidNative.ui.tasks

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.app.crudandroidNative.data.InMemoryTaskStorage
import com.app.crudandroidNative.data.SharedPreferencesTaskStorage
import com.app.crudandroidNative.data.Task
import com.app.crudandroidNative.data.TaskCategory
import com.app.crudandroidNative.data.TaskPriority
import com.app.crudandroidNative.data.TaskStorage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

enum class TaskFilter(val label: String) {
    ALL("All"),
    ACTIVE("Active"),
    COMPLETED("Completed")
}

enum class TaskSort(val label: String) {
    NEWEST("Newest"),
    PRIORITY("Priority"),
    TITLE("Title")
}

data class TasksUiState(
    val tasks: List<Task> = emptyList(),
    val searchQuery: String = "",
    val selectedFilter: TaskFilter = TaskFilter.ALL,
    val selectedSort: TaskSort = TaskSort.NEWEST,
    val editingTask: Task? = null,
    val isEditorOpen: Boolean = false
) {
    val totalCount: Int get() = tasks.size
    val completedCount: Int get() = tasks.count { it.isCompleted }
    val activeCount: Int get() = tasks.count { !it.isCompleted }
    val completionProgress: Float
        get() = if (tasks.isEmpty()) 0f else completedCount.toFloat() / tasks.size

    val filteredTasks: List<Task>
        get() {
            val query = searchQuery.trim()
            val matching = tasks.filter { task ->
                val matchesFilter = when (selectedFilter) {
                    TaskFilter.ALL -> true
                    TaskFilter.ACTIVE -> !task.isCompleted
                    TaskFilter.COMPLETED -> task.isCompleted
                }
                val matchesQuery = query.isEmpty() ||
                    task.title.contains(query, ignoreCase = true) ||
                    task.description.contains(query, ignoreCase = true) ||
                    task.category.label.contains(query, ignoreCase = true)
                matchesFilter && matchesQuery
            }

            return when (selectedSort) {
                TaskSort.NEWEST -> matching.sortedWith(
                    compareBy<Task> { it.isCompleted }.thenByDescending { it.createdAt }
                )
                TaskSort.PRIORITY -> matching.sortedWith(
                    compareBy<Task> { it.isCompleted }
                        .thenByDescending { it.priority.sortWeight }
                        .thenByDescending { it.createdAt }
                )
                TaskSort.TITLE -> matching.sortedWith(
                    compareBy<Task> { it.isCompleted }.thenBy { it.title.lowercase() }
                )
            }
        }
}

class TasksViewModel(
    private val storage: TaskStorage = InMemoryTaskStorage()
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        TasksUiState(tasks = storage.loadTasks())
    )
    val uiState: StateFlow<TasksUiState> = _uiState.asStateFlow()

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun onFilterSelected(filter: TaskFilter) {
        _uiState.update { it.copy(selectedFilter = filter) }
    }

    fun onSortSelected(sort: TaskSort) {
        _uiState.update { it.copy(selectedSort = sort) }
    }

    fun openCreateEditor() {
        _uiState.update { it.copy(editingTask = null, isEditorOpen = true) }
    }

    fun openEditEditor(task: Task) {
        _uiState.update { it.copy(editingTask = task, isEditorOpen = true) }
    }

    fun closeEditor() {
        _uiState.update { it.copy(editingTask = null, isEditorOpen = false) }
    }

    /**
     * Creates a new task or updates the currently edited task.
     * Returns true if saved, false if validation fails (e.g. blank title).
     */
    fun saveTask(
        title: String,
        description: String,
        priority: TaskPriority,
        category: TaskCategory
    ): Boolean {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) return false
        val cleanDescription = description.trim()
        val now = System.currentTimeMillis()

        _uiState.update { state ->
            val currentEditing = state.editingTask
            val updatedTasks = if (currentEditing == null) {
                val newTask = Task(
                    id = UUID.randomUUID().toString(),
                    title = cleanTitle,
                    description = cleanDescription,
                    priority = priority,
                    category = category,
                    isCompleted = false,
                    createdAt = now,
                    updatedAt = now
                )
                listOf(newTask) + state.tasks
            } else {
                state.tasks.map { existing ->
                    if (existing.id == currentEditing.id) {
                        existing.copy(
                            title = cleanTitle,
                            description = cleanDescription,
                            priority = priority,
                            category = category,
                            updatedAt = now
                        )
                    } else {
                        existing
                    }
                }
            }
            storage.saveTasks(updatedTasks)
            state.copy(
                tasks = updatedTasks,
                editingTask = null,
                isEditorOpen = false
            )
        }
        return true
    }

    fun toggleTaskCompletion(taskId: String) {
        val now = System.currentTimeMillis()
        _uiState.update { state ->
            val updatedTasks = state.tasks.map { task ->
                if (task.id == taskId) {
                    task.copy(isCompleted = !task.isCompleted, updatedAt = now)
                } else {
                    task
                }
            }
            storage.saveTasks(updatedTasks)
            state.copy(tasks = updatedTasks)
        }
    }

    /**
     * Deletes a task and returns it so callers can support Undo via Snackbar.
     */
    fun deleteTask(taskId: String): Task? {
        var removed: Task? = null
        _uiState.update { state ->
            removed = state.tasks.firstOrNull { it.id == taskId }
            if (removed == null) return@update state
            val updatedTasks = state.tasks.filterNot { it.id == taskId }
            storage.saveTasks(updatedTasks)
            state.copy(tasks = updatedTasks)
        }
        return removed
    }

    fun restoreTask(task: Task) {
        _uiState.update { state ->
            if (state.tasks.any { it.id == task.id }) return@update state
            val updatedTasks = listOf(task) + state.tasks
            storage.saveTasks(updatedTasks)
            state.copy(tasks = updatedTasks)
        }
    }

    fun clearCompletedTasks(): List<Task> {
        var cleared: List<Task> = emptyList()
        _uiState.update { state ->
            cleared = state.tasks.filter { it.isCompleted }
            if (cleared.isEmpty()) return@update state
            val updatedTasks = state.tasks.filterNot { it.isCompleted }
            storage.saveTasks(updatedTasks)
            state.copy(tasks = updatedTasks)
        }
        return cleared
    }

    fun restoreTasks(tasksToRestore: List<Task>) {
        if (tasksToRestore.isEmpty()) return
        _uiState.update { state ->
            val existingIds = state.tasks.map { it.id }.toSet()
            val uniqueRestored = tasksToRestore.filterNot { it.id in existingIds }
            val updatedTasks = uniqueRestored + state.tasks
            storage.saveTasks(updatedTasks)
            state.copy(tasks = updatedTasks)
        }
    }

    class Factory(private val context: Context) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(TasksViewModel::class.java)) {
                return TasksViewModel(SharedPreferencesTaskStorage(context)) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
