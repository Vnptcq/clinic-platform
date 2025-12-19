package com.hustle.clinic.modules.auth.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.hustle.clinic.modules.auth.entity.Role;

/**
 * Repository for Role entity
 */
@Repository
public interface RoleRepository extends JpaRepository<Role, UUID> {

    /**
     * Find role by name (case insensitive)
     */
    Optional<Role> findByNameIgnoreCase(String name);

    /**
     * Find role with permissions
     */
    @Query("SELECT DISTINCT r FROM Role r " +
            "LEFT JOIN FETCH r.permissions " +
            "WHERE r.id = :id AND r.deletedAt IS NULL")
    Optional<Role> findByIdWithPermissions(@Param("id") UUID id);

    /**
     * Find role with permissions by name
     */
    @Query("SELECT DISTINCT r FROM Role r " +
            "LEFT JOIN FETCH r.permissions " +
            "WHERE LOWER(r.name) = LOWER(:name) AND r.deletedAt IS NULL")
    Optional<Role> findByNameWithPermissions(@Param("name") String name);

    /**
     * Check if role name exists
     */
    boolean existsByNameIgnoreCase(String name);
}
