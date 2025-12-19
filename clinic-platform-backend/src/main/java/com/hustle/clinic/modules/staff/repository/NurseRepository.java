package com.hustle.clinic.modules.staff.repository;

import com.hustle.clinic.modules.staff.entity.Nurse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository for Nurse entity operations
 */
@Repository
public interface NurseRepository extends JpaRepository<Nurse, UUID> {
    
    /**
     * Find all nurses for a specific clinic
     * 
     * @param clinicId Clinic UUID
     * @return List of nurses
     */
    @Query("SELECT n FROM Nurse n WHERE n.clinic.id = :clinicId AND n.deletedAt IS NULL ORDER BY n.user.username")
    List<Nurse> findByClinicId(@Param("clinicId") UUID clinicId);
    
    /**
     * Find nurses by certification
     * 
     * @param clinicId Clinic UUID
     * @param certification Certification
     * @return List of nurses
     */
    @Query("SELECT n FROM Nurse n WHERE n.clinic.id = :clinicId AND n.certification = :certification AND n.deletedAt IS NULL ORDER BY n.user.username")
    List<Nurse> findByClinicIdAndCertification(@Param("clinicId") UUID clinicId, @Param("certification") String certification);
}
