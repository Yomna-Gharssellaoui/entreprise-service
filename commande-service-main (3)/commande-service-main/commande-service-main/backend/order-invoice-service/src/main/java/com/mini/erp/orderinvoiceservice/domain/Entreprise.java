package com.mini.erp.orderinvoiceservice.domain;

import lombok.*;

import javax.persistence.*;

@Entity
@Table(name = "entreprises")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Entreprise {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nom;

    @Column(nullable = false, unique = true)
    private String email;

    private String telephone;
    private String adresse;
    private String secteurActivite;

    @Column(nullable = false, unique = true)
    private String tenantId;

    private boolean active;

    @Column(name = "created_at")
    private String createdAt;
}