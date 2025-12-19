package com.hustle.clinic.modules.lab.mapper;

import com.hustle.clinic.modules.lab.dto.LabResultResponse;
import com.hustle.clinic.modules.lab.entity.LabResult;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * MapStruct mapper for LabResult entity
 */
@Mapper(componentModel = "spring")
public interface LabResultMapper {

    /**
     * Convert LabResult entity to response DTO
     */
    @Mapping(target = "formattedResult", expression = "java(labResult.getFormattedResult())")
    @Mapping(target = "isVerified", expression = "java(labResult.isVerified())")
    LabResultResponse toResponse(LabResult labResult);
}
