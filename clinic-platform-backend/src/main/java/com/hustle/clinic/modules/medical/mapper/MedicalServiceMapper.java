package com.hustle.clinic.modules.medical.mapper;

import com.hustle.clinic.modules.medical.dto.MedicalServiceResponse;
import com.hustle.clinic.modules.medical.entity.MedicalService;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

/**
 * Mapper for MedicalService entity
 * Phase 4.2: Request mapping now handled in service layer due to price snapshot logic
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface MedicalServiceMapper {
    
    MedicalServiceResponse toResponse(MedicalService entity);
}
