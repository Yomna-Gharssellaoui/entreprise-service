package com.mini.erp.orderinvoiceservice.web.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EntrepriseDto {

    private Long id;
    private String nom;
    private String email;
    private String telephone;
    private String adresse;
    private String secteurActivite;
    private String tenantId;
    private boolean active;
    private String createdAt;
}