package com.hustle.clinic.common.enums;

/**
 * Permission scope enum for RBAC
 */
public enum PermissionScope {
    /**
     * Global access across all clinics (admin only)
     */
    GLOBAL,

    /**
     * Clinic-level access (can see all data in assigned clinic)
     */
    CLINIC,

    /**
     * Department-level access (can see data in assigned department)
     */
    DEPARTMENT,

    /**
     * Personal access (can only see own data)
     */
    PERSONAL
}
