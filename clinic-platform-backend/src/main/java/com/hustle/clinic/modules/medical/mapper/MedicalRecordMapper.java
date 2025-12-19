package com.hustle.clinic.modules.medical.mapper;

import com.hustle.clinic.modules.medical.dto.CreateMedicalRecordRequest;
import com.hustle.clinic.modules.medical.dto.MedicalRecordResponse;
import com.hustle.clinic.modules.medical.entity.MedicalRecord;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

/**
 * Mapper for MedicalRecord entity
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface MedicalRecordMapper {

    MedicalRecord toEntity(CreateMedicalRecordRequest request);
    
    MedicalRecordResponse toResponse(MedicalRecord entity);
}
