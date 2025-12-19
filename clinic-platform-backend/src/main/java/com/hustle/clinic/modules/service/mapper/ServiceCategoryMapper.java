package com.hustle.clinic.modules.service.mapper;

import com.hustle.clinic.modules.service.dto.CreateServiceCategoryRequest;
import com.hustle.clinic.modules.service.dto.ServiceCategoryResponse;
import com.hustle.clinic.modules.service.entity.ServiceCategory;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

/**
 * Mapper for ServiceCategory entity
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ServiceCategoryMapper {

    ServiceCategory toEntity(CreateServiceCategoryRequest request);
    
    ServiceCategoryResponse toResponse(ServiceCategory entity);
}
