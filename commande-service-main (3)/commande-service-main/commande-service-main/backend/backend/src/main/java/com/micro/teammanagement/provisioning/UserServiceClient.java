package com.micro.teammanagement.provisioning;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class UserServiceClient {

    private static final Logger LOGGER = LoggerFactory.getLogger(UserServiceClient.class);

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;
    private final URI baseUri;

    public UserServiceClient(
            ObjectMapper objectMapper,
            @Value("${app.user-service.base-url:http://localhost:3000}") String baseUrl) {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
        this.objectMapper = objectMapper;
        this.baseUri = URI.create(baseUrl);
    }

    /**
     * Creates the user in user-service if it does not exist.
     *
     * @return true when the user was created, false when it already exists or provisioning failed.
     */
    public boolean createUserIfAbsent(String name, String email, String role, String password) {
        try {
            URI uri = baseUri.resolve("/users");
            String payload = objectMapper.writeValueAsString(Map.of(
                    "name", name,
                    "email", email,
                    "password", password,
                    "role", role
            ));

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(uri)
                    .timeout(Duration.ofSeconds(10))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(payload))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            int status = response.statusCode();
            if (status >= 200 && status < 300) {
                return true;
            }
            if (status == 409) {
                LOGGER.info("user-service user already exists for email={}", email);
                return false;
            }

            LOGGER.warn("user-service provisioning failed (status={}) for email={}: {}", status, email, safeBody(response.body()));
            return false;
        } catch (Exception ex) {
            LOGGER.warn("user-service provisioning failed for email={}", email, ex);
            return false;
        }
    }

    /**
     * Fetches user details from user-service by ID.
     */
    public
    Map<String, Object> getUserById(Long id) {
        try {
            URI uri = baseUri.resolve("/users/" + id);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(uri)
                    .timeout(Duration.ofSeconds(5))
                    .header("Accept", "application/json")
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                return objectMapper.readValue(response.body(), Map.class);
            }
            throw new RuntimeException("User not found in user-service (id=" + id + ")");
        } catch (Exception ex) {
            LOGGER.warn("Failed to fetch user from user-service: {}", ex.getMessage());
            return Map.of();
        }
    }

    private static String safeBody(String body) {
        if (body == null) {
            return "";
        }
        String trimmed = body.trim();
        return trimmed.length() > 500 ? trimmed.substring(0, 500) + "..." : trimmed;
    }
}
