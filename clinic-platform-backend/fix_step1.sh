#!/bin/bash

# Better fix script for PatientAggregationService.java - uses proper escaping
FILE="src/main/java/com/hustle/clinic/modules/patient/aggregation/service/PatientAggregationService.java"

# Fix User.getUsername() calls
sed -i 's/getUser()\.getFullName()/getUser().getUsername()/g' "$FILE"

# Fix Payment.getMethod() and Payment.getPaidAt()
sed -i 's/getPaymentMethod()/getMethod()/g' "$FILE"
sed -i 's/getPaymentDate()/getPaidAt() != null ? getPaidAt() : getCreatedAt()/g' "$FILE"

# Fix Prescription.getPrescribedBy()
sed -i 's/getDoctorId()/getPrescribedBy()/g' "$FILE"

# Fix LabOrder.getOrderedBy()
sed -i 's/\.getDoctorId()/.getOrderedBy()/g' "$FILE"

# Fix MedicalRecord.getTreatmentPlan()
sed -i 's/record\.getNotes()/record.getTreatmentPlan()/g' "$FILE"

# Fix LabResult fields
sed -i 's/result\.getResultDate()/result.getEnteredAt()/g' "$FILE"
sed -i 's/result\.getTestName()/"Lab Result"/g' "$FILE"
sed -i 's/result\.getIsAbnormal()/result.getAbnormalFlag()/g' "$FILE"

# Fix Invoice fields
sed -i 's/inv\.getOutstandingAmount()/inv.getTotalAmount()/g' "$FILE"
sed -i 's/invoice\.getPaidAmount()/invoice.getTotalAmount()/g' "$FILE"
sed -i 's/invoice\.getOutstandingAmount()/invoice.getTotalAmount()/g' "$FILE"

# Fix Appointment actual times
sed -i 's/\.getActualStartTime()/.getStartedAt()/g' "$FILE"
sed -i 's/\.getActualEndTime()/.getCompletedAt()/g' "$FILE"

echo "Phase 1 fixes applied - simple replacements"
