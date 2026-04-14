package com.micro.teammanagement.employees.dto;

import java.time.Instant;

public record EmployeeTokenResponseDto(
        EmployeeDto employee,
        String token,
        Instant expiresAt
) {
}
