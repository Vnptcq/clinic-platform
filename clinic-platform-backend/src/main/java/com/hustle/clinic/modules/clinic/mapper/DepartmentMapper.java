package com.hustle.clinic.modules.clinic.mapper;

import com.hustle.clinic.modules.clinic.dto.DepartmentResponse;
import com.hustle.clinic.modules.clinic.entity.Department;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

/**
 * MapStruct mapper for Department entity and DTOs
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface DepartmentMapper {
    
    /**
     * Convert entity to response DTO
     * 
     * @param department Department entity
     * @return Department response DTO
     */
    @Mapping(source = "clinic.id", target = "clinicId")
    @Mapping(source = "clinic.name", target = "clinicName")
    DepartmentResponse toResponse(Department department);
}
