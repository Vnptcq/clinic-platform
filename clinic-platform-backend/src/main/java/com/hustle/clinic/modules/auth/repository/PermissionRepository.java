package com.hustle.clinic.modules.auth.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.hustle.clinic.modules.auth.entity.Permission;

/**
 * Repository for Permission entity
 */
@Repository
public interface PermissionRepository extends JpaRepository<Permission, UUID> {

    /**
     * Find permission by code
     */
    Optional<Permission> findByCode(String code);

    /**
     * Find all permissions by module
     */
    List<Permission> findByModule(String module);

    /**
     * Find permission by code and not deleted
     */
    @Query("SELECT p FROM Permission p WHERE p.code = :code AND p.deletedAt IS NULL")
    Optional<Permission> findActiveByCode(@Param("code") String code);

    /**
     * Find all active permissions by module
     */
    @Query("SELECT p FROM Permission p WHERE p.module = :module AND p.deletedAt IS NULL")
    List<Permission> findActiveByModule(@Param("module") String module);

    /**
     * Check if permission code exists
     */
    boolean existsByCode(String code);
}
