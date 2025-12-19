package com.hustle.clinic.modules.appointment.enums;

/**
 * Queue status lifecycle
 * WAITING → CALLED → SERVING → COMPLETED/SKIPPED
 */
public enum QueueStatus {
    WAITING,    // Patient is waiting in queue
    CALLED,     // Patient has been called
    SERVING,    // Patient is currently being served
    COMPLETED,  // Service completed
    SKIPPED     // Patient skipped their turn
}
