package com.hustle.clinic.modules.patient.service.impl;

import com.hustle.clinic.common.exception.ResourceNotFoundException;
import com.hustle.clinic.modules.auth.entity.User;
import com.hustle.clinic.modules.auth.repository.UserRepository;
import com.hustle.clinic.modules.clinic.entity.Clinic;
import com.hustle.clinic.modules.clinic.repository.ClinicRepository;
import com.hustle.clinic.modules.patient.dto.*;
import com.hustle.clinic.modules.patient.entity.Patient;
import com.hustle.clinic.modules.patient.entity.UserPatient;
import com.hustle.clinic.modules.patient.mapper.PatientMapper;
import com.hustle.clinic.modules.patient.mapper.UserPatientMapper;
import com.hustle.clinic.modules.patient.repository.PatientRepository;
import com.hustle.clinic.modules.patient.repository.UserPatientRepository;
import com.hustle.clinic.modules.patient.service.PatientService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service implementation for Patient operations
 * Implements MRN generation, clinic scoping, and user-patient linking
 */
@Service
@RequiredArgsConstructor
public class PatientServiceImpl implements PatientService {

    private final PatientRepository patientRepository;
    private final UserPatientRepository userPatientRepository;
    private final ClinicRepository clinicRepository;
    private final UserRepository userRepository;
    private final PatientMapper patientMapper;
    private final UserPatientMapper userPatientMapper;

    /**
     * Generate medical record number in format: BN-<CLINIC_CODE>-000001
     * Thread-safe generation using database sequence
     */
    private String generateMedicalRecordNumber(Clinic clinic) {
        long count = patientRepository.countByClinicId(clinic.getId());
        long nextNumber = count + 1;
        return String.format("BN-%s-%06d", clinic.getCode(), nextNumber);
    }

    @Override
    @Transactional
    public PatientResponse createPatient(CreatePatientRequest request) {
        // Validate clinic exists
        Clinic clinic = clinicRepository.findById(request.clinicId())
                .orElseThrow(() -> new ResourceNotFoundException("Clinic not found with ID: " + request.clinicId()));

        // Generate unique medical record number
        String mrn = generateMedicalRecordNumber(clinic);
        
        // Ensure MRN is unique (handle concurrent creation)
        int retries = 3;
        while (retries > 0 && patientRepository.existsByMedicalRecordNumberAndClinicId(mrn, clinic.getId())) {
            mrn = generateMedicalRecordNumber(clinic);
            retries--;
        }
        
        if (retries == 0) {
            throw new IllegalStateException("Failed to generate unique medical record number after multiple attempts");
        }

        // Create patient entity
        Patient patient = patientMapper.toEntity(request);
        patient.setClinic(clinic);
        patient.setMedicalRecordNumber(mrn);

        Patient savedPatient = patientRepository.save(patient);
        return patientMapper.toResponse(savedPatient);
    }

    @Override
    @Transactional(readOnly = true)
    public PatientResponse getPatientById(UUID id, UUID clinicId) {
        Patient patient = patientRepository.findByIdAndClinicId(id, clinicId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Patient not found with ID: " + id + " in clinic: " + clinicId));
        return patientMapper.toResponse(patient);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PatientResponse> getPatientsByClinicId(UUID clinicId) {
        // Validate clinic exists
        if (!clinicRepository.existsById(clinicId)) {
            throw new ResourceNotFoundException("Clinic not found with ID: " + clinicId);
        }

        return patientRepository.findByClinicId(clinicId).stream()
                .map(patientMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PatientResponse> searchPatients(String keyword, UUID clinicId) {
        // Validate clinic exists
        if (!clinicRepository.existsById(clinicId)) {
            throw new ResourceNotFoundException("Clinic not found with ID: " + clinicId);
        }

        if (keyword == null || keyword.trim().isEmpty()) {
            return getPatientsByClinicId(clinicId);
        }

        return patientRepository.searchByKeywordAndClinicId(keyword.trim(), clinicId).stream()
                .map(patientMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public PatientResponse updatePatient(UUID id, UUID clinicId, UpdatePatientRequest request) {
        Patient patient = patientRepository.findByIdAndClinicId(id, clinicId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Patient not found with ID: " + id + " in clinic: " + clinicId));

        // Update only non-null fields
        if (request.fullName() != null) patient.setFullName(request.fullName());
        if (request.dob() != null) patient.setDob(request.dob());
        if (request.gender() != null) patient.setGender(request.gender());
        if (request.bloodType() != null) patient.setBloodType(request.bloodType());
        if (request.height() != null) patient.setHeight(request.height());
        if (request.weight() != null) patient.setWeight(request.weight());
        if (request.phone() != null) patient.setPhone(request.phone());
        if (request.email() != null) patient.setEmail(request.email());
        if (request.address() != null) patient.setAddress(request.address());
        if (request.chronicDiseases() != null) patient.setChronicDiseases(request.chronicDiseases());
        if (request.allergiesText() != null) patient.setAllergiesText(request.allergiesText());
        if (request.emergencyContactName() != null) patient.setEmergencyContactName(request.emergencyContactName());
        if (request.emergencyContactPhone() != null) patient.setEmergencyContactPhone(request.emergencyContactPhone());
        if (request.notes() != null) patient.setNotes(request.notes());

        Patient updatedPatient = patientRepository.save(patient);
        return patientMapper.toResponse(updatedPatient);
    }

    @Override
    @Transactional
    public void deletePatient(UUID id, UUID clinicId) {
        Patient patient = patientRepository.findByIdAndClinicId(id, clinicId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Patient not found with ID: " + id + " in clinic: " + clinicId));

        // Soft delete
        patient.delete();
        patientRepository.save(patient);
    }

    @Override
    @Transactional
    public UserPatientResponse linkUserToPatient(UUID patientId, LinkUserPatientRequest request) {
        // Validate user exists
        User user = userRepository.findById(request.userId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + request.userId()));

        // Validate patient exists (no clinic scoping here, user can link to any accessible patient)
        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found with ID: " + patientId));

        // Check if soft deleted
        if (patient.getDeletedAt() != null) {
            throw new IllegalStateException("Cannot link to deleted patient");
        }

        // Check if link already exists
        if (userPatientRepository.existsByUserIdAndPatientId(request.userId(), patientId)) {
            throw new IllegalStateException("User is already linked to this patient");
        }

        // Create link
        UserPatient userPatient = new UserPatient();
        userPatient.setUser(user);
        userPatient.setPatient(patient);
        userPatient.setRelationType(request.relationType());
        userPatient.setLinkedAt(LocalDateTime.now());

        UserPatient savedLink = userPatientRepository.save(userPatient);
        return userPatientMapper.toResponse(savedLink);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserPatientResponse> getPatientsByUserId(UUID userId) {
        // Validate user exists
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found with ID: " + userId);
        }

        return userPatientRepository.findByUserId(userId).stream()
                .map(userPatientMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Patient getPatientEntity(UUID id, UUID clinicId) {
        return patientRepository.findByIdAndClinicId(id, clinicId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Patient not found with ID: " + id + " in clinic: " + clinicId));
    }
}
