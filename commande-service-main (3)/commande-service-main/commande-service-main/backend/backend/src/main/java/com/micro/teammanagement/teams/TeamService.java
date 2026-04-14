package com.micro.teammanagement.teams;

import com.micro.teammanagement.common.enums.Role;
import com.micro.teammanagement.common.exception.ConflictException;
import com.micro.teammanagement.common.exception.ResourceNotFoundException;
import com.micro.teammanagement.employees.EmployeeRepository;
import com.micro.teammanagement.employees.model.Employee;
import com.micro.teammanagement.security.JwtUserPrincipal;
import com.micro.teammanagement.teams.dto.CreateTeamRequest;
import com.micro.teammanagement.teams.dto.TeamDto;
import com.micro.teammanagement.teams.dto.UpdateTeamRequest;
import com.micro.teammanagement.teams.model.Team;
import com.micro.teammanagement.teams.Entreprise;
import com.micro.teammanagement.teams.EntrepriseRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class TeamService {

    private final TeamRepository teamRepository;
    private final EmployeeRepository employeeRepository;
    private final EntrepriseRepository entrepriseRepository;
    private final com.micro.teammanagement.provisioning.EntrepriseServiceClient entrepriseServiceClient;

    public TeamService(TeamRepository teamRepository, 
                       EmployeeRepository employeeRepository, 
                       EntrepriseRepository entrepriseRepository,
                       com.micro.teammanagement.provisioning.EntrepriseServiceClient entrepriseServiceClient) {
        this.teamRepository = teamRepository;
        this.employeeRepository = employeeRepository;
        this.entrepriseRepository = entrepriseRepository;
        this.entrepriseServiceClient = entrepriseServiceClient;
    }

    public TeamDto create(String tenantId, CreateTeamRequest request) {
        ensureUniqueName(tenantId, request.getName(), null);
        Entreprise entreprise = null;
        
        if (request.getEntrepriseId() != null) {
            entreprise = entrepriseRepository.findById(request.getEntrepriseId()).orElse(null);
        }
        
        if (entreprise == null) {
            entreprise = entrepriseRepository.findByTenantId(tenantId).orElse(null);
        }

        if (entreprise == null) {
            // SYNC ON THE FLY
            try {
                java.util.Map<String, Object> data = entrepriseServiceClient.getEntrepriseByTenantId(tenantId);
                Long masterId = null;
                Object idObj = data.get("id");
                if (idObj instanceof Number) {
                    masterId = ((Number) idObj).longValue();
                } else if (idObj != null) {
                    masterId = Long.valueOf(idObj.toString());
                }

                entreprise = Entreprise.builder()
                        .id(masterId)
                        .nom((String) data.get("nom"))
                        .email((String) data.get("email"))
                        .telephone((String) data.get("telephone"))
                        .adresse((String) data.get("adresse"))
                        .tenantId(tenantId)
                        .active(true)
                        .build();
                entreprise = entrepriseRepository.save(entreprise);
            } catch (Exception ex) {
                // FAIL-SAFE: If master service returns 404 or fails, create a placeholder to allow progress
                String errorMsg = ex.getMessage();
                if (errorMsg != null && errorMsg.contains("404")) {
                    entreprise = Entreprise.builder()
                            .id(Long.valueOf(tenantId.matches("\\d+") ? tenantId : "999"))
                            .nom("Enterprise (Auto-Sync Placeholder)")
                            .email("sync-fallback-" + tenantId + "@internal")
                            .tenantId(tenantId)
                            .active(true)
                            .build();
                    entreprise = entrepriseRepository.save(entreprise);
                } else {
                    // Re-throw if it's a serious auth or connectivity error
                    throw new com.micro.teammanagement.common.exception.ConflictException(
                        "Synchronization failed: " + errorMsg);
                }
            }
        }
        
        Team team = new Team();
        team.setTenantId(tenantId);
        team.setName(request.getName());
        team.setDescription(request.getDescription());
        team.setEntreprise(entreprise);
        if (request.getManagerId() != null) {
            ensureManager(tenantId, request.getManagerId());
            team.setManagerId(request.getManagerId());
        }
        Team saved = teamRepository.save(team);
        return TeamMapper.toDto(fetchWithMembers(saved.getId(), tenantId));
    }

    @Transactional(readOnly = true)
    public List<TeamDto> findAll(JwtUserPrincipal principal) {
        String tenantId = principal.getTenantId();
        List<Team> teams;
        Role role = principal.getRole();
        if (role == Role.EMPLOYEE) {
            teams = teamRepository.findAllForEmployee(tenantId, resolveEmployeeId(tenantId, principal.getEmail()));
        } else if (role == Role.MANAGER) {
            teams = teamRepository.findAllForManager(tenantId, resolveEmployeeId(tenantId, principal.getEmail()));
        } else {
            teams = teamRepository.findAllWithMembers(tenantId);
        }
        return teams.stream().map(TeamMapper::toDto).toList();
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
    public TeamDto findOne(JwtUserPrincipal principal, UUID teamId) {
        String tenantId = principal.getTenantId();
        Role role = principal.getRole();

        Team team;
        if (role == Role.EMPLOYEE) {
            UUID employeeId = resolveEmployeeId(tenantId, principal.getEmail());
            team = teamRepository
                    .findByTenantIdAndIdForEmployeeWithMembers(tenantId, teamId, employeeId)
                    .orElseThrow(() -> new ResourceNotFoundException("Team not found for the provided tenant."));
        } else if (role == Role.MANAGER) {
            UUID managerId = resolveEmployeeId(tenantId, principal.getEmail());
            team = teamRepository
                    .findByTenantIdAndIdForManagerWithMembers(tenantId, teamId, managerId)
                    .orElseThrow(() -> new ResourceNotFoundException("Team not found for the provided tenant."));
        } else {
            team = fetchWithMembers(teamId, tenantId);
        }
        return TeamMapper.toDto(team);
    }

    public TeamDto update(String tenantId, UUID teamId, UpdateTeamRequest request) {
        Team team = fetchWithMembers(teamId, tenantId);
        if (request.getName() != null && !request.getName().equalsIgnoreCase(team.getName())) {
            ensureUniqueName(tenantId, request.getName(), teamId);
            team.setName(request.getName());
        }
        if (request.isDescriptionSet()) {
            team.setDescription(request.getDescription());
        }
        if (Boolean.TRUE.equals(request.getClearManager())) {
            team.setManagerId(null);
        } else if (request.getManagerId() != null) {
            ensureManager(tenantId, request.getManagerId());
            team.setManagerId(request.getManagerId());
        }
        Team saved = teamRepository.save(team);
        return TeamMapper.toDto(saved);
    }

    public void remove(String tenantId, UUID teamId) {
        Team team = fetchWithMembers(teamId, tenantId);
        teamRepository.delete(team);
    }

    private void ensureUniqueName(String tenantId, String name, UUID excludeId) {
        boolean exists = excludeId == null
                ? teamRepository.existsByTenantIdAndName(tenantId, name)
                : teamRepository.existsByTenantIdAndNameAndIdNot(tenantId, name, excludeId);
        if (exists) {
            throw new ConflictException("A team with this name already exists for the tenant.");
        }
    }

    private void ensureManager(String tenantId, UUID managerId) {
        employeeRepository.findByTenantIdAndId(tenantId, managerId)
                .orElseThrow(() -> new ResourceNotFoundException("Manager not found within the tenant."));
    }

    private Team fetchWithMembers(UUID teamId, String tenantId) {
        return teamRepository.findByTenantIdAndIdWithMembers(tenantId, teamId)
                .orElseThrow(() -> new ResourceNotFoundException("Team not found for the provided tenant."));
    }
}
