package com.mini.erp.orderinvoiceservice.service;

import com.mini.erp.orderinvoiceservice.domain.Product;
import com.mini.erp.orderinvoiceservice.integration.EntrepriseServiceClient;
import com.mini.erp.orderinvoiceservice.integration.ValidateResponse;
import com.mini.erp.orderinvoiceservice.repository.ProductRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class ProductService {

    private final ProductRepository productRepository;
    private final EntrepriseServiceClient entrepriseServiceClient;

    public ProductService(ProductRepository productRepository,
                          EntrepriseServiceClient entrepriseServiceClient) {
        this.productRepository = productRepository;
        this.entrepriseServiceClient = entrepriseServiceClient;
    }

    public List<Product> list(String tenantId) {
        return productRepository.findByTenantId(tenantId);
    }

    public List<Product> listAll() {
        return productRepository.findAll();
    }

    public Product get(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new java.util.NoSuchElementException("Product not found"));
    }

    public Product create(Product p) {
        if (p.getTenantId() == null || p.getTenantId().trim().isEmpty()) {
            throw new IllegalArgumentException("tenantId is required");
        }
        validateTenant(p.getTenantId());

        p.setId(null);
        return productRepository.save(p);
    }

    public Product update(Long id, Product p) {
        Product existing = get(id);

        if (p.getTenantId() != null && !p.getTenantId().equals(existing.getTenantId())) {
            validateTenant(p.getTenantId());
        }

        existing.setNom(p.getNom());
        existing.setPrix(p.getPrix());
        existing.setQuantiteDisponible(p.getQuantiteDisponible());
        existing.setCategorie(p.getCategorie());
        existing.setImageUrl(p.getImageUrl());
        existing.setTenantId(p.getTenantId());
        return productRepository.save(existing);
    }

    public void delete(Long id) {
        productRepository.deleteById(id);
    }

    public Product findById(Long id) {
        return productRepository.findById(id).orElse(null);
    }

    public Product save(Product p) {
        return productRepository.save(p);
    }

    public List<Product> search(String tenantId, String term, String categorie) {
        if ((term == null || term.isBlank()) && (categorie == null || categorie.isBlank())) {
            return list(tenantId);
        }
        return productRepository.findByTenantIdAndNomContainingIgnoreCaseOrTenantIdAndCategorieContainingIgnoreCase(
                tenantId, term != null ? term : "",
                tenantId, categorie != null ? categorie : ""
        );
    }

    public List<Product> searchAll(String term, String categorie) {
        if ((term == null || term.isBlank()) && (categorie == null || categorie.isBlank())) {
            return listAll();
        }
        // Needs a custom query method in ProductRepository, but we can do a fallback
        // We'll filter in memory here to save Repository modification 
        return productRepository.findAll().stream()
                .filter(p -> {
                    boolean matchTerm = term == null || term.isBlank() || (p.getNom() != null && p.getNom().toLowerCase().contains(term.toLowerCase()));
                    boolean matchCat = categorie == null || categorie.isBlank() || (p.getCategorie() != null && p.getCategorie().toLowerCase().contains(categorie.toLowerCase()));
                    return matchTerm && matchCat;
                })
                .toList();
    }

    public Product reserveStock(Long id, int qty) {
        Product p = get(id);
        int stock = p.getQuantiteDisponible() != null ? p.getQuantiteDisponible() : 0;
        if (qty <= 0) return p;
        if (stock < qty) {
            throw new IllegalStateException("Stock insuffisant pour ce produit");
        }
        p.setQuantiteDisponible(stock - qty);
        return productRepository.save(p);
    }

    public Product releaseStock(Long id, int qty) {
        Product p = get(id);
        int stock = p.getQuantiteDisponible() != null ? p.getQuantiteDisponible() : 0;
        if (qty <= 0) return p;
        p.setQuantiteDisponible(stock + qty);
        return productRepository.save(p);
    }

    public void ensureStock(Long id, int qty) {
        Product p = get(id);
        int stock = p.getQuantiteDisponible() != null ? p.getQuantiteDisponible() : 0;
        if (qty <= 0) return;
        if (stock < qty) throw new IllegalStateException("Stock insuffisant");
    }

    // ── helper ───────────────────────────────────────────────────────────────
    private void validateTenant(String tenantId) {
        if (tenantId == null || tenantId.equals("default-tenant")) return;
        try {
            ValidateResponse validation = entrepriseServiceClient.validateTenant(tenantId);
            if (!validation.isValid()) {
                // Log warning but allow for now to support new Keycloak tenants
                System.out.println("WARN: Entreprise record not found in entreprise-service for tenantId: " + tenantId);
                // throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Entreprise not found for tenant: " + tenantId);
            }
        } catch (Exception ex) {
            System.out.println("WARN: Unable to validate entreprise with entreprise-service: " + ex.getMessage());
        }
    }
}