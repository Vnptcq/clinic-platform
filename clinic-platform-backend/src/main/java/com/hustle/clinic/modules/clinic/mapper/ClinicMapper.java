package com.hustle.clinic.modules.clinic.mapper;

import com.hustle.clinic.modules.clinic.dto.ClinicResponse;
import com.hustle.clinic.modules.clinic.dto.CreateClinicRequest;
import com.hustle.clinic.modules.clinic.entity.Clinic;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

/**
 * MapStruct mapper for Clinic entity and DTOs
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ClinicMapper {
    
    /**
     * Convert create request to entity
     * Status will be set by @PrePersist in entity
     * 
     * @param request Create clinic request
     * @return Clinic entity
     */
    @Mapping(target = "status", ignore = true)
    Clinic toEntity(CreateClinicRequest request);
    
    /**
     * Convert entity to response DTO
     * 
     * @param clinic Clinic entity
     * @return Clinic response DTO
     */
    ClinicResponse toResponse(Clinic clinic);
}
