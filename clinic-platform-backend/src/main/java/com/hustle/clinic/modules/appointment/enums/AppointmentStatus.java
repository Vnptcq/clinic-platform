package com.hustle.clinic.modules.appointment.enums;

/**
 * Appointment status lifecycle
 * BOOKED → CHECKED_IN → IN_PROGRESS → COMPLETED
 * or BOOKED → CANCELLED
 */
public enum AppointmentStatus {
    BOOKED,         // Initial state when appointment is created
    CHECKED_IN,     // Patient has arrived and checked in
    IN_PROGRESS,    // Doctor is currently seeing the patient
    COMPLETED,      // Appointment finished successfully
    CANCELLED       // Appointment was cancelled
}
