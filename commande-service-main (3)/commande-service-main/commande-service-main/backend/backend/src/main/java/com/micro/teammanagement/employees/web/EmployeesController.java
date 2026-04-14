package com.micro.teammanagement.employees.web;

import com.micro.teammanagement.employees.EmployeeMapper;
import com.micro.teammanagement.employees.EmployeeService;
import com.micro.teammanagement.employees.dto.CreateEmployeeRequest;
import com.micro.teammanagement.employees.dto.EmployeeDto;
import com.micro.teammanagement.employees.dto.EmployeeTokenResponseDto;
import com.micro.teammanagement.employees.dto.UpdateEmployeeRequest;
import com.micro.teammanagement.mail.MailService;
import com.micro.teammanagement.provisioning.PasswordGenerator;
import com.micro.teammanagement.provisioning.UserServiceClient;
import com.micro.teammanagement.provisioning.EntrepriseServiceClient;
import com.micro.teammanagement.security.JwtUserPrincipal;
import com.micro.teammanagement.tokens.TokensService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/employees")
public class EmployeesController {

    private final EmployeeService employeeService;
    private final TokensService tokensService;
    private final MailService mailService;
    private final UserServiceClient userServiceClient;
    private final EntrepriseServiceClient entrepriseServiceClient;

    public EmployeesController(EmployeeService employeeService,
                               TokensService tokensService,
                               MailService mailService,
                               UserServiceClient userServiceClient,
                               EntrepriseServiceClient entrepriseServiceClient) {
        this.employeeService = employeeService;
        this.tokensService = tokensService;
        this.mailService = mailService;
        this.userServiceClient = userServiceClient;
        this.entrepriseServiceClient = entrepriseServiceClient;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public EmployeeTokenResponseDto create(@AuthenticationPrincipal JwtUserPrincipal principal,
                                           @Valid @RequestBody CreateEmployeeRequest request) {
        String tenantId = principal.getTenantId();
        EmployeeDto employee = employeeService.create(tenantId, request);
        EmployeeTokenResponseDto response = tokensService.issueForEmployee(employee);
        mailService.sendEmployeeTokenEmail(employee, response.token(), response.expiresAt());

        String temporaryPassword = PasswordGenerator.generate(12);
        boolean created = userServiceClient.createUserIfAbsent(
                employee.firstName() + " " + employee.lastName(),
                employee.email(),
                employee.role().name(),
                temporaryPassword);
        if (created) {
            mailService.sendEmployeeCredentialsEmail(employee, temporaryPassword);
        }
        return response;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public List<EmployeeDto> findAll(@AuthenticationPrincipal JwtUserPrincipal principal) {
        return employeeService.findAll(principal);
    }

    @GetMapping("/assignable")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public List<EmployeeDto> findAssignable(@AuthenticationPrincipal JwtUserPrincipal principal) {
        return employeeService.findAll(principal.getTenantId());
    }

    @GetMapping("/me")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','EMPLOYEE')")
    public EmployeeDto getProfile(@AuthenticationPrincipal JwtUserPrincipal principal) {
        return employeeService.findCurrent(principal);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public EmployeeDto findOne(@AuthenticationPrincipal JwtUserPrincipal principal, @PathVariable UUID id) {
        return employeeService.findOne(principal, id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public EmployeeDto update(@AuthenticationPrincipal JwtUserPrincipal principal,
                              @PathVariable UUID id,
                              @Valid @RequestBody UpdateEmployeeRequest request) {
        return employeeService.update(principal.getTenantId(), id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public void remove(@AuthenticationPrincipal JwtUserPrincipal principal, @PathVariable UUID id) {
        employeeService.remove(principal.getTenantId(), id);
    }

    @PostMapping("/{id}/token")
    @PreAuthorize("hasRole('ADMIN')")
    public EmployeeTokenResponseDto regenerateToken(@AuthenticationPrincipal JwtUserPrincipal principal,
                                                    @PathVariable UUID id) {
        EmployeeDto employee = employeeService.findOne(principal.getTenantId(), id);
        EmployeeTokenResponseDto response = tokensService.issueForEmployee(employee);
        mailService.sendEmployeeTokenEmail(employee, response.token(), response.expiresAt());
        return response;
    }
}
