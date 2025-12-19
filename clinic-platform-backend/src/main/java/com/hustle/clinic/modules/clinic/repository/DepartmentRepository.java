package com.hustle.clinic.modules.clinic.repository;

import com.hustle.clinic.modules.clinic.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for Department entity operations
 */
@Repository
public interface DepartmentRepository extends JpaRepository<Department, UUID> {
    
    /**
     * Find all departments for a specific clinic
     * 
     * @param clinicId Clinic UUID
     * @return List of departments
     */
    @Query("SELECT d FROM Department d WHERE d.clinic.id = :clinicId AND d.deletedAt IS NULL ORDER BY d.name")
    List<Department> findByClinicId(@Param("clinicId") UUID clinicId);
    
    /**
     * Find department by code within a clinic
     * 
     * @param clinicId Clinic UUID
     * @param code Department code
     * @return Optional containing department if found
     */
    @Query("SELECT d FROM Department d WHERE d.clinic.id = :clinicId AND d.code = :code AND d.deletedAt IS NULL")
    Optional<Department> findByClinicIdAndCode(@Param("clinicId") UUID clinicId, @Param("code") String code);
    
    /**
     * Check if department code exists within a clinic
     * 
     * @param clinicId Clinic UUID
     * @param code Department code
     * @return true if code exists
     */
    @Query("SELECT CASE WHEN COUNT(d) > 0 THEN true ELSE false END FROM Department d WHERE d.clinic.id = :clinicId AND d.code = :code AND d.deletedAt IS NULL")
    boolean existsByClinicIdAndCode(@Param("clinicId") UUID clinicId, @Param("code") String code);
    
    /**
     * Find department by ID with clinic loaded
     * 
     * @param id Department UUID
     * @return Optional containing department
     */
    @Query("SELECT d FROM Department d LEFT JOIN FETCH d.clinic WHERE d.id = :id AND d.deletedAt IS NULL")
    Optional<Department> findByIdWithClinic(@Param("id") UUID id);
}
