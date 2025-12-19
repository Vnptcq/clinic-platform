package com.hustle.clinic.modules.patient.repository;

import com.hustle.clinic.modules.patient.entity.UserPatient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for UserPatient junction entity
 * Manages relationships between users and patients
 */
@Repository
public interface UserPatientRepository extends JpaRepository<UserPatient, UUID> {

    /**
     * Find all patients linked to a user
     */
    @Query("SELECT up FROM UserPatient up " +
           "JOIN FETCH up.patient p " +
           "WHERE up.user.id = :userId AND p.deletedAt IS NULL " +
           "ORDER BY up.linkedAt DESC")
    List<UserPatient> findByUserId(@Param("userId") UUID userId);

    /**
     * Find all users linked to a patient
     */
    @Query("SELECT up FROM UserPatient up " +
           "WHERE up.patient.id = :patientId " +
           "ORDER BY up.linkedAt DESC")
    List<UserPatient> findByPatientId(@Param("patientId") UUID patientId);

    /**
     * Check if user-patient link exists
     */
    @Query("SELECT COUNT(up) > 0 FROM UserPatient up " +
           "WHERE up.user.id = :userId AND up.patient.id = :patientId")
    boolean existsByUserIdAndPatientId(@Param("userId") UUID userId, @Param("patientId") UUID patientId);

    /**
     * Find specific user-patient relationship
     */
    @Query("SELECT up FROM UserPatient up " +
           "WHERE up.user.id = :userId AND up.patient.id = :patientId")
    Optional<UserPatient> findByUserIdAndPatientId(@Param("userId") UUID userId, @Param("patientId") UUID patientId);

    /**
     * Delete user-patient link
     */
    void deleteByUserIdAndPatientId(UUID userId, UUID patientId);
}
