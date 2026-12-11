package com.app.crudandroidNative.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/**
 * Abstraction for persisting tasks across sessions and keeping unit tests isolated.
 */
interface TaskStorage {
    fun loadTasks(): List<Task>
    fun saveTasks(tasks: List<Task>)
}

class InMemoryTaskStorage(
    initialTasks: List<Task> = defaultSampleTasks()
) : TaskStorage {
    private var tasks: List<Task> = initialTasks

    override fun loadTasks(): List<Task> = tasks

    override fun saveTasks(tasks: List<Task>) {
        this.tasks = tasks
    }
}

class SharedPreferencesTaskStorage(context: Context) : TaskStorage {
    private val prefs = context.applicationContext.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    override fun loadTasks(): List<Task> {
        val isInitialized = prefs.getBoolean(KEY_INITIALIZED, false)
        if (!isInitialized) {
            val defaults = defaultSampleTasks()
            saveTasks(defaults)
            prefs.edit().putBoolean(KEY_INITIALIZED, true).apply()
            return defaults
        }

        val raw = prefs.getString(KEY_TASKS_JSON, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList(array.length()) {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    add(
                        Task(
                            id = obj.getString("id"),
                            title = obj.getString("title"),
                            description = obj.optString("description", ""),
                            priority = TaskPriority.entries.firstOrNull {
                                it.name == obj.optString("priority")
                            } ?: TaskPriority.MEDIUM,
                            category = TaskCategory.entries.firstOrNull {
                                it.name == obj.optString("category")
                            } ?: TaskCategory.OTHER,
                            isCompleted = obj.optBoolean("isCompleted", false),
                            createdAt = obj.optLong("createdAt", System.currentTimeMillis()),
                            updatedAt = obj.optLong("updatedAt", System.currentTimeMillis())
                        )
                    )
                }
            }
        }.getOrElse { emptyList() }
    }

    override fun saveTasks(tasks: List<Task>) {
        val array = JSONArray()
        tasks.forEach { task ->
            array.put(
                JSONObject().apply {
                    put("id", task.id)
                    put("title", task.title)
                    put("description", task.description)
                    put("priority", task.priority.name)
                    put("category", task.category.name)
                    put("isCompleted", task.isCompleted)
                    put("createdAt", task.createdAt)
                    put("updatedAt", task.updatedAt)
                }
            )
        }
        prefs.edit()
            .putBoolean(KEY_INITIALIZED, true)
            .putString(KEY_TASKS_JSON, array.toString())
            .apply()
    }

    private companion object {
        const val PREFS_NAME = "crud_tasks_prefs"
        const val KEY_TASKS_JSON = "tasks_json"
        const val KEY_INITIALIZED = "tasks_initialized"
    }
}
