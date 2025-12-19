package com.hustle.clinic.modules.auth.service;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hustle.clinic.common.enums.PermissionAction;
import com.hustle.clinic.common.enums.Status;
import com.hustle.clinic.common.exception.BusinessException;
import com.hustle.clinic.common.exception.ResourceNotFoundException;
import com.hustle.clinic.common.exception.ValidationException;
import com.hustle.clinic.modules.auth.dto.AuthResponse;
import com.hustle.clinic.modules.auth.dto.LoginRequest;
import com.hustle.clinic.modules.auth.dto.RefreshTokenRequest;
import com.hustle.clinic.modules.auth.dto.RegisterRequest;
import com.hustle.clinic.modules.auth.dto.UserInfo;
import com.hustle.clinic.modules.auth.entity.Permission;
import com.hustle.clinic.modules.auth.entity.Role;
import com.hustle.clinic.modules.auth.entity.User;
import com.hustle.clinic.modules.auth.entity.UserPermission;
import com.hustle.clinic.modules.auth.repository.RoleRepository;
import com.hustle.clinic.modules.auth.repository.UserPermissionRepository;
import com.hustle.clinic.modules.auth.repository.UserRepository;
import com.hustle.clinic.modules.auth.security.JwtTokenProvider;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Authentication service
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserPermissionRepository userPermissionRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    @Value("${app.jwt.expiration}")
    private long jwtExpiration;

    /**
     * User login
     */
    @Transactional
    public AuthResponse login(LoginRequest request) {
        // Find user by username
        User user = userRepository.findByUsernameWithRolesAndPermissions(request.username())
                .orElseThrow(() -> new ResourceNotFoundException("Invalid username or password"));

        // Check if user is deleted
        if (user.isDeleted()) {
            throw new BusinessException("USER_DELETED", "User account has been deleted");
        }

        // Check if user is locked
        if (user.isLocked()) {
            throw new BusinessException("USER_LOCKED", "User account is locked. Please try again later.");
        }

        // Check if user is active
        if (user.getStatus() != Status.ACTIVE) {
            throw new BusinessException("USER_INACTIVE", "User account is not active");
        }

        // Verify password
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            user.incrementFailedLoginCount();
            userRepository.save(user);
            throw new ValidationException("Invalid username or password");
        }

        // Reset failed login count on successful login
        user.resetFailedLoginCount();
        userRepository.save(user);

        // Get user permissions
        Set<String> permissions = getUserPermissions(user);
        Set<String> roles = user.getRoles().stream()
                .map(Role::getName)
                .collect(Collectors.toSet());

        // Generate tokens
        Map<String, Object> claims = new HashMap<>();
        claims.put("roles", roles);
        claims.put("permissions", permissions);

        String accessToken = jwtTokenProvider.generateAccessToken(user.getId(), user.getUsername(), claims);
        String refreshToken = jwtTokenProvider.generateRefreshToken(user.getId());

        // Build user info
        UserInfo userInfo = new UserInfo(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getPhone(),
                user.getAvatarUrl(),
                user.getStatus(),
                user.getLastLoginAt(),
                user.getLanguage(),
                user.getTimezone(),
                roles,
                permissions
        );

        log.info("User {} logged in successfully", user.getUsername());

        return new AuthResponse(accessToken, refreshToken, jwtExpiration, userInfo);
    }

    /**
     * User registration
     */
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        // Check if username already exists
        if (userRepository.existsByUsernameIgnoreCase(request.username())) {
            throw new ValidationException("username", "Username already exists");
        }

        // Check if email already exists
        if (userRepository.existsByEmailIgnoreCase(request.email())) {
            throw new ValidationException("email", "Email already exists");
        }

        // Create new user
        User user = User.builder()
                .username(request.username())
                .email(request.email())
                .phone(request.phone())
                .passwordHash(passwordEncoder.encode(request.password()))
                .status(Status.ACTIVE)
                .language("vi")
                .timezone("Asia/Ho_Chi_Minh")
                .failedLoginCount(0)
                .build();

        // Assign default role (USER)
        Optional<Role> userRole = roleRepository.findByNameIgnoreCase("USER");
        if (userRole.isPresent()) {
            user.getRoles().add(userRole.get());
        }

        user = userRepository.save(user);

        log.info("User {} registered successfully", user.getUsername());

        // Auto login after registration
        LoginRequest loginRequest = new LoginRequest(request.username(), request.password());
        return login(loginRequest);
    }

    /**
     * Refresh access token
     */
    @Transactional(readOnly = true)
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        String refreshToken = request.refreshToken();

        // Validate refresh token
        if (!jwtTokenProvider.validateToken(refreshToken)) {
            throw new ValidationException("Invalid refresh token");
        }

        // Get user ID from token
        UUID userId = jwtTokenProvider.getUserIdFromToken(refreshToken);

        // Find user
        User user = userRepository.findByIdWithRolesAndPermissions(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        // Check if user is active
        if (user.getStatus() != Status.ACTIVE || user.isDeleted() || user.isLocked()) {
            throw new BusinessException("USER_INACTIVE", "User account is not active");
        }

        // Get user permissions
        Set<String> permissions = getUserPermissions(user);
        Set<String> roles = user.getRoles().stream()
                .map(Role::getName)
                .collect(Collectors.toSet());

        // Generate new tokens
        Map<String, Object> claims = new HashMap<>();
        claims.put("roles", roles);
        claims.put("permissions", permissions);

        String accessToken = jwtTokenProvider.generateAccessToken(user.getId(), user.getUsername(), claims);
        String newRefreshToken = jwtTokenProvider.generateRefreshToken(user.getId());

        // Build user info
        UserInfo userInfo = new UserInfo(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getPhone(),
                user.getAvatarUrl(),
                user.getStatus(),
                user.getLastLoginAt(),
                user.getLanguage(),
                user.getTimezone(),
                roles,
                permissions
        );

        log.info("Refreshed token for user {}", user.getUsername());

        return new AuthResponse(accessToken, newRefreshToken, jwtExpiration, userInfo);
    }

    /**
     * Get user permissions with RBAC logic
     * Final permission = Role permissions + User ALLOW - User DENY
     */
    private Set<String> getUserPermissions(User user) {
        Set<String> permissions = new HashSet<>();

        // Get permissions from roles
        for (Role role : user.getRoles()) {
            permissions.addAll(
                    role.getPermissions().stream()
                            .map(Permission::getCode)
                            .collect(Collectors.toSet())
            );
        }

        // Get user-specific permissions
        List<UserPermission> userPermissions = userPermissionRepository.findActiveByUserId(user.getId());

        for (UserPermission up : userPermissions) {
            if (!up.isExpired()) {
                if (up.getAction() == PermissionAction.ALLOW) {
                    // Add explicit ALLOW permission
                    permissions.add(up.getPermission().getCode());
                } else if (up.getAction() == PermissionAction.DENY) {
                    // Remove explicit DENY permission
                    permissions.remove(up.getPermission().getCode());
                }
            }
        }

        return permissions;
    }
}
