package tn.esprit.fournisseurservice.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import tn.esprit.fournisseurservice.entity.Entreprise;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "fournisseurs")
public class Fournisseur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le nom est requis")
    @Pattern(regexp = "^[a-zA-ZÀ-ÿ0-9\\s'&.-]+$", message = "Le nom contient des caractères invalides")
    @Column(nullable = false)
    private String nom;

    @NotBlank(message = "L'email est requis")
    @Email(message = "Le format de l'email est invalide")
    @Column(nullable = false)
    private String email;

    @NotBlank(message = "Le téléphone est requis")
    @Pattern(regexp = "^\\d{8}$", message = "Le téléphone doit contenir exactement 8 chiffres")
    @Size(min = 8, max = 8, message = "Le téléphone doit contenir exactement 8 chiffres")
    @Column(nullable = false)
    private String telephone;

    @NotBlank(message = "L'adresse est requise")
    @Column(nullable = false)
    private String adresse;

    private String tenantId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "entreprise_id")
    private Entreprise entreprise;
}