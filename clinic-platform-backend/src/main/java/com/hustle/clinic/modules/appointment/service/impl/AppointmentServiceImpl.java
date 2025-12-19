package com.hustle.clinic.modules.appointment.service.impl;

import com.hustle.clinic.common.exception.ResourceNotFoundException;
import com.hustle.clinic.modules.appointment.dto.*;
import com.hustle.clinic.modules.appointment.entity.Appointment;
import com.hustle.clinic.modules.appointment.enums.AppointmentStatus;
import com.hustle.clinic.modules.appointment.exception.AppointmentConflictException;
import com.hustle.clinic.modules.appointment.exception.InvalidAppointmentStatusException;
import com.hustle.clinic.modules.appointment.mapper.AppointmentMapper;
import com.hustle.clinic.modules.appointment.repository.AppointmentRepository;
import com.hustle.clinic.modules.appointment.service.AppointmentService;
import com.hustle.clinic.modules.appointment.service.QueueService;
import com.hustle.clinic.modules.clinic.repository.RoomRepository;
import com.hustle.clinic.modules.patient.repository.PatientRepository;
import com.hustle.clinic.modules.staff.entity.Doctor;
import com.hustle.clinic.modules.staff.repository.DoctorRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

/**
 * Implementation of AppointmentService with all business rules
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AppointmentServiceImpl implements AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final AppointmentMapper appointmentMapper;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;
    private final RoomRepository roomRepository;
    private final QueueService queueService;

    @Override
    public AppointmentResponse createAppointment(UUID clinicId, CreateAppointmentRequest request) {
        log.info("Creating appointment for clinic: {}, patient: {}, doctor: {}", 
            clinicId, request.patientId(), request.doctorId());

        // Validate time range
        if (!request.startTime().isBefore(request.endTime())) {
            throw new IllegalArgumentException("Start time must be before end time");
        }

        // Validate patient exists and belongs to clinic
        validatePatientExists(clinicId, request.patientId());

        // Validate doctor exists, belongs to clinic, and is a Doctor (not Nurse)
        validateDoctorExists(clinicId, request.doctorId());

        // Validate room exists and belongs to clinic (if provided)
        if (request.roomId() != null) {
            validateRoomExists(clinicId, request.roomId());
        }

        // Check for doctor time conflicts
        if (hasOverlappingAppointmentsForDoctor(
            request.doctorId(), 
            clinicId, 
            request.appointmentDate(), 
            request.startTime(), 
            request.endTime(), 
            null
        )) {
            throw new AppointmentConflictException(
                "Doctor has overlapping appointment at the requested time"
            );
        }

        // Check for room time conflicts (if room specified)
        if (request.roomId() != null && hasOverlappingAppointmentsForRoom(
            request.roomId(), 
            clinicId, 
            request.appointmentDate(), 
            request.startTime(), 
            request.endTime(), 
            null
        )) {
            throw new AppointmentConflictException(
                "Room is already booked at the requested time"
            );
        }

        // Create appointment
        Appointment appointment = appointmentMapper.toEntity(request);
        appointment.setClinicId(clinicId);
        appointment.setStatus(AppointmentStatus.BOOKED);

        Appointment savedAppointment = appointmentRepository.save(appointment);
        log.info("Appointment created successfully with ID: {}", savedAppointment.getId());

        return appointmentMapper.toResponse(savedAppointment);
    }

    @Override
    @Transactional(readOnly = true)
    public AppointmentResponse getAppointmentById(UUID clinicId, UUID appointmentId) {
        Appointment appointment = findAppointmentByIdAndClinic(clinicId, appointmentId);
        return appointmentMapper.toResponse(appointment);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AppointmentResponse> getAllAppointments(UUID clinicId, Pageable pageable) {
        return appointmentRepository.findByClinicId(clinicId, pageable)
            .map(appointmentMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AppointmentResponse> getAppointmentsByPatient(UUID clinicId, UUID patientId, Pageable pageable) {
        // Validate patient belongs to clinic
        validatePatientExists(clinicId, patientId);
        
        return appointmentRepository.findByPatientIdAndClinicId(patientId, clinicId, pageable)
            .map(appointmentMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AppointmentResponse> getAppointmentsByDoctor(UUID clinicId, UUID doctorId, Pageable pageable) {
        // Validate doctor belongs to clinic
        validateDoctorExists(clinicId, doctorId);
        
        return appointmentRepository.findByDoctorIdAndClinicId(doctorId, clinicId, pageable)
            .map(appointmentMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AppointmentResponse> getAppointmentsByDate(UUID clinicId, LocalDate date) {
        return appointmentRepository.findByAppointmentDateAndClinicId(date, clinicId)
            .stream()
            .map(appointmentMapper::toResponse)
            .toList();
    }

    @Override
    public AppointmentResponse updateAppointment(UUID clinicId, UUID appointmentId, UpdateAppointmentRequest request) {
        log.info("Updating appointment: {} for clinic: {}", appointmentId, clinicId);

        Appointment appointment = findAppointmentByIdAndClinic(clinicId, appointmentId);

        // Only allow updates for BOOKED appointments
        if (appointment.getStatus() != AppointmentStatus.BOOKED) {
            throw new InvalidAppointmentStatusException(
                "Can only update appointments with BOOKED status. Current status: " + appointment.getStatus()
            );
        }

        // If time changed, validate new time range
        LocalTime newStartTime = request.startTime() != null ? request.startTime() : appointment.getStartTime();
        LocalTime newEndTime = request.endTime() != null ? request.endTime() : appointment.getEndTime();
        LocalDate newDate = request.appointmentDate() != null ? request.appointmentDate() : appointment.getAppointmentDate();
        
        if (!newStartTime.isBefore(newEndTime)) {
            throw new IllegalArgumentException("Start time must be before end time");
        }

        // If doctor changed, validate new doctor
        UUID newDoctorId = request.doctorId() != null ? request.doctorId() : appointment.getDoctorId();
        if (request.doctorId() != null && !request.doctorId().equals(appointment.getDoctorId())) {
            validateDoctorExists(clinicId, request.doctorId());
        }

        // If room changed, validate new room
        UUID newRoomId = request.roomId() != null ? request.roomId() : appointment.getRoomId();
        if (request.roomId() != null && !request.roomId().equals(appointment.getRoomId())) {
            validateRoomExists(clinicId, request.roomId());
        }

        // Check for conflicts if time, date, or doctor changed
        boolean timeChanged = !newStartTime.equals(appointment.getStartTime()) || 
                              !newEndTime.equals(appointment.getEndTime()) ||
                              !newDate.equals(appointment.getAppointmentDate());
        boolean doctorChanged = !newDoctorId.equals(appointment.getDoctorId());

        if (timeChanged || doctorChanged) {
            if (hasOverlappingAppointmentsForDoctor(newDoctorId, clinicId, newDate, newStartTime, newEndTime, appointmentId)) {
                throw new AppointmentConflictException("Doctor has overlapping appointment at the requested time");
            }
        }

        // Check for room conflicts if time, date, or room changed
        boolean roomChanged = newRoomId != null && !newRoomId.equals(appointment.getRoomId());
        if ((timeChanged || roomChanged) && newRoomId != null) {
            if (hasOverlappingAppointmentsForRoom(newRoomId, clinicId, newDate, newStartTime, newEndTime, appointmentId)) {
                throw new AppointmentConflictException("Room is already booked at the requested time");
            }
        }

        // Update appointment
        appointmentMapper.updateEntity(request, appointment);
        Appointment updatedAppointment = appointmentRepository.save(appointment);
        
        log.info("Appointment updated successfully: {}", appointmentId);
        return appointmentMapper.toResponse(updatedAppointment);
    }

    @Override
    public AppointmentResponse checkInAppointment(UUID clinicId, UUID appointmentId) {
        log.info("Checking in appointment: {} for clinic: {}", appointmentId, clinicId);

        Appointment appointment = findAppointmentByIdAndClinic(clinicId, appointmentId);

        // Validate status transition: BOOKED → CHECKED_IN
        if (appointment.getStatus() != AppointmentStatus.BOOKED) {
            throw new InvalidAppointmentStatusException(
                "Can only check-in appointments with BOOKED status. Current status: " + appointment.getStatus()
            );
        }

        // Update status
        appointment.setStatus(AppointmentStatus.CHECKED_IN);
        appointment.setCheckedInAt(LocalDateTime.now());
        Appointment updatedAppointment = appointmentRepository.save(appointment);

        // Automatically create queue entry
        queueService.createQueueForAppointment(clinicId, appointmentId);

        log.info("Appointment checked in successfully: {}", appointmentId);
        return appointmentMapper.toResponse(updatedAppointment);
    }

    @Override
    public AppointmentResponse startAppointment(UUID clinicId, UUID appointmentId) {
        log.info("Starting appointment: {} for clinic: {}", appointmentId, clinicId);

        Appointment appointment = findAppointmentByIdAndClinic(clinicId, appointmentId);

        // Validate status transition: CHECKED_IN → IN_PROGRESS
        if (appointment.getStatus() != AppointmentStatus.CHECKED_IN) {
            throw new InvalidAppointmentStatusException(
                "Can only start appointments with CHECKED_IN status. Current status: " + appointment.getStatus()
            );
        }

        appointment.setStatus(AppointmentStatus.IN_PROGRESS);
        appointment.setStartedAt(LocalDateTime.now());
        Appointment updatedAppointment = appointmentRepository.save(appointment);

        log.info("Appointment started successfully: {}", appointmentId);
        return appointmentMapper.toResponse(updatedAppointment);
    }

    @Override
    public AppointmentResponse completeAppointment(UUID clinicId, UUID appointmentId) {
        log.info("Completing appointment: {} for clinic: {}", appointmentId, clinicId);

        Appointment appointment = findAppointmentByIdAndClinic(clinicId, appointmentId);

        // Validate status transition: IN_PROGRESS → COMPLETED
        if (appointment.getStatus() != AppointmentStatus.IN_PROGRESS) {
            throw new InvalidAppointmentStatusException(
                "Can only complete appointments with IN_PROGRESS status. Current status: " + appointment.getStatus()
            );
        }

        appointment.setStatus(AppointmentStatus.COMPLETED);
        appointment.setCompletedAt(LocalDateTime.now());
        Appointment updatedAppointment = appointmentRepository.save(appointment);

        log.info("Appointment completed successfully: {}", appointmentId);
        return appointmentMapper.toResponse(updatedAppointment);
    }

    @Override
    public AppointmentResponse cancelAppointment(UUID clinicId, UUID appointmentId, CancelAppointmentRequest request) {
        log.info("Cancelling appointment: {} for clinic: {}", appointmentId, clinicId);

        Appointment appointment = findAppointmentByIdAndClinic(clinicId, appointmentId);

        // Can only cancel BOOKED or CHECKED_IN appointments
        if (appointment.getStatus() != AppointmentStatus.BOOKED && 
            appointment.getStatus() != AppointmentStatus.CHECKED_IN) {
            throw new InvalidAppointmentStatusException(
                "Can only cancel appointments with BOOKED or CHECKED_IN status. Current status: " + appointment.getStatus()
            );
        }

        appointment.setStatus(AppointmentStatus.CANCELLED);
        appointment.setCancelledAt(LocalDateTime.now());
        appointment.setCancellationReason(request.cancellationReason());
        Appointment updatedAppointment = appointmentRepository.save(appointment);

        log.info("Appointment cancelled successfully: {}", appointmentId);
        return appointmentMapper.toResponse(updatedAppointment);
    }

    @Override
    public void deleteAppointment(UUID clinicId, UUID appointmentId) {
        log.info("Deleting appointment: {} for clinic: {}", appointmentId, clinicId);

        Appointment appointment = findAppointmentByIdAndClinic(clinicId, appointmentId);
        appointment.delete();
        appointmentRepository.save(appointment);

        log.info("Appointment deleted successfully: {}", appointmentId);
    }

    // Private helper methods

    private Appointment findAppointmentByIdAndClinic(UUID clinicId, UUID appointmentId) {
        return appointmentRepository.findByIdAndClinicId(appointmentId, clinicId)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Appointment not found with ID: " + appointmentId + " in clinic: " + clinicId
            ));
    }

    private void validatePatientExists(UUID clinicId, UUID patientId) {
        if (!patientRepository.findByIdAndClinicId(patientId, clinicId).isPresent()) {
            throw new ResourceNotFoundException(
                "Patient not found with ID: " + patientId + " in clinic: " + clinicId
            );
        }
    }

    private void validateDoctorExists(UUID clinicId, UUID doctorId) {
        Doctor doctor = doctorRepository.findById(doctorId)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Doctor not found with ID: " + doctorId
            ));

        // Verify doctor belongs to the clinic
        if (!doctor.getClinic().getId().equals(clinicId)) {
            throw new ResourceNotFoundException(
                "Doctor not found with ID: " + doctorId + " in clinic: " + clinicId
            );
        }
    }

    private void validateRoomExists(UUID clinicId, UUID roomId) {
        roomRepository.findById(roomId)
            .filter(room -> room.getClinic().getId().equals(clinicId))
            .orElseThrow(() -> new ResourceNotFoundException(
                "Room not found with ID: " + roomId + " in clinic: " + clinicId
            ));
    }

    private boolean hasOverlappingAppointmentsForDoctor(
        UUID doctorId, 
        UUID clinicId, 
        LocalDate date, 
        java.time.LocalTime startTime, 
        java.time.LocalTime endTime,
        UUID excludeAppointmentId
    ) {
        return appointmentRepository.hasOverlappingAppointmentsForDoctor(
            doctorId, clinicId, date, startTime, endTime, excludeAppointmentId
        );
    }

    private boolean hasOverlappingAppointmentsForRoom(
        UUID roomId, 
        UUID clinicId, 
        LocalDate date, 
        java.time.LocalTime startTime, 
        java.time.LocalTime endTime,
        UUID excludeAppointmentId
    ) {
        return appointmentRepository.hasOverlappingAppointmentsForRoom(
            roomId, clinicId, date, startTime, endTime, excludeAppointmentId
        );
    }
}
