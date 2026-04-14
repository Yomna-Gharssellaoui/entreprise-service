package tn.esprit.fournisseurservice.service;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.fournisseurservice.entity.Fournisseur;
import tn.esprit.fournisseurservice.integration.CommandeCustomerClient;
import tn.esprit.fournisseurservice.integration.EntrepriseServiceClient;
import tn.esprit.fournisseurservice.integration.UserServiceClient;
import tn.esprit.fournisseurservice.repository.FournisseurRepository;
import tn.esprit.fournisseurservice.entity.Entreprise;
import tn.esprit.fournisseurservice.repository.EntrepriseRepository;

import java.util.List;

@Service
@Transactional
public class FournisseurServiceImpl implements FournisseurService {

    private final FournisseurRepository repository;
    private final UserServiceClient userServiceClient;
    private final CommandeCustomerClient commandeCustomerClient;
    private final EntrepriseServiceClient entrepriseServiceClient;
    private final boolean validateUserEmail;

    private final EntrepriseRepository entrepriseRepository;

    public FournisseurServiceImpl(
            FournisseurRepository repository,
            UserServiceClient userServiceClient,
            CommandeCustomerClient commandeCustomerClient,
            EntrepriseServiceClient entrepriseServiceClient,
            EntrepriseRepository entrepriseRepository,
            @Value("${app.cross-service.validate-user-email:true}") boolean validateUserEmail
    ) {
        this.repository = repository;
        this.userServiceClient = userServiceClient;
        this.commandeCustomerClient = commandeCustomerClient;
        this.entrepriseServiceClient = entrepriseServiceClient;
        this.entrepriseRepository = entrepriseRepository;
        this.validateUserEmail = validateUserEmail;
    }

    private void validateWithOtherServices(String email, String tenantId) {
        // Validate entreprise exists
        if (tenantId != null && !tenantId.trim().isEmpty()) {
            entrepriseServiceClient.requireEntrepriseByTenantId(tenantId);
        }

        if (validateUserEmail) {
            userServiceClient.requireUserByEmail(email);
        }
        commandeCustomerClient.requireCustomerByEmail(email);
    }

    @Override
    public Fournisseur create(Fournisseur fournisseur) {
        // Validate tenant and services
        if (fournisseur.getTenantId() == null || fournisseur.getTenantId().trim().isEmpty()) {
            throw new IllegalArgumentException("tenantId is required");
        }
        
        String tenantId = fournisseur.getTenantId();
        Entreprise entreprise = null;
        
        if (fournisseur.getEntreprise() != null && fournisseur.getEntreprise().getId() != null) {
            entreprise = entrepriseRepository.findById(fournisseur.getEntreprise().getId()).orElse(null);
        }
        
        if (entreprise == null) {
            entreprise = entrepriseRepository.findByTenantId(tenantId).orElse(null);
        }

        if (entreprise == null) {
            // SYNC ON THE FLY
            try {
                java.util.Map<String, Object> data = entrepriseServiceClient.getEntrepriseByTenantId(tenantId);
                entreprise = Entreprise.builder()
                        .id(Long.valueOf(data.get("id").toString()))
                        .nom((String) data.get("nom"))
                        .email((String) data.get("email"))
                        .tenantId(tenantId)
                        .active(true)
                        .build();
                entreprise = entrepriseRepository.save(entreprise);
            } catch (Exception ex) {
                throw new IllegalArgumentException("No entreprise found locally for tenant " + tenantId + 
                    " and sync failed: " + ex.getMessage());
            }
        }
        
        fournisseur.setEntreprise(entreprise);
        validateWithOtherServices(fournisseur.getEmail(), tenantId);
        return repository.save(fournisseur);
    }

    @Override
    public Fournisseur update(Long id, Fournisseur fournisseur) {
        Fournisseur existing = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Fournisseur not found"));

        String newEmail = fournisseur.getEmail();
        if (newEmail != null
                && !newEmail.trim().equalsIgnoreCase(existing.getEmail() != null ? existing.getEmail().trim() : "")) {
            validateWithOtherServices(newEmail, fournisseur.getTenantId());
        }

        existing.setNom(fournisseur.getNom());
        existing.setEmail(fournisseur.getEmail());
        existing.setTelephone(fournisseur.getTelephone());
        existing.setAdresse(fournisseur.getAdresse());
        existing.setTenantId(fournisseur.getTenantId());
        //existing.setEntrepriseId(fournisseur.getEntrepriseId());
        if (fournisseur.getEntreprise() != null) {
            existing.setEntreprise(fournisseur.getEntreprise());
        }

        return repository.save(existing);
    }

    @Override
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("Fournisseur not found");
        }
        repository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Fournisseur get(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Fournisseur not found"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Fournisseur> getAll(String tenantId) {
        if (tenantId == null || tenantId.isBlank()) {
            return repository.findByTenantId("default");
        }
        return repository.findByTenantId(tenantId);
    }
}






























