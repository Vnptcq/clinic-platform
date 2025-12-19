package com.hustle.clinic.modules.service.repository;

import com.hustle.clinic.modules.service.entity.ServiceCategory;
import com.hustle.clinic.modules.service.enums.ServiceType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for ServiceCategory entity
 */
@Repository
public interface ServiceCategoryRepository extends JpaRepository<ServiceCategory, UUID> {

    @Query("SELECT sc FROM ServiceCategory sc WHERE sc.id = :id AND sc.clinicId = :clinicId AND sc.deletedAt IS NULL")
    Optional<ServiceCategory> findByIdAndClinicId(@Param("id") UUID id, @Param("clinicId") UUID clinicId);

    @Query("SELECT sc FROM ServiceCategory sc WHERE sc.clinicId = :clinicId AND sc.deletedAt IS NULL ORDER BY sc.name ASC")
    List<ServiceCategory> findAllByClinicId(@Param("clinicId") UUID clinicId);

    @Query("SELECT sc FROM ServiceCategory sc WHERE sc.clinicId = :clinicId AND sc.serviceType = :serviceType AND sc.deletedAt IS NULL ORDER BY sc.name ASC")
    List<ServiceCategory> findAllByClinicIdAndServiceType(@Param("clinicId") UUID clinicId, @Param("serviceType") ServiceType serviceType);

    @Query("SELECT sc FROM ServiceCategory sc WHERE sc.clinicId = :clinicId AND sc.isActive = true AND sc.deletedAt IS NULL ORDER BY sc.name ASC")
    List<ServiceCategory> findAllActiveByClinicId(@Param("clinicId") UUID clinicId);

    @Query("SELECT COUNT(sc) > 0 FROM ServiceCategory sc WHERE sc.code = :code AND sc.deletedAt IS NULL")
    boolean existsByCode(@Param("code") String code);
}
