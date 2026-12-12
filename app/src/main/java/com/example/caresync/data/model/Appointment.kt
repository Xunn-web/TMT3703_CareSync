package com.example.caresync.data.model

/**
 * Temporary Data Model Proposal for an Appointment in CareSync.
 *
 * Used by the Dashboard module to prepare and render upcoming appointment info.
 * The final shared data model will be defined and supplied by the Appointment Management developer.
 *
 * Agreed Data Contract Proposal:
 * @param id Unique appointment identifier.
 * @param doctorName Practitioner or provider name.
 * @param specialty Department or specialty category.
 * @param scheduledAt Scheduled timestamp in epoch milliseconds.
 * @param formattedDate Human-readable date string (e.g. "Tomorrow").
 * @param formattedTime Human-readable time string (e.g. "10:30 AM").
 * @param location Healthcare facility, room detail, or address.
 * @param status Appointment status ("CONFIRMED", "PENDING", etc.).
 * @param notes Optional personal prep notes or reminder remarks.
 */
data class Appointment(
    val id: String,
    val doctorName: String,
    val specialty: String,
    val scheduledAt: Long,
    val formattedDate: String,
    val formattedTime: String,
    val location: String,
    val status: String = "CONFIRMED",
    val notes: String? = null
)
