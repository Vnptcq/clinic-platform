package com.hustle.clinic.modules.staff.repository;

import com.hustle.clinic.modules.staff.entity.WorkShift;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for WorkShift entity operations
 */
@Repository
public interface WorkShiftRepository extends JpaRepository<WorkShift, UUID> {
    
    /**
     * Find all work shifts for a specific staff member
     * 
     * @param staffId Staff UUID
     * @return List of work shifts
     */
    @Query("SELECT w FROM WorkShift w WHERE w.staff.id = :staffId AND w.deletedAt IS NULL ORDER BY w.dayOfWeek, w.startTime")
    List<WorkShift> findByStaffId(@Param("staffId") UUID staffId);
    
    /**
     * Find all work shifts for a specific clinic
     * 
     * @param clinicId Clinic UUID
     * @return List of work shifts
     */
    @Query("SELECT w FROM WorkShift w WHERE w.clinic.id = :clinicId AND w.deletedAt IS NULL ORDER BY w.dayOfWeek, w.startTime")
    List<WorkShift> findByClinicId(@Param("clinicId") UUID clinicId);
    
    /**
     * Find work shifts for staff on a specific day
     * 
     * @param staffId Staff UUID
     * @param dayOfWeek Day of the week
     * @return List of work shifts
     */
    @Query("SELECT w FROM WorkShift w WHERE w.staff.id = :staffId AND w.dayOfWeek = :dayOfWeek AND w.deletedAt IS NULL ORDER BY w.startTime")
    List<WorkShift> findByStaffIdAndDayOfWeek(@Param("staffId") UUID staffId, @Param("dayOfWeek") DayOfWeek dayOfWeek);
    
    /**
     * Find work shift by ID with staff and clinic loaded
     * 
     * @param id WorkShift UUID
     * @return Optional containing work shift
     */
    @Query("SELECT w FROM WorkShift w LEFT JOIN FETCH w.staff LEFT JOIN FETCH w.clinic WHERE w.id = :id AND w.deletedAt IS NULL")
    Optional<WorkShift> findByIdWithRelations(@Param("id") UUID id);
    
    /**
     * Check for overlapping shifts for the same staff on the same day
     * 
     * @param staffId Staff UUID
     * @param dayOfWeek Day of the week
     * @param startTime Start time
     * @param endTime End time
     * @param excludeId Optional shift ID to exclude (for updates)
     * @return true if overlapping shift exists
     */
    @Query("SELECT CASE WHEN COUNT(w) > 0 THEN true ELSE false END FROM WorkShift w " +
           "WHERE w.staff.id = :staffId " +
           "AND w.dayOfWeek = :dayOfWeek " +
           "AND w.deletedAt IS NULL " +
           "AND (:excludeId IS NULL OR w.id != :excludeId) " +
           "AND ((w.startTime < :endTime AND w.endTime > :startTime))")
    boolean hasOverlappingShift(
        @Param("staffId") UUID staffId,
        @Param("dayOfWeek") DayOfWeek dayOfWeek,
        @Param("startTime") LocalTime startTime,
        @Param("endTime") LocalTime endTime,
        @Param("excludeId") UUID excludeId
    );
}
