package com.hustle.clinic.modules.staff.mapper;

import com.hustle.clinic.modules.staff.dto.WorkShiftResponse;
import com.hustle.clinic.modules.staff.entity.WorkShift;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

/**
 * MapStruct mapper for WorkShift entity and DTOs
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface WorkShiftMapper {
    
    /**
     * Convert work shift entity to response DTO
     * 
     * @param workShift WorkShift entity
     * @return WorkShift response DTO
     */
    @Mapping(source = "staff.id", target = "staffId")
    @Mapping(source = "staff.user.username", target = "staffName")
    @Mapping(source = "clinic.id", target = "clinicId")
    @Mapping(source = "clinic.name", target = "clinicName")
    WorkShiftResponse toResponse(WorkShift workShift);
}
