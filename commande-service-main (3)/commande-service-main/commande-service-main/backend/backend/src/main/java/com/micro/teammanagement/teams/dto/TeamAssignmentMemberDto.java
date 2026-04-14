package com.micro.teammanagement.teams.dto;

import com.micro.teammanagement.employees.dto.EmployeeDto;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record TeamAssignmentMemberDto(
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
        EmployeeDto employee
) {
}
