package com.hustle.clinic.modules.service.service;

import com.hustle.clinic.modules.medical.dto.AddMedicalServiceRequest;
import com.hustle.clinic.modules.medical.dto.MedicalServiceResponse;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * Service interface for managing medical services
 * Handles service addition with price snapshot and RBAC validation
 */
public interface MedicalServiceService {

    /**
     * Add a medical service to a medical record with price snapshot
     * 
     * CRITICAL: Implements price snapshot pattern:
     * 1. Validate medical record NOT finalized
     * 2. Validate service catalog is ACTIVE
     * 3. Check RBAC: If service.isControlled=true, require Doctor role
     * 4. Fetch current effective price for clinic/service/price_type/date
     * 5. Create MedicalService with snapshot: serviceCatalogId, unitPrice, quantity, totalPrice
     * 6. Price is immutable after creation
     * 
     * @param clinicId the clinic ID
     * @param medicalRecordId the medical record ID
     * @param request the service request with serviceCatalogId, priceType, quantity
     * @return the created medical service with snapshot price
     * @throws ServiceNotActiveException if service is INACTIVE
     * @throws UnauthorizedServiceAccessException if controlled service and not Doctor
     * @throws ServicePriceNotFoundException if no effective price found
     * @throws IllegalStateException if medical record is finalized
     */
    MedicalServiceResponse addMedicalService(UUID clinicId, UUID medicalRecordId,
                                            AddMedicalServiceRequest request);

    /**
     * Get all medical services for a medical record
     * 
     * @param clinicId the clinic ID
     * @param medicalRecordId the medical record ID
     * @return list of medical services with snapshot prices
     */
    List<MedicalServiceResponse> getMedicalServicesByRecord(UUID clinicId, UUID medicalRecordId);

    /**
     * Remove a medical service from a medical record
     * 
     * Only allowed if medical record is NOT finalized
     * 
     * @param clinicId the clinic ID
     * @param id the medical service ID
     * @throws IllegalStateException if medical record is finalized
     */
    void removeMedicalService(UUID clinicId, UUID id);

    /**
     * Calculate total cost of all services in a medical record
     * 
     * Sums all totalPrice fields (quantity * unitPrice snapshot)
     * 
     * @param medicalRecordId the medical record ID
     * @return total cost
     */
    BigDecimal calculateRecordTotal(UUID medicalRecordId);
}
