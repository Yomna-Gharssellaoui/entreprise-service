package com.micro.teammanagement.teams.web;

import com.micro.teammanagement.security.JwtUserPrincipal;
import com.micro.teammanagement.teams.TeamService;
import com.micro.teammanagement.teams.dto.CreateTeamRequest;
import com.micro.teammanagement.teams.dto.TeamDto;
import com.micro.teammanagement.teams.dto.UpdateTeamRequest;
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
@RequestMapping("/teams")
public class TeamsController {

    private final TeamService teamService;
    private final com.micro.teammanagement.provisioning.UserServiceClient userServiceClient;

    public TeamsController(TeamService teamService, 
                           com.micro.teammanagement.provisioning.UserServiceClient userServiceClient) {
        this.teamService = teamService;
        this.userServiceClient = userServiceClient;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public TeamDto create(@AuthenticationPrincipal JwtUserPrincipal principal,
                          @Valid @RequestBody CreateTeamRequest request) {
        String effectiveTenantId = principal.getTenantId();

        // Smart resolution if on default-tenant
        if ("default".equals(effectiveTenantId) || "default-tenant".equals(effectiveTenantId)) {
            String subject = principal.getRawSubject();
            if (subject != null && !subject.isBlank() && !subject.equals("admin") && !subject.equals("undefined")) {
                try {
                    java.util.Map<String, Object> userData = userServiceClient.getUserById(Long.parseLong(subject));
                    if (userData.containsKey("entrepriseId") && userData.get("entrepriseId") != null) {
                        effectiveTenantId = userData.get("entrepriseId").toString();
                    }
                } catch (Exception e) {
                    // Fallback to principal tenantId
                }
            }
        }

        return teamService.create(effectiveTenantId, request);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','EMPLOYEE')")
    public List<TeamDto> findAll(@AuthenticationPrincipal JwtUserPrincipal principal) {
        return teamService.findAll(principal);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','EMPLOYEE')")
    public TeamDto findOne(@AuthenticationPrincipal JwtUserPrincipal principal, @PathVariable UUID id) {
        return teamService.findOne(principal, id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public TeamDto update(@AuthenticationPrincipal JwtUserPrincipal principal,
                          @PathVariable UUID id,
                          @Valid @RequestBody UpdateTeamRequest request) {
        return teamService.update(principal.getTenantId(), id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public void remove(@AuthenticationPrincipal JwtUserPrincipal principal, @PathVariable UUID id) {
        teamService.remove(principal.getTenantId(), id);
    }
}
