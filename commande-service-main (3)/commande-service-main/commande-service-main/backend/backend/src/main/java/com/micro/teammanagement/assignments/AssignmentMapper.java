package com.micro.teammanagement.assignments;

import com.micro.teammanagement.assignments.dto.AssignmentDto;
import com.micro.teammanagement.assignments.model.TeamAssignment;
import com.micro.teammanagement.employees.EmployeeMapper;
import com.micro.teammanagement.employees.dto.EmployeeDto;
import com.micro.teammanagement.teams.TeamMapper;
import com.micro.teammanagement.teams.dto.TeamSummaryDto;

public final class AssignmentMapper {
    private AssignmentMapper() {}

    public static AssignmentDto toDto(TeamAssignment assignment) {
        TeamSummaryDto team = assignment.getTeam() != null ? TeamMapper.toSummary(assignment.getTeam()) : null;
        EmployeeDto employee = assignment.getEmployee() != null ? EmployeeMapper.toDto(assignment.getEmployee()) : null;
        return new AssignmentDto(
                assignment.getId(),
                assignment.getTenantId(),
                assignment.getTeamId(),
                assignment.getEmployeeId(),
                assignment.getResponsibility(),
                assignment.getAllocation(),
                assignment.getStartDate(),
                assignment.getEndDate(),
                assignment.getCreatedAt(),
                assignment.getUpdatedAt(),
                team,
                employee);
    }
}
