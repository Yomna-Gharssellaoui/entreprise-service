package com.micro.teammanagement.employees;

import com.micro.teammanagement.employees.model.Employee;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, UUID> {
    boolean existsByTenantIdAndEmail(String tenantId, String email);
  Optional<Employee> findByTenantIdAndEmailIgnoreCase(String tenantId, String email);
    Optional<Employee> findByTenantIdAndId(String tenantId, UUID id);
    List<Employee> findAllByTenantIdOrderByCreatedAtDesc(String tenantId);

    @Query("""
        select distinct e from Employee e
        left join e.assignments assignments
        left join assignments.team t
        where e.tenantId = :tenantId
          and (
              e.id = :managerId
              or (
                t is not null
                and t.tenantId = :tenantId
                and (
                    t.managerId = :managerId
                    or exists (
                        select 1 from TeamAssignment managerMembership
                        where managerMembership.team = t
                          and managerMembership.employee.id = :managerId
                    )
                )
              )
          )
        order by e.createdAt desc
        """)
    List<Employee> findAllVisibleToManager(
        @Param("tenantId") String tenantId,
        @Param("managerId") UUID managerId);

    @Query("""
        select e from Employee e
        where e.tenantId = :tenantId
          and e.id = :employeeId
          and (
              e.id = :managerId
              or exists (
                select 1 from TeamAssignment membership
                join membership.team t
                where membership.employee = e
                  and t.tenantId = :tenantId
                  and (
                      t.managerId = :managerId
                      or exists (
                        select 1 from TeamAssignment managerMembership
                        where managerMembership.team = t
                          and managerMembership.employee.id = :managerId
                      )
                  )
              )
          )
        """)
    Optional<Employee> findByTenantIdAndIdVisibleToManager(
        @Param("tenantId") String tenantId,
        @Param("employeeId") UUID employeeId,
        @Param("managerId") UUID managerId);
}
