package com.hustle.clinic.modules.insurance.mapper;

import com.hustle.clinic.modules.insurance.dto.InsuranceClaimItemResponse;
import com.hustle.clinic.modules.insurance.dto.InsuranceClaimResponse;
import com.hustle.clinic.modules.insurance.entity.InsuranceClaim;
import com.hustle.clinic.modules.insurance.entity.InsuranceClaimItem;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class InsuranceClaimMapper {
    
    public InsuranceClaimResponse toResponse(InsuranceClaim claim, List<InsuranceClaimItem> items) {
        return new InsuranceClaimResponse(
            claim.getId(),
            claim.getClinicId(),
            claim.getInvoiceId(),
            claim.getPolicyId(),
            claim.getStatus(),
            claim.getTotalInvoiceAmount(),
            claim.getInsuranceAmount(),
            claim.getPatientPayAmount(),
            claim.getSubmittedAt(),
            claim.getApprovedAt(),
            claim.getApprovedBy(),
            claim.getRejectedReason(),
            items.stream().map(this::toItemResponse).collect(Collectors.toList()),
            claim.getCreatedAt(),
            claim.getUpdatedAt()
        );
    }
    
    public InsuranceClaimItemResponse toItemResponse(InsuranceClaimItem item) {
        return new InsuranceClaimItemResponse(
            item.getId(),
            item.getClaimId(),
            item.getInvoiceItemId(),
            item.getServiceCatalogId(),
            item.getCoveredAmount(),
            item.getCoverageApplied()
        );
    }
}
