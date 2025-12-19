package com.hustle.clinic.modules.clinic.mapper;

import com.hustle.clinic.modules.clinic.dto.RoomResponse;
import com.hustle.clinic.modules.clinic.entity.Room;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

/**
 * MapStruct mapper for Room entity and DTOs
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface RoomMapper {
    
    /**
     * Convert entity to response DTO
     * 
     * @param room Room entity
     * @return Room response DTO
     */
    @Mapping(source = "department.id", target = "departmentId")
    @Mapping(source = "department.name", target = "departmentName")
    @Mapping(source = "clinic.id", target = "clinicId")
    @Mapping(source = "clinic.name", target = "clinicName")
    RoomResponse toResponse(Room room);
}
