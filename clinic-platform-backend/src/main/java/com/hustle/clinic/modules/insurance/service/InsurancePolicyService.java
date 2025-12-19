package com.hustle.clinic.modules.insurance.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hustle.clinic.modules.insurance.dto.AddInsuranceCoverageRequest;
import com.hustle.clinic.modules.insurance.dto.CreateInsurancePolicyRequest;
import com.hustle.clinic.modules.insurance.dto.InsurancePolicyResponse;
import com.hustle.clinic.modules.insurance.entity.InsuranceCoverage;
import com.hustle.clinic.modules.insurance.entity.InsurancePolicy;
import com.hustle.clinic.modules.insurance.enums.InsuranceCoverageType;
import com.hustle.clinic.modules.insurance.enums.InsurancePolicyStatus;
import com.hustle.clinic.modules.insurance.exception.InsurancePolicyInactiveException;
import com.hustle.clinic.modules.insurance.exception.InsurancePolicyNotFoundException;
import com.hustle.clinic.modules.insurance.mapper.InsurancePolicyMapper;
import com.hustle.clinic.modules.insurance.repository.InsuranceCoverageRepository;
import com.hustle.clinic.modules.insurance.repository.InsurancePolicyRepository;
import com.hustle.clinic.modules.service.repository.ServiceCatalogRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class InsurancePolicyService {
    
    private final InsurancePolicyRepository policyRepository;
    private final InsuranceCoverageRepository coverageRepository;
    private final ServiceCatalogRepository serviceCatalogRepository;
    private final InsurancePolicyMapper policyMapper;
    
    @Transactional
    public InsurancePolicyResponse createPolicy(UUID clinicId, CreateInsurancePolicyRequest request) {
        // Validate unique policy number
        if (policyRepository.existsByPolicyNumberAndClinicId(request.policyNumber(), clinicId)) {
            throw new IllegalArgumentException("Policy number already exists: " + request.policyNumber());
        }
        
        // Validate dates
        if (!request.validTo().isAfter(request.validFrom())) {
            throw new IllegalArgumentException("validTo must be after validFrom");
        }
        
        InsurancePolicy policy = InsurancePolicy.builder()
            .clinicId(clinicId)
            .providerName(request.providerName())
            .policyNumber(request.policyNumber())
            .patientId(request.patientId())
            .validFrom(request.validFrom())
            .validTo(request.validTo())
            .status(InsurancePolicyStatus.ACTIVE)
            .build();
        
        policy = policyRepository.save(policy);
        
        return policyMapper.toResponse(policy);
    }
    
    @Transactional
    public InsurancePolicyResponse activatePolicy(UUID clinicId, UUID policyId) {
        InsurancePolicy policy = policyRepository.findByIdAndClinicId(policyId, clinicId)
            .orElseThrow(() -> new InsurancePolicyNotFoundException(policyId));
        
        if (!policy.getStatus().canBeUsedForClaim()) {
            throw new InsurancePolicyInactiveException("Cannot activate policy with status: " + policy.getStatus());
        }
        
        policy.setStatus(InsurancePolicyStatus.ACTIVE);
        policy = policyRepository.save(policy);
        
        return policyMapper.toResponse(policy);
    }
    
    @Transactional
    public InsurancePolicyResponse suspendPolicy(UUID clinicId, UUID policyId) {
        InsurancePolicy policy = policyRepository.findByIdAndClinicId(policyId, clinicId)
            .orElseThrow(() -> new InsurancePolicyNotFoundException(policyId));
        
        policy.setStatus(InsurancePolicyStatus.SUSPENDED);
        policy = policyRepository.save(policy);
        
        return policyMapper.toResponse(policy);
    }
    
    @Transactional
    public void addCoverage(UUID clinicId, UUID policyId, AddInsuranceCoverageRequest request) {
        // Validate policy exists
        InsurancePolicy policy = policyRepository.findByIdAndClinicId(policyId, clinicId)
            .orElseThrow(() -> new InsurancePolicyNotFoundException(policyId));
        
        // Validate service catalog exists
        if (!serviceCatalogRepository.existsById(request.serviceCatalogId())) {
            throw new IllegalArgumentException("Service catalog not found: " + request.serviceCatalogId());
        }
        
        // Validate coverage value
        if (request.coverageType() == InsuranceCoverageType.PERCENTAGE) {
            if (request.coverageValue().compareTo(BigDecimal.ZERO) <= 0 ||
                request.coverageValue().compareTo(new BigDecimal("100")) > 0) {
                throw new IllegalArgumentException("PERCENTAGE coverage must be between 0 and 100");
            }
        } else if (request.coverageType() == InsuranceCoverageType.FIXED_AMOUNT) {
            if (request.coverageValue().compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("FIXED_AMOUNT coverage must be greater than 0");
            }
        }
        
        InsuranceCoverage coverage = InsuranceCoverage.builder()
            .policyId(policyId)
            .serviceCatalogId(request.serviceCatalogId())
            .coverageType(request.coverageType())
            .coverageValue(request.coverageValue())
            .maxAmountPerService(request.maxAmountPerService())
            .build();
        
        coverageRepository.save(coverage);
    }
    
    @Transactional(readOnly = true)
    public InsurancePolicyResponse getPolicyById(UUID clinicId, UUID policyId) {
        InsurancePolicy policy = policyRepository.findByIdAndClinicId(policyId, clinicId)
            .orElseThrow(() -> new InsurancePolicyNotFoundException(policyId));
        
        return policyMapper.toResponse(policy);
    }
    
    @Transactional(readOnly = true)
    public List<InsurancePolicyResponse> getPoliciesByPatientId(UUID patientId) {
        List<InsurancePolicy> policies = policyRepository.findActiveByPatientId(patientId);
        return policies.stream()
            .map(policyMapper::toResponse)
            .collect(Collectors.toList());
    }
}
