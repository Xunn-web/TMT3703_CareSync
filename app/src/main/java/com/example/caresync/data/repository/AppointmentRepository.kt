package com.example.caresync.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.example.caresync.data.model.Appointment
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Locale

/**
 * Agreed Repository Interface Contract for Appointment Data.
 */
/**CREATED BY RAYME: Shared contract so Dashboard and Appointment screens talk to the same data*/
interface AppointmentRepository {
    fun getAllAppointments(): Flow<List<Appointment>>
    suspend fun saveAppointment(appointment: Appointment)
    suspend fun deleteAppointment(id: String)
}

/**
 * Substantive Local Persistence Repository for CareSync Appointment Management.
 * Implemented by Nur Fatima Damia (107468).
 *
 * Uses SharedPreferences + JSON serialization for persistent Create, Read, Update,
 * and Delete (CRUD) operations across app restarts, exposing a reactive StateFlow
 * so the Dashboard and Appointment screens stay synchronized.
 */

/**CREATED BY DAMIA: added LocalAppointmentRepository so appointments save permanently to the phone instead of disappearing when the app closes**/
/**SUBSTANTIVE CLASS: Saves, updates, deletes, and loads appointments on the phone*/
class LocalAppointmentRepository(context: Context) : AppointmentRepository {

    /**opens a private local storage file on the user's phone for storing appointment data*/
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    /**Live data stream: whenever this list updates, both Dashboard and Appointment screens refresh automatically*/
    private val _appointmentsFlow = MutableStateFlow<List<Appointment>>(emptyList())

    /**Runs once when the app opens: loads saved appointments, or creates 2 sample ones on first launch*/
    init {
        val loaded = loadFromStorage()
        if (loaded.isEmpty() && !prefs.getBoolean(KEY_INITIALIZED, false)) {
            val defaults = createDefaultAppointments()
            saveToStorage(defaults)
            prefs.edit().putBoolean(KEY_INITIALIZED, true).apply()
            _appointmentsFlow.value = defaults
        } else {
            _appointmentsFlow.value = loaded
        }
    }

    /**READ: Gives other screens a live, read-only stream of all appointments*/
    override fun getAllAppointments(): Flow<List<Appointment>> {
        return _appointmentsFlow.asStateFlow()
    }

    /**CREATE & UPDATE: If ID exists, update it; if new ID, add it. Then sort earliest-to-latest and save.*/
    override suspend fun saveAppointment(appointment: Appointment) {
        val currentList = _appointmentsFlow.value.toMutableList()
        val index = currentList.indexOfFirst { it.id == appointment.id }
        if (index >= 0) {
            currentList[index] = appointment // Update existing appointment
        } else {
            currentList.add(appointment) // Create new appointment
        }
        val sortedList = currentList.sortedBy { it.scheduledAt } //sort earliest to latest
        saveToStorage(sortedList) //save permanently to phone
        _appointmentsFlow.value = sortedList //notify UI screens immediately
    }

    /**DELETE: Removes the appointment with the matching ID and saves the updated list*/
    override suspend fun deleteAppointment(id: String) {
        val updatedList = _appointmentsFlow.value.filter { it.id != id }
        saveToStorage(updatedList)
        _appointmentsFlow.value = updatedList
    }

    /**Helper: Finds one specific appointment by its ID*/
    fun getAppointmentById(id: String): Appointment? {
        return _appointmentsFlow.value.find { it.id == id }
    }

    /**Helper: Restores the 2 sample appointments if the user cleared everything*/
    fun resetSampleAppointments() {
        val defaults = createDefaultAppointments()
        saveToStorage(defaults)
        _appointmentsFlow.value = defaults
    }

    /**Reads the saved JSON text from SharedPreferences and converts it back into Appointment objects*/
    private fun loadFromStorage(): List<Appointment> {
        val jsonString = prefs.getString(KEY_APPOINTMENTS, null) ?: return emptyList()
        val result = mutableListOf<Appointment>()
        try {
            val jsonArray = JSONArray(jsonString)
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                result.add(
                    Appointment(
                        id = obj.getString("id"),
                        doctorName = obj.getString("doctorName"),
                        specialty = obj.getString("specialty"),
                        scheduledAt = obj.getLong("scheduledAt"),
                        formattedDate = obj.getString("formattedDate"),
                        formattedTime = obj.getString("formattedTime"),
                        location = obj.getString("location"),
                        status = obj.optString("status", "CONFIRMED"),
                        notes = if (obj.isNull("notes")) null else obj.optString("notes")
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return result.sortedBy { it.scheduledAt }
    }

    /**Converts the list of Appointment objects into JSON text so SharedPreferences can store it*/
    private fun saveToStorage(appointments: List<Appointment>) {
        val jsonArray = JSONArray()
        for (apt in appointments) {
            val obj = JSONObject().apply {
                put("id", apt.id)
                put("doctorName", apt.doctorName)
                put("specialty", apt.specialty)
                put("scheduledAt", apt.scheduledAt)
                put("formattedDate", apt.formattedDate)
                put("formattedTime", apt.formattedTime)
                put("location", apt.location)
                put("status", apt.status)
                put("notes", apt.notes ?: JSONObject.NULL)
            }
            jsonArray.put(obj)
        }
        prefs.edit().putString(KEY_APPOINTMENTS, jsonArray.toString()).apply()
    }

    /**Creates 2 starter appointments for first-time app users*/
    private fun createDefaultAppointments(): List<Appointment> {
        val now = System.currentTimeMillis()
        return listOf(
            Appointment(
                id = "apt-101",
                doctorName = "Dr. Sarah Jenkins",
                specialty = "Cardiology",
                scheduledAt = now + 86400000L,
                formattedDate = "2026-12-11",
                formattedTime = "10:30",
                location = "Sarawak General Hospital, Clinic B",
                status = "CONFIRMED",
                notes = "Bring previous blood pressure log and IC."
            ),
            Appointment(
                id = "apt-102",
                doctorName = "Dr. Michael Chen",
                specialty = "General Practice",
                scheduledAt = now + (86400000L * 4),
                formattedDate = "2026-12-14",
                formattedTime = "14:15",
                location = "Klinik Kesihatan Kota Samarahan, Room 4",
                status = "PENDING",
                notes = "Routine follow-up consultation."
            )
        )
    }

    companion object {
        private const val PREFS_NAME = "caresync_appointments_prefs"
        private const val KEY_APPOINTMENTS = "saved_appointments_json"
        private const val KEY_INITIALIZED = "has_initialized_defaults"

        // Singleton pattern: ensures Dashboard and Appointment screens share the exact same repository instance
        @Volatile
        private var INSTANCE: LocalAppointmentRepository? = null

        fun getInstance(context: Context): LocalAppointmentRepository {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: LocalAppointmentRepository(context.applicationContext).also {
                    INSTANCE = it
                }
            }
        }

        /**
         * Converts YYYY-MM-DD and HH:mm strings into epoch milliseconds
         * so DashboardRepository can sort upcoming appointments accurately.
         */
        fun parseDateTimeToMillis(dateStr: String, timeStr: String): Long {
            return try {
                val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
                sdf.isLenient = false
                sdf.parse("$dateStr $timeStr")?.time ?: (System.currentTimeMillis() + 86400000L)
            } catch (e: Exception) {
                System.currentTimeMillis() + 86400000L
            }
        }
    }
}

/**
 * Rayme's temporary in-memory repository (kept so Rayme's unit tests still compile and pass)
 */
object InMemoryAppointmentRepository : AppointmentRepository {
    private val _appointmentsFlow = MutableStateFlow<List<Appointment>>(emptyList())

    override fun getAllAppointments(): Flow<List<Appointment>> = _appointmentsFlow.asStateFlow()

    override suspend fun saveAppointment(appointment: Appointment) {
        val list = _appointmentsFlow.value.toMutableList()
        val index = list.indexOfFirst { it.id == appointment.id }
        if (index >= 0) list[index] = appointment else list.add(appointment)
        _appointmentsFlow.value = list
    }

    override suspend fun deleteAppointment(id: String) {
        _appointmentsFlow.value = _appointmentsFlow.value.filter { it.id != id }
    }

    fun clearAllAppointments() {
        _appointmentsFlow.value = emptyList()
    }

    fun resetToSampleData() {
        _appointmentsFlow.value = emptyList()
    }
}