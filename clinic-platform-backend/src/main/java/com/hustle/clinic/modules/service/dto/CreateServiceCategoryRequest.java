package com.hustle.clinic.modules.service.dto;

import com.hustle.clinic.modules.service.enums.ServiceType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * DTO for creating service category
 */
public record CreateServiceCategoryRequest(
    @NotBlank(message = "Code is required")
    String code,

    @NotBlank(message = "Name is required")
    String name,

    @NotNull(message = "Service type is required")
    ServiceType serviceType
) {
}
