package tn.esprit.fournisseurservice.integration;

import java.time.Duration;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

@Component
public class EntrepriseServiceClient {

    private final RestTemplate restTemplate;
    private final String baseUrl;

    public EntrepriseServiceClient(
            RestTemplateBuilder builder,
            @Value("${app.entreprise-service.base-url:http://localhost:8082}") String baseUrl
    ) {
        this.baseUrl = baseUrl;
        this.restTemplate = builder
                .setConnectTimeout(Duration.ofSeconds(3))
                .setReadTimeout(Duration.ofSeconds(5))
                .build();
    }

    /**
     * Validates that an Entreprise exists for the given tenantId.
     * @throws IllegalStateException if entreprise-service reports tenant does not exist.
     */
    /**
     * Propagates the Authorization header from the current request.
     */
    private org.springframework.http.HttpEntity<Void> getAuthorizedEntity() {
        org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
        // Since cross-service endpoints like /tenant/{id} and /validate are permitAll() 
        // We do not send the Keycloak token which would fail HMAC validation on entreprise-service
        return new org.springframework.http.HttpEntity<>(headers);
    }

    public void requireEntrepriseByTenantId(String tenantId) {
        if (tenantId == null || tenantId.trim().isEmpty()) {
            throw new IllegalArgumentException("Tenant ID is required");
        }

        String trimmedTenantId = tenantId.trim();
        String normalizedBaseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        java.net.URI uri = UriComponentsBuilder
            .fromHttpUrl(normalizedBaseUrl)
            .path("/api/entreprises/validate/{tenantId}")
            .buildAndExpand(trimmedTenantId)
            .encode(java.nio.charset.StandardCharsets.UTF_8)
            .toUri();

        try {
            ResponseEntity<Map> resp = restTemplate.exchange(uri, org.springframework.http.HttpMethod.GET, getAuthorizedEntity(), Map.class);
            if (!resp.getStatusCode().is2xxSuccessful() || resp.getBody() == null) {
                throw new IllegalStateException("Unable to validate entreprise (url=" + uri + ")");
            }
            
            Object valid = resp.getBody().get("valid");
            if (valid instanceof Boolean && !((Boolean) valid)) {
                throw new IllegalStateException("Entreprise not found for tenant: " + tenantId);
            }
        } catch (HttpClientErrorException.NotFound nf) {
            throw new IllegalStateException("Entreprise not found for tenant: " + tenantId + " (url=" + uri + ")");
        } catch (HttpClientErrorException ex) {
            String body = ex.getResponseBodyAsString();
            if (body == null || body.trim().isEmpty()) {
                body = "<empty body>";
            }
            throw new IllegalStateException(
                    "Entreprise-service call failed (status=" + ex.getStatusCode().value() + ", url=" + uri + ", body=" + body + ")"
            );
        }
    }

    /**
     * Fetches full enterprise details from entreprise-service by tenantId.
     */
    public Map<String, Object> getEntrepriseByTenantId(String tenantId) {
        String normalizedBaseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        java.net.URI uri = UriComponentsBuilder
            .fromHttpUrl(normalizedBaseUrl)
            .path("/api/entreprises/tenant/" + tenantId)
            .build()
            .toUri();

        try {
            ResponseEntity<Map> resp = restTemplate.exchange(uri, org.springframework.http.HttpMethod.GET, getAuthorizedEntity(), Map.class);
            if (resp.getStatusCode().is2xxSuccessful() && resp.getBody() != null) {
                return (Map<String, Object>) resp.getBody();
            }
            throw new IllegalStateException("Entreprise not found in master service (tenantId=" + tenantId + ")");
        } catch (Exception ex) {
            throw new RuntimeException("Failed to fetch entreprise from master service: " + ex.getMessage(), ex);
        }
    }
}
