package com.hustle.clinic.modules.service.repository;

import com.hustle.clinic.modules.service.entity.ServiceCatalog;
import com.hustle.clinic.modules.service.enums.ServiceStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for ServiceCatalog entity
 */
@Repository
public interface ServiceCatalogRepository extends JpaRepository<ServiceCatalog, UUID> {

    @Query("SELECT s FROM ServiceCatalog s WHERE s.id = :id AND s.clinicId = :clinicId AND s.deletedAt IS NULL")
    Optional<ServiceCatalog> findByIdAndClinicId(@Param("id") UUID id, @Param("clinicId") UUID clinicId);

    @Query("SELECT s FROM ServiceCatalog s WHERE s.clinicId = :clinicId AND s.deletedAt IS NULL ORDER BY s.name ASC")
    List<ServiceCatalog> findAllByClinicId(@Param("clinicId") UUID clinicId);

    @Query("SELECT s FROM ServiceCatalog s WHERE s.clinicId = :clinicId AND s.categoryId = :categoryId AND s.deletedAt IS NULL ORDER BY s.name ASC")
    List<ServiceCatalog> findAllByClinicIdAndCategoryId(@Param("clinicId") UUID clinicId, @Param("categoryId") UUID categoryId);

    @Query("SELECT s FROM ServiceCatalog s WHERE s.clinicId = :clinicId AND s.status = :status AND s.deletedAt IS NULL ORDER BY s.name ASC")
    List<ServiceCatalog> findAllByClinicIdAndStatus(@Param("clinicId") UUID clinicId, @Param("status") ServiceStatus status);

    @Query("SELECT COUNT(s) > 0 FROM ServiceCatalog s WHERE s.code = :code AND s.deletedAt IS NULL")
    boolean existsByCode(@Param("code") String code);

    @Query("SELECT s FROM ServiceCatalog s WHERE s.clinicId = :clinicId AND s.status = 'ACTIVE' AND s.deletedAt IS NULL ORDER BY s.name ASC")
    List<ServiceCatalog> findAllActiveByClinicId(@Param("clinicId") UUID clinicId);
}
