package com.hustle.clinic.modules.insurance.controller;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hustle.clinic.modules.insurance.dto.CreateInsuranceClaimRequest;
import com.hustle.clinic.modules.insurance.dto.InsuranceClaimResponse;
import com.hustle.clinic.modules.insurance.dto.RejectInsuranceClaimRequest;
import com.hustle.clinic.modules.insurance.service.InsuranceClaimService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/insurance/claims")
@RequiredArgsConstructor
public class InsuranceClaimController {
    
    private final InsuranceClaimService claimService;
    
    @PostMapping
    public ResponseEntity<InsuranceClaimResponse> createClaim(
        @RequestHeader("X-Clinic-Id") UUID clinicId,
        @Valid @RequestBody CreateInsuranceClaimRequest request
    ) {
        InsuranceClaimResponse response = claimService.createClaim(clinicId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @PostMapping("/{id}/submit")
    public ResponseEntity<InsuranceClaimResponse> submitClaim(
        @RequestHeader("X-Clinic-Id") UUID clinicId,
        @PathVariable UUID id
    ) {
        InsuranceClaimResponse response = claimService.submitClaim(clinicId, id);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/{id}/approve")
    public ResponseEntity<InsuranceClaimResponse> approveClaim(
        @RequestHeader("X-Clinic-Id") UUID clinicId,
        @RequestHeader("X-User-Id") UUID approvedBy,
        @PathVariable UUID id
    ) {
        InsuranceClaimResponse response = claimService.approveClaim(clinicId, id, approvedBy);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/{id}/reject")
    public ResponseEntity<InsuranceClaimResponse> rejectClaim(
        @RequestHeader("X-Clinic-Id") UUID clinicId,
        @PathVariable UUID id,
        @Valid @RequestBody RejectInsuranceClaimRequest request
    ) {
        InsuranceClaimResponse response = claimService.rejectClaim(clinicId, id, request);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<InsuranceClaimResponse> getClaimById(
        @RequestHeader("X-Clinic-Id") UUID clinicId,
        @PathVariable UUID id
    ) {
        InsuranceClaimResponse response = claimService.getClaimById(clinicId, id);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/invoice/{invoiceId}")
    public ResponseEntity<InsuranceClaimResponse> getClaimByInvoice(
        @RequestHeader("X-Clinic-Id") UUID clinicId,
        @PathVariable UUID invoiceId
    ) {
        InsuranceClaimResponse response = claimService.getClaimByInvoice(clinicId, invoiceId);
        return ResponseEntity.ok(response);
    }
}
