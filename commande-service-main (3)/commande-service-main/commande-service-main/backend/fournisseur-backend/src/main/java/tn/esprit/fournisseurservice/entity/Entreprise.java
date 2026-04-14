package tn.esprit.fournisseurservice.entity;

import jakarta.persistence.*;
import lombok.*;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@Entity
@Table(name = "entreprises")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Entreprise {

    @Id
    private Long id;

    @Column(nullable = false)
    private String nom;

    @Column(nullable = false, unique = true)
    private String email;

    private String telephone;
    private String adresse;
    private String secteurActivite;

    // Multi-tenant identifier (CORE OF SaaS)
    @Column(nullable = false, unique = true)
    private String tenantId;

    private boolean active;

    @Column(name = "created_at")
    private String createdAt;
}