package com.hustle.clinic.modules.medical.service.impl;

import com.hustle.clinic.modules.appointment.entity.Appointment;
import com.hustle.clinic.modules.appointment.enums.AppointmentStatus;
import com.hustle.clinic.modules.appointment.repository.AppointmentRepository;
import com.hustle.clinic.modules.medical.dto.*;
import com.hustle.clinic.modules.medical.entity.MedicalAttachment;
import com.hustle.clinic.modules.medical.entity.MedicalRecord;
import com.hustle.clinic.modules.medical.entity.MedicalService;
import com.hustle.clinic.modules.medical.exception.AppointmentNotCompletedException;
import com.hustle.clinic.modules.medical.exception.MedicalRecordFinalizedException;
import com.hustle.clinic.modules.medical.exception.MedicalRecordHashMismatchException;
import com.hustle.clinic.modules.medical.exception.MedicalRecordNotFoundException;
import com.hustle.clinic.modules.medical.mapper.MedicalAttachmentMapper;
import com.hustle.clinic.modules.medical.mapper.MedicalRecordMapper;
import com.hustle.clinic.modules.medical.mapper.MedicalServiceMapper;
import com.hustle.clinic.modules.medical.repository.MedicalAttachmentRepository;
import com.hustle.clinic.modules.medical.repository.MedicalRecordRepository;
import com.hustle.clinic.modules.medical.repository.MedicalServiceRepository;
import com.hustle.clinic.modules.medical.service.MedicalRecordService;
import com.hustle.clinic.modules.medical.util.MedicalRecordHashUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Implementation of MedicalRecordService
 * Enforces immutability rules for finalized records
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MedicalRecordServiceImpl implements MedicalRecordService {

    private final MedicalRecordRepository medicalRecordRepository;
    private final MedicalServiceRepository medicalServiceRepository;
    private final MedicalAttachmentRepository medicalAttachmentRepository;
    private final AppointmentRepository appointmentRepository;
    
    private final MedicalRecordMapper medicalRecordMapper;
    private final MedicalServiceMapper medicalServiceMapper;
    private final MedicalAttachmentMapper medicalAttachmentMapper;

    @Override
    @Transactional
    public MedicalRecordResponse createMedicalRecord(UUID clinicId, UUID doctorId, CreateMedicalRecordRequest request) {
        log.info("Creating medical record for appointment: {} by doctor: {}", request.appointmentId(), doctorId);

        // Validate appointment exists and is COMPLETED
        Appointment appointment = appointmentRepository.findByIdAndClinicId(request.appointmentId(), clinicId)
            .orElseThrow(() -> new AppointmentNotCompletedException(
                "Appointment not found: " + request.appointmentId()));

        if (appointment.getStatus() != AppointmentStatus.COMPLETED) {
            throw new AppointmentNotCompletedException(
                "Appointment must be COMPLETED before creating medical record. Current status: " + appointment.getStatus());
        }

        // Check if medical record already exists for this appointment
        if (medicalRecordRepository.existsByAppointmentIdAndClinicId(request.appointmentId(), clinicId)) {
            throw new IllegalStateException("Medical record already exists for appointment: " + request.appointmentId());
        }

        // Create medical record
        MedicalRecord medicalRecord = medicalRecordMapper.toEntity(request);
        medicalRecord.setClinicId(clinicId);
        medicalRecord.setDoctorId(doctorId);
        medicalRecord.setIsFinalized(false);
        medicalRecord.setCreatedAt(LocalDateTime.now());
        medicalRecord.setUpdatedAt(LocalDateTime.now());

        MedicalRecord saved = medicalRecordRepository.save(medicalRecord);
        log.info("Medical record created successfully: {}", saved.getId());

        return medicalRecordMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public MedicalRecordResponse updateMedicalRecord(UUID clinicId, UUID id, UUID userId, UpdateMedicalRecordRequest request) {
        log.info("Updating medical record: {} by user: {}", id, userId);

        MedicalRecord medicalRecord = findMedicalRecordByIdAndClinicId(id, clinicId);

        // Check if record is modifiable
        if (!medicalRecord.isModifiable()) {
            throw new MedicalRecordFinalizedException(
                "Cannot update finalized medical record: " + id);
        }

        // Update fields
        if (request.chiefComplaint() != null) {
            medicalRecord.setChiefComplaint(request.chiefComplaint());
        }
        if (request.icd10Main() != null) {
            medicalRecord.setIcd10Main(request.icd10Main());
        }
        if (request.icd10Sub() != null) {
            medicalRecord.setIcd10Sub(request.icd10Sub());
        }
        if (request.diagnosis() != null) {
            medicalRecord.setDiagnosis(request.diagnosis());
        }
        if (request.treatmentPlan() != null) {
            medicalRecord.setTreatmentPlan(request.treatmentPlan());
        }
        if (request.vitalSignsJson() != null) {
            medicalRecord.setVitalSignsJson(request.vitalSignsJson());
        }
        if (request.followUpDate() != null) {
            medicalRecord.setFollowUpDate(request.followUpDate());
        }

        medicalRecord.setUpdatedAt(LocalDateTime.now());
        medicalRecord.setUpdatedBy(userId);

        MedicalRecord updated = medicalRecordRepository.save(medicalRecord);
        log.info("Medical record updated successfully: {}", updated.getId());

        return medicalRecordMapper.toResponse(updated);
    }

    @Override
    @Transactional
    public MedicalRecordResponse finalizeMedicalRecord(UUID clinicId, UUID id, UUID userId) {
        log.info("Finalizing medical record: {} by user: {}", id, userId);

        MedicalRecord medicalRecord = findMedicalRecordByIdAndClinicId(id, clinicId);

        // Check if already finalized
        if (medicalRecord.getIsFinalized()) {
            throw new MedicalRecordFinalizedException(
                "Medical record is already finalized: " + id);
        }

        // Check if ready for finalization
        if (!medicalRecord.isReadyForFinalization()) {
            throw new IllegalStateException(
                "Medical record is not ready for finalization. Required fields missing: " + id);
        }

        // Generate hash
        LocalDateTime now = LocalDateTime.now();
        medicalRecord.setFinalizedAt(now);
        String hash = MedicalRecordHashUtil.generateHash(medicalRecord);

        // Finalize record
        medicalRecord.finalize(userId, hash);

        MedicalRecord finalized = medicalRecordRepository.save(medicalRecord);
        log.info("Medical record finalized successfully: {} with hash: {}", finalized.getId(), hash);

        // TODO: Create audit log entry for finalization

        return medicalRecordMapper.toResponse(finalized);
    }

    @Override
    @Transactional(readOnly = true)
    public MedicalRecordResponse getMedicalRecordById(UUID clinicId, UUID id) {
        log.debug("Getting medical record: {}", id);

        MedicalRecord medicalRecord = findMedicalRecordByIdAndClinicId(id, clinicId);

        // Verify hash for finalized records
        if (medicalRecord.getIsFinalized()) {
            if (!MedicalRecordHashUtil.verifyHash(medicalRecord)) {
                log.error("Hash mismatch for medical record: {}", id);
                throw new MedicalRecordHashMismatchException(
                    "Medical record hash verification failed. Data may have been tampered: " + id);
            }
        }

        return medicalRecordMapper.toResponse(medicalRecord);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MedicalRecordResponse> getMedicalRecordsByPatient(UUID clinicId, UUID patientId) {
        log.debug("Getting medical records for patient: {}", patientId);

        List<MedicalRecord> records = medicalRecordRepository.findAllByPatientIdAndClinicId(patientId, clinicId);

        // Verify hashes for finalized records
        records.stream()
            .filter(MedicalRecord::getIsFinalized)
            .forEach(record -> {
                if (!MedicalRecordHashUtil.verifyHash(record)) {
                    log.error("Hash mismatch for medical record: {}", record.getId());
                    throw new MedicalRecordHashMismatchException(
                        "Medical record hash verification failed: " + record.getId());
                }
            });

        return records.stream()
            .map(medicalRecordMapper::toResponse)
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<MedicalRecordResponse> getMedicalRecordsByDoctor(UUID clinicId, UUID doctorId) {
        log.debug("Getting medical records for doctor: {}", doctorId);

        List<MedicalRecord> records = medicalRecordRepository.findAllByDoctorIdAndClinicId(doctorId, clinicId);

        return records.stream()
            .map(medicalRecordMapper::toResponse)
            .toList();
    }

    /**
     * Phase 4.2: Service operations moved to MedicalServiceService
     * See com.hustle.clinic.modules.service.service.MedicalServiceService for:
     * - addMedicalService() with price snapshot
     * - getMedicalServicesByRecord()
     * - removeMedicalService()
     * - calculateRecordTotal()
     */

    @Override
    @Transactional
    public MedicalAttachmentResponse addAttachmentToRecord(UUID clinicId, UUID medicalRecordId, AddMedicalAttachmentRequest request) {
        log.info("Adding attachment to medical record: {}", medicalRecordId);

        MedicalRecord medicalRecord = findMedicalRecordByIdAndClinicId(medicalRecordId, clinicId);

        // Check if record is modifiable
        if (!medicalRecord.isModifiable()) {
            throw new MedicalRecordFinalizedException(
                "Cannot add attachment to finalized medical record: " + medicalRecordId);
        }

        // Create medical attachment
        MedicalAttachment medicalAttachment = medicalAttachmentMapper.toEntity(request);
        medicalAttachment.setMedicalRecordId(medicalRecordId);
        medicalAttachment.setCreatedAt(LocalDateTime.now());

        MedicalAttachment saved = medicalAttachmentRepository.save(medicalAttachment);
        log.info("Attachment added to medical record successfully: {}", saved.getId());

        return medicalAttachmentMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MedicalAttachmentResponse> getAttachmentsForRecord(UUID clinicId, UUID medicalRecordId) {
        log.debug("Getting attachments for medical record: {}", medicalRecordId);

        // Verify record exists and belongs to clinic
        findMedicalRecordByIdAndClinicId(medicalRecordId, clinicId);

        List<MedicalAttachment> attachments = medicalAttachmentRepository.findAllByMedicalRecordId(medicalRecordId);

        return attachments.stream()
            .map(medicalAttachmentMapper::toResponse)
            .toList();
    }

    @Override
    @Transactional
    public void deleteMedicalRecord(UUID clinicId, UUID id, UUID userId) {
        log.info("Deleting medical record: {} by user: {}", id, userId);

        MedicalRecord medicalRecord = findMedicalRecordByIdAndClinicId(id, clinicId);

        // Check if record is modifiable
        if (!medicalRecord.isModifiable()) {
            throw new MedicalRecordFinalizedException(
                "Cannot delete finalized medical record: " + id);
        }

        // Soft delete
        medicalRecord.setDeletedAt(LocalDateTime.now());

        medicalRecordRepository.save(medicalRecord);
        log.info("Medical record deleted successfully: {}", id);
    }

    /**
     * Helper method to find medical record with clinic scoping
     */
    private MedicalRecord findMedicalRecordByIdAndClinicId(UUID id, UUID clinicId) {
        return medicalRecordRepository.findByIdAndClinicId(id, clinicId)
            .orElseThrow(() -> new MedicalRecordNotFoundException(
                "Medical record not found: " + id));
    }
}
