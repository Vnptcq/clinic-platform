package com.hustle.clinic.modules.appointment.repository;

import com.hustle.clinic.modules.appointment.entity.Appointment;
import com.hustle.clinic.modules.appointment.enums.AppointmentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, UUID> {

    /**
     * Find appointment by ID and clinic (multi-tenant scoping)
     */
    @Query("SELECT a FROM Appointment a WHERE a.id = :id AND a.clinicId = :clinicId AND a.deletedAt IS NULL")
    Optional<Appointment> findByIdAndClinicId(@Param("id") UUID id, @Param("clinicId") UUID clinicId);

    /**
     * Find all appointments for a clinic with pagination
     */
    @Query("SELECT a FROM Appointment a WHERE a.clinicId = :clinicId AND a.deletedAt IS NULL")
    Page<Appointment> findByClinicId(@Param("clinicId") UUID clinicId, Pageable pageable);

    /**
     * Find appointments by patient and clinic
     */
    @Query("SELECT a FROM Appointment a WHERE a.patientId = :patientId AND a.clinicId = :clinicId AND a.deletedAt IS NULL")
    Page<Appointment> findByPatientIdAndClinicId(@Param("patientId") UUID patientId, @Param("clinicId") UUID clinicId, Pageable pageable);

    /**
     * Find appointments by doctor and clinic
     */
    @Query("SELECT a FROM Appointment a WHERE a.doctorId = :doctorId AND a.clinicId = :clinicId AND a.deletedAt IS NULL")
    Page<Appointment> findByDoctorIdAndClinicId(@Param("doctorId") UUID doctorId, @Param("clinicId") UUID clinicId, Pageable pageable);

    /**
     * Find appointments by status and clinic
     */
    @Query("SELECT a FROM Appointment a WHERE a.status = :status AND a.clinicId = :clinicId AND a.deletedAt IS NULL")
    Page<Appointment> findByStatusAndClinicId(@Param("status") AppointmentStatus status, @Param("clinicId") UUID clinicId, Pageable pageable);

    /**
     * Find appointments by date and clinic
     */
    @Query("SELECT a FROM Appointment a WHERE a.appointmentDate = :date AND a.clinicId = :clinicId AND a.deletedAt IS NULL")
    List<Appointment> findByAppointmentDateAndClinicId(@Param("date") LocalDate date, @Param("clinicId") UUID clinicId);

    /**
     * Check for overlapping appointments for a doctor
     * Used to prevent double-booking a doctor
     */
    @Query("""
        SELECT COUNT(a) > 0 FROM Appointment a 
        WHERE a.doctorId = :doctorId 
        AND a.clinicId = :clinicId 
        AND a.appointmentDate = :date 
        AND a.status NOT IN ('CANCELLED', 'COMPLETED')
        AND a.deletedAt IS NULL
        AND (
            (a.startTime < :endTime AND a.endTime > :startTime)
        )
        AND (:excludeAppointmentId IS NULL OR a.id != :excludeAppointmentId)
    """)
    boolean hasOverlappingAppointmentsForDoctor(
        @Param("doctorId") UUID doctorId,
        @Param("clinicId") UUID clinicId,
        @Param("date") LocalDate date,
        @Param("startTime") LocalTime startTime,
        @Param("endTime") LocalTime endTime,
        @Param("excludeAppointmentId") UUID excludeAppointmentId
    );

    /**
     * Check for overlapping appointments for a room
     * Used to prevent double-booking a room
     */
    @Query("""
        SELECT COUNT(a) > 0 FROM Appointment a 
        WHERE a.roomId = :roomId 
        AND a.clinicId = :clinicId 
        AND a.appointmentDate = :date 
        AND a.status NOT IN ('CANCELLED', 'COMPLETED')
        AND a.deletedAt IS NULL
        AND (
            (a.startTime < :endTime AND a.endTime > :startTime)
        )
        AND (:excludeAppointmentId IS NULL OR a.id != :excludeAppointmentId)
    """)
    boolean hasOverlappingAppointmentsForRoom(
        @Param("roomId") UUID roomId,
        @Param("clinicId") UUID clinicId,
        @Param("date") LocalDate date,
        @Param("startTime") LocalTime startTime,
        @Param("endTime") LocalTime endTime,
        @Param("excludeAppointmentId") UUID excludeAppointmentId
    );

    /**
     * Find appointments by doctor and date range
     */
    @Query("""
        SELECT a FROM Appointment a 
        WHERE a.doctorId = :doctorId 
        AND a.clinicId = :clinicId 
        AND a.appointmentDate BETWEEN :startDate AND :endDate 
        AND a.deletedAt IS NULL
        ORDER BY a.appointmentDate, a.startTime
    """)
    List<Appointment> findByDoctorIdAndDateRange(
        @Param("doctorId") UUID doctorId,
        @Param("clinicId") UUID clinicId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );

    // ==================== Phase 7.2: Patient Aggregation Methods ====================

    /**
     * Find all appointments by patient and clinic (no pagination)
     */
    @Query("SELECT a FROM Appointment a WHERE a.patientId = :patientId AND a.clinicId = :clinicId AND a.deletedAt IS NULL ORDER BY a.scheduledTime DESC")
    List<Appointment> findByPatientIdAndClinicId(@Param("patientId") UUID patientId, @Param("clinicId") UUID clinicId);

    /**
     * Find appointments by patient, clinic ordered by scheduled time descending
     */
    @Query("SELECT a FROM Appointment a WHERE a.patientId = :patientId AND a.clinicId = :clinicId AND a.deletedAt IS NULL ORDER BY a.scheduledTime DESC")
    List<Appointment> findByPatientIdAndClinicIdOrderByScheduledTimeDesc(@Param("patientId") UUID patientId, @Param("clinicId") UUID clinicId);

    /**
     * Find upcoming appointments by patient, clinic and status after given date
     */
    @Query("SELECT a FROM Appointment a WHERE a.patientId = :patientId AND a.clinicId = :clinicId AND a.status IN :statuses AND a.scheduledTime > :after AND a.deletedAt IS NULL ORDER BY a.scheduledTime")
    List<Appointment> findByPatientIdAndClinicIdAndStatusInAndScheduledTimeAfter(
        @Param("patientId") UUID patientId,
        @Param("clinicId") UUID clinicId,
        @Param("statuses") List<String> statuses,
        @Param("after") LocalDateTime after
    );

    /**
     * Count upcoming appointments
     */
    @Query("SELECT COUNT(a) FROM Appointment a WHERE a.patientId = :patientId AND a.clinicId = :clinicId AND a.status IN :statuses AND a.scheduledTime > :after AND a.deletedAt IS NULL")
    long countByPatientIdAndClinicIdAndStatusInAndScheduledTimeAfter(
        @Param("patientId") UUID patientId,
        @Param("clinicId") UUID clinicId,
        @Param("statuses") List<String> statuses,
        @Param("after") LocalDateTime after
    );
}
