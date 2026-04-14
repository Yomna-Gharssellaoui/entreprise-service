package com.micro.teammanagement.employees;

import com.micro.teammanagement.employees.dto.EmployeeDto;
import com.micro.teammanagement.employees.model.Employee;

public final class EmployeeMapper {
    private EmployeeMapper() {}

    public static EmployeeDto toDto(Employee entity) {
        return new EmployeeDto(
                entity.getId(),
                entity.getTenantId(),
                entity.getFirstName(),
                entity.getLastName(),
                entity.getEmail(),
                entity.getRole(),
                entity.isActive(),
                entity.getCreatedAt(),
                entity.getUpdatedAt());
    }
}
