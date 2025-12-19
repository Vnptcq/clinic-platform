package com.hustle.clinic.modules.insurance.service;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hustle.clinic.modules.billing.dto.CompletePaymentRequest;
import com.hustle.clinic.modules.billing.dto.CreatePaymentRequest;
import com.hustle.clinic.modules.billing.enums.PaymentMethod;
import com.hustle.clinic.modules.billing.service.PaymentService;
import com.hustle.clinic.modules.insurance.entity.InsuranceClaim;
import com.hustle.clinic.modules.insurance.entity.InsurancePayment;
import com.hustle.clinic.modules.insurance.enums.InsuranceClaimStatus;
import com.hustle.clinic.modules.insurance.enums.InsurancePaymentStatus;
import com.hustle.clinic.modules.insurance.exception.InsuranceClaimImmutableException;
import com.hustle.clinic.modules.insurance.exception.InsuranceClaimNotFoundException;
import com.hustle.clinic.modules.insurance.repository.InsuranceClaimRepository;
import com.hustle.clinic.modules.insurance.repository.InsurancePaymentRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class InsurancePaymentService {
    
    private final InsurancePaymentRepository insurancePaymentRepository;
    private final InsuranceClaimRepository claimRepository;
    private final PaymentService paymentService;
    
    /**
     * CRITICAL: Pay insurance claim by creating Payment(method=INSURANCE) via PaymentService
     */
    @Transactional
    public void payClaim(UUID clinicId, UUID claimId, UUID processedBy) {
        // Validate claim
        InsuranceClaim claim = claimRepository.findByIdAndClinicId(claimId, clinicId)
            .orElseThrow(() -> new InsuranceClaimNotFoundException(claimId));
        
        // Must be APPROVED
        if (claim.getStatus() != InsuranceClaimStatus.APPROVED) {
            throw new InsuranceClaimImmutableException(
                "Only APPROVED claims can be paid. Current: " + claim.getStatus()
            );
        }
        
        // Check if already paid
        if (insurancePaymentRepository.existsByClaimId(claimId)) {
            throw new IllegalStateException("Insurance payment already exists for claim: " + claimId);
        }
        
        // Create InsurancePayment (PENDING)
        InsurancePayment insurancePayment = InsurancePayment.builder()
            .claimId(claimId)
            .invoiceId(claim.getInvoiceId())
            .amount(claim.getInsuranceAmount())
            .status(InsurancePaymentStatus.PENDING)
            .build();
        
        insurancePayment = insurancePaymentRepository.save(insurancePayment);
        
        try {
            // CRITICAL: Create Payment via PaymentService (method=INSURANCE)
            CreatePaymentRequest paymentRequest = new CreatePaymentRequest(
                claim.getInvoiceId(),
                claim.getInsuranceAmount(),
                PaymentMethod.INSURANCE,
                "Insurance payment for claim: " + claimId
            );
            
            var paymentResponse = paymentService.createPayment(clinicId, processedBy, paymentRequest);
            
            // Complete the payment immediately
            CompletePaymentRequest completeRequest = new CompletePaymentRequest(
                LocalDateTime.now()
            );
            
            paymentService.completePayment(clinicId, paymentResponse.id(), completeRequest);
            
            // Update InsurancePayment to PAID
            insurancePayment.setPaymentId(paymentResponse.id());
            insurancePayment.setStatus(InsurancePaymentStatus.PAID);
            insurancePayment.setPaidAt(LocalDateTime.now());
            insurancePaymentRepository.save(insurancePayment);
            
            // Update claim to PAID
            claim.setStatus(InsuranceClaimStatus.PAID);
            claimRepository.save(claim);
            
            // Note: PaymentService automatically updates invoice balance
            // If patientPayAmount = 0, invoice will auto-transition to PAID
            
        } catch (Exception e) {
            // Reject insurance payment on failure
            insurancePayment.setStatus(InsurancePaymentStatus.REJECTED);
            insurancePaymentRepository.save(insurancePayment);
            throw new RuntimeException("Failed to process insurance payment: " + e.getMessage(), e);
        }
    }
    
    @Transactional(readOnly = true)
    public InsurancePayment getPaymentByClaimId(UUID claimId) {
        return insurancePaymentRepository.findByClaimId(claimId)
            .orElse(null);
    }
    
    @Transactional(readOnly = true)
    public InsurancePayment getPaymentByInvoiceId(UUID invoiceId) {
        return insurancePaymentRepository.findByInvoiceId(invoiceId)
            .orElse(null);
    }
}
