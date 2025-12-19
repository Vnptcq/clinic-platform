package com.hustle.clinic.modules.medical.util;

import com.hustle.clinic.modules.medical.entity.MedicalRecord;
import lombok.experimental.UtilityClass;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.TreeMap;

/**
 * Utility class for generating tamper-proof SHA-256 hash for medical records
 * Hash includes: patient_id, doctor_id, appointment_id, chief_complaint, icd10_main, icd10_sub,
 * diagnosis, treatment_plan, vital_signs_json, follow_up_date, finalized_at
 */
@UtilityClass
public class MedicalRecordHashUtil {

    private static final String HASH_ALGORITHM = "SHA-256";
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE;
    private static final DateTimeFormatter DATETIME_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    /**
     * Generates SHA-256 hash for a medical record
     * @param record the medical record to hash
     * @return SHA-256 hash as hexadecimal string
     */
    public static String generateHash(MedicalRecord record) {
        try {
            StringBuilder dataToHash = new StringBuilder();
            
            // Add core identifiers
            appendValue(dataToHash, record.getPatientId());
            appendValue(dataToHash, record.getDoctorId());
            appendValue(dataToHash, record.getAppointmentId());
            
            // Add medical data
            appendValue(dataToHash, record.getChiefComplaint());
            appendValue(dataToHash, record.getIcd10Main());
            appendValue(dataToHash, record.getIcd10Sub());
            appendValue(dataToHash, record.getDiagnosis());
            appendValue(dataToHash, record.getTreatmentPlan());
            
            // Add vital signs (sorted to ensure deterministic hash)
            if (record.getVitalSignsJson() != null && !record.getVitalSignsJson().isEmpty()) {
                TreeMap<String, Object> sortedVitals = new TreeMap<>(record.getVitalSignsJson());
                sortedVitals.forEach((key, value) -> {
                    appendValue(dataToHash, key);
                    appendValue(dataToHash, value);
                });
            }
            
            // Add follow-up date
            if (record.getFollowUpDate() != null) {
                appendValue(dataToHash, record.getFollowUpDate().format(DATE_FORMATTER));
            }
            
            // Add finalization timestamp
            if (record.getFinalizedAt() != null) {
                appendValue(dataToHash, record.getFinalizedAt().format(DATETIME_FORMATTER));
            }
            
            // Generate hash
            MessageDigest digest = MessageDigest.getInstance(HASH_ALGORITHM);
            byte[] hashBytes = digest.digest(dataToHash.toString().getBytes(StandardCharsets.UTF_8));
            
            // Convert to hexadecimal
            return bytesToHex(hashBytes);
            
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not available", e);
        }
    }

    /**
     * Verifies if the stored hash matches the computed hash
     * @param record the medical record to verify
     * @return true if hash matches, false otherwise
     */
    public static boolean verifyHash(MedicalRecord record) {
        if (record.getRecordHash() == null || record.getRecordHash().isBlank()) {
            return false;
        }
        String computedHash = generateHash(record);
        return record.getRecordHash().equals(computedHash);
    }

    /**
     * Appends a value to the hash data, handling null values
     */
    private static void appendValue(StringBuilder sb, Object value) {
        if (value != null) {
            sb.append(value.toString()).append("|");
        } else {
            sb.append("NULL|");
        }
    }

    /**
     * Converts byte array to hexadecimal string
     */
    private static String bytesToHex(byte[] bytes) {
        StringBuilder hexString = new StringBuilder(2 * bytes.length);
        for (byte b : bytes) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) {
                hexString.append('0');
            }
            hexString.append(hex);
        }
        return hexString.toString();
    }
}
