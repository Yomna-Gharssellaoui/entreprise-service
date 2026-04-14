package com.micro.teammanagement.provisioning;

import java.time.Duration;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

/**
 * Fetch entreprise details by ID or Tenant ID from entreprise-service securely.
 */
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

    private org.springframework.http.HttpEntity<Void> getAuthorizedEntity() {
        org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
        try {
            jakarta.servlet.http.HttpServletRequest request = 
                ((org.springframework.web.context.request.ServletRequestAttributes) 
                org.springframework.web.context.request.RequestContextHolder.getRequestAttributes()).getRequest();
            String authHeader = request.getHeader("Authorization");
            if (authHeader != null) {
                headers.set("Authorization", authHeader);
            }
        } catch (Exception e) {
            // Context might be unavailable in background tasks
        }
        return new org.springframework.http.HttpEntity<>(headers);
    }

    public Map<String, Object> getEntrepriseById(Long entrepriseId) {
        String normalizedBaseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        java.net.URI uri = UriComponentsBuilder
            .fromHttpUrl(normalizedBaseUrl)
            .path("/api/entreprises/" + entrepriseId)
            .build()
            .toUri();

        ResponseEntity<Map> resp = restTemplate.exchange(uri, org.springframework.http.HttpMethod.GET, getAuthorizedEntity(), Map.class);
        return (Map<String, Object>) resp.getBody();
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
            throw new RuntimeException("Entreprise not found in master service (tenantId=" + tenantId + ")");
        } catch (org.springframework.web.client.HttpStatusCodeException ex) {
            throw new RuntimeException("Master service returned " + ex.getStatusCode().value() + " " + ex.getStatusText() + ": " + ex.getResponseBodyAsString());
        } catch (Exception ex) {
            throw new RuntimeException("Failed to fetch entreprise from master service: " + ex.getMessage(), ex);
        }
    }
}
