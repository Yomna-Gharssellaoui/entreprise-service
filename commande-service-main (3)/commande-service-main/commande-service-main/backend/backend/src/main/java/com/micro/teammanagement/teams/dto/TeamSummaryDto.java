package com.micro.teammanagement.teams.dto;

import java.time.Instant;
import java.util.UUID;

public record TeamSummaryDto(
        UUID id,
        String tenantId,
        String name,
        String description,
        UUID managerId,
        Long entrepriseId,
        Instant createdAt,
        Instant updatedAt
) {
}
