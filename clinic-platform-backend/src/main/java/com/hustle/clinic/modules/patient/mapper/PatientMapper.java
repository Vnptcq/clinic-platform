package com.hustle.clinic.modules.patient.mapper;

import com.hustle.clinic.modules.patient.dto.CreatePatientRequest;
import com.hustle.clinic.modules.patient.dto.PatientResponse;
import com.hustle.clinic.modules.patient.entity.Patient;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;

/**
 * MapStruct mapper for Patient entity and DTOs
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface PatientMapper {

    /**
     * Convert create request to entity
     * Clinic and MRN will be set by service layer
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "clinic", ignore = true)
    @Mapping(target = "medicalRecordNumber", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    Patient toEntity(CreatePatientRequest request);

    /**
     * Convert entity to response DTO
     */
    @Mapping(target = "clinicId", source = "clinic.id")
    @Mapping(target = "clinicName", source = "clinic.name")
    PatientResponse toResponse(Patient patient);

    /**
     * Update entity from request (partial update)
     * Only updates non-null fields
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "clinic", ignore = true)
    @Mapping(target = "medicalRecordNumber", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    void updateEntityFromRequest(com.hustle.clinic.modules.patient.dto.UpdatePatientRequest request, @MappingTarget Patient patient);
}
