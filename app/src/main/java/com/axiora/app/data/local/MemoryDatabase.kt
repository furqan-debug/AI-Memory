package com.axiora.app.data.local

import android.content.Context
import android.content.SharedPreferences
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import org.json.JSONArray
import org.json.JSONObject

@Singleton
class MemoryDatabase @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val prefs: SharedPreferences = context.getSharedPreferences("axiora_memory_db", Context.MODE_PRIVATE)

    fun saveTask(taskName: String, person: String?, time: String?) {
        val tasks = getTasks()
        val newTask = JSONObject().apply {
            put("id", System.currentTimeMillis().toString())
            put("taskName", taskName)
            put("person", person ?: "")
            put("time", time ?: "")
            put("status", "pending")
        }
        tasks.put(newTask)
        prefs.edit().putString("tasks", tasks.toString()).apply()
    }

    fun getTasks(): JSONArray {
        val tasksStr = prefs.getString("tasks", "[]") ?: "[]"
        return try {
            JSONArray(tasksStr)
        } catch (e: Exception) {
            JSONArray()
        }
    }

    fun saveReminder(reminderText: String, time: String?) {
        val reminders = getReminders()
        val newReminder = JSONObject().apply {
            put("id", System.currentTimeMillis().toString())
            put("reminderText", reminderText)
            put("time", time ?: "")
            put("status", "pending")
        }
        reminders.put(newReminder)
        prefs.edit().putString("reminders", reminders.toString()).apply()
    }

    fun getReminders(): JSONArray {
        val remindersStr = prefs.getString("reminders", "[]") ?: "[]"
        return try {
            JSONArray(remindersStr)
        } catch (e: Exception) {
            JSONArray()
        }
    }
}
