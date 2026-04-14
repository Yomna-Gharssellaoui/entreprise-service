package com.mini.erp.orderinvoiceservice.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.*;

import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "invoices")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Invoice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "order_id", unique = true)
    @JsonIgnore
    private Order order;

    private LocalDateTime dateFacture;
    private BigDecimal montant;

    @Enumerated(EnumType.STRING)
    private InvoiceStatus status;

    @NotNull
    @Column(nullable = false)
    private String tenantId;

    @NotNull
    @Column(name = "entreprise_id", nullable = false)
    private Long entrepriseId;          // ← replaces Entreprise entity
}