package com.hustle.clinic.modules.clinic.service.impl;

import com.hustle.clinic.common.exception.ResourceNotFoundException;
import com.hustle.clinic.common.exception.ValidationException;
import com.hustle.clinic.modules.clinic.dto.CreateRoomRequest;
import com.hustle.clinic.modules.clinic.dto.RoomResponse;
import com.hustle.clinic.modules.clinic.dto.UpdateRoomRequest;
import com.hustle.clinic.modules.clinic.entity.Department;
import com.hustle.clinic.modules.clinic.entity.Room;
import com.hustle.clinic.modules.clinic.mapper.RoomMapper;
import com.hustle.clinic.modules.clinic.repository.DepartmentRepository;
import com.hustle.clinic.modules.clinic.repository.RoomRepository;
import com.hustle.clinic.modules.clinic.service.RoomService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Implementation of room service
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class RoomServiceImpl implements RoomService {
    
    private final RoomRepository roomRepository;
    private final DepartmentRepository departmentRepository;
    private final RoomMapper roomMapper;
    
    @Override
    @Transactional
    public RoomResponse createRoom(CreateRoomRequest request) {
        log.info("Creating new room with number: {} for department: {}", request.roomNumber(), request.departmentId());
        
        // Validate department exists and load with clinic
        Department department = departmentRepository.findByIdWithClinic(request.departmentId())
            .orElseThrow(() -> new ResourceNotFoundException("Department not found with ID: " + request.departmentId()));
        
        // Validate unique room number per department
        if (roomRepository.existsByDepartmentIdAndRoomNumber(request.departmentId(), request.roomNumber())) {
            throw new ValidationException("Room number already exists in this department: " + request.roomNumber());
        }
        
        Room room = Room.builder()
            .name(request.name())
            .roomNumber(request.roomNumber())
            .department(department)
            .clinic(department.getClinic())
            .description(request.description())
            .capacity(request.capacity())
            .build();
        
        Room savedRoom = roomRepository.save(room);
        log.info("Room created successfully with ID: {}", savedRoom.getId());
        
        return roomMapper.toResponse(savedRoom);
    }
    
    @Override
    public RoomResponse getRoomById(UUID id) {
        log.debug("Fetching room by ID: {}", id);
        
        Room room = roomRepository.findByIdWithDepartmentAndClinic(id)
            .orElseThrow(() -> new ResourceNotFoundException("Room not found with ID: " + id));
        
        return roomMapper.toResponse(room);
    }
    
    @Override
    public List<RoomResponse> getRoomsByDepartmentId(UUID departmentId) {
        log.debug("Fetching rooms for department: {}", departmentId);
        
        // Validate department exists
        if (!departmentRepository.existsById(departmentId)) {
            throw new ResourceNotFoundException("Department not found with ID: " + departmentId);
        }
        
        return roomRepository.findByDepartmentId(departmentId).stream()
            .map(roomMapper::toResponse)
            .toList();
    }
    
    @Override
    public List<RoomResponse> getRoomsByClinicId(UUID clinicId) {
        log.debug("Fetching rooms for clinic: {}", clinicId);
        
        return roomRepository.findByClinicId(clinicId).stream()
            .map(roomMapper::toResponse)
            .toList();
    }
    
    @Override
    @Transactional
    public RoomResponse updateRoom(UUID id, UpdateRoomRequest request) {
        log.info("Updating room with ID: {}", id);
        
        Room room = roomRepository.findByIdWithDepartmentAndClinic(id)
            .orElseThrow(() -> new ResourceNotFoundException("Room not found with ID: " + id));
        
        // Update only provided fields
        if (request.name() != null) {
            room.setName(request.name());
        }
        if (request.description() != null) {
            room.setDescription(request.description());
        }
        if (request.capacity() != null) {
            room.setCapacity(request.capacity());
        }
        
        Room updatedRoom = roomRepository.save(room);
        log.info("Room updated successfully: {}", id);
        
        return roomMapper.toResponse(updatedRoom);
    }
    
    @Override
    @Transactional
    public void deleteRoom(UUID id) {
        log.info("Soft deleting room with ID: {}", id);
        
        Room room = roomRepository.findById(id)
            .filter(r -> r.getDeletedAt() == null)
            .orElseThrow(() -> new ResourceNotFoundException("Room not found with ID: " + id));
        
        room.delete();
        roomRepository.save(room);
        
        log.info("Room soft deleted successfully: {}", id);
    }
}
