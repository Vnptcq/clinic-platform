package com.hustle.clinic.modules.clinic.service.impl;

import com.hustle.clinic.common.exception.ResourceNotFoundException;
import com.hustle.clinic.common.exception.ValidationException;
import com.hustle.clinic.modules.clinic.dto.CreateDepartmentRequest;
import com.hustle.clinic.modules.clinic.dto.DepartmentResponse;
import com.hustle.clinic.modules.clinic.dto.UpdateDepartmentRequest;
import com.hustle.clinic.modules.clinic.entity.Clinic;
import com.hustle.clinic.modules.clinic.entity.Department;
import com.hustle.clinic.modules.clinic.mapper.DepartmentMapper;
import com.hustle.clinic.modules.clinic.repository.ClinicRepository;
import com.hustle.clinic.modules.clinic.repository.DepartmentRepository;
import com.hustle.clinic.modules.clinic.service.DepartmentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Implementation of department service
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class DepartmentServiceImpl implements DepartmentService {
    
    private final DepartmentRepository departmentRepository;
    private final ClinicRepository clinicRepository;
    private final DepartmentMapper departmentMapper;
    
    @Override
    @Transactional
    public DepartmentResponse createDepartment(CreateDepartmentRequest request) {
        log.info("Creating new department with code: {} for clinic: {}", request.code(), request.clinicId());
        
        // Validate clinic exists
        Clinic clinic = clinicRepository.findById(request.clinicId())
            .filter(c -> c.getDeletedAt() == null)
            .orElseThrow(() -> new ResourceNotFoundException("Clinic not found with ID: " + request.clinicId()));
        
        // Validate unique code per clinic
        if (departmentRepository.existsByClinicIdAndCode(request.clinicId(), request.code())) {
            throw new ValidationException("Department code already exists in this clinic: " + request.code());
        }
        
        Department department = Department.builder()
            .name(request.name())
            .code(request.code())
            .clinic(clinic)
            .description(request.description())
            .build();
        
        Department savedDepartment = departmentRepository.save(department);
        log.info("Department created successfully with ID: {}", savedDepartment.getId());
        
        return departmentMapper.toResponse(savedDepartment);
    }
    
    @Override
    public DepartmentResponse getDepartmentById(UUID id) {
        log.debug("Fetching department by ID: {}", id);
        
        Department department = departmentRepository.findByIdWithClinic(id)
            .orElseThrow(() -> new ResourceNotFoundException("Department not found with ID: " + id));
        
        return departmentMapper.toResponse(department);
    }
    
    @Override
    public List<DepartmentResponse> getDepartmentsByClinicId(UUID clinicId) {
        log.debug("Fetching departments for clinic: {}", clinicId);
        
        // Validate clinic exists
        if (!clinicRepository.existsById(clinicId)) {
            throw new ResourceNotFoundException("Clinic not found with ID: " + clinicId);
        }
        
        return departmentRepository.findByClinicId(clinicId).stream()
            .map(departmentMapper::toResponse)
            .toList();
    }
    
    @Override
    @Transactional
    public DepartmentResponse updateDepartment(UUID id, UpdateDepartmentRequest request) {
        log.info("Updating department with ID: {}", id);
        
        Department department = departmentRepository.findByIdWithClinic(id)
            .orElseThrow(() -> new ResourceNotFoundException("Department not found with ID: " + id));
        
        // Update only provided fields
        if (request.name() != null) {
            department.setName(request.name());
        }
        if (request.description() != null) {
            department.setDescription(request.description());
        }
        
        Department updatedDepartment = departmentRepository.save(department);
        log.info("Department updated successfully: {}", id);
        
        return departmentMapper.toResponse(updatedDepartment);
    }
    
    @Override
    @Transactional
    public void deleteDepartment(UUID id) {
        log.info("Soft deleting department with ID: {}", id);
        
        Department department = departmentRepository.findById(id)
            .filter(d -> d.getDeletedAt() == null)
            .orElseThrow(() -> new ResourceNotFoundException("Department not found with ID: " + id));
        
        department.delete();
        departmentRepository.save(department);
        
        log.info("Department soft deleted successfully: {}", id);
    }
}
