package com.mini.erp.orderinvoiceservice.domain;



import lombok.*;

import javax.persistence.*;

@Entity
@Table(name = "customers")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Customer {
    @Id
    @Column(length = 255)
    private String id;

    private String nom;
    private String email;
    private String telephone;
    private String adresse;

    private String keycloakId;
    private String tenantId;

    private Long entrepriseId;
}
