package com.hustle.clinic.common.security;

import java.util.Set;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Wrapper for the currently authenticated user
 * Contains user identity, clinic context, and roles for authorization
 * 
 * Used throughout the application for:
 * - Role-based access control
 * - Multi-tenant clinic scoping
 * - Audit trail
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CurrentUser {
    
    /**
     * User ID from authentication token
     */
    private UUID userId;
    
    /**
     * Username for display/logging
     */
    private String username;
    
    /**
     * Current clinic context
     * Used for multi-tenant isolation
     */
    private UUID clinicId;
    
    /**
     * Staff ID if user is staff member
     * Null if user is patient or external user
     */
    private UUID staffId;
    
    /**
     * User's roles in the system
     * Examples: DOCTOR, NURSE, RECEPTIONIST, LAB_TECHNICIAN, PHARMACIST, CASHIER, ADMIN_STAFF
     */
    private Set<String> roles;
    
    /**
     * Check if user has a specific role
     * @param role Role to check (e.g., "DOCTOR", "NURSE")
     * @return true if user has the role
     */
    public boolean hasRole(String role) {
        return roles != null && roles.contains(role);
    }
    
    /**
     * Check if user has any of the specified roles
     * @param roles Roles to check
     * @return true if user has at least one of the roles
     */
    public boolean hasAnyRole(String... roles) {
        if (this.roles == null || this.roles.isEmpty()) {
            return false;
        }
        for (String role : roles) {
            if (this.roles.contains(role)) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * Require user to have a specific role
     * @param role Required role
     * @throws com.hustle.clinic.common.exception.RoleViolationException if user doesn't have the role
     */
    public void requireRole(String role) {
        if (!hasRole(role)) {
            throw new com.hustle.clinic.common.exception.RoleViolationException(
                "User does not have required role: " + role
            );
        }
    }
    
    /**
     * Require user to have at least one of the specified roles
     * @param roles Required roles
     * @throws com.hustle.clinic.common.exception.RoleViolationException if user doesn't have any of the roles
     */
    public void requireAnyRole(String... roles) {
        if (!hasAnyRole(roles)) {
            throw new com.hustle.clinic.common.exception.RoleViolationException(
                "User does not have any of the required roles: " + String.join(", ", roles)
            );
        }
    }
    
    /**
     * Check if user belongs to ADMIN_STAFF role
     * Admin staff have special privileges across clinics
     */
    public boolean isAdmin() {
        return hasRole("ADMIN_STAFF");
    }
}
