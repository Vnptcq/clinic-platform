package com.hustle.clinic.modules.insurance.mapper;

import com.hustle.clinic.modules.insurance.dto.InsurancePolicyResponse;
import com.hustle.clinic.modules.insurance.entity.InsurancePolicy;
import org.springframework.stereotype.Component;

@Component
public class InsurancePolicyMapper {
    
    public InsurancePolicyResponse toResponse(InsurancePolicy policy) {
        return new InsurancePolicyResponse(
            policy.getId(),
            policy.getClinicId(),
            policy.getProviderName(),
            policy.getPolicyNumber(),
            policy.getPatientId(),
            policy.getValidFrom(),
            policy.getValidTo(),
            policy.getStatus(),
            policy.isActiveAndValid(java.time.LocalDate.now()),
            policy.getCreatedAt(),
            policy.getUpdatedAt()
        );
    }
}
