package com.micro.teammanagement.employees.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.micro.teammanagement.common.enums.Role;
import java.time.Instant;
import java.util.UUID;

public record EmployeeDto(
        UUID id,
        String tenantId,
        String firstName,
        String lastName,
        String email,
        Role role,
                boolean active,
        Instant createdAt,
        Instant updatedAt
) {

        @JsonProperty("isActive")
        public boolean isActive() {
                return active;
        }
}
