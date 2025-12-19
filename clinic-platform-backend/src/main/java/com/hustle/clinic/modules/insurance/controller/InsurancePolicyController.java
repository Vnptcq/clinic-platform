package com.hustle.clinic.modules.insurance.controller;

import java.util.List;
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

import com.hustle.clinic.modules.insurance.dto.AddInsuranceCoverageRequest;
import com.hustle.clinic.modules.insurance.dto.CreateInsurancePolicyRequest;
import com.hustle.clinic.modules.insurance.dto.InsurancePolicyResponse;
import com.hustle.clinic.modules.insurance.service.InsurancePolicyService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/insurance/policies")
@RequiredArgsConstructor
public class InsurancePolicyController {
    
    private final InsurancePolicyService policyService;
    
    @PostMapping
    public ResponseEntity<InsurancePolicyResponse> updatePolicy(
        @RequestHeader("X-Clinic-Id") UUID clinicId,
        @Valid @RequestBody CreateInsurancePolicyRequest request
    ) {
        InsurancePolicyResponse response = policyService.createPolicy(clinicId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @PostMapping("/{policyId}/activate")
    public ResponseEntity<InsurancePolicyResponse> activatePolicy(
        @RequestHeader("X-Clinic-Id") UUID clinicId,
        @PathVariable UUID id
    ) {
        InsurancePolicyResponse response = policyService.activatePolicy(clinicId, id);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/{id}/suspend")
    public ResponseEntity<InsurancePolicyResponse> suspendPolicy(
        @RequestHeader("X-Clinic-Id") UUID clinicId,
        @PathVariable UUID id
    ) {
        InsurancePolicyResponse response = policyService.suspendPolicy(clinicId, id);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/{id}/coverages")
    public ResponseEntity<Void> addCoverage(
        @RequestHeader("X-Clinic-Id") UUID clinicId,
        @PathVariable UUID id,
        @Valid @RequestBody AddInsuranceCoverageRequest request
    ) {
        policyService.addCoverage(clinicId, id, request);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<InsurancePolicyResponse> getPolicy(
        @RequestHeader("X-Clinic-Id") UUID clinicId,
        @PathVariable UUID id
    ) {
        InsurancePolicyResponse response = policyService.getPolicyById(clinicId, id);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/patient/{patientId}")
    public ResponseEntity<List<InsurancePolicyResponse>> getPoliciesByPatientId(
        @PathVariable UUID patientId
    ) {
        List<InsurancePolicyResponse> responses = policyService.getPoliciesByPatientId(patientId);
        return ResponseEntity.ok(responses);
    }
}
