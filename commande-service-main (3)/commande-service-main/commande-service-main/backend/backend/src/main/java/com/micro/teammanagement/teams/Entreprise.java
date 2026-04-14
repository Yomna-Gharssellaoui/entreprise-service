package com.micro.teammanagement.teams;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "entreprises")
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

    @Column(nullable = false, unique = true)
    private String tenantId;

    private boolean active;

    @Column(name = "created_at")
    private String createdAt;
}
