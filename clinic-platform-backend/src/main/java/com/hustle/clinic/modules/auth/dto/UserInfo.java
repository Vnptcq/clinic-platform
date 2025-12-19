package com.hustle.clinic.modules.auth.dto;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

import com.hustle.clinic.common.enums.Status;

/**
 * User info DTO
 */
public record UserInfo(
        UUID id,
        String username,
        String email,
        String phone,
        String avatarUrl,
        Status status,
        LocalDateTime lastLoginAt,
        String language,
        String timezone,
        Set<String> roles,
        Set<String> permissions
) {}
