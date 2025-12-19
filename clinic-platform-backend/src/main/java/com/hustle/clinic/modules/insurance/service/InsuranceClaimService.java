package com.hustle.clinic.modules.insurance.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hustle.clinic.modules.billing.entity.Invoice;
import com.hustle.clinic.modules.billing.entity.InvoiceItem;
import com.hustle.clinic.modules.billing.enums.InvoiceItemSourceType;
import com.hustle.clinic.modules.billing.enums.InvoiceStatus;
import com.hustle.clinic.modules.billing.exception.InvoiceNotFoundException;
import com.hustle.clinic.modules.billing.repository.InvoiceItemRepository;
import com.hustle.clinic.modules.billing.repository.InvoiceRepository;
import com.hustle.clinic.modules.insurance.dto.CreateInsuranceClaimRequest;
import com.hustle.clinic.modules.insurance.dto.InsuranceClaimResponse;
import com.hustle.clinic.modules.insurance.dto.RejectInsuranceClaimRequest;
import com.hustle.clinic.modules.insurance.entity.InsuranceClaim;
import com.hustle.clinic.modules.insurance.entity.InsuranceClaimItem;
import com.hustle.clinic.modules.insurance.entity.InsuranceCoverage;
import com.hustle.clinic.modules.insurance.entity.InsurancePolicy;
import com.hustle.clinic.modules.insurance.enums.InsuranceClaimStatus;
import com.hustle.clinic.modules.insurance.exception.InsuranceAlreadyClaimedException;
import com.hustle.clinic.modules.insurance.exception.InsuranceClaimImmutableException;
import com.hustle.clinic.modules.insurance.exception.InsuranceClaimNotFoundException;
import com.hustle.clinic.modules.insurance.exception.InsurancePolicyInactiveException;
import com.hustle.clinic.modules.insurance.exception.InsurancePolicyNotFoundException;
import com.hustle.clinic.modules.insurance.exception.InvoiceNotEligibleForInsuranceException;
import com.hustle.clinic.modules.insurance.mapper.InsuranceClaimMapper;
import com.hustle.clinic.modules.insurance.repository.InsuranceClaimItemRepository;
import com.hustle.clinic.modules.insurance.repository.InsuranceClaimRepository;
import com.hustle.clinic.modules.insurance.repository.InsuranceCoverageRepository;
import com.hustle.clinic.modules.insurance.repository.InsurancePolicyRepository;
import com.hustle.clinic.modules.medical.entity.MedicalService;
import com.hustle.clinic.modules.medical.repository.MedicalServiceRepository;
import com.hustle.clinic.modules.prescription.entity.PrescriptionItem;
import com.hustle.clinic.modules.prescription.repository.PrescriptionItemRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class InsuranceClaimService {
    
    private final InsuranceClaimRepository claimRepository;
    private final InsuranceClaimItemRepository claimItemRepository;
    private final InsurancePolicyRepository policyRepository;
    private final InsuranceCoverageRepository coverageRepository;
    private final InvoiceRepository invoiceRepository;
    private final InvoiceItemRepository invoiceItemRepository;
    private final MedicalServiceRepository medicalServiceRepository;
    private final PrescriptionItemRepository prescriptionItemRepository;
    private final InsuranceClaimMapper claimMapper;
    
    @Transactional
    public InsuranceClaimResponse createClaim(UUID clinicId, CreateInsuranceClaimRequest request) {
        // Validate invoice
        Invoice invoice = invoiceRepository.findByIdAndClinicId(request.invoiceId(), clinicId)
            .orElseThrow(() -> new InvoiceNotFoundException(request.invoiceId().toString()));
        
        // Invoice must be ISSUED
        if (invoice.getStatus() != InvoiceStatus.ISSUED) {
            throw new InvoiceNotEligibleForInsuranceException(
                "Invoice must be ISSUED. Current status: " + invoice.getStatus()
            );
        }
        
        // Invoice must NOT have existing claim (ONE per invoice)
        if (claimRepository.existsByInvoiceId(invoice.getId())) {
            throw new InsuranceAlreadyClaimedException(invoice.getId());
        }
        
        // Validate policy
        InsurancePolicy policy = policyRepository.findByIdAndClinicId(request.policyId(), clinicId)
            .orElseThrow(() -> new InsurancePolicyNotFoundException(request.policyId()));
        
        // Policy must be ACTIVE and within validity
        if (!policy.isActiveAndValid(java.time.LocalDate.now())) {
            throw new InsurancePolicyInactiveException(
                "Policy is not active or outside validity period"
            );
        }
        
        // Get invoice items
        List<InvoiceItem> invoiceItems = invoiceItemRepository.findAllByInvoiceId(invoice.getId());
        
        // Calculate coverage for each item
        List<InsuranceClaimItem> claimItems = new ArrayList<>();
        BigDecimal totalInsuranceAmount = BigDecimal.ZERO;
        
        for (InvoiceItem item : invoiceItems) {
            // Get serviceCatalogId from source entity
            UUID serviceCatalogId = getServiceCatalogIdFromSource(item);
            
            if (serviceCatalogId == null) {
                // Skip items without service catalog (shouldn't happen)
                continue;
            }
            
            // Lookup coverage
            InsuranceCoverage coverage = coverageRepository
                .findByPolicyIdAndServiceCatalogId(policy.getId(), serviceCatalogId)
                .orElse(null);
            
            if (coverage != null) {
                // Calculate covered amount
                BigDecimal coveredAmount = coverage.calculateCoveredAmount(item.getAmount());
                
                // Build coverage description
                String coverageApplied = buildCoverageDescription(coverage);
                
                InsuranceClaimItem claimItem = InsuranceClaimItem.builder()
                    .invoiceItemId(item.getId())
                    .serviceCatalogId(serviceCatalogId)
                    .coveredAmount(coveredAmount)
                    .coverageApplied(coverageApplied)
                    .build();
                
                claimItems.add(claimItem);
                totalInsuranceAmount = totalInsuranceAmount.add(coveredAmount);
            }
        }
        
        // Calculate patient pay amount
        BigDecimal patientPayAmount = invoice.getTotalAmount().subtract(totalInsuranceAmount);
        
        // Create claim
        InsuranceClaim claim = InsuranceClaim.builder()
            .clinicId(clinicId)
            .invoiceId(invoice.getId())
            .policyId(policy.getId())
            .status(InsuranceClaimStatus.DRAFT)
            .totalInvoiceAmount(invoice.getTotalAmount())
            .insuranceAmount(totalInsuranceAmount)
            .patientPayAmount(patientPayAmount)
            .build();
        
        claim = claimRepository.save(claim);
        
        // Save claim items
        final UUID claimId = claim.getId();
        claimItems.forEach(item -> item.setClaimId(claimId));
        claimItemRepository.saveAll(claimItems);
        
        // Validate balance
        if (!claim.isBalanced()) {
            throw new IllegalStateException("Claim balance validation failed");
        }
        
        return claimMapper.toResponse(claim, claimItems);
    }
    
    @Transactional
    public InsuranceClaimResponse submitClaim(UUID clinicId, UUID claimId) {
        InsuranceClaim claim = claimRepository.findByIdAndClinicId(claimId, clinicId)
            .orElseThrow(() -> new InsuranceClaimNotFoundException(claimId));
        
        // Must be DRAFT
        if (claim.getStatus() != InsuranceClaimStatus.DRAFT) {
            throw new InsuranceClaimImmutableException(
                "Claim must be in DRAFT status. Current: " + claim.getStatus()
            );
        }
        
        claim.setStatus(InsuranceClaimStatus.SUBMITTED);
        claim.setSubmittedAt(LocalDateTime.now());
        claim = claimRepository.save(claim);
        
        List<InsuranceClaimItem> items = claimItemRepository.findByClaimId(claimId);
        return claimMapper.toResponse(claim, items);
    }
    
    @Transactional
    public InsuranceClaimResponse approveClaim(UUID clinicId, UUID claimId, UUID approvedBy) {
        InsuranceClaim claim = claimRepository.findByIdAndClinicId(claimId, clinicId)
            .orElseThrow(() -> new InsuranceClaimNotFoundException(claimId));
        
        // Must be SUBMITTED
        if (claim.getStatus() != InsuranceClaimStatus.SUBMITTED) {
            throw new InsuranceClaimImmutableException(
                "Only SUBMITTED claims can be approved. Current: " + claim.getStatus()
            );
        }
        
        // Approve claim
        claim.setStatus(InsuranceClaimStatus.APPROVED);
        claim.setApprovedAt(LocalDateTime.now());
        claim.setApprovedBy(approvedBy);
        claim = claimRepository.save(claim);
        
        // CRITICAL: Update invoice with insurance amounts
        final UUID invoiceId = claim.getInvoiceId();
        Invoice invoice = invoiceRepository.findById(invoiceId)
            .orElseThrow(() -> new InvoiceNotFoundException(invoiceId.toString()));
        
        invoice.setInsuranceAmount(claim.getInsuranceAmount());
        invoice.setPatientPayAmount(claim.getPatientPayAmount());
        invoiceRepository.save(invoice);
        
        List<InsuranceClaimItem> items = claimItemRepository.findByClaimId(claimId);
        return claimMapper.toResponse(claim, items);
    }
    
    @Transactional
    public InsuranceClaimResponse rejectClaim(UUID clinicId, UUID claimId, RejectInsuranceClaimRequest request) {
        InsuranceClaim claim = claimRepository.findByIdAndClinicId(claimId, clinicId)
            .orElseThrow(() -> new InsuranceClaimNotFoundException(claimId));
        
        // Must be SUBMITTED
        if (claim.getStatus() != InsuranceClaimStatus.SUBMITTED) {
            throw new InsuranceClaimImmutableException(
                "Only SUBMITTED claims can be rejected. Current: " + claim.getStatus()
            );
        }
        
        claim.setStatus(InsuranceClaimStatus.REJECTED);
        claim.setRejectedReason(request.rejectedReason());
        claim = claimRepository.save(claim);
        
        List<InsuranceClaimItem> items = claimItemRepository.findByClaimId(claimId);
        return claimMapper.toResponse(claim, items);
    }
    
    @Transactional(readOnly = true)
    public InsuranceClaimResponse getClaimById(UUID clinicId, UUID claimId) {
        InsuranceClaim claim = claimRepository.findByIdAndClinicId(claimId, clinicId)
            .orElseThrow(() -> new InsuranceClaimNotFoundException(claimId));
        
        List<InsuranceClaimItem> items = claimItemRepository.findByClaimId(claimId);
        return claimMapper.toResponse(claim, items);
    }
    
    @Transactional(readOnly = true)
    public InsuranceClaimResponse getClaimByInvoice(UUID clinicId, UUID invoiceId) {
        // Validate invoice exists
        invoiceRepository.findByIdAndClinicId(invoiceId, clinicId)
            .orElseThrow(() -> new InvoiceNotFoundException(invoiceId.toString()));
        
        InsuranceClaim claim = claimRepository.findByInvoiceId(invoiceId)
            .orElseThrow(() -> new InsuranceClaimNotFoundException("No claim for invoice: " + invoiceId));
        
        List<InsuranceClaimItem> items = claimItemRepository.findByClaimId(claim.getId());
        return claimMapper.toResponse(claim, items);
    }
    
    private String buildCoverageDescription(InsuranceCoverage coverage) {
        StringBuilder desc = new StringBuilder();
        
        switch (coverage.getCoverageType()) {
            case PERCENTAGE:
                desc.append(coverage.getCoverageValue()).append("% coverage");
                break;
            case FIXED_AMOUNT:
                desc.append("Fixed amount: ").append(coverage.getCoverageValue());
                break;
        }
        
        if (coverage.getMaxAmountPerService() != null) {
            desc.append(", max: ").append(coverage.getMaxAmountPerService());
        }
        
        return desc.toString();
    }
    
    /**
     * CRITICAL: Get serviceCatalogId from invoice item source
     * InvoiceItem only has sourceType + sourceId, must lookup the actual entity
     */
    private UUID getServiceCatalogIdFromSource(InvoiceItem item) {
        if (item.getSourceType() == InvoiceItemSourceType.MEDICAL_SERVICE) {
            return medicalServiceRepository.findById(item.getSourceId())
                .map(MedicalService::getServiceCatalogId)
                .orElse(null);
        } else if (item.getSourceType() == InvoiceItemSourceType.PRESCRIPTION) {
            return prescriptionItemRepository.findById(item.getSourceId())
                .map(PrescriptionItem::getServiceCatalogId)
                .orElse(null);
        }
        return null;
    }
}
