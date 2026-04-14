package com.micro.teammanagement.teams;

import com.micro.teammanagement.assignments.model.TeamAssignment;
import com.micro.teammanagement.employees.EmployeeMapper;
import com.micro.teammanagement.employees.dto.EmployeeDto;
import com.micro.teammanagement.teams.dto.TeamAssignmentMemberDto;
import com.micro.teammanagement.teams.dto.TeamDto;
import com.micro.teammanagement.teams.dto.TeamSummaryDto;
import com.micro.teammanagement.teams.model.Team;
import java.util.Comparator;
import java.util.List;

public final class TeamMapper {
    private TeamMapper() {}

    public static TeamDto toDto(Team team) {
        EmployeeDto managerDto = team.getManager() != null ? EmployeeMapper.toDto(team.getManager()) : null;
        List<TeamAssignmentMemberDto> assignments = team.getAssignments().stream()
                .sorted(Comparator.comparing(TeamAssignment::getCreatedAt).reversed())
                .map(TeamMapper::toMemberDto)
                .toList();
        return new TeamDto(
                team.getId(),
                team.getTenantId(),
                team.getName(),
                team.getDescription(),
                team.getManagerId(),
                team.getEntreprise() != null ? team.getEntreprise().getId() : null,
                managerDto,
                assignments,
                team.getCreatedAt(),
                team.getUpdatedAt());
    }

    public static TeamSummaryDto toSummary(Team team) {
        return new TeamSummaryDto(
                team.getId(),
                team.getTenantId(),
                team.getName(),
                team.getDescription(),
                team.getManagerId(),
                team.getEntreprise() != null ? team.getEntreprise().getId() : null,
                team.getCreatedAt(),
                team.getUpdatedAt());
    }

    private static TeamAssignmentMemberDto toMemberDto(TeamAssignment assignment) {
        EmployeeDto employee = assignment.getEmployee() != null ? EmployeeMapper.toDto(assignment.getEmployee()) : null;
        return new TeamAssignmentMemberDto(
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
                employee);
    }
}
