package com.hustle.clinic.modules.staff.service.impl;

import com.hustle.clinic.common.enums.EmploymentStatus;
import com.hustle.clinic.common.exception.ResourceNotFoundException;
import com.hustle.clinic.common.exception.ValidationException;
import com.hustle.clinic.modules.auth.entity.User;
import com.hustle.clinic.modules.auth.repository.UserRepository;
import com.hustle.clinic.modules.clinic.entity.Clinic;
import com.hustle.clinic.modules.clinic.entity.Department;
import com.hustle.clinic.modules.clinic.repository.ClinicRepository;
import com.hustle.clinic.modules.clinic.repository.DepartmentRepository;
import com.hustle.clinic.modules.staff.dto.*;
import com.hustle.clinic.modules.staff.entity.Doctor;
import com.hustle.clinic.modules.staff.entity.Nurse;
import com.hustle.clinic.modules.staff.entity.Staff;
import com.hustle.clinic.modules.staff.mapper.StaffMapper;
import com.hustle.clinic.modules.staff.repository.DoctorRepository;
import com.hustle.clinic.modules.staff.repository.NurseRepository;
import com.hustle.clinic.modules.staff.repository.StaffRepository;
import com.hustle.clinic.modules.staff.service.StaffService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Implementation of staff service
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class StaffServiceImpl implements StaffService {
    
    private final StaffRepository staffRepository;
    private final DoctorRepository doctorRepository;
    private final NurseRepository nurseRepository;
    private final UserRepository userRepository;
    private final ClinicRepository clinicRepository;
    private final DepartmentRepository departmentRepository;
    private final StaffMapper staffMapper;
    
    @Override
    @Transactional
    public StaffResponse createStaff(CreateStaffRequest request) {
        log.info("Creating new staff assignment for user: {} at clinic: {}", request.userId(), request.clinicId());
        
        // Validate user exists
        User user = userRepository.findById(request.userId())
            .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + request.userId()));
        
        // Validate clinic exists
        Clinic clinic = clinicRepository.findById(request.clinicId())
            .filter(c -> c.getDeletedAt() == null)
            .orElseThrow(() -> new ResourceNotFoundException("Clinic not found with ID: " + request.clinicId()));
        
        // Validate no duplicate assignment
        if (staffRepository.existsByUserIdAndClinicId(request.userId(), request.clinicId())) {
            throw new ValidationException("User already has staff assignment at this clinic");
        }
        
        // Validate and load department if provided
        Department department = null;
        if (request.departmentId() != null) {
            department = departmentRepository.findById(request.departmentId())
                .filter(d -> d.getDeletedAt() == null)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with ID: " + request.departmentId()));
            
            // Validate department belongs to clinic
            if (!department.getClinic().getId().equals(request.clinicId())) {
                throw new ValidationException("Department does not belong to the specified clinic");
            }
        }
        
        Staff staff = Staff.builder()
            .user(user)
            .clinic(clinic)
            .department(department)
            .employeeId(request.employeeId())
            .jobTitle(request.jobTitle())
            .hireDate(request.hireDate())
            .build();
        
        Staff savedStaff = staffRepository.save(staff);
        log.info("Staff assignment created successfully with ID: {}", savedStaff.getId());
        
        return staffMapper.toResponse(savedStaff);
    }
    
    @Override
    @Transactional
    public DoctorResponse createDoctor(CreateDoctorRequest request) {
        log.info("Creating new doctor for user: {} at clinic: {}", request.userId(), request.clinicId());
        
        // Validate user exists
        User user = userRepository.findById(request.userId())
            .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + request.userId()));
        
        // Validate clinic exists
        Clinic clinic = clinicRepository.findById(request.clinicId())
            .filter(c -> c.getDeletedAt() == null)
            .orElseThrow(() -> new ResourceNotFoundException("Clinic not found with ID: " + request.clinicId()));
        
        // Validate no duplicate assignment
        if (staffRepository.existsByUserIdAndClinicId(request.userId(), request.clinicId())) {
            throw new ValidationException("User already has staff assignment at this clinic");
        }
        
        // Validate and load department if provided
        Department department = null;
        if (request.departmentId() != null) {
            department = departmentRepository.findById(request.departmentId())
                .filter(d -> d.getDeletedAt() == null)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with ID: " + request.departmentId()));
            
            if (!department.getClinic().getId().equals(request.clinicId())) {
                throw new ValidationException("Department does not belong to the specified clinic");
            }
        }
        
        Doctor doctor = Doctor.builder()
            .user(user)
            .clinic(clinic)
            .department(department)
            .employeeId(request.employeeId())
            .jobTitle(request.jobTitle())
            .hireDate(request.hireDate())
            .licenseNumber(request.licenseNumber())
            .specialization(request.specialization())
            .yearsOfExperience(request.yearsOfExperience())
            .education(request.education())
            .build();
        
        Doctor savedDoctor = doctorRepository.save(doctor);
        log.info("Doctor created successfully with ID: {}", savedDoctor.getId());
        
        return staffMapper.toDoctorResponse(savedDoctor);
    }
    
    @Override
    @Transactional
    public NurseResponse createNurse(CreateNurseRequest request) {
        log.info("Creating new nurse for user: {} at clinic: {}", request.userId(), request.clinicId());
        
        // Validate user exists
        User user = userRepository.findById(request.userId())
            .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + request.userId()));
        
        // Validate clinic exists
        Clinic clinic = clinicRepository.findById(request.clinicId())
            .filter(c -> c.getDeletedAt() == null)
            .orElseThrow(() -> new ResourceNotFoundException("Clinic not found with ID: " + request.clinicId()));
        
        // Validate no duplicate assignment
        if (staffRepository.existsByUserIdAndClinicId(request.userId(), request.clinicId())) {
            throw new ValidationException("User already has staff assignment at this clinic");
        }
        
        // Validate and load department if provided
        Department department = null;
        if (request.departmentId() != null) {
            department = departmentRepository.findById(request.departmentId())
                .filter(d -> d.getDeletedAt() == null)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with ID: " + request.departmentId()));
            
            if (!department.getClinic().getId().equals(request.clinicId())) {
                throw new ValidationException("Department does not belong to the specified clinic");
            }
        }
        
        Nurse nurse = Nurse.builder()
            .user(user)
            .clinic(clinic)
            .department(department)
            .employeeId(request.employeeId())
            .jobTitle(request.jobTitle())
            .hireDate(request.hireDate())
            .certification(request.certification())
            .level(request.level())
            .specialization(request.specialization())
            .build();
        
        Nurse savedNurse = nurseRepository.save(nurse);
        log.info("Nurse created successfully with ID: {}", savedNurse.getId());
        
        return staffMapper.toNurseResponse(savedNurse);
    }
    
    @Override
    public StaffResponse getStaffById(UUID id) {
        log.debug("Fetching staff by ID: {}", id);
        
        Staff staff = staffRepository.findByIdWithRelations(id)
            .orElseThrow(() -> new ResourceNotFoundException("Staff not found with ID: " + id));
        
        return staffMapper.toResponse(staff);
    }
    
    @Override
    public DoctorResponse getDoctorById(UUID id) {
        log.debug("Fetching doctor by ID: {}", id);
        
        Doctor doctor = doctorRepository.findById(id)
            .filter(d -> d.getDeletedAt() == null)
            .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with ID: " + id));
        
        return staffMapper.toDoctorResponse(doctor);
    }
    
    @Override
    public NurseResponse getNurseById(UUID id) {
        log.debug("Fetching nurse by ID: {}", id);
        
        Nurse nurse = nurseRepository.findById(id)
            .filter(n -> n.getDeletedAt() == null)
            .orElseThrow(() -> new ResourceNotFoundException("Nurse not found with ID: " + id));
        
        return staffMapper.toNurseResponse(nurse);
    }
    
    @Override
    public List<StaffResponse> getStaffByClinicId(UUID clinicId) {
        log.debug("Fetching staff for clinic: {}", clinicId);
        
        return staffRepository.findByClinicId(clinicId).stream()
            .map(staffMapper::toResponse)
            .toList();
    }
    
    @Override
    public List<DoctorResponse> getDoctorsByClinicId(UUID clinicId) {
        log.debug("Fetching doctors for clinic: {}", clinicId);
        
        return doctorRepository.findByClinicId(clinicId).stream()
            .map(staffMapper::toDoctorResponse)
            .toList();
    }
    
    @Override
    public List<NurseResponse> getNursesByClinicId(UUID clinicId) {
        log.debug("Fetching nurses for clinic: {}", clinicId);
        
        return nurseRepository.findByClinicId(clinicId).stream()
            .map(staffMapper::toNurseResponse)
            .toList();
    }
    
    @Override
    @Transactional
    public StaffResponse updateStaff(UUID id, UpdateStaffRequest request) {
        log.info("Updating staff with ID: {}", id);
        
        Staff staff = staffRepository.findByIdWithRelations(id)
            .orElseThrow(() -> new ResourceNotFoundException("Staff not found with ID: " + id));
        
        // Update department if provided
        if (request.departmentId() != null) {
            Department department = departmentRepository.findById(request.departmentId())
                .filter(d -> d.getDeletedAt() == null)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with ID: " + request.departmentId()));
            
            // Validate department belongs to staff's clinic
            if (!department.getClinic().getId().equals(staff.getClinic().getId())) {
                throw new ValidationException("Department does not belong to staff's clinic");
            }
            
            staff.setDepartment(department);
        }
        
        // Update other fields if provided
        if (request.employeeId() != null) {
            staff.setEmployeeId(request.employeeId());
        }
        if (request.jobTitle() != null) {
            staff.setJobTitle(request.jobTitle());
        }
        if (request.employmentStatus() != null) {
            staff.setEmploymentStatus(request.employmentStatus());
        }
        if (request.terminationDate() != null) {
            staff.setTerminationDate(request.terminationDate());
        }
        
        Staff updatedStaff = staffRepository.save(staff);
        log.info("Staff updated successfully: {}", id);
        
        return staffMapper.toResponse(updatedStaff);
    }
    
    @Override
    @Transactional
    public StaffResponse updateStaffStatus(UUID id, EmploymentStatus status) {
        log.info("Updating staff status for ID: {} to {}", id, status);
        
        Staff staff = staffRepository.findByIdWithRelations(id)
            .orElseThrow(() -> new ResourceNotFoundException("Staff not found with ID: " + id));
        
        staff.setEmploymentStatus(status);
        
        Staff updatedStaff = staffRepository.save(staff);
        log.info("Staff status updated successfully: {}", id);
        
        return staffMapper.toResponse(updatedStaff);
    }
    
    @Override
    @Transactional
    public void deleteStaff(UUID id) {
        log.info("Soft deleting staff with ID: {}", id);
        
        Staff staff = staffRepository.findById(id)
            .filter(s -> s.getDeletedAt() == null)
            .orElseThrow(() -> new ResourceNotFoundException("Staff not found with ID: " + id));
        
        staff.delete();
        staffRepository.save(staff);
        
        log.info("Staff soft deleted successfully: {}", id);
    }
}
