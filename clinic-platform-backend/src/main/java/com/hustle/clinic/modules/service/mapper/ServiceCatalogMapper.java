package com.hustle.clinic.modules.service.mapper;

import com.hustle.clinic.modules.service.dto.CreateServiceRequest;
import com.hustle.clinic.modules.service.dto.ServicePriceResponse;
import com.hustle.clinic.modules.service.dto.ServiceResponse;
import com.hustle.clinic.modules.service.entity.ServiceCatalog;
import com.hustle.clinic.modules.service.entity.ServicePrice;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

/**
 * Mapper for ServiceCatalog entity
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ServiceCatalogMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "clinicId", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "status", ignore = true)
    ServiceCatalog toEntity(CreateServiceRequest request);
    
    @Mapping(target = "prices", ignore = true)
    ServiceResponse toResponse(ServiceCatalog entity);
    
    @Mapping(target = "isCurrentlyEffective", expression = "java(entity.isCurrentlyEffective())")
    ServicePriceResponse toPriceResponse(ServicePrice entity);
}
