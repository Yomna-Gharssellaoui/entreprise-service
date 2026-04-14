package com.mini.erp.orderinvoiceservice.service;

import com.mini.erp.orderinvoiceservice.domain.Customer;
import com.mini.erp.orderinvoiceservice.integration.EntrepriseServiceClient;
import com.mini.erp.orderinvoiceservice.integration.ValidateResponse;
import com.mini.erp.orderinvoiceservice.repository.CustomerRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final EntrepriseServiceClient entrepriseServiceClient;

    public CustomerService(CustomerRepository customerRepository,
                           EntrepriseServiceClient entrepriseServiceClient) {
        this.customerRepository = customerRepository;
        this.entrepriseServiceClient = entrepriseServiceClient;
    }

    public List<Customer> getAll(String tenantId) {
        if (tenantId == null || tenantId.isBlank()) {
            return customerRepository.findByTenantId("default");
        }
        return customerRepository.findByTenantId(tenantId);
    }

    public Customer get(String id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found"));
    }

    public Customer getByEmail(String email, String tenantId) {
        String normalized = email == null ? "" : email.trim();
        if (normalized.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "email is required");
        }
        
        if (tenantId == null || tenantId.isBlank()) {
            return customerRepository.findFirstByEmailIgnoreCase(normalized)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found"));
        }

        return customerRepository.findFirstByEmailIgnoreCaseAndTenantId(normalized, tenantId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found for your tenant"));
    }

    public Customer create(Customer c) {
        if (c.getTenantId() == null || c.getTenantId().trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "tenantId is required");
        }

        // validate tenant exists via Feign, unless it's the global default tenant
        if (!"default-tenant".equalsIgnoreCase(c.getTenantId()) && !"default".equalsIgnoreCase(c.getTenantId())) {
            validateTenant(c.getTenantId());
        }

        if (c.getId() == null || c.getId().trim().isEmpty()) {
            c.setId(java.util.UUID.randomUUID().toString());
        }
        return customerRepository.save(c);
    }

    public Customer update(String id, Customer c) {
        Customer existing = get(id);

        // validate tenantId only if it changed and is not the global default tenant
        if (c.getTenantId() != null && !c.getTenantId().equals(existing.getTenantId())) {
            if (!"default-tenant".equalsIgnoreCase(c.getTenantId()) && !"default".equalsIgnoreCase(c.getTenantId())) {
                validateTenant(c.getTenantId());
            }
        }

        existing.setNom(c.getNom());
        existing.setEmail(c.getEmail());
        existing.setTelephone(c.getTelephone());
        existing.setAdresse(c.getAdresse());
        existing.setTenantId(c.getTenantId());
        existing.setEntrepriseId(c.getEntrepriseId());
        return customerRepository.save(existing);
    }

    public void delete(String id) {
        customerRepository.deleteById(id);
    }

    // ── helper to avoid repeating validation logic ───────────────────────────
    private void validateTenant(String tenantId) {
        if (tenantId == null || tenantId.equals("default") || tenantId.equals("default-tenant")) return;
        try {
            ValidateResponse validation = entrepriseServiceClient.validateTenant(tenantId);
            if (!validation.isValid()) {
                 // Log and allow for now to support new Keycloak tenants
                 System.out.println("WARN: Entreprise record not found for tenantId: " + tenantId);
            }
        } catch (Exception ex) {
            System.out.println("WARN: Unable to validate entreprise: " + ex.getMessage());
        }
    }
}