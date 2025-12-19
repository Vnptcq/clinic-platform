package com.hustle.clinic.modules.auth.security;

import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import com.hustle.clinic.common.security.CurrentUser;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * JWT authentication filter
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenProvider jwtTokenProvider;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        try {
            String jwt = getJwtFromRequest(request);

            if (StringUtils.hasText(jwt) && jwtTokenProvider.validateToken(jwt)) {
                UUID userId = jwtTokenProvider.getUserIdFromToken(jwt);
                String username = jwtTokenProvider.getUsernameFromToken(jwt);
                Claims claims = jwtTokenProvider.getClaims(jwt);

                // Extract roles from JWT claims
                @SuppressWarnings("unchecked")
                List<String> rolesFromToken = claims.get("roles", List.class);
                Set<String> roles = rolesFromToken != null ? new HashSet<>(rolesFromToken) : new HashSet<>();

                // Extract clinicId from X-Clinic-Id header (multi-tenant context)
                String clinicIdHeader = request.getHeader("X-Clinic-Id");
                UUID clinicId = null;
                if (StringUtils.hasText(clinicIdHeader)) {
                    try {
                        clinicId = UUID.fromString(clinicIdHeader);
                    } catch (IllegalArgumentException e) {
                        log.warn("Invalid X-Clinic-Id header: {}", clinicIdHeader);
                    }
                }

                // TODO: Extract staffId from database query (User -> Staff lookup by clinicId)
                // For now, we'll set it to null and implement the lookup later
                UUID staffId = null;

                // Build CurrentUser
                CurrentUser currentUser = CurrentUser.builder()
                        .userId(userId)
                        .username(username)
                        .clinicId(clinicId)
                        .staffId(staffId)
                        .roles(roles)
                        .build();

                // Create authorities for Spring Security (prefix with ROLE_)
                List<SimpleGrantedAuthority> authorities = roles.stream()
                        .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
                        .collect(Collectors.toList());

                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                currentUser,  // Store CurrentUser as principal
                                null,
                                authorities
                        );
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                SecurityContextHolder.getContext().setAuthentication(authentication);
                log.debug("Set authentication for user: {} with roles: {}", username, roles);
            }
        } catch (Exception ex) {
            log.error("Could not set user authentication in security context", ex);
        }

        filterChain.doFilter(request, response);
    }

    /**
     * Extract JWT token from Authorization header
     */
    private String getJwtFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}
