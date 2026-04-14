package com.micro.teammanagement.assignments.web;

import com.micro.teammanagement.assignments.AssignmentsService;
import com.micro.teammanagement.assignments.dto.AssignmentDto;
import com.micro.teammanagement.assignments.dto.CreateAssignmentRequest;
import com.micro.teammanagement.assignments.dto.UpdateAssignmentRequest;
import com.micro.teammanagement.security.JwtUserPrincipal;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/assignments")
public class AssignmentsController {

    private final AssignmentsService assignmentsService;

    public AssignmentsController(AssignmentsService assignmentsService) {
        this.assignmentsService = assignmentsService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public AssignmentDto create(@AuthenticationPrincipal JwtUserPrincipal principal,
                                @Valid @RequestBody CreateAssignmentRequest request) {
        return assignmentsService.create(principal.getTenantId(), request);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','EMPLOYEE')")
    public List<AssignmentDto> findAll(@AuthenticationPrincipal JwtUserPrincipal principal,
                                       @RequestParam(name = "teamId", required = false) UUID teamId,
                                       @RequestParam(name = "employeeId", required = false) UUID employeeId) {
        return assignmentsService.findAll(principal, teamId, employeeId);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public AssignmentDto findOne(@AuthenticationPrincipal JwtUserPrincipal principal,
                                 @PathVariable UUID id) {
        return assignmentsService.findOne(principal.getTenantId(), id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public AssignmentDto update(@AuthenticationPrincipal JwtUserPrincipal principal,
                                @PathVariable UUID id,
                                @Valid @RequestBody UpdateAssignmentRequest request) {
        return assignmentsService.update(principal.getTenantId(), id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public void remove(@AuthenticationPrincipal JwtUserPrincipal principal, @PathVariable UUID id) {
        assignmentsService.remove(principal.getTenantId(), id);
    }
}
