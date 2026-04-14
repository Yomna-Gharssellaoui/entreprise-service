package tn.esprit.fournisseurservice.controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;
import tn.esprit.fournisseurservice.entity.Fournisseur;
import tn.esprit.fournisseurservice.service.FournisseurService;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/fournisseurs")
public class FournisseurController {

    private final FournisseurService service;
    private final tn.esprit.fournisseurservice.integration.UserServiceClient userServiceClient;

    public FournisseurController(FournisseurService service, 
                                 tn.esprit.fournisseurservice.integration.UserServiceClient userServiceClient) {
        this.service = service;
        this.userServiceClient = userServiceClient;
    }

    @GetMapping
    public ResponseEntity<List<Fournisseur>> getAll(@RequestHeader(name = "X-Tenant-Id", required = false) String tenantId) {
        return ResponseEntity.ok(service.getAll(tenantId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Fournisseur> get(@PathVariable Long id) {
        return ResponseEntity.ok(service.get(id));
    }

    @PostMapping
    public ResponseEntity<Fournisseur> create(
            @RequestHeader(name = "X-Tenant-Id", required = false) String tenantId,
            @RequestHeader(name = "X-User-Id", required = false) String userIdStr,
            @Valid @RequestBody Fournisseur fournisseur, 
            UriComponentsBuilder uriBuilder) {
        
        String effectiveTenantId = tenantId;
        
        // Smart resolution if on default-tenant
        if ("default".equals(effectiveTenantId) || "default-tenant".equals(effectiveTenantId)) {
            if (userIdStr != null && !userIdStr.isBlank() && !userIdStr.equals("admin") && !userIdStr.equals("undefined")) {
                try {
                    java.util.Map<String, Object> userData = userServiceClient.getUserById(Long.parseLong(userIdStr));
                    if (userData.containsKey("entrepriseId") && userData.get("entrepriseId") != null) {
                        effectiveTenantId = userData.get("entrepriseId").toString();
                    }
                } catch (Exception e) {
                    // Fallback to original tenantId
                }
            }
        }

        // Overwrite the tenantId if we successfully resolved a real one from the manager profile
        if (!effectiveTenantId.equals(tenantId)) {
            fournisseur.setTenantId(effectiveTenantId);
        } else if (fournisseur.getTenantId() == null) {
            fournisseur.setTenantId(effectiveTenantId);
        }
        
        Fournisseur created = service.create(fournisseur);
        URI location = uriBuilder.path("/fournisseurs/{id}").buildAndExpand(created.getId()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Fournisseur> update(@PathVariable Long id, @Valid @RequestBody Fournisseur fournisseur) {
        return ResponseEntity.ok(service.update(id, fournisseur));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}