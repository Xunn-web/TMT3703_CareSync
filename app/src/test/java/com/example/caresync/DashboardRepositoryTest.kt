package com.example.caresync

import com.example.caresync.data.model.Appointment
import com.example.caresync.data.repository.AppointmentRepository
import com.example.caresync.data.repository.DashboardRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DashboardRepositoryTest {

    private val referenceTime = 1000000L

    private val pastAppointment = Appointment(
        id = "past-1",
        doctorName = "Dr. Past",
        specialty = "General",
        scheduledAt = 500000L, // Past appointment relative to referenceTime
        formattedDate = "Yesterday",
        formattedTime = "09:00 AM",
        location = "Clinic A"
    )

    private val futureAppointment1 = Appointment(
        id = "fut-1",
        doctorName = "Dr. Near Future",
        specialty = "Cardiology",
        scheduledAt = 1200000L, // Earliest upcoming appointment
        formattedDate = "Tomorrow",
        formattedTime = "10:00 AM",
        location = "Clinic B"
    )

    private val futureAppointment2 = Appointment(
        id = "fut-2",
        doctorName = "Dr. Far Future",
        specialty = "Dermatology",
        scheduledAt = 1800000L, // Later upcoming appointment
        formattedDate = "Next Week",
        formattedTime = "02:00 PM",
        location = "Clinic C"
    )

    private class MockAppointmentRepository(
        private val appointments: List<Appointment>
    ) : AppointmentRepository {
        override fun getAllAppointments(): Flow<List<Appointment>> = flowOf(appointments)
        override suspend fun saveAppointment(appointment: Appointment) {}
        override suspend fun deleteAppointment(id: String) {}
    }

    @Test
    fun getUpcomingAppointments_filtersPastAppointmentsAndSortsChronologically() {
        val allAppointments = listOf(futureAppointment2, pastAppointment, futureAppointment1)
        val mockRepo = MockAppointmentRepository(allAppointments)
        val dashboardRepo = DashboardRepository(mockRepo)

        val upcoming = dashboardRepo.getUpcomingAppointments(allAppointments, referenceTime)

        assertEquals(2, upcoming.size)
        assertEquals("fut-1", upcoming[0].id)
        assertEquals("fut-2", upcoming[1].id)
    }

    @Test
    fun getNearestAppointment_returnsEarliestFutureAppointment() {
        val allAppointments = listOf(futureAppointment2, pastAppointment, futureAppointment1)
        val dashboardRepo = DashboardRepository(MockAppointmentRepository(allAppointments))

        val nearest = dashboardRepo.getNearestAppointment(allAppointments, referenceTime)

        assertEquals("fut-1", nearest?.id)
        assertEquals("Dr. Near Future", nearest?.doctorName)
    }

    @Test
    fun getNearestAppointment_returnsNullWhenNoUpcomingAppointmentsExist() {
        val allAppointments = listOf(pastAppointment)
        val dashboardRepo = DashboardRepository(MockAppointmentRepository(allAppointments))

        val nearest = dashboardRepo.getNearestAppointment(allAppointments, referenceTime)
        val upcoming = dashboardRepo.getUpcomingAppointments(allAppointments, referenceTime)

        assertNull(nearest)
        assertEquals(0, upcoming.size)
    }
}
