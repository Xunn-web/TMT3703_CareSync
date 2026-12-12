package com.example.caresync.data.repository

import com.example.caresync.data.model.Appointment
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * DashboardRepository for CareSync.
 *
 * Belongs to Rayme's assigned dashboard responsibility.
 * Purpose: Retrieve and prepare appointment information specifically for display on the dashboard.
 *
 * Requirements met:
 * 1. Provides [getUpcomingAppointmentsFlow] and [getUpcomingAppointments] to retrieve upcoming appointments.
 * 2. Provides [getNearestAppointment] to retrieve the nearest upcoming appointment.
 * 3. Sorts appointments chronologically by scheduled date and time.
 * 4. Excludes past appointments whose scheduled time has passed.
 * 5. Handles empty appointment lists gracefully (returns empty list / null).
 * 6. Utilizes the shared [Appointment] model and [AppointmentRepository] interface.
 * 7. Avoids creating a duplicate appointment database or implementing appointment CRUD.
 * 8. Fully decoupled from the Compose UI layer.
 */
class DashboardRepository(
    private val appointmentRepository: AppointmentRepository = InMemoryAppointmentRepository
) {

    /**
     * Retrieves a reactive [Flow] of upcoming appointments, filtered so past appointments
     * are excluded, and sorted chronologically by scheduled date and time.
     *
     * @param referenceTime Epoch timestamp in milliseconds. Defaults to current system time.
     */
    fun getUpcomingAppointmentsFlow(
        referenceTime: Long = System.currentTimeMillis()
    ): Flow<List<Appointment>> {
        return appointmentRepository.getAllAppointments().map { appointments ->
            filterAndSortUpcoming(appointments, referenceTime)
        }
    }

    /**
     * Retrieves a filtered and chronologically sorted list of upcoming appointments.
     *
     * @param appointments Full list of appointments from repository.
     * @param referenceTime Current reference time in milliseconds (defaults to System.currentTimeMillis()).
     */
    fun getUpcomingAppointments(
        appointments: List<Appointment>,
        referenceTime: Long = System.currentTimeMillis()
    ): List<Appointment> {
        return filterAndSortUpcoming(appointments, referenceTime)
    }

    /**
     * Retrieves the single nearest upcoming appointment, or null if no upcoming appointments exist.
     *
     * @param appointments Full list of appointments from repository.
     * @param referenceTime Current reference time in milliseconds.
     */
    fun getNearestAppointment(
        appointments: List<Appointment>,
        referenceTime: Long = System.currentTimeMillis()
    ): Appointment? {
        return filterAndSortUpcoming(appointments, referenceTime).firstOrNull()
    }

    /**
     * Filters out past appointments (scheduledAt < referenceTime)
     * and sorts the remaining upcoming appointments by scheduledAt ascending.
     */
    private fun filterAndSortUpcoming(
        appointments: List<Appointment>,
        referenceTime: Long
    ): List<Appointment> {
        return appointments
            .filter { it.scheduledAt >= referenceTime }
            .sortedBy { it.scheduledAt }
    }
}
