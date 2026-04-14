package com.micro.teammanagement.teams.dto;

import com.micro.teammanagement.employees.dto.EmployeeDto;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record TeamDto(
        UUID id,
        String tenantId,
        String name,
        String description,
        UUID managerId,
        Long entrepriseId,
        EmployeeDto manager,
        List<TeamAssignmentMemberDto> assignments,
        Instant createdAt,
        Instant updatedAt
) {
}
