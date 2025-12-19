package com.hustle.clinic.common.enums;

/**
 * Permission action for user permission override
 */
public enum PermissionAction {
    /**
     * Explicitly grant permission (even if role doesn't have it)
     */
    ALLOW,

    /**
     * Explicitly deny permission (even if role has it)
     */
    DENY
}
