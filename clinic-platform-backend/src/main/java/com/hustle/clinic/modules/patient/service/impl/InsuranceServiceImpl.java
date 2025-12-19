package com.hustle.clinic.modules.patient.service.impl;

import com.hustle.clinic.common.exception.ResourceNotFoundException;
import com.hustle.clinic.modules.patient.dto.CreateInsuranceRequest;
import com.hustle.clinic.modules.patient.dto.InsuranceResponse;
import com.hustle.clinic.modules.patient.dto.UpdateInsuranceRequest;
import com.hustle.clinic.modules.patient.entity.Insurance;
import com.hustle.clinic.modules.patient.entity.Patient;
import com.hustle.clinic.modules.patient.mapper.InsuranceMapper;
import com.hustle.clinic.modules.patient.repository.InsuranceRepository;
import com.hustle.clinic.modules.patient.repository.PatientRepository;
import com.hustle.clinic.modules.patient.service.InsuranceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service implementation for Insurance operations
 */
@Service
@RequiredArgsConstructor
public class InsuranceServiceImpl implements InsuranceService {

    private final InsuranceRepository insuranceRepository;
    private final PatientRepository patientRepository;
    private final InsuranceMapper insuranceMapper;

    @Override
    @Transactional
    public InsuranceResponse createInsurance(CreateInsuranceRequest request) {
        // Validate patient exists
        Patient patient = patientRepository.findById(request.patientId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with ID: " + request.patientId()));

        // Check if patient is soft deleted
        if (patient.getDeletedAt() != null) {
            throw new IllegalStateException("Cannot create insurance for deleted patient");
        }

        // Check if policy number already exists for this patient
        if (insuranceRepository.existsByPatientIdAndPolicyNumber(request.patientId(), request.policyNumber())) {
            throw new IllegalStateException("Policy number already exists for this patient");
        }

        // If this is primary, unset other primary insurances
        if (Boolean.TRUE.equals(request.isPrimary())) {
            insuranceRepository.findPrimaryByPatientId(request.patientId())
                    .ifPresent(existingPrimary -> {
                        existingPrimary.setIsPrimary(false);
                        insuranceRepository.save(existingPrimary);
                    });
        }

        // Create insurance
        Insurance insurance = insuranceMapper.toEntity(request);
        insurance.setPatient(patient);

        Insurance savedInsurance = insuranceRepository.save(insurance);
        return insuranceMapper.toResponse(savedInsurance);
    }

    @Override
    @Transactional(readOnly = true)
    public InsuranceResponse getInsuranceById(UUID id) {
        Insurance insurance = insuranceRepository.findByIdAndNotDeleted(id)
                .orElseThrow(() -> new ResourceNotFoundException("Insurance not found with ID: " + id));
        return insuranceMapper.toResponse(insurance);
    }

    @Override
    @Transactional(readOnly = true)
    public List<InsuranceResponse> getInsurancesByPatientId(UUID patientId) {
        // Validate patient exists
        if (!patientRepository.existsById(patientId)) {
            throw new ResourceNotFoundException("Patient not found with ID: " + patientId);
        }

        return insuranceRepository.findByPatientId(patientId).stream()
                .map(insuranceMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<InsuranceResponse> getValidInsurancesByPatientId(UUID patientId) {
        // Validate patient exists
        if (!patientRepository.existsById(patientId)) {
            throw new ResourceNotFoundException("Patient not found with ID: " + patientId);
        }

        return insuranceRepository.findValidByPatientId(patientId).stream()
                .map(insuranceMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public InsuranceResponse getPrimaryInsuranceByPatientId(UUID patientId) {
        // Validate patient exists
        if (!patientRepository.existsById(patientId)) {
            throw new ResourceNotFoundException("Patient not found with ID: " + patientId);
        }

        return insuranceRepository.findPrimaryByPatientId(patientId)
                .map(insuranceMapper::toResponse)
                .orElse(null);
    }

    @Override
    @Transactional
    public InsuranceResponse updateInsurance(UUID id, UpdateInsuranceRequest request) {
        Insurance insurance = insuranceRepository.findByIdAndNotDeleted(id)
                .orElseThrow(() -> new ResourceNotFoundException("Insurance not found with ID: " + id));

        // If setting as primary, unset other primary insurances for this patient
        if (Boolean.TRUE.equals(request.isPrimary()) && !Boolean.TRUE.equals(insurance.getIsPrimary())) {
            insuranceRepository.findPrimaryByPatientId(insurance.getPatient().getId())
                    .ifPresent(existingPrimary -> {
                        if (!existingPrimary.getId().equals(id)) {
                            existingPrimary.setIsPrimary(false);
                            insuranceRepository.save(existingPrimary);
                        }
                    });
        }

        // Update fields
        if (request.provider() != null) insurance.setProvider(request.provider());
        if (request.policyNumber() != null) {
            // Check if new policy number already exists for this patient
            if (!request.policyNumber().equals(insurance.getPolicyNumber()) &&
                insuranceRepository.existsByPatientIdAndPolicyNumber(insurance.getPatient().getId(), request.policyNumber())) {
                throw new IllegalStateException("Policy number already exists for this patient");
            }
            insurance.setPolicyNumber(request.policyNumber());
        }
        if (request.expiryDate() != null) insurance.setExpiryDate(request.expiryDate());
        if (request.coveragePercentage() != null) insurance.setCoveragePercentage(request.coveragePercentage());
        if (request.maxCoverageAmount() != null) insurance.setMaxCoverageAmount(request.maxCoverageAmount());
        if (request.isPrimary() != null) insurance.setIsPrimary(request.isPrimary());
        if (request.notes() != null) insurance.setNotes(request.notes());

        Insurance updatedInsurance = insuranceRepository.save(insurance);
        return insuranceMapper.toResponse(updatedInsurance);
    }

    @Override
    @Transactional
    public void deleteInsurance(UUID id) {
        Insurance insurance = insuranceRepository.findByIdAndNotDeleted(id)
                .orElseThrow(() -> new ResourceNotFoundException("Insurance not found with ID: " + id));

        // Soft delete
        insurance.delete();
        insuranceRepository.save(insurance);
    }
}
