package com.micro.teammanagement.employees;

import com.micro.teammanagement.common.exception.ConflictException;
import com.micro.teammanagement.common.exception.ResourceNotFoundException;
import com.micro.teammanagement.common.enums.Role;
import com.micro.teammanagement.employees.dto.CreateEmployeeRequest;
import com.micro.teammanagement.employees.dto.EmployeeDto;
import com.micro.teammanagement.employees.dto.UpdateEmployeeRequest;
import com.micro.teammanagement.employees.model.Employee;
import com.micro.teammanagement.security.JwtUserPrincipal;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class EmployeeService {

    private final EmployeeRepository employeeRepository;

    public EmployeeService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    public EmployeeDto create(String tenantId, CreateEmployeeRequest request) {
        if (employeeRepository.existsByTenantIdAndEmail(tenantId, request.getEmail())) {
            throw new ConflictException("An employee with this email already exists for the tenant.");
        }
        Employee employee = new Employee();
        employee.setTenantId(tenantId);
        mapRequestToEntity(employee, request);
        employee.setRole(request.getRole());
        employee.setActive(Boolean.TRUE.equals(request.getActive()));
        Employee saved = employeeRepository.save(employee);
        return EmployeeMapper.toDto(saved);
    }

    @Transactional(readOnly = true)
    public List<EmployeeDto> findAll(String tenantId) {
        return employeeRepository.findAllByTenantIdOrderByCreatedAtDesc(tenantId).stream()
                .map(EmployeeMapper::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<EmployeeDto> findAll(JwtUserPrincipal principal) {
        String tenantId = principal.getTenantId();
        Role role = principal.getRole();
        List<Employee> employees;

        if (role == Role.MANAGER) {
            UUID managerEmployeeId = resolveEmployeeId(tenantId, principal.getEmail());
            employees = employeeRepository.findAllVisibleToManager(tenantId, managerEmployeeId);
        } else {
            employees = employeeRepository.findAllByTenantIdOrderByCreatedAtDesc(tenantId);
        }

        return employees.stream().map(EmployeeMapper::toDto).toList();
    }

    @Transactional(readOnly = true)
    public EmployeeDto findOne(String tenantId, UUID employeeId) {
        return EmployeeMapper.toDto(getEntity(tenantId, employeeId));
    }

    @Transactional(readOnly = true)
    public EmployeeDto findOne(JwtUserPrincipal principal, UUID employeeId) {
        String tenantId = principal.getTenantId();
        Role role = principal.getRole();

        if (role == Role.MANAGER) {
            UUID managerEmployeeId = resolveEmployeeId(tenantId, principal.getEmail());
            Employee employee = employeeRepository
                    .findByTenantIdAndIdVisibleToManager(tenantId, employeeId, managerEmployeeId)
                    .orElseThrow(() -> new ResourceNotFoundException("Employee not found for the provided tenant."));
            return EmployeeMapper.toDto(employee);
        }

        return findOne(tenantId, employeeId);
    }

    public EmployeeDto update(String tenantId, UUID employeeId, UpdateEmployeeRequest request) {
        Employee employee = getEntity(tenantId, employeeId);

        if (request.getEmail() != null && !request.getEmail().equalsIgnoreCase(employee.getEmail())) {
            if (employeeRepository.existsByTenantIdAndEmail(tenantId, request.getEmail())) {
                throw new ConflictException("Another employee already uses this email within the tenant.");
            }
            employee.setEmail(request.getEmail());
        }

        if (request.getFirstName() != null) {
            employee.setFirstName(request.getFirstName());
        }
        if (request.getLastName() != null) {
            employee.setLastName(request.getLastName());
        }
        if (request.getRole() != null) {
            employee.setRole(request.getRole());
        }
        if (request.getActive() != null) {
            employee.setActive(request.getActive());
        }

        Employee saved = employeeRepository.save(employee);
        return EmployeeMapper.toDto(saved);
    }

    public void remove(String tenantId, UUID employeeId) {
        Employee employee = getEntity(tenantId, employeeId);
        employeeRepository.delete(employee);
    }

    public Employee getEntity(String tenantId, UUID id) {
        return employeeRepository
                .findByTenantIdAndId(tenantId, id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found for the provided tenant."));
    }

    @Transactional(readOnly = true)
    public EmployeeDto findCurrent(JwtUserPrincipal principal) {
        String email = principal.getEmail();
        if (email == null || email.isBlank()) {
            throw new ResourceNotFoundException("Token does not contain an email claim.");
        }
        Employee employee = employeeRepository
                .findByTenantIdAndEmailIgnoreCase(principal.getTenantId(), email)
                .orElseThrow(() -> new ResourceNotFoundException("Employee profile not found for this account."));
        return EmployeeMapper.toDto(employee);
    }

    private UUID resolveEmployeeId(String tenantId, String email) {
        if (email == null || email.isBlank()) {
            throw new ResourceNotFoundException("Token does not contain an email claim.");
        }
        return employeeRepository
                .findByTenantIdAndEmailIgnoreCase(tenantId, email)
                .map(Employee::getId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee profile not found for this account."));
    }

    private void mapRequestToEntity(Employee employee, CreateEmployeeRequest request) {
        employee.setFirstName(request.getFirstName());
        employee.setLastName(request.getLastName());
        employee.setEmail(request.getEmail());
    }
}
