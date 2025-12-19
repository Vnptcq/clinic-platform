package com.hustle.clinic.modules.appointment.repository;

import com.hustle.clinic.modules.appointment.entity.Queue;
import com.hustle.clinic.modules.appointment.enums.QueueStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface QueueRepository extends JpaRepository<Queue, UUID> {

    /**
     * Find queue by ID and clinic (multi-tenant scoping)
     */
    @Query("SELECT q FROM Queue q WHERE q.id = :id AND q.clinicId = :clinicId AND q.deletedAt IS NULL")
    Optional<Queue> findByIdAndClinicId(@Param("id") UUID id, @Param("clinicId") UUID clinicId);

    /**
     * Find queue by appointment ID and clinic
     */
    @Query("SELECT q FROM Queue q WHERE q.appointmentId = :appointmentId AND q.clinicId = :clinicId AND q.deletedAt IS NULL")
    Optional<Queue> findByAppointmentIdAndClinicId(@Param("appointmentId") UUID appointmentId, @Param("clinicId") UUID clinicId);

    /**
     * Find all queues for a clinic with pagination
     */
    @Query("SELECT q FROM Queue q WHERE q.clinicId = :clinicId AND q.deletedAt IS NULL")
    Page<Queue> findByClinicId(@Param("clinicId") UUID clinicId, Pageable pageable);

    /**
     * Find queues by date and clinic
     */
    @Query("SELECT q FROM Queue q WHERE q.queueDate = :date AND q.clinicId = :clinicId AND q.deletedAt IS NULL ORDER BY q.queueNumber")
    List<Queue> findByQueueDateAndClinicId(@Param("date") LocalDate date, @Param("clinicId") UUID clinicId);

    /**
     * Find queues by status, date and clinic
     */
    @Query("SELECT q FROM Queue q WHERE q.status = :status AND q.queueDate = :date AND q.clinicId = :clinicId AND q.deletedAt IS NULL ORDER BY q.queueNumber")
    List<Queue> findByStatusAndQueueDateAndClinicId(
        @Param("status") QueueStatus status,
        @Param("date") LocalDate date,
        @Param("clinicId") UUID clinicId
    );

    /**
     * Get the maximum queue number for a specific date and clinic
     * Used for generating the next queue number
     */
    @Query("SELECT COALESCE(MAX(q.queueNumber), 0) FROM Queue q WHERE q.queueDate = :date AND q.clinicId = :clinicId AND q.deletedAt IS NULL")
    Integer getMaxQueueNumberForDate(@Param("date") LocalDate date, @Param("clinicId") UUID clinicId);

    /**
     * Count queues waiting for a specific date and clinic
     */
    @Query("SELECT COUNT(q) FROM Queue q WHERE q.status = 'WAITING' AND q.queueDate = :date AND q.clinicId = :clinicId AND q.deletedAt IS NULL")
    Long countWaitingQueuesByDateAndClinicId(@Param("date") LocalDate date, @Param("clinicId") UUID clinicId);
}
