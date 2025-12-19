package com.hustle.clinic.modules.auth.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.hustle.clinic.common.enums.PermissionAction;
import com.hustle.clinic.modules.auth.entity.UserPermission;

/**
 * Repository for UserPermission entity
 */
@Repository
public interface UserPermissionRepository extends JpaRepository<UserPermission, UserPermission.UserPermissionId> {

    /**
     * Find all user permissions by user ID
     */
    @Query("SELECT up FROM UserPermission up " +
            "JOIN FETCH up.permission p " +
            "WHERE up.user.id = :userId " +
            "AND (up.expiresAt IS NULL OR up.expiresAt > CURRENT_TIMESTAMP)")
    List<UserPermission> findActiveByUserId(@Param("userId") UUID userId);

    /**
     * Find user permissions by action
     */
    @Query("SELECT up FROM UserPermission up " +
            "JOIN FETCH up.permission p " +
            "WHERE up.user.id = :userId " +
            "AND up.action = :action " +
            "AND (up.expiresAt IS NULL OR up.expiresAt > CURRENT_TIMESTAMP)")
    List<UserPermission> findByUserIdAndAction(
            @Param("userId") UUID userId,
            @Param("action") PermissionAction action
    );

    /**
     * Delete all user permissions for a user
     */
    void deleteByUserId(UUID userId);

    /**
     * Delete user permission by user ID and permission code
     */
    @Query("DELETE FROM UserPermission up WHERE up.user.id = :userId AND up.permission.code = :permissionCode")
    void deleteByUserIdAndPermissionCode(@Param("userId") UUID userId, @Param("permissionCode") String permissionCode);
}
