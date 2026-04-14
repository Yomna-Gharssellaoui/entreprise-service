package com.micro.teammanagement.assignments;

import com.micro.teammanagement.assignments.model.TeamAssignment;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface TeamAssignmentRepository extends JpaRepository<TeamAssignment, UUID> {

    boolean existsByTenantIdAndTeamIdAndEmployeeId(String tenantId, UUID teamId, UUID employeeId);

    boolean existsByTenantIdAndTeamIdAndEmployeeIdAndIdNot(
            String tenantId, UUID teamId, UUID employeeId, UUID excludeId);

    Optional<TeamAssignment> findByTenantIdAndId(String tenantId, UUID id);

    @Query("""
            select assignment from TeamAssignment assignment
            left join fetch assignment.team
            left join fetch assignment.employee
            where assignment.tenantId = :tenantId and assignment.id = :assignmentId
            """)
    Optional<TeamAssignment> findByTenantIdAndIdWithRelations(
            @Param("tenantId") String tenantId,
            @Param("assignmentId") UUID assignmentId);

    @Query("""
            select assignment from TeamAssignment assignment
            left join fetch assignment.team team
            left join fetch assignment.employee employee
            where assignment.tenantId = :tenantId
              and (:teamId is null or team.id = :teamId)
              and (:employeeId is null or employee.id = :employeeId)
            order by assignment.createdAt desc
            """)
    List<TeamAssignment> findAllWithRelations(
            @Param("tenantId") String tenantId,
            @Param("teamId") UUID teamId,
            @Param("employeeId") UUID employeeId);

    @Query("""
            select assignment from TeamAssignment assignment
            left join fetch assignment.team team
            left join fetch assignment.employee employee
            where assignment.tenantId = :tenantId
              and (:teamId is null or team.id = :teamId)
            order by assignment.startDate asc, team.name asc
            """)
    List<TeamAssignment> findPlanningEntries(
            @Param("tenantId") String tenantId,
            @Param("teamId") UUID teamId);

    @Query("""
            select assignment from TeamAssignment assignment
            left join fetch assignment.employee employee
            where assignment.tenantId = :tenantId
            """)
    List<TeamAssignment> findAllWithEmployees(@Param("tenantId") String tenantId);
}
