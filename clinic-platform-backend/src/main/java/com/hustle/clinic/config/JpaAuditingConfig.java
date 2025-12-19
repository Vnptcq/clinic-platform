package com.hustle.clinic.config;

import java.util.Optional;
import java.util.UUID;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * JPA Auditing configuration
 */
@Configuration
@EnableJpaAuditing(auditorAwareRef = "auditorProvider")
public class JpaAuditingConfig {

    public AuditorAware<UUID> auditorProvider() {
        return () -> {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            
            if (authentication == null || !authentication.isAuthenticated() || 
                "anonymousUser".equals(authentication.getPrincipal())) {
                return Optional.empty();
            }

            try {
                // Extract user ID from JWT claims or principal
                Object principal = authentication.getPrincipal();
                if (principal instanceof String) {
                    return Optional.of(UUID.fromString((String) principal));
                }
            } catch (Exception e) {
                return Optional.empty();
            }

            return Optional.empty();
        };
    }
}
