package com.mini.erp.orderinvoiceservice.integration;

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
public class UserServiceClient {

    private final RestTemplate restTemplate;
    private final String baseUrl;

    public UserServiceClient(
            RestTemplateBuilder builder,
            @Value("${app.user-service.base-url:http://localhost:3000}") String baseUrl
    ) {
        this.baseUrl = baseUrl;
        this.restTemplate = builder
                .setConnectTimeout(Duration.ofSeconds(3))
                .setReadTimeout(Duration.ofSeconds(5))
                .build();
    }

    /**
     * Ensures a user exists in user-service for the given email.
     * @throws IllegalStateException if user-service reports the user does not exist.
     */
    /**
     * Propagates the Authorization header from the current request to the outgoing request.
     */
    private org.springframework.http.HttpEntity<Void> getAuthorizedEntity() {
        org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
        try {
            javax.servlet.http.HttpServletRequest request = 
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

    public void requireUserByEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Customer email is required");
        }

        String trimmedEmail = email.trim();
        String normalizedBaseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        java.net.URI uri = UriComponentsBuilder
            .fromHttpUrl(normalizedBaseUrl)
            .path("/users/by-email")
            .queryParam("email", trimmedEmail)
            .build()
            .encode(java.nio.charset.StandardCharsets.UTF_8)
            .toUri();

        try {
            ResponseEntity<Map> resp = restTemplate.exchange(uri, org.springframework.http.HttpMethod.GET, getAuthorizedEntity(), Map.class);
            if (!resp.getStatusCode().is2xxSuccessful() || resp.getBody() == null) {
                throw new IllegalStateException("Unable to validate customer in user-service (url=" + uri + ")");
            }
        } catch (HttpClientErrorException.NotFound nf) {
            throw new IllegalStateException("Customer user not found in user-service (url=" + uri + ")");
        } catch (HttpClientErrorException ex) {
            String body = ex.getResponseBodyAsString();
            if (body == null || body.trim().isEmpty()) {
                body = "<empty body>";
            }
            throw new IllegalStateException(
                    "user-service call failed (status=" + ex.getStatusCode().value() + ", url=" + uri + ", body=" + body + ")"
            );
        }
    }

    /**
     * Fetches user details from user-service by ID.
     */
    public Map<String, Object> getUserById(Object id) {
        String normalizedBaseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        java.net.URI uri = UriComponentsBuilder
            .fromHttpUrl(normalizedBaseUrl)
            .path("/users/" + id)
            .build()
            .toUri();

        try {
            ResponseEntity<Map> resp = restTemplate.exchange(uri, org.springframework.http.HttpMethod.GET, getAuthorizedEntity(), Map.class);
            if (resp.getStatusCode().is2xxSuccessful() && resp.getBody() != null) {
                return (Map<String, Object>) resp.getBody();
            }
            throw new IllegalStateException("User not found in user-service (id=" + id + ")");
        } catch (Exception ex) {
            throw new RuntimeException("Failed to fetch user from user-service: " + ex.getMessage(), ex);
        }
    }
}
