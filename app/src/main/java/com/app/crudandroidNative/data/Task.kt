package com.app.crudandroidNative.data

import androidx.compose.runtime.Immutable
import java.util.UUID

enum class TaskPriority(val label: String, val sortWeight: Int) {
    HIGH("High", 3),
    MEDIUM("Medium", 2),
    LOW("Low", 1)
}

enum class TaskCategory(val label: String) {
    WORK("Work"),
    PERSONAL("Personal"),
    STUDY("Study"),
    HEALTH("Health"),
    OTHER("Other")
}

@Immutable
data class Task(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String = "",
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val category: TaskCategory = TaskCategory.WORK,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

fun defaultSampleTasks(): List<Task> {
    val now = System.currentTimeMillis()
    return listOf(
        Task(
            id = "sample-1",
            title = "Design Material 3 Navigation",
            description = "Use filled/outlined icons, active task badges, and smooth state restoration.",
            priority = TaskPriority.HIGH,
            category = TaskCategory.WORK,
            isCompleted = true,
            createdAt = now - 3_600_000L * 5,
            updatedAt = now - 3_600_000L * 2
        ),
        Task(
            id = "sample-2",
            title = "Build Full CRUD Task Manager",
            description = "Support creating, searching, filtering, editing, completing, and deleting tasks with undo.",
            priority = TaskPriority.HIGH,
            category = TaskCategory.STUDY,
            isCompleted = false,
            createdAt = now - 3_600_000L * 3,
            updatedAt = now - 3_600_000L * 3
        ),
        Task(
            id = "sample-3",
            title = "Evening 5km Run",
            description = "Keep a steady pace and hydrate well before heading out.",
            priority = TaskPriority.MEDIUM,
            category = TaskCategory.HEALTH,
            isCompleted = false,
            createdAt = now - 3_600_000L * 2,
            updatedAt = now - 3_600_000L * 2
        ),
        Task(
            id = "sample-4",
            title = "Pick up groceries",
            description = "Oats, coffee beans, Greek yogurt, and fresh fruit.",
            priority = TaskPriority.LOW,
            category = TaskCategory.PERSONAL,
            isCompleted = false,
            createdAt = now - 3_600_000L,
            updatedAt = now - 3_600_000L
        )
    )
}
