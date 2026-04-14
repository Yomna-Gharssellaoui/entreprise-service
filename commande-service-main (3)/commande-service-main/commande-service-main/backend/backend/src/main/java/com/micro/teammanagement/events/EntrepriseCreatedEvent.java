package com.micro.teammanagement.events;

public record EntrepriseCreatedEvent(
    Long id,
    String nom,
    String tenantId
) {}
