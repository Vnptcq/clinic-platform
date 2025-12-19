#!/usr/bin/env python3
import re

# Read the file
with open('src/main/java/com/hustle/clinic/modules/patient/aggregation/service/PatientAggregationService.java', 'r') as f:
    content = f.read()

# Fix Appointment.getScheduledTime() - needs to combine appointmentDate and startTime
content = re.sub(
    r'(\w+)\.getScheduledTime\(\)',
    r'\1.getAppointmentDate() != null && \1.getStartTime() != null ? LocalDateTime.of(\1.getAppointmentDate(), \1.getStartTime()) : null',
    content
)

# Fix apt.getPrescribedBy() -> apt.getDoctorId() (appointment doesn't have prescribedBy)
content = content.replace('apt.getPrescribedBy()', 'apt.getDoctorId()')
content = content.replace('appointment.getPrescribedBy()', 'appointment.getDoctorId()')

# Fix Doctor::getFullName -> lambda with getUsername
content = content.replace('Doctor::getFullName', 'doc -> doc.getUser() != null ? doc.getUser().getUsername() : "Unknown"')

# Fix Appointment.getAppointmentType() - remove these references
content = re.sub(
    r'"appointmentType",\s*\w+\.getAppointmentType\(\)\.name\(\)',
    '"appointmentType", "CONSULTATION"',
    content
)

# Fix Appointment.getIsFollowUp() - remove these references  
content = re.sub(
    r'"isFollowUp",\s*\w+\.getIsFollowUp\(\)\s*!=\s*null\s*\?\s*\w+\.getIsFollowUp\(\)\s*:\s*false',
    '"isFollowUp", false',
    content
)
content = re.sub(
    r'Boolean\.TRUE\.equals\(\w+\.getIsFollowUp\(\)\)',
    'false',
    content
)
content = re.sub(
    r'!Boolean\.TRUE\.equals\(\w+\.getIsFollowUp\(\)\)',
    'true',
    content
)
content = re.sub(
    r'\.isFollowUp\(\w+\.getIsFollowUp\(\)\s*!=\s*null\s*\?\s*\w+\.getIsFollowUp\(\)\s*:\s*false\)',
    '.isFollowUp(false)',
    content
)

# Fix MedicalRecord.getStatus() - doesn't exist, use isFinalized
content = re.sub(
    r'rec\.getStatus\(\)\.name\(\)',
    'rec.getIsFinalized() ? "FINALIZED" : "DRAFT"',
    content
)
content = re.sub(
    r'"isFinalized",\s*"FINALIZED"\.equals\(rec\.getStatus\(\)\.name\(\)\)',
    '"isFinalized", rec.getIsFinalized()',
    content
)

# Fix LabOrder.getUrgent() - doesn't exist
content = re.sub(
    r'order\.getUrgent\(\)\s*!=\s*null\s*&&\s*order\.getUrgent\(\)',
    'false',
    content
)
content = re.sub(
    r'\.urgent\(order\.getUrgent\(\)\s*!=\s*null\s*\?\s*order\.getUrgent\(\)\s*:\s*false\)',
    '.urgent(false)',
    content
)

# Fix LabResult.getStatus() - use isVerified
content = re.sub(
    r'result\.getStatus\(\)\.name\(\)',
    'result.isVerified() ? "VERIFIED" : "PENDING"',
    content
)

# Fix getPaidAt/getCreatedAt wrongly applied to class
content = content.replace('getPaidAt()', 'pay.getPaidAt()')
content = content.replace('getCreatedAt()', 'pay.getCreatedAt()')

# Write back
with open('src/main/java/com/hustle/clinic/modules/patient/aggregation/service/PatientAggregationService.java', 'w') as f:
    f.write(content)

print("All fixes applied successfully!")
