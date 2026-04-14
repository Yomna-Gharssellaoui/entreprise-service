package com.micro.teammanagement.tokens;

import com.micro.teammanagement.employees.dto.EmployeeDto;
import com.micro.teammanagement.employees.dto.EmployeeTokenResponseDto;
import org.springframework.stereotype.Service;
import java.time.Instant;

@Service
public class TokensService {

    public TokensService() {
    }

    public EmployeeTokenResponseDto issueForEmployee(EmployeeDto employee) {
        // Redundant with Keycloak SSO. Returning dummy for compilation compatibility.
        return new EmployeeTokenResponseDto(employee, "managed-by-keycloak", Instant.now().plusSeconds(3600 * 24 * 365));
    }
}
