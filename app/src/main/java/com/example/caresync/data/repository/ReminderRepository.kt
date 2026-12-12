package com.example.caresync.data.repository

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

data class Reminder(
    val id: String,
    val title: String,
    val description: String,
    val time: String,
    val isEnabled: Boolean
)

class ReminderRepository(context: Context) {
    private val prefs: SharedPreferences = context.applicationContext.getSharedPreferences("caresync_reminders_prefs", Context.MODE_PRIVATE)
    private val _remindersFlow = MutableStateFlow<List<Reminder>>(emptyList())

    init {
        val loaded = loadFromStorage()
        if (loaded.isEmpty() && !prefs.getBoolean("initialized", false)) {
            val defaults = listOf(
                Reminder("rem-1", "Morning Medication", "Take 1 pill of Metformin with water", "08:00 AM", true),
                Reminder("rem-2", "Blood Pressure Check", "Log daily BP reading", "07:30 PM", false)
            )
            saveToStorage(defaults)
            prefs.edit().putBoolean("initialized", true).apply()
            _remindersFlow.value = defaults
        } else {
            _remindersFlow.value = loaded
        }
    }

    fun getAllReminders(): Flow<List<Reminder>> = _remindersFlow.asStateFlow()

    suspend fun saveReminder(reminder: Reminder) {
        val currentList = _remindersFlow.value.toMutableList()
        val index = currentList.indexOfFirst { it.id == reminder.id }
        if (index >= 0) currentList[index] = reminder else currentList.add(reminder)
        saveToStorage(currentList)
        _remindersFlow.value = currentList
    }

    suspend fun deleteReminder(id: String) {
        val updatedList = _remindersFlow.value.filter { it.id != id }
        saveToStorage(updatedList)
        _remindersFlow.value = updatedList
    }

    private fun loadFromStorage(): List<Reminder> {
        val jsonString = prefs.getString("saved_reminders_json", null) ?: return emptyList()
        val result = mutableListOf<Reminder>()
        try {
            val jsonArray = JSONArray(jsonString)
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                result.add(
                    Reminder(
                        id = obj.getString("id"),
                        title = obj.getString("title"),
                        description = obj.getString("description"),
                        time = obj.getString("time"),
                        isEnabled = obj.getBoolean("isEnabled")
                    )
                )
            }
        } catch (e: Exception) { e.printStackTrace() }
        return result
    }

    private fun saveToStorage(reminders: List<Reminder>) {
        val jsonArray = JSONArray()
        for (rem in reminders) {
            val obj = JSONObject().apply {
                put("id", rem.id)
                put("title", rem.title)
                put("description", rem.description)
                put("time", rem.time)
                put("isEnabled", rem.isEnabled)
            }
            jsonArray.put(obj)
        }
        prefs.edit().putString("saved_reminders_json", jsonArray.toString()).apply()
    }

    companion object {
        @Volatile private var INSTANCE: ReminderRepository? = null
        fun getInstance(context: Context): ReminderRepository {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: ReminderRepository(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
}