package com.mini.erp.orderinvoiceservice.repository;

import com.mini.erp.orderinvoiceservice.domain.Invoice;
import com.mini.erp.orderinvoiceservice.domain.InvoiceStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {
    Optional<Invoice> findByOrderId(Long orderId);

    java.util.List<Invoice> findByTenantId(String tenantId);

    @Query("select sum(i.montant) from Invoice i where i.status = :status and i.tenantId = :tenantId")
    java.math.BigDecimal sumByStatusAndTenantId(InvoiceStatus status, String tenantId);
}
