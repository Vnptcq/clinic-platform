package com.hustle.clinic.modules.patient.mapper;

import com.hustle.clinic.modules.patient.dto.CreateInsuranceRequest;
import com.hustle.clinic.modules.patient.dto.InsuranceResponse;
import com.hustle.clinic.modules.patient.entity.Insurance;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;

/**
 * MapStruct mapper for Insurance entity and DTOs
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface InsuranceMapper {

    /**
     * Convert create request to entity
     * Patient will be set by service layer
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "patient", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    Insurance toEntity(CreateInsuranceRequest request);

    /**
     * Convert entity to response DTO
     */
    @Mapping(target = "patientId", source = "patient.id")
    @Mapping(target = "patientName", source = "patient.fullName")
    @Mapping(target = "medicalRecordNumber", source = "patient.medicalRecordNumber")
    @Mapping(target = "isValid", expression = "java(insurance.isValid())")
    InsuranceResponse toResponse(Insurance insurance);

    /**
     * Update entity from request (partial update)
     * Only updates non-null fields
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "patient", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    void updateEntityFromRequest(com.hustle.clinic.modules.patient.dto.UpdateInsuranceRequest request, @MappingTarget Insurance insurance);
}
