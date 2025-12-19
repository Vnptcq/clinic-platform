package com.hustle.clinic.modules.medical.mapper;

import com.hustle.clinic.modules.medical.dto.AddMedicalAttachmentRequest;
import com.hustle.clinic.modules.medical.dto.MedicalAttachmentResponse;
import com.hustle.clinic.modules.medical.entity.MedicalAttachment;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

/**
 * Mapper for MedicalAttachment entity
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface MedicalAttachmentMapper {

    MedicalAttachment toEntity(AddMedicalAttachmentRequest request);
    
    MedicalAttachmentResponse toResponse(MedicalAttachment entity);
}
