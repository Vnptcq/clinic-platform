package com.hustle.clinic.modules.insurance.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.hustle.clinic.modules.insurance.entity.InsurancePolicy;
import com.hustle.clinic.modules.insurance.enums.InsurancePolicyStatus;

public interface InsurancePolicyRepository extends JpaRepository<InsurancePolicy, UUID> {
    
    Optional<InsurancePolicy> findByIdAndClinicId(UUID id, UUID clinicId);
    
    List<InsurancePolicy> findByPatientIdAndStatus(UUID patientId, InsurancePolicyStatus status);
    
    @Query("SELECT ip FROM InsurancePolicy ip WHERE ip.patientId = :patientId " +
           "AND ip.status = 'ACTIVE' " +
           "AND ip.validFrom <= CURRENT_DATE " +
           "AND ip.validTo >= CURRENT_DATE")
    List<InsurancePolicy> findActiveByPatientId(@Param("patientId") UUID patientId);
    
    boolean existsByPolicyNumberAndClinicId(String policyNumber, UUID clinicId);
    
    @Query("SELECT ip FROM InsurancePolicy ip WHERE ip.patientId = :patientId " +
           "AND ip.status = :status " +
           "AND ip.validFrom <= :date " +
           "AND ip.validTo >= :date")
    List<InsurancePolicy> findByPatientIdAndStatusAndValidDate(
        @Param("patientId") Long patientId,
        @Param("status") InsurancePolicyStatus status,
        @Param("date") LocalDate date
    );
}
