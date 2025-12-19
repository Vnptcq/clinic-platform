package com.hustle.clinic.modules.staff.service.impl;

import com.hustle.clinic.common.exception.ResourceNotFoundException;
import com.hustle.clinic.common.exception.ValidationException;
import com.hustle.clinic.modules.staff.dto.CreateWorkShiftRequest;
import com.hustle.clinic.modules.staff.dto.UpdateWorkShiftRequest;
import com.hustle.clinic.modules.staff.dto.WorkShiftResponse;
import com.hustle.clinic.modules.staff.entity.Staff;
import com.hustle.clinic.modules.staff.entity.WorkShift;
import com.hustle.clinic.modules.staff.mapper.WorkShiftMapper;
import com.hustle.clinic.modules.staff.repository.StaffRepository;
import com.hustle.clinic.modules.staff.repository.WorkShiftRepository;
import com.hustle.clinic.modules.staff.service.WorkShiftService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.util.List;
import java.util.UUID;

/**
 * Implementation of work shift service
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class WorkShiftServiceImpl implements WorkShiftService {
    
    private final WorkShiftRepository workShiftRepository;
    private final StaffRepository staffRepository;
    private final WorkShiftMapper workShiftMapper;
    
    @Override
    @Transactional
    public WorkShiftResponse createWorkShift(CreateWorkShiftRequest request) {
        log.info("Creating new work shift for staff: {} on {}", request.staffId(), request.dayOfWeek());
        
        // Validate staff exists and load with clinic
        Staff staff = staffRepository.findByIdWithRelations(request.staffId())
            .orElseThrow(() -> new ResourceNotFoundException("Staff not found with ID: " + request.staffId()));
        
        // Validate time logic
        if (!request.endTime().isAfter(request.startTime())) {
            throw new ValidationException("End time must be after start time");
        }
        
        // Check for overlapping shifts
        if (workShiftRepository.hasOverlappingShift(
            request.staffId(),
            request.dayOfWeek(),
            request.startTime(),
            request.endTime(),
            null
        )) {
            throw new ValidationException("Work shift overlaps with existing shift for this staff member");
        }
        
        WorkShift workShift = WorkShift.builder()
            .staff(staff)
            .clinic(staff.getClinic())
            .dayOfWeek(request.dayOfWeek())
            .startTime(request.startTime())
            .endTime(request.endTime())
            .notes(request.notes())
            .build();
        
        WorkShift savedWorkShift = workShiftRepository.save(workShift);
        log.info("Work shift created successfully with ID: {}", savedWorkShift.getId());
        
        return workShiftMapper.toResponse(savedWorkShift);
    }
    
    @Override
    public WorkShiftResponse getWorkShiftById(UUID id) {
        log.debug("Fetching work shift by ID: {}", id);
        
        WorkShift workShift = workShiftRepository.findByIdWithRelations(id)
            .orElseThrow(() -> new ResourceNotFoundException("Work shift not found with ID: " + id));
        
        return workShiftMapper.toResponse(workShift);
    }
    
    @Override
    public List<WorkShiftResponse> getWorkShiftsByStaffId(UUID staffId) {
        log.debug("Fetching work shifts for staff: {}", staffId);
        
        // Validate staff exists
        if (!staffRepository.existsById(staffId)) {
            throw new ResourceNotFoundException("Staff not found with ID: " + staffId);
        }
        
        return workShiftRepository.findByStaffId(staffId).stream()
            .map(workShiftMapper::toResponse)
            .toList();
    }
    
    @Override
    public List<WorkShiftResponse> getWorkShiftsByStaffIdAndDay(UUID staffId, DayOfWeek dayOfWeek) {
        log.debug("Fetching work shifts for staff: {} on {}", staffId, dayOfWeek);
        
        // Validate staff exists
        if (!staffRepository.existsById(staffId)) {
            throw new ResourceNotFoundException("Staff not found with ID: " + staffId);
        }
        
        return workShiftRepository.findByStaffIdAndDayOfWeek(staffId, dayOfWeek).stream()
            .map(workShiftMapper::toResponse)
            .toList();
    }
    
    @Override
    public List<WorkShiftResponse> getWorkShiftsByClinicId(UUID clinicId) {
        log.debug("Fetching work shifts for clinic: {}", clinicId);
        
        return workShiftRepository.findByClinicId(clinicId).stream()
            .map(workShiftMapper::toResponse)
            .toList();
    }
    
    @Override
    @Transactional
    public WorkShiftResponse updateWorkShift(UUID id, UpdateWorkShiftRequest request) {
        log.info("Updating work shift with ID: {}", id);
        
        WorkShift workShift = workShiftRepository.findByIdWithRelations(id)
            .orElseThrow(() -> new ResourceNotFoundException("Work shift not found with ID: " + id));
        
        // Determine final values for validation
        DayOfWeek finalDay = request.dayOfWeek() != null ? request.dayOfWeek() : workShift.getDayOfWeek();
        var finalStartTime = request.startTime() != null ? request.startTime() : workShift.getStartTime();
        var finalEndTime = request.endTime() != null ? request.endTime() : workShift.getEndTime();
        
        // Validate time logic
        if (!finalEndTime.isAfter(finalStartTime)) {
            throw new ValidationException("End time must be after start time");
        }
        
        // Check for overlapping shifts (excluding current shift)
        if (workShiftRepository.hasOverlappingShift(
            workShift.getStaff().getId(),
            finalDay,
            finalStartTime,
            finalEndTime,
            id
        )) {
            throw new ValidationException("Updated work shift would overlap with existing shift");
        }
        
        // Update fields
        if (request.dayOfWeek() != null) {
            workShift.setDayOfWeek(request.dayOfWeek());
        }
        if (request.startTime() != null) {
            workShift.setStartTime(request.startTime());
        }
        if (request.endTime() != null) {
            workShift.setEndTime(request.endTime());
        }
        if (request.notes() != null) {
            workShift.setNotes(request.notes());
        }
        
        WorkShift updatedWorkShift = workShiftRepository.save(workShift);
        log.info("Work shift updated successfully: {}", id);
        
        return workShiftMapper.toResponse(updatedWorkShift);
    }
    
    @Override
    @Transactional
    public void deleteWorkShift(UUID id) {
        log.info("Soft deleting work shift with ID: {}", id);
        
        WorkShift workShift = workShiftRepository.findById(id)
            .filter(w -> w.getDeletedAt() == null)
            .orElseThrow(() -> new ResourceNotFoundException("Work shift not found with ID: " + id));
        
        workShift.delete();
        workShiftRepository.save(workShift);
        
        log.info("Work shift soft deleted successfully: {}", id);
    }
}
