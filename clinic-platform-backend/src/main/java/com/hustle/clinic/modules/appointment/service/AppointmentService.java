package com.hustle.clinic.modules.appointment.service;

import com.hustle.clinic.modules.appointment.dto.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Service interface for Appointment operations
 */
public interface AppointmentService {

    /**
     * Create a new appointment
     * Validates:
     * - Doctor must exist and be a Doctor (not Nurse)
     * - No overlapping appointments for doctor
     * - No overlapping appointments for room (if roomId provided)
     * - Start time must be before end time
     * - All resources must belong to the same clinic
     */
    AppointmentResponse createAppointment(UUID clinicId, CreateAppointmentRequest request);

    /**
     * Get appointment by ID
     */
    AppointmentResponse getAppointmentById(UUID clinicId, UUID appointmentId);

    /**
     * Get all appointments for a clinic
     */
    Page<AppointmentResponse> getAllAppointments(UUID clinicId, Pageable pageable);

    /**
     * Get appointments by patient
     */
    Page<AppointmentResponse> getAppointmentsByPatient(UUID clinicId, UUID patientId, Pageable pageable);

    /**
     * Get appointments by doctor
     */
    Page<AppointmentResponse> getAppointmentsByDoctor(UUID clinicId, UUID doctorId, Pageable pageable);

    /**
     * Get appointments by date
     */
    List<AppointmentResponse> getAppointmentsByDate(UUID clinicId, LocalDate date);

    /**
     * Update appointment
     * Validates same rules as create if doctor, room, or time changed
     */
    AppointmentResponse updateAppointment(UUID clinicId, UUID appointmentId, UpdateAppointmentRequest request);

    /**
     * Check in appointment
     * Status transition: BOOKED → CHECKED_IN
     * Automatically creates a queue entry
     */
    AppointmentResponse checkInAppointment(UUID clinicId, UUID appointmentId);

    /**
     * Start appointment
     * Status transition: CHECKED_IN → IN_PROGRESS
     */
    AppointmentResponse startAppointment(UUID clinicId, UUID appointmentId);

    /**
     * Complete appointment
     * Status transition: IN_PROGRESS → COMPLETED
     */
    AppointmentResponse completeAppointment(UUID clinicId, UUID appointmentId);

    /**
     * Cancel appointment
     * Status transition: BOOKED/CHECKED_IN → CANCELLED
     */
    AppointmentResponse cancelAppointment(UUID clinicId, UUID appointmentId, CancelAppointmentRequest request);

    /**
     * Delete appointment (soft delete)
     */
    void deleteAppointment(UUID clinicId, UUID appointmentId);
}
