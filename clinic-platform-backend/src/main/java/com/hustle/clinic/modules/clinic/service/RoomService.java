package com.hustle.clinic.modules.clinic.service;

import com.hustle.clinic.modules.clinic.dto.CreateRoomRequest;
import com.hustle.clinic.modules.clinic.dto.RoomResponse;
import com.hustle.clinic.modules.clinic.dto.UpdateRoomRequest;

import java.util.List;
import java.util.UUID;

/**
 * Service interface for room operations
 */
public interface RoomService {
    
    /**
     * Create a new room
     * 
     * @param request Room creation data
     * @return Created room
     */
    RoomResponse createRoom(CreateRoomRequest request);
    
    /**
     * Get room by ID
     * 
     * @param id Room UUID
     * @return Room data
     */
    RoomResponse getRoomById(UUID id);
    
    /**
     * Get all rooms for a specific department
     * 
     * @param departmentId Department UUID
     * @return List of rooms
     */
    List<RoomResponse> getRoomsByDepartmentId(UUID departmentId);
    
    /**
     * Get all rooms for a specific clinic
     * 
     * @param clinicId Clinic UUID
     * @return List of rooms
     */
    List<RoomResponse> getRoomsByClinicId(UUID clinicId);
    
    /**
     * Update room information
     * 
     * @param id Room UUID
     * @param request Update data
     * @return Updated room
     */
    RoomResponse updateRoom(UUID id, UpdateRoomRequest request);
    
    /**
     * Soft delete a room
     * 
     * @param id Room UUID
     */
    void deleteRoom(UUID id);
}
