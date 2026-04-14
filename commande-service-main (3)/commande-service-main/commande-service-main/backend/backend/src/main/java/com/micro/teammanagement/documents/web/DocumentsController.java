package com.micro.teammanagement.documents.web;

import com.micro.teammanagement.documents.DocumentsService;
import com.micro.teammanagement.documents.dto.GeneratedFile;
import com.micro.teammanagement.security.JwtUserPrincipal;
import java.util.UUID;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/documents")
public class DocumentsController {

    private final DocumentsService documentsService;

    public DocumentsController(DocumentsService documentsService) {
        this.documentsService = documentsService;
    }

    @GetMapping("/teams/{id}/sheet.pdf")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<ByteArrayResource> downloadTeamSheet(@AuthenticationPrincipal JwtUserPrincipal principal,
                                                               @PathVariable UUID id) {
        GeneratedFile file = documentsService.generateTeamSheetPdf(principal.getTenantId(), id);
        return toResponse(file);
    }

    @GetMapping("/assignments/planning.pdf")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<ByteArrayResource> downloadPlanning(@AuthenticationPrincipal JwtUserPrincipal principal,
                                                              @RequestParam(name = "teamId", required = false) UUID teamId) {
        GeneratedFile file = documentsService.generateAssignmentPlanningPdf(principal.getTenantId(), teamId);
        return toResponse(file);
    }

    @GetMapping("/reports/workload.pdf")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<ByteArrayResource> downloadWorkload(@AuthenticationPrincipal JwtUserPrincipal principal) {
        GeneratedFile file = documentsService.generateWorkloadReportPdf(principal.getTenantId());
        return toResponse(file);
    }

    @GetMapping("/assignments/export")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<ByteArrayResource> exportAssignments(@AuthenticationPrincipal JwtUserPrincipal principal,
                                                               @RequestParam(name = "format", defaultValue = "excel") String format) {
        GeneratedFile file = documentsService.exportAssignments(principal.getTenantId(), format);
        return toResponse(file);
    }

    private ResponseEntity<ByteArrayResource> toResponse(GeneratedFile file) {
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(file.mimeType()))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + file.filename() + "\"")
                .body(new ByteArrayResource(file.data()));
    }
}
