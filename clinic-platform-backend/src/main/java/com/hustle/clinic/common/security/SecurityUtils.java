package com.hustle.clinic.common.security;

import java.util.UUID;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import com.hustle.clinic.common.exception.ClinicMismatchException;
import com.hustle.clinic.common.exception.UnauthorizedException;

/**
 * Static utility class for authorization checks
 * Provides convenient methods for:
 * - Getting current authenticated user
 * - Role validation
 * - Clinic context validation
 * 
 * Used in service layer for fine-grained authorization
 */
public final class SecurityUtils {
    
    private SecurityUtils() {
        // Prevent instantiation
    }
    
    /**
     * Get the current authenticated user from SecurityContext
     * @return CurrentUser
     * @throws UnauthorizedException if user is not authenticated
     */
    public static CurrentUser getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication == null || !authentication.isAuthenticated() || 
            authentication.getPrincipal() == null) {
            throw new UnauthorizedException("User is not authenticated");
        }
        
        Object principal = authentication.getPrincipal();
        
        if (principal instanceof CurrentUser) {
            return (CurrentUser) principal;
        }
        
        throw new UnauthorizedException("Invalid authentication principal");
    }
    
    /**
     * Require user to have a specific role
     * @param role Required role
     * @throws UnauthorizedException if not authenticated
     * @throws com.hustle.clinic.common.exception.RoleViolationException if user doesn't have the role
     */
    public static void requireRole(String role) {
        CurrentUser currentUser = getCurrentUser();
        currentUser.requireRole(role);
    }
    
    /**
     * Require user to have at least one of the specified roles
     * @param roles Required roles
     * @throws UnauthorizedException if not authenticated
     * @throws com.hustle.clinic.common.exception.RoleViolationException if user doesn't have any role
     */
    public static void requireAnyRole(String... roles) {
        CurrentUser currentUser = getCurrentUser();
        currentUser.requireAnyRole(roles);
    }
    
    /**
     * Require that the entity belongs to the same clinic as the current user
     * @param entityClinicId Clinic ID of the entity being accessed
     * @throws UnauthorizedException if not authenticated
     * @throws ClinicMismatchException if clinic IDs don't match
     */
    public static void requireSameClinic(UUID entityClinicId) {
        CurrentUser currentUser = getCurrentUser();
        
        if (currentUser.getClinicId() == null) {
            throw new UnauthorizedException("User clinic context is not set");
        }
        
        if (!currentUser.getClinicId().equals(entityClinicId)) {
            throw new ClinicMismatchException(
                "Access denied: Entity belongs to different clinic"
            );
        }
    }
    
    /**
     * Require that the entity belongs to the same clinic as the current user,
     * OR user is an admin (ADMIN_STAFF can access across clinics)
     * @param entityClinicId Clinic ID of the entity being accessed
     * @throws UnauthorizedException if not authenticated
     * @throws ClinicMismatchException if clinic IDs don't match and user is not admin
     */
    public static void requireSameClinicOrAdmin(UUID entityClinicId) {
        CurrentUser currentUser = getCurrentUser();
        
        // Admin staff can access across clinics
        if (currentUser.isAdmin()) {
            return;
        }
        
        requireSameClinic(entityClinicId);
    }
    
    /**
     * Check if current user has a specific role
     * @param role Role to check
     * @return true if user has the role, false otherwise
     */
    public static boolean hasRole(String role) {
        try {
            CurrentUser currentUser = getCurrentUser();
            return currentUser.hasRole(role);
        } catch (UnauthorizedException e) {
            return false;
        }
    }
    
    /**
     * Check if current user has any of the specified roles
     * @param roles Roles to check
     * @return true if user has at least one role, false otherwise
     */
    public static boolean hasAnyRole(String... roles) {
        try {
            CurrentUser currentUser = getCurrentUser();
            return currentUser.hasAnyRole(roles);
        } catch (UnauthorizedException e) {
            return false;
        }
    }
    
    /**
     * Get current user's clinic ID
     * @return Clinic ID
     * @throws UnauthorizedException if not authenticated or clinic context not set
     */
    public static UUID getCurrentClinicId() {
        CurrentUser currentUser = getCurrentUser();
        
        if (currentUser.getClinicId() == null) {
            throw new UnauthorizedException("User clinic context is not set");
        }
        
        return currentUser.getClinicId();
    }
    
    /**
     * Get current user ID
     * @return User ID
     * @throws UnauthorizedException if not authenticated
     */
    public static UUID getCurrentUserId() {
        return getCurrentUser().getUserId();
    }
}
