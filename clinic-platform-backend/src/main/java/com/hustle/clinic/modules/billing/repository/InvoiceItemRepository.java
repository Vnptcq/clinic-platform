package com.hustle.clinic.modules.billing.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.hustle.clinic.modules.billing.entity.InvoiceItem;
import com.hustle.clinic.modules.billing.enums.InvoiceItemSourceType;

/**
 * Repository for InvoiceItem entity
 */
@Repository
public interface InvoiceItemRepository extends JpaRepository<InvoiceItem, UUID> {

    /**
     * Find all items for an invoice
     */
    @Query("SELECT ii FROM InvoiceItem ii WHERE ii.invoiceId = :invoiceId " +
           "AND ii.deletedAt IS NULL ORDER BY ii.createdAt ASC")
    List<InvoiceItem> findAllByInvoiceId(@Param("invoiceId") UUID invoiceId);

    /**
     * Count items for an invoice
     */
    @Query("SELECT COUNT(ii) FROM InvoiceItem ii WHERE ii.invoiceId = :invoiceId AND ii.deletedAt IS NULL")
    long countByInvoiceId(@Param("invoiceId") UUID invoiceId);

    /**
     * Find items by source type
     */
    @Query("SELECT ii FROM InvoiceItem ii WHERE ii.invoiceId = :invoiceId " +
           "AND ii.sourceType = :sourceType AND ii.deletedAt IS NULL")
    List<InvoiceItem> findByInvoiceIdAndSourceType(@Param("invoiceId") UUID invoiceId,
                                                   @Param("sourceType") InvoiceItemSourceType sourceType);

    /**
     * Find item by source ID
     * Used to check if source entity already has invoice item
     */
    @Query("SELECT ii FROM InvoiceItem ii WHERE ii.sourceId = :sourceId " +
           "AND ii.sourceType = :sourceType AND ii.deletedAt IS NULL")
    List<InvoiceItem> findBySourceIdAndSourceType(@Param("sourceId") UUID sourceId,
                                                  @Param("sourceType") InvoiceItemSourceType sourceType);

    /**
     * Delete all items for an invoice (soft delete)
     * Used when deleting invoice
     */
    @Query("UPDATE InvoiceItem ii SET ii.deletedAt = CURRENT_TIMESTAMP " +
           "WHERE ii.invoiceId = :invoiceId AND ii.deletedAt IS NULL")
    void softDeleteAllByInvoiceId(@Param("invoiceId") UUID invoiceId);
}
