package com.hustle.clinic.modules.clinic.service.impl;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hustle.clinic.common.exception.ResourceNotFoundException;
import com.hustle.clinic.common.exception.ValidationException;
import com.hustle.clinic.modules.clinic.dto.ClinicResponse;
import com.hustle.clinic.modules.clinic.dto.CreateClinicRequest;
import com.hustle.clinic.modules.clinic.dto.UpdateClinicRequest;
import com.hustle.clinic.modules.clinic.entity.Clinic;
import com.hustle.clinic.modules.clinic.mapper.ClinicMapper;
import com.hustle.clinic.modules.clinic.repository.ClinicRepository;
import com.hustle.clinic.modules.clinic.service.ClinicService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Implementation of clinic service
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class ClinicServiceImpl implements ClinicService {
    
    private final ClinicRepository clinicRepository;
    private final ClinicMapper clinicMapper;
    
    @Override
    @Transactional
    public ClinicResponse createClinic(CreateClinicRequest request) {
        log.info("Creating new clinic with code: {}", request.code());
        
        // Validate unique code
        if (clinicRepository.existsByCode(request.code())) {
            throw new ValidationException("Clinic code already exists: " + request.code());
        }
        
        Clinic clinic = clinicMapper.toEntity(request);
        Clinic savedClinic = clinicRepository.save(clinic);
        
        log.info("Clinic created successfully with ID: {}", savedClinic.getId());
        return clinicMapper.toResponse(savedClinic);
    }
    
    @Override
    public ClinicResponse getClinicById(UUID id) {
        log.debug("Fetching clinic by ID: {}", id);
        
        Clinic clinic = clinicRepository.findById(id)
            .filter(c -> c.getDeletedAt() == null)
            .orElseThrow(() -> new ResourceNotFoundException("Clinic not found with ID: " + id));
        
        return clinicMapper.toResponse(clinic);
    }
    
    @Override
    public ClinicResponse getClinicByCode(String code) {
        log.debug("Fetching clinic by code: {}", code);
        
        Clinic clinic = clinicRepository.findByCode(code)
            .filter(c -> c.getDeletedAt() == null)
            .orElseThrow(() -> new ResourceNotFoundException("Clinic not found with code: " + code));
        
        return clinicMapper.toResponse(clinic);
    }
    
    @Override
    public List<ClinicResponse> getAllClinics() {
        log.debug("Fetching all clinics");
        
        return clinicRepository.findAllActive().stream()
            .map(clinicMapper::toResponse)
            .toList();
    }
    
    @Override
    @Transactional
    public ClinicResponse updateClinic(UUID id, UpdateClinicRequest request) {
        log.info("Updating clinic with ID: {}", id);
        
        Clinic clinic = clinicRepository.findById(id)
            .filter(c -> c.getDeletedAt() == null)
            .orElseThrow(() -> new ResourceNotFoundException("Clinic not found with ID: " + id));
        
        // Update only provided fields
        if (request.name() != null) {
            clinic.setName(request.name());
        }
        if (request.address() != null) {
            clinic.setAddress(request.address());
        }
        if (request.phone() != null) {
            clinic.setPhone(request.phone());
        }
        if (request.email() != null) {
            clinic.setEmail(request.email());
        }
        if (request.status() != null) {
            clinic.setStatus(request.status());
        }
        
        Clinic updatedClinic = clinicRepository.save(clinic);
        log.info("Clinic updated successfully: {}", id);
        
        return clinicMapper.toResponse(updatedClinic);
    }
    
    @Override
    @Transactional
    public void deleteClinic(UUID id) {
        log.info("Soft deleting clinic with ID: {}", id);
        
        Clinic clinic = clinicRepository.findById(id)
            .filter(c -> c.getDeletedAt() == null)
            .orElseThrow(() -> new ResourceNotFoundException("Clinic not found with ID: " + id));
        
        clinic.delete();
        clinicRepository.save(clinic);
        
        log.info("Clinic soft deleted successfully: {}", id);
    }
}
