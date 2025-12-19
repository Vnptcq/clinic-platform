package com.hustle.clinic.modules.lab.mapper;

import com.hustle.clinic.modules.lab.dto.LabOrderItemResponse;
import com.hustle.clinic.modules.lab.dto.LabOrderResponse;
import com.hustle.clinic.modules.lab.entity.LabOrder;
import com.hustle.clinic.modules.lab.entity.LabOrderItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * MapStruct mapper for LabOrder entity
 */
@Mapper(componentModel = "spring")
public interface LabOrderMapper {

    /**
     * Convert LabOrder entity to response DTO
     * Items will be populated separately in service layer
     */
    @Mapping(target = "items", ignore = true)
    LabOrderResponse toResponse(LabOrder labOrder);

    /**
     * Convert LabOrderItem entity to response DTO
     * Result will be populated separately in service layer
     */
    @Mapping(target = "result", ignore = true)
    LabOrderItemResponse toItemResponse(LabOrderItem labOrderItem);
}
