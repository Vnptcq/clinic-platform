package com.hustle.clinic.modules.appointment.service;

import com.hustle.clinic.modules.appointment.dto.QueueResponse;
import com.hustle.clinic.modules.appointment.dto.UpdateQueueNotesRequest;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Service interface for Queue operations
 */
public interface QueueService {

    /**
     * Create queue for an appointment after check-in
     * Business rule: Queue is created ONLY when appointment status is CHECKED_IN
     * Generates sequential queue number per day per clinic
     */
    QueueResponse createQueueForAppointment(UUID clinicId, UUID appointmentId);

    /**
     * Get queue by ID
     */
    QueueResponse getQueueById(UUID clinicId, UUID queueId);

    /**
     * Get queue by appointment ID
     */
    QueueResponse getQueueByAppointmentId(UUID clinicId, UUID appointmentId);

    /**
     * Get all queues for a specific date
     */
    List<QueueResponse> getQueuesByDate(UUID clinicId, LocalDate date);

    /**
     * Get waiting queues for a specific date
     */
    List<QueueResponse> getWaitingQueuesByDate(UUID clinicId, LocalDate date);

    /**
     * Call next patient in queue
     * Status transition: WAITING → CALLED
     */
    QueueResponse callQueue(UUID clinicId, UUID queueId);

    /**
     * Start serving patient
     * Status transition: CALLED → SERVING
     * Also updates appointment status to IN_PROGRESS
     */
    QueueResponse startServing(UUID clinicId, UUID queueId);

    /**
     * Complete queue service
     * Status transition: SERVING → COMPLETED
     * Also updates appointment status to COMPLETED
     */
    QueueResponse completeQueue(UUID clinicId, UUID queueId);

    /**
     * Skip queue
     * Status transition: WAITING/CALLED → SKIPPED
     */
    QueueResponse skipQueue(UUID clinicId, UUID queueId);

    /**
     * Update queue notes
     */
    QueueResponse updateQueueNotes(UUID clinicId, UUID queueId, UpdateQueueNotesRequest request);
}
