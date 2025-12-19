package com.hustle.clinic.modules.insurance.controller;

import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hustle.clinic.modules.insurance.entity.InsurancePayment;
import com.hustle.clinic.modules.insurance.service.InsurancePaymentService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/insurance/payments")
@RequiredArgsConstructor
public class InsurancePaymentController {
    
    private final InsurancePaymentService insurancePaymentService;
    
    /**
     * CRITICAL: Pay insurance claim - creates Payment(method=INSURANCE) via PaymentService
     */
    @PostMapping("/claims/{claimId}/pay")
    public ResponseEntity<Void> payClaim(
        @RequestHeader("X-Clinic-Id") UUID clinicId,
        @RequestHeader("X-User-Id") UUID processedBy,
        @PathVariable UUID claimId
    ) {
        insurancePaymentService.payClaim(clinicId, claimId, processedBy);
        return ResponseEntity.ok().build();
    }
    
    @GetMapping("/claims/{claimId}")
    public ResponseEntity<InsurancePayment> getPaymentByClaimId(
        @PathVariable UUID claimId
    ) {
        InsurancePayment payment = insurancePaymentService.getPaymentByClaimId(claimId);
        return payment != null ? ResponseEntity.ok(payment) : ResponseEntity.notFound().build();
    }
}
