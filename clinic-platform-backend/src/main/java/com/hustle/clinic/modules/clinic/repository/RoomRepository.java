package com.hustle.clinic.modules.clinic.repository;

import com.hustle.clinic.modules.clinic.entity.Room;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for Room entity operations
 */
@Repository
public interface RoomRepository extends JpaRepository<Room, UUID> {
    
    /**
     * Find all rooms for a specific department
     * 
     * @param departmentId Department UUID
     * @return List of rooms
     */
    @Query("SELECT r FROM Room r WHERE r.department.id = :departmentId AND r.deletedAt IS NULL ORDER BY r.roomNumber")
    List<Room> findByDepartmentId(@Param("departmentId") UUID departmentId);
    
    /**
     * Find all rooms for a specific clinic
     * 
     * @param clinicId Clinic UUID
     * @return List of rooms
     */
    @Query("SELECT r FROM Room r WHERE r.clinic.id = :clinicId AND r.deletedAt IS NULL ORDER BY r.department.name, r.roomNumber")
    List<Room> findByClinicId(@Param("clinicId") UUID clinicId);
    
    /**
     * Find room by room number within a department
     * 
     * @param departmentId Department UUID
     * @param roomNumber Room number
     * @return Optional containing room if found
     */
    @Query("SELECT r FROM Room r WHERE r.department.id = :departmentId AND r.roomNumber = :roomNumber AND r.deletedAt IS NULL")
    Optional<Room> findByDepartmentIdAndRoomNumber(@Param("departmentId") UUID departmentId, @Param("roomNumber") String roomNumber);
    
    /**
     * Check if room number exists within a department
     * 
     * @param departmentId Department UUID
     * @param roomNumber Room number
     * @return true if room number exists
     */
    @Query("SELECT CASE WHEN COUNT(r) > 0 THEN true ELSE false END FROM Room r WHERE r.department.id = :departmentId AND r.roomNumber = :roomNumber AND r.deletedAt IS NULL")
    boolean existsByDepartmentIdAndRoomNumber(@Param("departmentId") UUID departmentId, @Param("roomNumber") String roomNumber);
    
    /**
     * Find room by ID with department and clinic loaded
     * 
     * @param id Room UUID
     * @return Optional containing room
     */
    @Query("SELECT r FROM Room r LEFT JOIN FETCH r.department d LEFT JOIN FETCH d.clinic WHERE r.id = :id AND r.deletedAt IS NULL")
    Optional<Room> findByIdWithDepartmentAndClinic(@Param("id") UUID id);
}
