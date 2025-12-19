package com.hustle.clinic.modules.lab.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Request to create a lab order
 */
public record CreateLabOrderRequest(
    String notes,
    
    @NotEmpty(message = "At least one lab test is required")
    @Size(min = 1, message = "At least one lab test is required")
    @Valid
    List<AddLabOrderItemRequest> items
) {
}
