package com.hustle.clinic.modules.lab.service;

import com.hustle.clinic.modules.lab.dto.EnterLabResultRequest;
import com.hustle.clinic.modules.lab.dto.LabResultResponse;
import com.hustle.clinic.modules.lab.dto.UpdateLabResultRequest;

import java.util.UUID;

/**
 * Service interface for lab result operations
 * 
 * Handles lab test result entry and verification workflow
 */
public interface LabResultService {

    /**
     * Enter lab result for a lab order item
     * 
     * VALIDATIONS:
     * - LabOrderItem must exist
     * - Result must NOT already exist (use update instead)
     * - enteredBy typically Lab Technician role
     * 
     * @param clinicId the clinic ID
     * @param labOrderItemId the lab order item ID
     * @param enteredBy the user ID who entered the result
     * @param request the result data
     * @return created lab result
     */
    LabResultResponse enterLabResult(UUID clinicId, UUID labOrderItemId, 
                                    UUID enteredBy, EnterLabResultRequest request);

    /**
     * Update lab result before verification
     * 
     * CRITICAL:
     * - Result must NOT be verified (immutable after verification)
     * - Throws LabResultVerifiedException if already verified
     * 
     * @param clinicId the clinic ID
     * @param labResultId the lab result ID
     * @param request the updated result data
     * @return updated lab result
     */
    LabResultResponse updateLabResult(UUID clinicId, UUID labResultId, 
                                     UpdateLabResultRequest request);

    /**
     * Verify lab result (FINAL, IMMUTABLE)
     * 
     * CRITICAL:
     * - verifiedBy must be Doctor role
     * - After verification, result becomes IMMUTABLE
     * - Automatically updates LabOrderItem status to COMPLETED
     * - If all items completed, updates LabOrder status to COMPLETED
     * 
     * @param clinicId the clinic ID
     * @param labResultId the lab result ID
     * @param verifiedBy the doctor ID who verified
     * @return verified lab result
     */
    LabResultResponse verifyLabResult(UUID clinicId, UUID labResultId, UUID verifiedBy);

    /**
     * Get lab result by lab order item ID
     * 
     * @param clinicId the clinic ID
     * @param labOrderItemId the lab order item ID
     * @return lab result if exists
     */
    LabResultResponse getLabResultByItem(UUID clinicId, UUID labOrderItemId);

    /**
     * Get lab result by result ID
     * 
     * @param clinicId the clinic ID
     * @param labResultId the lab result ID
     * @return lab result
     */
    LabResultResponse getLabResultById(UUID clinicId, UUID labResultId);
}
