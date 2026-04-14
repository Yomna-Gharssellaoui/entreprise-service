package com.micro.teammanagement.teams;

import com.micro.teammanagement.teams.model.Team;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface TeamRepository extends JpaRepository<Team, UUID> {

    boolean existsByTenantIdAndName(String tenantId, String name);
    boolean existsByTenantIdAndNameAndIdNot(String tenantId, String name, UUID id);
        Optional<Team> findByTenantIdAndId(String tenantId, UUID id);

    @Query("""
            select distinct t from Team t
            left join fetch t.manager
            left join fetch t.assignments assignments
            left join fetch assignments.employee
            where t.tenantId = :tenantId
            order by t.name asc
            """)
    List<Team> findAllWithMembers(@Param("tenantId") String tenantId);

    @Query("""
            select distinct t from Team t
            left join fetch t.manager
            left join fetch t.assignments assignments
            left join fetch assignments.employee
            where t.tenantId = :tenantId
              and exists (
                    select 1 from TeamAssignment membership
                    where membership.team = t and membership.employee.id = :employeeId)
            order by t.name asc
            """)
    List<Team> findAllForEmployee(@Param("tenantId") String tenantId, @Param("employeeId") UUID employeeId);

    @Query("""
            select distinct t from Team t
            left join fetch t.manager
            left join fetch t.assignments assignments
            left join fetch assignments.employee
            where t.tenantId = :tenantId
              and (
                    t.managerId = :managerId or
                    exists (
                        select 1 from TeamAssignment membership
                        where membership.team = t and membership.employee.id = :managerId)
                  )
            order by t.name asc
            """)
    List<Team> findAllForManager(@Param("tenantId") String tenantId, @Param("managerId") UUID managerId);

    @Query("""
            select distinct t from Team t
            left join fetch t.manager
            left join fetch t.assignments assignments
            left join fetch assignments.employee
            where t.tenantId = :tenantId and t.id = :teamId
            """)
    Optional<Team> findByTenantIdAndIdWithMembers(
            @Param("tenantId") String tenantId,
            @Param("teamId") UUID teamId);

    @Query("""
            select distinct t from Team t
            left join fetch t.manager
            left join fetch t.assignments assignments
            left join fetch assignments.employee
            where t.tenantId = :tenantId
              and t.id = :teamId
              and exists (
                    select 1 from TeamAssignment membership
                    where membership.team = t and membership.employee.id = :employeeId)
            """)
    Optional<Team> findByTenantIdAndIdForEmployeeWithMembers(
            @Param("tenantId") String tenantId,
            @Param("teamId") UUID teamId,
            @Param("employeeId") UUID employeeId);

    @Query("""
            select distinct t from Team t
            left join fetch t.manager
            left join fetch t.assignments assignments
            left join fetch assignments.employee
            where t.tenantId = :tenantId
              and t.id = :teamId
              and (
                    t.managerId = :managerId or
                    exists (
                        select 1 from TeamAssignment membership
                        where membership.team = t and membership.employee.id = :managerId)
                  )
            """)
    Optional<Team> findByTenantIdAndIdForManagerWithMembers(
            @Param("tenantId") String tenantId,
            @Param("teamId") UUID teamId,
            @Param("managerId") UUID managerId);
}
