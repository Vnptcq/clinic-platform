package com.hustle.clinic.modules.billing.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.hustle.clinic.modules.billing.dto.InvoiceItemResponse;
import com.hustle.clinic.modules.billing.dto.InvoiceResponse;
import com.hustle.clinic.modules.billing.dto.InvoiceSummaryResponse;
import com.hustle.clinic.modules.billing.entity.Invoice;
import com.hustle.clinic.modules.billing.entity.InvoiceItem;

/**
 * MapStruct mapper for Invoice entities and DTOs
 */
@Mapper(componentModel = "spring")
public interface InvoiceMapper {

    /**
     * Map Invoice entity to full response
     * Items must be populated manually by service layer
     */
    @Mapping(target = "items", ignore = true)
    InvoiceResponse toResponse(Invoice invoice);

    /**
     * Map Invoice entity to summary response (no items)
     */
    InvoiceSummaryResponse toSummaryResponse(Invoice invoice);

    /**
     * Map InvoiceItem entity to response
     */
    InvoiceItemResponse toItemResponse(InvoiceItem invoiceItem);
}
