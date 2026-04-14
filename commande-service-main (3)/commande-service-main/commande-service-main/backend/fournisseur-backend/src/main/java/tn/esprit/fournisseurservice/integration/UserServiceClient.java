package tn.esprit.fournisseurservice.integration;

import java.time.Duration;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;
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
     * Vérifie qu'un utilisateur existe dans user-service pour cet email (même principe que commande → user).
     */
    public void requireUserByEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "L'email du fournisseur est requis");
        }

        String trimmed = email.trim();
        String normalizedBase = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        var uri = UriComponentsBuilder
                .fromUriString(normalizedBase)
                .path("/users/by-email")
                .queryParam("email", trimmed)
                .build()
                .encode(java.nio.charset.StandardCharsets.UTF_8)
                .toUri();

        try {
            ResponseEntity<Map> resp = restTemplate.getForEntity(uri, Map.class);
            if (!resp.getStatusCode().is2xxSuccessful() || resp.getBody() == null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_GATEWAY,
                        "Impossible de valider l'utilisateur (user-service, url=" + uri + ")"
                );
            }
        } catch (HttpClientErrorException.NotFound e) {
            throw new ResponseStatusException(
                    HttpStatus.UNPROCESSABLE_ENTITY,
                    "Aucun utilisateur pour cet email : créez d'abord un compte avec le même email dans l'application, ou désactivez app.cross-service.validate-user-email en dev."
            );
        } catch (HttpClientErrorException ex) {
            String body = ex.getResponseBodyAsString();
            if (body == null || body.isBlank()) {
                body = "<empty>";
            }
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "user-service erreur (status=" + ex.getStatusCode().value() + ", body=" + body + ")"
            );
        } catch (ResourceAccessException ex) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "user-service inaccessible (vérifiez que le service tourne sur " + normalizedBase + ")"
            );
        }
    }

    /**
     * Récupère les détails d'un utilisateur par son ID.
     */
    public Map<String, Object> getUserById(Long id) {
        String normalizedBase = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        var uri = UriComponentsBuilder
                .fromUriString(normalizedBase)
                .path("/users/" + id)
                .build()
                .toUri();

        try {
            ResponseEntity<Map> resp = restTemplate.getForEntity(uri, Map.class);
            if (resp.getStatusCode().is2xxSuccessful() && resp.getBody() != null) {
                return (Map<String, Object>) resp.getBody();
            }
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilisateur non trouvé dans user-service (id=" + id + ")");
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Échec de récupération de l'utilisateur : " + ex.getMessage());
        }
    }
}
