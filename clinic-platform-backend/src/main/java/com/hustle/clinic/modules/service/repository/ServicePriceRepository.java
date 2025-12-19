package com.hustle.clinic.modules.service.repository;

import com.hustle.clinic.modules.service.entity.ServicePrice;
import com.hustle.clinic.modules.service.enums.PriceType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for ServicePrice entity
 */
@Repository
public interface ServicePriceRepository extends JpaRepository<ServicePrice, UUID> {

    @Query("SELECT sp FROM ServicePrice sp WHERE sp.serviceId = :serviceId AND sp.deletedAt IS NULL ORDER BY sp.effectiveFrom DESC")
    List<ServicePrice> findAllByServiceId(@Param("serviceId") UUID serviceId);

    @Query("SELECT sp FROM ServicePrice sp WHERE sp.clinicId = :clinicId AND sp.serviceId = :serviceId AND sp.priceType = :priceType " +
           "AND (sp.effectiveFrom IS NULL OR sp.effectiveFrom <= :date) " +
           "AND (sp.effectiveTo IS NULL OR sp.effectiveTo >= :date) " +
           "AND sp.deletedAt IS NULL")
    Optional<ServicePrice> findEffectivePrice(
        @Param("clinicId") UUID clinicId,
        @Param("serviceId") UUID serviceId,
        @Param("priceType") PriceType priceType,
        @Param("date") LocalDate date
    );

    @Query("SELECT sp FROM ServicePrice sp WHERE sp.clinicId = :clinicId AND sp.serviceId = :serviceId AND sp.priceType = :priceType " +
           "AND sp.deletedAt IS NULL " +
           "AND (" +
           "  (sp.effectiveFrom <= :effectiveTo AND (sp.effectiveTo IS NULL OR sp.effectiveTo >= :effectiveFrom))" +
           ")")
    List<ServicePrice> findOverlappingPrices(
        @Param("clinicId") UUID clinicId,
        @Param("serviceId") UUID serviceId,
        @Param("priceType") PriceType priceType,
        @Param("effectiveFrom") LocalDate effectiveFrom,
        @Param("effectiveTo") LocalDate effectiveTo
    );

    @Query("SELECT sp FROM ServicePrice sp WHERE sp.serviceId = :serviceId AND sp.priceType = :priceType AND sp.deletedAt IS NULL ORDER BY sp.effectiveFrom DESC")
    List<ServicePrice> findAllByServiceIdAndPriceType(@Param("serviceId") UUID serviceId, @Param("priceType") PriceType priceType);
}
