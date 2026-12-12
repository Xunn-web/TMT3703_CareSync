package com.example.caresync

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.caresync.data.model.Appointment
import com.example.caresync.data.repository.LocalAppointmentRepository
import com.example.caresync.ui.theme.CareSyncTheme
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.UUID

/**
 * Distinct Activity for Appointment Management (CRUD).
 * Owned and implemented by Nur Fatima Damia binti Mohammad Yazis (107468).
 */
class AppointmentActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()  //Makes UI extend cleanly behind status/navigation bars
        setContent {
            CareSyncTheme {
                AppointmentScreen(
                    onNavigateBack = { finish() }  // Closes this Activity when Back is pressed
                )
            }
        }
    }
}

/**MAIN UI SCREEN: Displays the appointment list, filter chips, Add button, and dialogs*/
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppointmentScreen(
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    // Connects to the local storage repository
    val repository = remember { LocalAppointmentRepository.getInstance(context) }
    //Automatically updates the UI whenever appointments are added, edited, or deleted
    val appointments by repository.getAllAppointments().collectAsState(initial = emptyList())
    val coroutineScope = rememberCoroutineScope()

    // Filter state: ALL, CONFIRMED, PENDING, COMPLETED
    var selectedFilter by remember { mutableStateOf("ALL") }

    // Add / Edit Dialog state
    var showFormDialog by remember { mutableStateOf(false) }

    // Holds the appointment being edited (null means we are adding a brand-new appointment)
    var editingAppointment by remember { mutableStateOf<Appointment?>(null) }

    // Delete Confirmation Dialog state (null means dialog is hidden)
    var appointmentToDelete by remember { mutableStateOf<Appointment?>(null) }

    // Feedback snackbar - controls bottom confirmation messages (e.g., "Appointment added")
    val snackbarHostState = remember { SnackbarHostState() }

    // Filters the full appointment list based on the selected chip
    val filteredAppointments = remember(appointments, selectedFilter) {
        if (selectedFilter == "ALL") appointments
        else appointments.filter { it.status.equals(selectedFilter, ignoreCase = true) }
    }

    Scaffold(
        // TopAppBar (header) with back button
        topBar = {
            TopAppBar(
                title = { Text("Clinic Appointments", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        },
        //'+' button to create a new appointment
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingAppointment = null  // Clear editing state so form opens blank
                    showFormDialog = true
                }
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Appointment")
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            // Scrollable status filter chips so all 4 options fit comfortably on any screen
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(listOf("ALL", "CONFIRMED", "PENDING", "COMPLETED")) { filter ->
                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = { selectedFilter = filter },
                        label = { Text(filter, fontWeight = FontWeight.SemiBold) }
                    )
                }
            }

            //Show empty message if no appointments match, otherwise show scrollable list
            if (filteredAppointments.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "No appointments found",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Tap + to schedule a clinic visit.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                // Scrollable list of appointments cards
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 84.dp)
                ) {
                    items(filteredAppointments, key = { it.id }) { appointment ->
                        AppointmentItemCard(
                            appointment = appointment,
                            //One-tap button to mark an appointment as attended
                            onMarkCompletedClick = {
                                coroutineScope.launch {
                                    repository.saveAppointment(
                                        appointment.copy(status = "COMPLETED")
                                    )
                                    snackbarHostState.showSnackbar("Marked as Attended (COMPLETED)")
                                }
                            },
                            //Edit button to edit an appointment
                            onEditClick = {
                                editingAppointment = appointment
                                showFormDialog = true
                            },
                            //Delete button to delete an appointment
                            onDeleteClick = {
                                appointmentToDelete = appointment
                            }
                        )
                    }
                }
            }
        }

        // Create / Update Form Dialog with Input Validation
        if (showFormDialog) {
            AppointmentFormDialog(
                existingAppointment = editingAppointment,
                onDismiss = { showFormDialog = false },
                onSave = { savedAppointment ->
                    coroutineScope.launch {
                        repository.saveAppointment(savedAppointment)
                        showFormDialog = false
                        val msg = if (editingAppointment == null) {
                            "Appointment added"
                        } else {
                            "Appointment updated"
                        }
                        snackbarHostState.showSnackbar(msg)
                    }
                }
            )
        }

        // Delete Confirmation Dialog
        appointmentToDelete?.let { target ->
            AlertDialog(
                onDismissRequest = { appointmentToDelete = null },
                title = { Text("Delete Appointment?") },
                text = {
                    Text("Remove appointment with ${target.doctorName} on ${target.formattedDate}?")
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            coroutineScope.launch {
                                repository.deleteAppointment(target.id)
                                appointmentToDelete = null
                                snackbarHostState.showSnackbar("Appointment deleted")
                            }
                        }
                    ) {
                        Text("Delete", color = MaterialTheme.colorScheme.error)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { appointmentToDelete = null }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

//SINGLE CARD UI: Displays one appointment with color-coded status and action buttons
@Composable
private fun AppointmentItemCard(
    appointment: Appointment,
    onMarkCompletedClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    // Determine if the scheduled date & time has already passed and wasn't marked COMPLETED
    val isPassed = appointment.scheduledAt < System.currentTimeMillis() &&
            !appointment.status.equals("COMPLETED", ignoreCase = true)

    val displayStatus = if (isPassed) "PASSED" else appointment.status.uppercase()

    // High-contrast, elderly-friendly status colors
    val (badgeBgColor, badgeTextColor) = when (displayStatus) {
        "CONFIRMED" -> Pair(Color(0xFFE8F5E9), Color(0xFF1B5E20)) // Green = confirmed
        "PENDING" -> Pair(Color(0xFFFFF3E0), Color(0xFFE65100))   // Amber = waiting
        "COMPLETED" -> Pair(Color(0xFFE3F2FD), Color(0xFF0D47A1)) // Blue = attended
        "PASSED" -> Pair(Color(0xFFFFEBEE), Color(0xFFB71C1C))    // Red = missed/passed
        else -> Pair(
            MaterialTheme.colorScheme.secondaryContainer,
            MaterialTheme.colorScheme.onSecondaryContainer
        )
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Row to display department/specialty and status badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = appointment.specialty,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = badgeBgColor
                ) {
                    Text(
                        text = displayStatus,
                        color = badgeTextColor,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Row to display doctor name and date/time
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = appointment.doctorName, style = MaterialTheme.typography.bodyLarge)
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Row to display date/time
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Event, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "${appointment.formattedDate} at ${appointment.formattedTime}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Row to display location
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = appointment.location, style = MaterialTheme.typography.bodyMedium)
            }

            // Optional notes (only shown if user entered notes)
            if (!appointment.notes.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Notes: ${appointment.notes}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Row to display buttons (Attended, Edit, Delete)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // One-tap button to mark attendance if not yet completed
                if (!appointment.status.equals("COMPLETED", ignoreCase = true)) {
                    TextButton(onClick = onMarkCompletedClick) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = Color(0xFF0D47A1),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Attended", color = Color(0xFF0D47A1), fontWeight = FontWeight.SemiBold)
                    }
                }
                TextButton(onClick = onEditClick) {
                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Edit")
                }
                TextButton(onClick = onDeleteClick) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

// ADD / EDIT FORM DIALOG: Includes input validation so users cannot save broken data
@Composable
private fun AppointmentFormDialog(
    existingAppointment: Appointment?,
    onDismiss: () -> Unit,
    onSave: (Appointment) -> Unit
) {
    // Form input fields (pre-filled if editing, blank if adding new)
    var doctorName by remember { mutableStateOf(existingAppointment?.doctorName ?: "") }
    var specialty by remember { mutableStateOf(existingAppointment?.specialty ?: "") }
    var dateText by remember { mutableStateOf(existingAppointment?.formattedDate ?: "") }
    var timeText by remember { mutableStateOf(existingAppointment?.formattedTime ?: "") }
    var location by remember { mutableStateOf(existingAppointment?.location ?: "") }
    var status by remember { mutableStateOf(existingAppointment?.status ?: "CONFIRMED") }
    var notes by remember { mutableStateOf(existingAppointment?.notes ?: "") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // INPUT VALIDATION: Checks every required field before saving
    fun validateAndSubmit() {
        if (doctorName.isBlank()) {
            errorMessage = "Please enter the doctor or practitioner name."
            return
        }
        if (specialty.isBlank()) {
            errorMessage = "Please enter the clinic department or specialty."
            return
        }
        if (!isValidDate(dateText.trim())) {
            errorMessage = "Enter a valid date in YYYY-MM-DD format (e.g., 2026-12-20)."
            return
        }
        if (!isValidTime(timeText.trim())) {
            errorMessage = "Enter a valid 24-hour time in HH:MM format (e.g., 10:30)."
            return
        }
        if (location.isBlank()) {
            errorMessage = "Please enter the hospital or clinic location."
            return
        }

        val cleanDate = dateText.trim()
        val cleanTime = timeText.trim()
        val scheduledMillis = LocalAppointmentRepository.parseDateTimeToMillis(cleanDate, cleanTime)

        // Create the new appointment object (keeps old ID if editing, generates new ID if creating)
        val appointment = Appointment(
            id = existingAppointment?.id ?: "apt-${UUID.randomUUID().toString().take(6)}",
            doctorName = doctorName.trim(),
            specialty = specialty.trim(),
            scheduledAt = scheduledMillis,
            formattedDate = cleanDate,
            formattedTime = cleanTime,
            location = location.trim(),
            status = status,
            notes = notes.trim().ifBlank { null }
        )
        onSave(appointment)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (existingAppointment == null) "New Appointment" else "Edit Appointment")
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                // Error message if validation fails
                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                OutlinedTextField(
                    value = doctorName,
                    onValueChange = { doctorName = it; errorMessage = null },
                    label = { Text("Doctor Name *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = specialty,
                    onValueChange = { specialty = it; errorMessage = null },
                    label = { Text("Department / Specialty *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = dateText,
                        onValueChange = { dateText = it; errorMessage = null },
                        label = { Text("Date (YYYY-MM-DD) *") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = timeText,
                        onValueChange = { timeText = it; errorMessage = null },
                        label = { Text("Time (HH:MM) *") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it; errorMessage = null },
                    label = { Text("Hospital / Clinic Location *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                // Filter chips for status inside the form
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(listOf("CONFIRMED", "PENDING", "COMPLETED")) { option ->
                        FilterChip(
                            selected = status == option,
                            onClick = { status = option },
                            label = { Text(option) }
                        )
                    }
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Preparation Notes (Optional)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = { validateAndSubmit() }) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

// Helper functions for input validation : ensures date matches YYYY-MM-DD and is a real calendar date
private fun isValidDate(dateStr: String): Boolean {
    if (!Regex("""^\d{4}-\d{2}-\d{2}$""").matches(dateStr)) return false
    return try {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        sdf.isLenient = false
        sdf.parse(dateStr) != null
    } catch (e: Exception) {
        false
    }
}

// Helper functions for input validation : ensures time matches HH:MM and is a real clock time
private fun isValidTime(timeStr: String): Boolean {
    if (!Regex("""^\d{2}:\d{2}$""").matches(timeStr)) return false
    return try {
        val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
        sdf.isLenient = false
        sdf.parse(timeStr) != null
    } catch (e: Exception) {
        false
    }
}