package com.hustle.clinic.modules.staff.repository;

import com.hustle.clinic.common.enums.EmploymentStatus;
import com.hustle.clinic.common.enums.StaffType;
import com.hustle.clinic.modules.staff.entity.Staff;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for Staff entity operations
 */
@Repository
public interface StaffRepository extends JpaRepository<Staff, UUID> {
    
    /**
     * Find all staff for a specific clinic
     * 
     * @param clinicId Clinic UUID
     * @return List of staff
     */
    @Query("SELECT s FROM Staff s WHERE s.clinic.id = :clinicId AND s.deletedAt IS NULL ORDER BY s.user.username")
    List<Staff> findByClinicId(@Param("clinicId") UUID clinicId);
    
    /**
     * Find staff by user and clinic
     * 
     * @param userId User UUID
     * @param clinicId Clinic UUID
     * @return Optional containing staff if found
     */
    @Query("SELECT s FROM Staff s WHERE s.user.id = :userId AND s.clinic.id = :clinicId AND s.deletedAt IS NULL")
    Optional<Staff> findByUserIdAndClinicId(@Param("userId") UUID userId, @Param("clinicId") UUID clinicId);
    
    /**
     * Find all staff for a specific user (across all clinics)
     * 
     * @param userId User UUID
     * @return List of staff assignments
     */
    @Query("SELECT s FROM Staff s WHERE s.user.id = :userId AND s.deletedAt IS NULL ORDER BY s.clinic.name")
    List<Staff> findByUserId(@Param("userId") UUID userId);
    
    /**
     * Find staff by clinic and staff type
     * 
     * @param clinicId Clinic UUID
     * @param staffType Staff type
     * @return List of staff
     */
    @Query("SELECT s FROM Staff s WHERE s.clinic.id = :clinicId AND s.staffType = :staffType AND s.deletedAt IS NULL ORDER BY s.user.username")
    List<Staff> findByClinicIdAndStaffType(@Param("clinicId") UUID clinicId, @Param("staffType") StaffType staffType);
    
    /**
     * Find staff by department
     * 
     * @param departmentId Department UUID
     * @return List of staff
     */
    @Query("SELECT s FROM Staff s WHERE s.department.id = :departmentId AND s.deletedAt IS NULL ORDER BY s.user.username")
    List<Staff> findByDepartmentId(@Param("departmentId") UUID departmentId);
    
    /**
     * Find staff by ID with user, clinic, and department loaded
     * 
     * @param id Staff UUID
     * @return Optional containing staff
     */
    @Query("SELECT s FROM Staff s LEFT JOIN FETCH s.user LEFT JOIN FETCH s.clinic LEFT JOIN FETCH s.department WHERE s.id = :id AND s.deletedAt IS NULL")
    Optional<Staff> findByIdWithRelations(@Param("id") UUID id);
    
    /**
     * Check if user already has staff assignment at clinic
     * 
     * @param userId User UUID
     * @param clinicId Clinic UUID
     * @return true if assignment exists
     */
    @Query("SELECT CASE WHEN COUNT(s) > 0 THEN true ELSE false END FROM Staff s WHERE s.user.id = :userId AND s.clinic.id = :clinicId AND s.deletedAt IS NULL")
    boolean existsByUserIdAndClinicId(@Param("userId") UUID userId, @Param("clinicId") UUID clinicId);
    
    /**
     * Find active staff by clinic
     * 
     * @param clinicId Clinic UUID
     * @param status Employment status
     * @return List of active staff
     */
    @Query("SELECT s FROM Staff s WHERE s.clinic.id = :clinicId AND s.employmentStatus = :status AND s.deletedAt IS NULL ORDER BY s.user.username")
    List<Staff> findByClinicIdAndEmploymentStatus(@Param("clinicId") UUID clinicId, @Param("status") EmploymentStatus status);
}
