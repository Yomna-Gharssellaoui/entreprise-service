package com.micro.teammanagement.assignments.dto;

import com.micro.teammanagement.employees.dto.EmployeeDto;
import com.micro.teammanagement.teams.dto.TeamSummaryDto;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record AssignmentDto(
        UUID id,
        String tenantId,
        UUID teamId,
        UUID employeeId,
        String responsibility,
        Double allocation,
        LocalDate startDate,
        LocalDate endDate,
        Instant createdAt,
        Instant updatedAt,
        TeamSummaryDto team,
        EmployeeDto employee
) {
}
