package com.hustle.clinic.modules.prescription.mapper;

import com.hustle.clinic.modules.prescription.dto.PrescriptionItemResponse;
import com.hustle.clinic.modules.prescription.dto.PrescriptionResponse;
import com.hustle.clinic.modules.prescription.entity.Prescription;
import com.hustle.clinic.modules.prescription.entity.PrescriptionItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

/**
 * MapStruct mapper for Prescription entity
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface PrescriptionMapper {

    /**
     * Map Prescription entity to response DTO
     * Items are manually populated in service layer
     */
    @Mapping(target = "items", ignore = true)
    PrescriptionResponse toResponse(Prescription prescription);

    /**
     * Map PrescriptionItem entity to response DTO
     */
    PrescriptionItemResponse toItemResponse(PrescriptionItem item);
}
