package com.hustle.clinic.modules.lab.service.impl;

import com.hustle.clinic.modules.lab.dto.EnterLabResultRequest;
import com.hustle.clinic.modules.lab.dto.LabResultResponse;
import com.hustle.clinic.modules.lab.dto.UpdateLabResultRequest;
import com.hustle.clinic.modules.lab.entity.LabOrder;
import com.hustle.clinic.modules.lab.entity.LabOrderItem;
import com.hustle.clinic.modules.lab.entity.LabResult;
import com.hustle.clinic.modules.lab.enums.LabOrderStatus;
import com.hustle.clinic.modules.lab.enums.LabTestStatus;
import com.hustle.clinic.modules.lab.exception.LabOrderItemNotFoundException;
import com.hustle.clinic.modules.lab.exception.LabResultNotFoundException;
import com.hustle.clinic.modules.lab.exception.LabResultVerifiedException;
import com.hustle.clinic.modules.lab.mapper.LabResultMapper;
import com.hustle.clinic.modules.lab.repository.LabOrderItemRepository;
import com.hustle.clinic.modules.lab.repository.LabOrderRepository;
import com.hustle.clinic.modules.lab.repository.LabResultRepository;
import com.hustle.clinic.modules.lab.service.LabResultService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Implementation of LabResultService
 * 
 * CRITICAL RULES:
 * 1. Results are IMMUTABLE after verification
 * 2. Verification requires Doctor role (TODO: implement when auth added)
 * 3. After result verified → LabOrderItem status = COMPLETED
 * 4. If all items completed → LabOrder status = COMPLETED
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LabResultServiceImpl implements LabResultService {

    private final LabResultRepository labResultRepository;
    private final LabOrderItemRepository labOrderItemRepository;
    private final LabOrderRepository labOrderRepository;
    
    private final LabResultMapper labResultMapper;

    @Override
    @Transactional
    public LabResultResponse enterLabResult(UUID clinicId, UUID labOrderItemId,
                                           UUID enteredBy, EnterLabResultRequest request) {
        log.info("Entering lab result for item: {}, enteredBy: {}, type: {}",
            labOrderItemId, enteredBy, request.resultType());

        // 1. Validate lab order item exists
        LabOrderItem labOrderItem = getLabOrderItemEntity(clinicId, labOrderItemId);

        // 2. Check if result already exists
        if (labResultRepository.existsByLabOrderItemId(labOrderItemId)) {
            throw new IllegalStateException(
                "Result already exists for lab order item: " + labOrderItemId +
                ". Use update instead.");
        }

        // 3. Create LabResult
        LabResult labResult = LabResult.builder()
            .labOrderItemId(labOrderItemId)
            .resultType(request.resultType())
            .numericValue(request.numericValue())
            .textValue(request.textValue())
            .booleanValue(request.booleanValue())
            .unit(request.unit())
            .referenceRange(request.referenceRange())
            .abnormalFlag(request.abnormalFlag())
            .resultNotes(request.resultNotes())
            .enteredBy(enteredBy)
            .enteredAt(LocalDateTime.now())
            .build();

        LabResult saved = labResultRepository.save(labResult);

        // 4. Update LabOrderItem status to COLLECTED (sample was collected to get result)
        if (labOrderItem.getStatus() == LabTestStatus.PENDING) {
            labOrderItem.setStatus(LabTestStatus.COLLECTED);
            labOrderItem.setUpdatedAt(LocalDateTime.now());
            labOrderItemRepository.save(labOrderItem);
            
            log.debug("Updated lab order item status: {} → COLLECTED", labOrderItemId);
        }

        log.info("Lab result entered successfully: {}", saved.getId());

        return labResultMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public LabResultResponse updateLabResult(UUID clinicId, UUID labResultId,
                                            UpdateLabResultRequest request) {
        log.info("Updating lab result: {}", labResultId);

        // 1. Get result
        LabResult labResult = getLabResultEntity(clinicId, labResultId);

        // 2. CRITICAL: Check if result is verified (IMMUTABLE)
        if (!labResult.isModifiable()) {
            throw new LabResultVerifiedException(
                "Cannot update verified lab result: " + labResultId);
        }

        // 3. Update result fields
        labResult.setResultType(request.resultType());
        labResult.setNumericValue(request.numericValue());
        labResult.setTextValue(request.textValue());
        labResult.setBooleanValue(request.booleanValue());
        labResult.setUnit(request.unit());
        labResult.setReferenceRange(request.referenceRange());
        labResult.setAbnormalFlag(request.abnormalFlag());
        labResult.setResultNotes(request.resultNotes());
        labResult.setUpdatedAt(LocalDateTime.now());

        LabResult updated = labResultRepository.save(labResult);

        log.info("Lab result updated successfully: {}", labResultId);

        return labResultMapper.toResponse(updated);
    }

    @Override
    @Transactional
    public LabResultResponse verifyLabResult(UUID clinicId, UUID labResultId, UUID verifiedBy) {
        log.info("Verifying lab result: {}, verifiedBy: {}", labResultId, verifiedBy);

        // 1. Get result
        LabResult labResult = getLabResultEntity(clinicId, labResultId);

        // 2. Check if already verified
        if (labResult.isVerified()) {
            throw new LabResultVerifiedException(
                "Lab result already verified: " + labResultId);
        }

        // TODO: Validate verifiedBy has Doctor role when authentication is implemented

        // 3. CRITICAL: Mark result as verified (IMMUTABLE)
        labResult.setVerifiedBy(verifiedBy);
        labResult.setVerifiedAt(LocalDateTime.now());
        labResult.setUpdatedAt(LocalDateTime.now());

        LabResult verified = labResultRepository.save(labResult);

        log.info("Lab result VERIFIED: {} (IMMUTABLE)", labResultId);

        // 4. Update LabOrderItem status to COMPLETED
        LabOrderItem labOrderItem = getLabOrderItemEntity(clinicId, 
            labResult.getLabOrderItemId());

        if (labOrderItem.canTransitionTo(LabTestStatus.COMPLETED)) {
            labOrderItem.setStatus(LabTestStatus.COMPLETED);
            labOrderItem.setUpdatedAt(LocalDateTime.now());
            labOrderItemRepository.save(labOrderItem);

            log.info("Lab order item completed: {}", labOrderItem.getId());

            // 5. Check if all items are completed → update LabOrder to COMPLETED
            checkAndCompleteLabOrder(clinicId, labOrderItem.getLabOrderId());
        }

        return labResultMapper.toResponse(verified);
    }

    @Override
    @Transactional(readOnly = true)
    public LabResultResponse getLabResultByItem(UUID clinicId, UUID labOrderItemId) {
        log.debug("Getting lab result for item: {}", labOrderItemId);

        // Validate lab order item exists
        getLabOrderItemEntity(clinicId, labOrderItemId);

        LabResult labResult = labResultRepository.findByLabOrderItemId(labOrderItemId)
            .orElseThrow(() -> new LabResultNotFoundException(
                "Lab result not found for item: " + labOrderItemId));

        return labResultMapper.toResponse(labResult);
    }

    @Override
    @Transactional(readOnly = true)
    public LabResultResponse getLabResultById(UUID clinicId, UUID labResultId) {
        log.debug("Getting lab result: {}", labResultId);

        LabResult labResult = getLabResultEntity(clinicId, labResultId);

        return labResultMapper.toResponse(labResult);
    }

    /**
     * Helper: Get lab order item entity with validation
     */
    private LabOrderItem getLabOrderItemEntity(UUID clinicId, UUID labOrderItemId) {
        LabOrderItem item = labOrderItemRepository.findById(labOrderItemId)
            .orElseThrow(() -> new LabOrderItemNotFoundException(
                "Lab order item not found: " + labOrderItemId));

        // Validate clinic ID via lab order
        LabOrder labOrder = labOrderRepository.findByIdAndClinicId(
            item.getLabOrderId(), clinicId)
            .orElseThrow(() -> new IllegalArgumentException(
                "Lab order not found or does not belong to clinic: " + 
                item.getLabOrderId()));

        return item;
    }

    /**
     * Helper: Get lab result entity with clinic validation
     */
    private LabResult getLabResultEntity(UUID clinicId, UUID labResultId) {
        LabResult result = labResultRepository.findById(labResultId)
            .orElseThrow(() -> new LabResultNotFoundException(
                "Lab result not found: " + labResultId));

        // Validate via lab order item → lab order → clinic
        getLabOrderItemEntity(clinicId, result.getLabOrderItemId());

        return result;
    }

    /**
     * CRITICAL HELPER: Check if all lab order items are completed
     * If yes, automatically update LabOrder status to COMPLETED
     */
    private void checkAndCompleteLabOrder(UUID clinicId, UUID labOrderId) {
        log.debug("Checking if all items completed for lab order: {}", labOrderId);

        // Count items that are NOT completed
        long uncompletedCount = labOrderItemRepository
            .countByLabOrderIdAndStatus(labOrderId, LabTestStatus.PENDING) +
            labOrderItemRepository
            .countByLabOrderIdAndStatus(labOrderId, LabTestStatus.COLLECTED) +
            labOrderItemRepository
            .countByLabOrderIdAndStatus(labOrderId, LabTestStatus.PROCESSING);

        if (uncompletedCount == 0) {
            // All items completed → update lab order to COMPLETED
            LabOrder labOrder = labOrderRepository.findByIdAndClinicId(labOrderId, clinicId)
                .orElseThrow(() -> new IllegalArgumentException(
                    "Lab order not found: " + labOrderId));

            if (labOrder.canTransitionTo(LabOrderStatus.COMPLETED)) {
                labOrder.setStatus(LabOrderStatus.COMPLETED);
                labOrder.setUpdatedAt(LocalDateTime.now());
                labOrderRepository.save(labOrder);

                log.info("Lab order auto-completed (all items done): {}", labOrderId);
            }
        } else {
            log.debug("Lab order {} has {} uncompleted items", labOrderId, uncompletedCount);
        }
    }
}
