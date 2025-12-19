package com.hustle.clinic.modules.patient.aggregation.service;

import com.hustle.clinic.common.exception.ResourceNotFoundException;
import com.hustle.clinic.common.security.CurrentUser;
import com.hustle.clinic.common.security.SecurityUtils;
import com.hustle.clinic.modules.appointment.entity.Appointment;
import com.hustle.clinic.modules.appointment.repository.AppointmentRepository;
import com.hustle.clinic.modules.billing.entity.Invoice;
import com.hustle.clinic.modules.billing.entity.Payment;
import com.hustle.clinic.modules.billing.repository.InvoiceRepository;
import com.hustle.clinic.modules.billing.repository.PaymentRepository;
import com.hustle.clinic.modules.lab.entity.LabOrder;
import com.hustle.clinic.modules.lab.entity.LabResult;
import com.hustle.clinic.modules.lab.repository.LabOrderRepository;
import com.hustle.clinic.modules.lab.repository.LabResultRepository;
import com.hustle.clinic.modules.medical.entity.MedicalRecord;
import com.hustle.clinic.modules.medical.repository.MedicalRecordRepository;
import com.hustle.clinic.modules.patient.aggregation.dto.*;
import com.hustle.clinic.modules.patient.entity.Patient;
import com.hustle.clinic.modules.patient.entity.PatientStatus;
import com.hustle.clinic.modules.patient.repository.PatientRepository;
import com.hustle.clinic.modules.prescription.entity.Prescription;
import com.hustle.clinic.modules.prescription.repository.PrescriptionRepository;
import com.hustle.clinic.modules.staff.entity.Doctor;
import com.hustle.clinic.modules.staff.repository.DoctorRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Patient Aggregation Service
 * Phase 7.2: Patient-Centric API Layer
 * 
 * PURPOSE: Read-only aggregation of patient data from multiple sources
 * RULES:
 * - NO write operations
 * - NO transaction modification
 * - NO lazy entity exposure
 * - Maximum 5 DB queries per API
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class PatientAggregationService {

    private final PatientRepository patientRepository;
    private final AppointmentRepository appointmentRepository;
    private final MedicalRecordRepository medicalRecordRepository;
    private final LabOrderRepository labOrderRepository;
    private final LabResultRepository labResultRepository;
    private final PrescriptionRepository prescriptionRepository;
    private final InvoiceRepository invoiceRepository;
    private final PaymentRepository paymentRepository;
    private final DoctorRepository doctorRepository;

    /**
     * Get complete patient timeline with all events
     * Data sources: Appointments, Medical Records, Lab Orders, Lab Results, Prescriptions, Invoices, Payments
     */
    public PatientTimelineResponse getPatientTimeline(UUID clinicId, UUID patientId) {
        log.info("Fetching patient timeline for patientId: {}, clinicId: {}", patientId, clinicId);
        
        // Validate clinic context
        CurrentUser currentUser = SecurityUtils.getCurrentUser();
        SecurityUtils.requireSameClinic(clinicId);
        
        // Load patient
        Patient patient = patientRepository.findByIdAndClinicId(patientId, clinicId)
            .orElseThrow(() -> new ResourceNotFoundException("Patient not found"));
        
        // Collect all timeline items
        List<PatientTimelineItemResponse> items = new ArrayList<>();
        
        // Role-based data visibility
        boolean canSeeClinical = currentUser.hasAnyRole("DOCTOR", "NURSE");
        boolean canSeeBilling = currentUser.hasAnyRole("CASHIER", "DOCTOR");
        
        // 1. Appointments
        List<Appointment> appointments = appointmentRepository.findByPatientIdAndClinicId(patientId, clinicId);
        items.addAll(mapAppointmentsToTimeline(appointments));
        
        // 2. Medical Records
        if (canSeeClinical) {
            List<MedicalRecord> medicalRecords = medicalRecordRepository.findByPatientIdAndClinicId(patientId, clinicId);
            items.addAll(mapMedicalRecordsToTimeline(medicalRecords));
        }
        
        // 3. Lab Orders
        if (canSeeClinical) {
            List<LabOrder> labOrders = labOrderRepository.findByPatientIdAndClinicId(patientId, clinicId);
            items.addAll(mapLabOrdersToTimeline(labOrders));
        }
        
        // 4. Lab Results
        if (canSeeClinical) {
            List<LabResult> labResults = labResultRepository.findByPatientIdAndClinicId(patientId, clinicId);
            items.addAll(mapLabResultsToTimeline(labResults));
        }
        
        // 5. Prescriptions
        if (canSeeClinical) {
            List<Prescription> prescriptions = prescriptionRepository.findByPatientIdAndClinicId(patientId, clinicId);
            items.addAll(mapPrescriptionsToTimeline(prescriptions));
        }
        
        // 6. Invoices
        if (canSeeBilling) {
            List<Invoice> invoices = invoiceRepository.findByPatientIdAndClinicId(patientId, clinicId);
            items.addAll(mapInvoicesToTimeline(invoices));
        }
        
        // 7. Payments
        if (canSeeBilling) {
            List<Payment> payments = paymentRepository.findByPatientIdAndClinicId(patientId, clinicId);
            items.addAll(mapPaymentsToTimeline(payments));
        }
        
        // Sort by dateTime DESC
        items.sort(Comparator.comparing(PatientTimelineItemResponse::getDateTime).reversed());
        
        return PatientTimelineResponse.builder()
            .patientId(patient.getId())
            .patientName(patient.getFullName())
            .medicalRecordNumber(patient.getMedicalRecordNumber())
            .status(patient.getStatus())
            .items(items)
            .build();
    }

    /**
     * Get patient medical summary (clinical data only, no billing)
     */
    public PatientMedicalSummaryResponse getPatientMedicalSummary(UUID clinicId, UUID patientId) {
        log.info("Fetching patient medical summary for patientId: {}, clinicId: {}", patientId, clinicId);
        
        // Validate clinic context
        SecurityUtils.requireSameClinic(clinicId);
        
        // Load patient
        Patient patient = patientRepository.findByIdAndClinicId(patientId, clinicId)
            .orElseThrow(() -> new ResourceNotFoundException("Patient not found"));
        
        // Get last completed appointment
        List<Appointment> completedAppointments = appointmentRepository
            .findByPatientIdAndClinicIdOrderByScheduledTimeDesc(patientId, clinicId);
        
        Appointment lastVisit = completedAppointments.stream()
            .filter(a -> "COMPLETED".equals(a.getStatus().name()))
            .findFirst()
            .orElse(null);
        
        String lastDoctorName = null;
        String lastDiagnosis = null;
        
        if (lastVisit != null && lastVisit.getDoctorId() != null) {
            Doctor lastDoctor = doctorRepository.findById(lastVisit.getDoctorId()).orElse(null);
            if (lastDoctor != null) {
                lastDoctorName = lastDoctor.getUser() != null ? lastDoctor.getUser().getUsername() : "Unknown";
            }
            
            // Get diagnosis from medical record
            Optional<MedicalRecord> lastRecord = medicalRecordRepository
                .findByAppointmentIdAndClinicId(lastVisit.getId(), clinicId);
            if (lastRecord.isPresent()) {
                lastDiagnosis = lastRecord.get().getDiagnosis();
            }
        }
        
        // Count active prescriptions
        long activePrescriptionsCount = prescriptionRepository
            .countByPatientIdAndClinicIdAndStatusIn(patientId, clinicId, 
                Arrays.asList("ISSUED", "PARTIALLY_DISPENSED"));
        
        // Count pending lab orders
        long pendingLabOrdersCount = labOrderRepository
            .countByPatientIdAndClinicIdAndStatusIn(patientId, clinicId,
                Arrays.asList("ORDERED", "SAMPLE_COLLECTED", "PROCESSING"));
        
        // Count upcoming appointments
        long upcomingAppointmentsCount = appointmentRepository
            .countByPatientIdAndClinicIdAndStatusInAndScheduledTimeAfter(
                patientId, clinicId, 
                Arrays.asList("SCHEDULED", "CHECKED_IN"),
                LocalDateTime.now());
        
        return PatientMedicalSummaryResponse.builder()
            .patientId(patient.getId())
            .patientName(patient.getFullName())
            .medicalRecordNumber(patient.getMedicalRecordNumber())
            .status(patient.getStatus())
            .dob(patient.getDob())
            .gender(patient.getGender())
            .bloodType(patient.getBloodType())
            .chronicDiseases(patient.getChronicDiseases())
            .allergies(patient.getAllergiesText())
            .lastVisitDate(lastVisit != null ? lastVisit.getAppointmentDate() != null && lastVisit.getStartTime() != null ? LocalDateTime.of(lastVisit.getAppointmentDate(), lastVisit.getStartTime()) : null : null)
            .lastDoctorName(lastDoctorName)
            .lastDiagnosis(lastDiagnosis)
            .activePrescriptionsCount(Math.toIntExact(activePrescriptionsCount))
            .pendingLabOrdersCount(Math.toIntExact(pendingLabOrdersCount))
            .upcomingAppointmentsCount(Math.toIntExact(upcomingAppointmentsCount))
            .build();
    }

    /**
     * Get active care view (ongoing treatment)
     */
    public PatientActiveCareResponse getPatientActiveCare(UUID clinicId, UUID patientId) {
        log.info("Fetching patient active care for patientId: {}, clinicId: {}", patientId, clinicId);
        
        // Validate clinic context
        SecurityUtils.requireSameClinic(clinicId);
        
        // Load patient
        Patient patient = patientRepository.findByIdAndClinicId(patientId, clinicId)
            .orElseThrow(() -> new ResourceNotFoundException("Patient not found"));
        
        // Get active prescriptions
        List<Prescription> activePrescriptions = prescriptionRepository
            .findByPatientIdAndClinicIdAndStatusIn(patientId, clinicId,
                Arrays.asList("ISSUED", "PARTIALLY_DISPENSED"));
        
        // Get pending lab orders
        List<LabOrder> pendingLabOrders = labOrderRepository
            .findByPatientIdAndClinicIdAndStatusIn(patientId, clinicId,
                Arrays.asList("ORDERED", "SAMPLE_COLLECTED", "PROCESSING"));
        
        // Get upcoming appointments
        List<Appointment> upcomingAppointments = appointmentRepository
            .findByPatientIdAndClinicIdAndStatusInAndScheduledTimeAfter(
                patientId, clinicId,
                Arrays.asList("SCHEDULED", "CHECKED_IN"),
                LocalDateTime.now());
        
        // Separate follow-up appointments
        List<Appointment> followUps = upcomingAppointments.stream()
            .filter(a -> false)
            .collect(Collectors.toList());
        
        List<Appointment> regularAppointments = upcomingAppointments.stream()
            .filter(a -> !false)
            .collect(Collectors.toList());
        
        return PatientActiveCareResponse.builder()
            .patientId(patient.getId())
            .patientName(patient.getFullName())
            .medicalRecordNumber(patient.getMedicalRecordNumber())
            .activePrescriptions(mapToActivePrescriptionInfo(activePrescriptions))
            .pendingLabOrders(mapToPendingLabOrderInfo(pendingLabOrders))
            .upcomingAppointments(mapToUpcomingAppointmentInfo(regularAppointments))
            .followUpAppointments(mapToUpcomingAppointmentInfo(followUps))
            .build();
    }

    // ==================== TIMELINE MAPPING METHODS ====================
    
    private List<PatientTimelineItemResponse> mapAppointmentsToTimeline(List<Appointment> appointments) {
        return appointments.stream()
            .map(apt -> {
                String doctorName = apt.getDoctorId() != null 
                    ? doctorRepository.findById(apt.getDoctorId())
                        .map(doc -> doc.getUser() != null ? doc.getUser().getUsername() : "Unknown").orElse("Unknown")
                    : "No doctor assigned";
                
                return PatientTimelineItemResponse.builder()
                    .type(TimelineItemType.APPOINTMENT)
                    .refId(apt.getId())
                    .dateTime(apt.getAppointmentDate() != null && apt.getStartTime() != null ? LocalDateTime.of(apt.getAppointmentDate(), apt.getStartTime()) : null)
                    .title("Appointment with " + doctorName)
                    .summary(apt.getReason())
                    .status(apt.getStatus().name())
                    .metadata(Map.of(
                        "appointmentType", "CONSULTATION",
                        "isFollowUp", false
                    ))
                    .build();
            })
            .collect(Collectors.toList());
    }
    
    private List<PatientTimelineItemResponse> mapMedicalRecordsToTimeline(List<MedicalRecord> records) {
        return records.stream()
            .map(rec -> PatientTimelineItemResponse.builder()
                .type(TimelineItemType.MEDICAL_RECORD)
                .refId(rec.getId())
                .dateTime(rec.getCreatedAt())
                .title("Medical Record")
                .summary(rec.getChiefComplaint())
                .status(rec.getIsFinalized() ? "FINALIZED" : "DRAFT")
                .metadata(Map.of(
                    "diagnosis", rec.getDiagnosis() != null ? rec.getDiagnosis() : "",
                    "isFinalized", "FINALIZED".equals(rec.getIsFinalized() ? "FINALIZED" : "DRAFT")
                ))
                .build())
            .collect(Collectors.toList());
    }
    
    private List<PatientTimelineItemResponse> mapLabOrdersToTimeline(List<LabOrder> labOrders) {
        return labOrders.stream()
            .map(order -> PatientTimelineItemResponse.builder()
                .type(TimelineItemType.LAB_ORDER)
                .refId(order.getId())
                .dateTime(order.getOrderedAt())
                .title("Lab Order")
                .summary("Lab tests ordered")
                .status(order.getStatus().name())
                .metadata(Map.of(
                    "urgent", false
                ))
                .build())
            .collect(Collectors.toList());
    }
    
    private List<PatientTimelineItemResponse> mapLabResultsToTimeline(List<LabResult> results) {
        return results.stream()
            .map(result -> PatientTimelineItemResponse.builder()
                .type(TimelineItemType.LAB_RESULT)
                .refId(result.getId())
                .dateTime(result.getEnteredAt())
                .title("Lab Result")
                .summary("Lab Result")
                .status(result.isVerified() ? "VERIFIED" : "PENDING")
                .metadata(Map.of(
                    "isAbnormal", result.getAbnormalFlag() != null ? result.getAbnormalFlag() : false
                ))
                .build())
            .collect(Collectors.toList());
    }
    
    private List<PatientTimelineItemResponse> mapPrescriptionsToTimeline(List<Prescription> prescriptions) {
        return prescriptions.stream()
            .map(presc -> PatientTimelineItemResponse.builder()
                .type(TimelineItemType.PRESCRIPTION)
                .refId(presc.getId())
                .dateTime(presc.getIssuedAt())
                .title("Prescription")
                .summary("Medications prescribed")
                .status(presc.getStatus().name())
                .metadata(Map.of())
                .build())
            .collect(Collectors.toList());
    }
    
    private List<PatientTimelineItemResponse> mapInvoicesToTimeline(List<Invoice> invoices) {
        return invoices.stream()
            .map(inv -> PatientTimelineItemResponse.builder()
                .type(TimelineItemType.INVOICE)
                .refId(inv.getId())
                .dateTime(inv.getIssuedAt())
                .title("Invoice")
                .summary("Invoice " + inv.getInvoiceNumber())
                .status(inv.getStatus().name())
                .metadata(Map.of(
                    "totalAmount", inv.getTotalAmount(),
                    "outstandingAmount", inv.getTotalAmount()
                ))
                .build())
            .collect(Collectors.toList());
    }
    
    private List<PatientTimelineItemResponse> mapPaymentsToTimeline(List<Payment> payments) {
        return payments.stream()
            .map(pay -> PatientTimelineItemResponse.builder()
                .type(TimelineItemType.PAYMENT)
                .refId(pay.getId())
                .dateTime(pay.getPaidAt() != null ? pay.getPaidAt() : pay.getCreatedAt())
                .title("Payment")
                .summary("Payment via " + pay.getMethod().name())
                .status(pay.getStatus().name())
                .metadata(Map.of(
                    "amount", pay.getAmount()
                ))
                .build())
            .collect(Collectors.toList());
    }
    
    // ==================== ACTIVE CARE MAPPING METHODS ====================
    
    private List<ActivePrescriptionInfo> mapToActivePrescriptionInfo(List<Prescription> prescriptions) {
        return prescriptions.stream()
            .map(presc -> {
                String doctorName = presc.getPrescribedBy() != null
                    ? doctorRepository.findById(presc.getPrescribedBy())
                        .map(doc -> doc.getUser() != null ? doc.getUser().getUsername() : "Unknown").orElse("Unknown")
                    : "Unknown";
                
                return ActivePrescriptionInfo.builder()
                    .prescriptionId(presc.getId())
                    .issuedDate(presc.getIssuedAt())
                    .doctorName(doctorName)
                    .status(presc.getStatus().name())
                    .itemCount(0) // Will need to count from prescription items
                    .medicationSummary("Multiple medications") // Simplified
                    .build();
            })
            .collect(Collectors.toList());
    }
    
    private List<PendingLabOrderInfo> mapToPendingLabOrderInfo(List<LabOrder> labOrders) {
        return labOrders.stream()
            .map(order -> {
                String doctorName = order.getOrderedBy() != null
                    ? doctorRepository.findById(order.getOrderedBy())
                        .map(doc -> doc.getUser() != null ? doc.getUser().getUsername() : "Unknown").orElse("Unknown")
                    : "Unknown";
                
                return PendingLabOrderInfo.builder()
                    .labOrderId(order.getId())
                    .orderedDate(order.getOrderedAt())
                    .doctorName(doctorName)
                    .status(order.getStatus().name())
                    .itemCount(0) // Will need to count from lab order items
                    .testSummary("Multiple tests") // Simplified
                    .urgent(false)
                    .build();
            })
            .collect(Collectors.toList());
    }
    
    private List<UpcomingAppointmentInfo> mapToUpcomingAppointmentInfo(List<Appointment> appointments) {
        return appointments.stream()
            .map(apt -> {
                String doctorName = apt.getDoctorId() != null
                    ? doctorRepository.findById(apt.getDoctorId())
                        .map(doc -> doc.getUser() != null ? doc.getUser().getUsername() : "Unknown").orElse("Unknown")
                    : "No doctor assigned";
                
                return UpcomingAppointmentInfo.builder()
                    .appointmentId(apt.getId())
                    .scheduledTime(apt.getAppointmentDate() != null && apt.getStartTime() != null ? LocalDateTime.of(apt.getAppointmentDate(), apt.getStartTime()) : null)
                    .doctorName(doctorName)
                    .appointmentType("CONSULTATION")
                    .status(apt.getStatus().name())
                    .reason(apt.getReason())
                    .isFollowUp(false)
                    .build();
            })
            .collect(Collectors.toList());
    }

    /**
     * Get visit summary for an appointment
     * Temporary solution until Visit entity is created in Phase 7.3
     */
    public VisitSummaryResponse getVisitSummary(UUID clinicId, UUID appointmentId) {
        log.info("Fetching visit summary for appointmentId: {}, clinicId: {}", appointmentId, clinicId);
        
        // Validate clinic context
        CurrentUser currentUser = SecurityUtils.getCurrentUser();
        SecurityUtils.requireSameClinic(clinicId);
        
        // Load appointment
        Appointment appointment = appointmentRepository.findByIdAndClinicId(appointmentId, clinicId)
            .orElseThrow(() -> new ResourceNotFoundException("Appointment not found"));
        
        // Load patient
        Patient patient = patientRepository.findById(appointment.getPatientId())
            .orElseThrow(() -> new ResourceNotFoundException("Patient not found"));
        
        // Get doctor name
        String doctorName = appointment.getDoctorId() != null
            ? doctorRepository.findById(appointment.getDoctorId())
                .map(doc -> doc.getUser() != null ? doc.getUser().getUsername() : "Unknown").orElse("Unknown")
            : "No doctor assigned";
        
        // Load medical record
        Optional<MedicalRecord> medicalRecordOpt = medicalRecordRepository
            .findByAppointmentIdAndClinicId(appointmentId, clinicId);
        
        UUID medicalRecordId = null;
        String chiefComplaint = null;
        String diagnosis = null;
        String treatmentPlan = null;
        String notes = null;
        
        if (medicalRecordOpt.isPresent()) {
            MedicalRecord record = medicalRecordOpt.get();
            medicalRecordId = record.getId();
            chiefComplaint = record.getChiefComplaint();
            diagnosis = record.getDiagnosis();
            treatmentPlan = record.getTreatmentPlan();
            notes = record.getTreatmentPlan();
        }
        
        // Load lab orders
        List<VisitSummaryResponse.LabOrderSummary> labOrders = new ArrayList<>();
        if (medicalRecordId != null && currentUser.hasAnyRole("DOCTOR", "NURSE", "LAB_TECHNICIAN")) {
            List<LabOrder> orders = labOrderRepository.findAllByMedicalRecordIdAndClinicId(medicalRecordId, clinicId);
            labOrders = orders.stream()
                .map(order -> VisitSummaryResponse.LabOrderSummary.builder()
                    .labOrderId(order.getId())
                    .orderedDate(order.getOrderedAt())
                    .status(order.getStatus().name())
                    .itemCount(0) // Simplified
                    .testSummary("Lab tests")
                    .build())
                .collect(Collectors.toList());
        }
        
        // Load prescriptions
        List<VisitSummaryResponse.PrescriptionSummary> prescriptions = new ArrayList<>();
        if (medicalRecordId != null && currentUser.hasAnyRole("DOCTOR", "NURSE", "PHARMACIST")) {
            Optional<Prescription> prescriptionOpt = prescriptionRepository
                .findByMedicalRecordIdAndClinicId(medicalRecordId, clinicId);
            if (prescriptionOpt.isPresent()) {
                Prescription prescription = prescriptionOpt.get();
                prescriptions.add(VisitSummaryResponse.PrescriptionSummary.builder()
                    .prescriptionId(prescription.getId())
                    .issuedDate(prescription.getIssuedAt())
                    .status(prescription.getStatus().name())
                    .itemCount(0) // Simplified
                    .medicationSummary("Medications")
                    .build());
            }
        }
        
        // Load invoice and payments (billing roles only)
        VisitSummaryResponse.InvoiceSummary invoiceSummary = null;
        if (currentUser.hasAnyRole("CASHIER", "DOCTOR")) {
            Optional<Invoice> invoiceOpt = invoiceRepository
                .findByAppointmentIdAndClinicId(appointmentId, clinicId);
            if (invoiceOpt.isPresent()) {
                Invoice invoice = invoiceOpt.get();
                
                // Load payments
                List<Payment> payments = paymentRepository.findAllByInvoiceIdOrderByCreatedAtDesc(invoice.getId());
                List<VisitSummaryResponse.PaymentInfo> paymentInfos = payments.stream()
                    .map(pay -> VisitSummaryResponse.PaymentInfo.builder()
                        .paymentId(pay.getId())
                        .amount(pay.getAmount())
                        .paymentMethod(pay.getMethod().name())
                        .paymentDate(pay.getPaidAt() != null ? pay.getPaidAt() : pay.getCreatedAt())
                        .status(pay.getStatus().name())
                        .build())
                    .collect(Collectors.toList());
                
                invoiceSummary = VisitSummaryResponse.InvoiceSummary.builder()
                    .invoiceId(invoice.getId())
                    .totalAmount(invoice.getTotalAmount())
                    .paidAmount(invoice.getTotalAmount())
                    .outstandingAmount(invoice.getTotalAmount())
                    .status(invoice.getStatus().name())
                    .issuedDate(invoice.getIssuedAt())
                    .payments(paymentInfos)
                    .build();
            }
        }
        
        return VisitSummaryResponse.builder()
            .appointmentId(appointment.getId())
            .scheduledTime(appointment.getAppointmentDate() != null && appointment.getStartTime() != null ? LocalDateTime.of(appointment.getAppointmentDate(), appointment.getStartTime()) : null)
            .actualStartTime(appointment.getStartedAt())
            .actualEndTime(appointment.getCompletedAt())
            .appointmentType("CONSULTATION")
            .status(appointment.getStatus().name())
            .reason(appointment.getReason())
            .doctorName(doctorName)
            .patientId(patient.getId())
            .patientName(patient.getFullName())
            .medicalRecordNumber(patient.getMedicalRecordNumber())
            .medicalRecordId(medicalRecordId)
            .chiefComplaint(chiefComplaint)
            .diagnosis(diagnosis)
            .treatmentPlan(treatmentPlan)
            .notes(notes)
            .labOrders(labOrders)
            .prescriptions(prescriptions)
            .invoice(invoiceSummary)
            .build();
    }
}
