package com.hustle.clinic.modules.appointment.service.impl;

import com.hustle.clinic.common.exception.ResourceNotFoundException;
import com.hustle.clinic.modules.appointment.dto.QueueResponse;
import com.hustle.clinic.modules.appointment.dto.UpdateQueueNotesRequest;
import com.hustle.clinic.modules.appointment.entity.Appointment;
import com.hustle.clinic.modules.appointment.entity.Queue;
import com.hustle.clinic.modules.appointment.enums.AppointmentStatus;
import com.hustle.clinic.modules.appointment.enums.QueueStatus;
import com.hustle.clinic.modules.appointment.exception.InvalidAppointmentStatusException;
import com.hustle.clinic.modules.appointment.exception.QueueAlreadyExistsException;
import com.hustle.clinic.modules.appointment.mapper.QueueMapper;
import com.hustle.clinic.modules.appointment.repository.AppointmentRepository;
import com.hustle.clinic.modules.appointment.repository.QueueRepository;
import com.hustle.clinic.modules.appointment.service.QueueService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Implementation of QueueService with all business rules
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class QueueServiceImpl implements QueueService {

    private final QueueRepository queueRepository;
    private final QueueMapper queueMapper;
    private final AppointmentRepository appointmentRepository;

    @Override
    public QueueResponse createQueueForAppointment(UUID clinicId, UUID appointmentId) {
        log.info("Creating queue for appointment: {} in clinic: {}", appointmentId, clinicId);

        // Get appointment and validate it belongs to clinic
        Appointment appointment = appointmentRepository.findByIdAndClinicId(appointmentId, clinicId)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Appointment not found with ID: " + appointmentId + " in clinic: " + clinicId
            ));

        // Validate appointment status is CHECKED_IN
        if (appointment.getStatus() != AppointmentStatus.CHECKED_IN) {
            throw new InvalidAppointmentStatusException(
                "Queue can only be created for CHECKED_IN appointments. Current status: " + appointment.getStatus()
            );
        }

        // Check if queue already exists for this appointment
        if (queueRepository.findByAppointmentIdAndClinicId(appointmentId, clinicId).isPresent()) {
            throw new QueueAlreadyExistsException(
                "Queue already exists for appointment: " + appointmentId
            );
        }

        // Get next queue number for today
        LocalDate today = LocalDate.now();
        Integer maxQueueNumber = queueRepository.getMaxQueueNumberForDate(today, clinicId);
        Integer nextQueueNumber = maxQueueNumber + 1;

        // Create queue
        Queue queue = Queue.builder()
            .clinicId(clinicId)
            .appointmentId(appointmentId)
            .queueDate(today)
            .queueNumber(nextQueueNumber)
            .status(QueueStatus.WAITING)
            .build();

        Queue savedQueue = queueRepository.save(queue);
        log.info("Queue created successfully with number: {} for appointment: {}", 
            savedQueue.getFormattedQueueNumber(), appointmentId);

        return queueMapper.toResponse(savedQueue);
    }

    @Override
    @Transactional(readOnly = true)
    public QueueResponse getQueueById(UUID clinicId, UUID queueId) {
        Queue queue = findQueueByIdAndClinic(clinicId, queueId);
        return queueMapper.toResponse(queue);
    }

    @Override
    @Transactional(readOnly = true)
    public QueueResponse getQueueByAppointmentId(UUID clinicId, UUID appointmentId) {
        Queue queue = queueRepository.findByAppointmentIdAndClinicId(appointmentId, clinicId)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Queue not found for appointment: " + appointmentId + " in clinic: " + clinicId
            ));
        return queueMapper.toResponse(queue);
    }

    @Override
    @Transactional(readOnly = true)
    public List<QueueResponse> getQueuesByDate(UUID clinicId, LocalDate date) {
        return queueRepository.findByQueueDateAndClinicId(date, clinicId)
            .stream()
            .map(queueMapper::toResponse)
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<QueueResponse> getWaitingQueuesByDate(UUID clinicId, LocalDate date) {
        return queueRepository.findByStatusAndQueueDateAndClinicId(QueueStatus.WAITING, date, clinicId)
            .stream()
            .map(queueMapper::toResponse)
            .toList();
    }

    @Override
    public QueueResponse callQueue(UUID clinicId, UUID queueId) {
        log.info("Calling queue: {} for clinic: {}", queueId, clinicId);

        Queue queue = findQueueByIdAndClinic(clinicId, queueId);

        // Validate status transition: WAITING → CALLED
        if (queue.getStatus() != QueueStatus.WAITING) {
            throw new InvalidAppointmentStatusException(
                "Can only call queues with WAITING status. Current status: " + queue.getStatus()
            );
        }

        queue.setStatus(QueueStatus.CALLED);
        queue.setCalledAt(LocalDateTime.now());
        Queue updatedQueue = queueRepository.save(queue);

        log.info("Queue called successfully: {}", queueId);
        return queueMapper.toResponse(updatedQueue);
    }

    @Override
    public QueueResponse startServing(UUID clinicId, UUID queueId) {
        log.info("Starting to serve queue: {} for clinic: {}", queueId, clinicId);

        Queue queue = findQueueByIdAndClinic(clinicId, queueId);

        // Validate status transition: CALLED → SERVING
        if (queue.getStatus() != QueueStatus.CALLED) {
            throw new InvalidAppointmentStatusException(
                "Can only start serving queues with CALLED status. Current status: " + queue.getStatus()
            );
        }

        queue.setStatus(QueueStatus.SERVING);
        queue.setServingStartedAt(LocalDateTime.now());
        Queue updatedQueue = queueRepository.save(queue);

        // Also update appointment status to IN_PROGRESS
        Appointment appointment = appointmentRepository.findByIdAndClinicId(queue.getAppointmentId(), clinicId)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Appointment not found with ID: " + queue.getAppointmentId()
            ));
        
        if (appointment.getStatus() == AppointmentStatus.CHECKED_IN) {
            appointment.setStatus(AppointmentStatus.IN_PROGRESS);
            appointment.setStartedAt(LocalDateTime.now());
            appointmentRepository.save(appointment);
            log.info("Appointment status updated to IN_PROGRESS: {}", appointment.getId());
        }

        log.info("Queue serving started successfully: {}", queueId);
        return queueMapper.toResponse(updatedQueue);
    }

    @Override
    public QueueResponse completeQueue(UUID clinicId, UUID queueId) {
        log.info("Completing queue: {} for clinic: {}", queueId, clinicId);

        Queue queue = findQueueByIdAndClinic(clinicId, queueId);

        // Validate status transition: SERVING → COMPLETED
        if (queue.getStatus() != QueueStatus.SERVING) {
            throw new InvalidAppointmentStatusException(
                "Can only complete queues with SERVING status. Current status: " + queue.getStatus()
            );
        }

        queue.setStatus(QueueStatus.COMPLETED);
        queue.setCompletedAt(LocalDateTime.now());
        Queue updatedQueue = queueRepository.save(queue);

        // Also update appointment status to COMPLETED
        Appointment appointment = appointmentRepository.findByIdAndClinicId(queue.getAppointmentId(), clinicId)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Appointment not found with ID: " + queue.getAppointmentId()
            ));
        
        if (appointment.getStatus() == AppointmentStatus.IN_PROGRESS) {
            appointment.setStatus(AppointmentStatus.COMPLETED);
            appointment.setCompletedAt(LocalDateTime.now());
            appointmentRepository.save(appointment);
            log.info("Appointment status updated to COMPLETED: {}", appointment.getId());
        }

        log.info("Queue completed successfully: {}", queueId);
        return queueMapper.toResponse(updatedQueue);
    }

    @Override
    public QueueResponse skipQueue(UUID clinicId, UUID queueId) {
        log.info("Skipping queue: {} for clinic: {}", queueId, clinicId);

        Queue queue = findQueueByIdAndClinic(clinicId, queueId);

        // Can skip WAITING or CALLED queues
        if (queue.getStatus() != QueueStatus.WAITING && queue.getStatus() != QueueStatus.CALLED) {
            throw new InvalidAppointmentStatusException(
                "Can only skip queues with WAITING or CALLED status. Current status: " + queue.getStatus()
            );
        }

        queue.setStatus(QueueStatus.SKIPPED);
        queue.setSkippedAt(LocalDateTime.now());
        Queue updatedQueue = queueRepository.save(queue);

        log.info("Queue skipped successfully: {}", queueId);
        return queueMapper.toResponse(updatedQueue);
    }

    @Override
    public QueueResponse updateQueueNotes(UUID clinicId, UUID queueId, UpdateQueueNotesRequest request) {
        log.info("Updating queue notes: {} for clinic: {}", queueId, clinicId);

        Queue queue = findQueueByIdAndClinic(clinicId, queueId);
        queue.setNotes(request.notes());
        Queue updatedQueue = queueRepository.save(queue);

        log.info("Queue notes updated successfully: {}", queueId);
        return queueMapper.toResponse(updatedQueue);
    }

    // Private helper methods

    private Queue findQueueByIdAndClinic(UUID clinicId, UUID queueId) {
        return queueRepository.findByIdAndClinicId(queueId, clinicId)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Queue not found with ID: " + queueId + " in clinic: " + clinicId
            ));
    }
}
