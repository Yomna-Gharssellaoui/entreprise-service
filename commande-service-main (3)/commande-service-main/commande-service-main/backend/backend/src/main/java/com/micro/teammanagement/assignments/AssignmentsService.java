package com.micro.teammanagement.assignments;

import com.micro.teammanagement.assignments.dto.AssignmentDto;
import com.micro.teammanagement.assignments.dto.CreateAssignmentRequest;
import com.micro.teammanagement.assignments.dto.UpdateAssignmentRequest;
import com.micro.teammanagement.assignments.model.TeamAssignment;
import com.micro.teammanagement.common.enums.Role;
import com.micro.teammanagement.common.exception.ConflictException;
import com.micro.teammanagement.common.exception.ResourceNotFoundException;
import com.micro.teammanagement.employees.EmployeeRepository;
import com.micro.teammanagement.employees.model.Employee;
import com.micro.teammanagement.security.JwtUserPrincipal;
import com.micro.teammanagement.teams.TeamRepository;
import com.micro.teammanagement.teams.model.Team;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AssignmentsService {

    private final TeamAssignmentRepository assignmentRepository;
    private final TeamRepository teamRepository;
    private final EmployeeRepository employeeRepository;

    public AssignmentsService(TeamAssignmentRepository assignmentRepository,
                              TeamRepository teamRepository,
                              EmployeeRepository employeeRepository) {
        this.assignmentRepository = assignmentRepository;
        this.teamRepository = teamRepository;
        this.employeeRepository = employeeRepository;
    }

    public AssignmentDto create(String tenantId, CreateAssignmentRequest request) {
        ensureTeam(tenantId, request.getTeamId());
        ensureEmployee(tenantId, request.getEmployeeId());
        ensureNoDuplicate(tenantId, request.getTeamId(), request.getEmployeeId(), Optional.empty());

        TeamAssignment assignment = new TeamAssignment();
        assignment.setTenantId(tenantId);
        assignment.setTeamId(request.getTeamId());
        assignment.setEmployeeId(request.getEmployeeId());
        assignment.setResponsibility(request.getResponsibility());
        assignment.setAllocation(request.getAllocation());
        assignment.setStartDate(request.getStartDate());
        assignment.setEndDate(request.getEndDate());
        TeamAssignment saved = assignmentRepository.save(assignment);
        return AssignmentMapper.toDto(fetchWithRelations(saved.getId(), tenantId));
    }

    @Transactional(readOnly = true)
    public List<AssignmentDto> findAll(JwtUserPrincipal principal,
                                       UUID teamFilter,
                                       UUID employeeFilter) {
        String tenantId = principal.getTenantId();
        Role role = principal.getRole();
        UUID effectiveEmployeeFilter = employeeFilter;
        if (role == Role.EMPLOYEE) {
            effectiveEmployeeFilter = resolveEmployeeId(tenantId, principal.getEmail());
        }
        return assignmentRepository.findAllWithRelations(tenantId, teamFilter, effectiveEmployeeFilter).stream()
                .map(AssignmentMapper::toDto)
                .toList();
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

    @Transactional(readOnly = true)
    public AssignmentDto findOne(String tenantId, UUID assignmentId) {
        return AssignmentMapper.toDto(fetchWithRelations(assignmentId, tenantId));
    }

    public AssignmentDto update(String tenantId, UUID assignmentId, UpdateAssignmentRequest request) {
        TeamAssignment assignment = getAssignment(tenantId, assignmentId);

        if (request.getTeamId() != null && !request.getTeamId().equals(assignment.getTeamId())) {
            ensureTeam(tenantId, request.getTeamId());
            assignment.setTeamId(request.getTeamId());
        }

        if (request.getEmployeeId() != null && !request.getEmployeeId().equals(assignment.getEmployeeId())) {
            ensureEmployee(tenantId, request.getEmployeeId());
            assignment.setEmployeeId(request.getEmployeeId());
        }

        if (request.getTeamId() != null || request.getEmployeeId() != null) {
            UUID teamId = request.getTeamId() != null ? request.getTeamId() : assignment.getTeamId();
            UUID employeeId = request.getEmployeeId() != null ? request.getEmployeeId() : assignment.getEmployeeId();
            ensureNoDuplicate(tenantId, teamId, employeeId, Optional.of(assignmentId));
        }

        if (request.isResponsibilitySet()) {
            assignment.setResponsibility(request.getResponsibility());
        }
        if (request.isAllocationSet()) {
            assignment.setAllocation(request.getAllocation());
        }
        if (request.isStartDateSet()) {
            assignment.setStartDate(request.getStartDate());
        }
        if (request.isEndDateSet()) {
            assignment.setEndDate(request.getEndDate());
        }

        TeamAssignment saved = assignmentRepository.save(assignment);
        return AssignmentMapper.toDto(fetchWithRelations(saved.getId(), tenantId));
    }

    public void remove(String tenantId, UUID assignmentId) {
        TeamAssignment assignment = getAssignment(tenantId, assignmentId);
        assignmentRepository.delete(assignment);
    }

    private void ensureTeam(String tenantId, UUID teamId) {
        teamRepository.findByTenantIdAndId(tenantId, teamId)
                .orElseThrow(() -> new ResourceNotFoundException("Team not found within the tenant."));
    }

    private void ensureEmployee(String tenantId, UUID employeeId) {
        employeeRepository.findByTenantIdAndId(tenantId, employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found within the tenant."));
    }

    private void ensureNoDuplicate(String tenantId, UUID teamId, UUID employeeId, Optional<UUID> excludeId) {
        boolean exists = excludeId
                .map(id -> assignmentRepository.existsByTenantIdAndTeamIdAndEmployeeIdAndIdNot(tenantId, teamId, employeeId, id))
                .orElseGet(() -> assignmentRepository.existsByTenantIdAndTeamIdAndEmployeeId(tenantId, teamId, employeeId));
        if (exists) {
            throw new ConflictException("Employee already assigned to the selected team.");
        }
    }

    private TeamAssignment getAssignment(String tenantId, UUID id) {
        return assignmentRepository.findByTenantIdAndId(tenantId, id)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found within the tenant."));
    }

    private TeamAssignment fetchWithRelations(UUID assignmentId, String tenantId) {
        return assignmentRepository.findByTenantIdAndIdWithRelations(tenantId, assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found within the tenant."));
    }
}
