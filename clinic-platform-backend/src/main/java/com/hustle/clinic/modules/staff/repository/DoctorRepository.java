package com.hustle.clinic.modules.staff.repository;

import com.hustle.clinic.modules.staff.entity.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository for Doctor entity operations
 */
@Repository
public interface DoctorRepository extends JpaRepository<Doctor, UUID> {
    
    /**
     * Find all doctors for a specific clinic
     * 
     * @param clinicId Clinic UUID
     * @return List of doctors
     */
    @Query("SELECT d FROM Doctor d WHERE d.clinic.id = :clinicId AND d.deletedAt IS NULL ORDER BY d.user.username")
    List<Doctor> findByClinicId(@Param("clinicId") UUID clinicId);
    
    /**
     * Find doctors by specialization
     * 
     * @param clinicId Clinic UUID
     * @param specialization Specialization
     * @return List of doctors
     */
    @Query("SELECT d FROM Doctor d WHERE d.clinic.id = :clinicId AND d.specialization = :specialization AND d.deletedAt IS NULL ORDER BY d.user.username")
    List<Doctor> findByClinicIdAndSpecialization(@Param("clinicId") UUID clinicId, @Param("specialization") String specialization);
}
