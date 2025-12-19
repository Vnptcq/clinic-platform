package com.hustle.clinic.modules.patient.mapper;

import com.hustle.clinic.modules.patient.dto.UserPatientResponse;
import com.hustle.clinic.modules.patient.entity.UserPatient;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

/**
 * MapStruct mapper for UserPatient entity and DTOs
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface UserPatientMapper {

    /**
     * Convert entity to response DTO
     */
    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "username", source = "user.username")
    @Mapping(target = "patientId", source = "patient.id")
    @Mapping(target = "patientName", source = "patient.fullName")
    @Mapping(target = "medicalRecordNumber", source = "patient.medicalRecordNumber")
    UserPatientResponse toResponse(UserPatient userPatient);
}
