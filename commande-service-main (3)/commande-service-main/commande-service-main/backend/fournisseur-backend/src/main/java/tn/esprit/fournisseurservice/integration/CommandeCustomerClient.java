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

/**
 * Appels HTTP vers le microservice commande (clients / customers).
 */
@Component
public class CommandeCustomerClient {

    private final RestTemplate restTemplate;
    private final String baseUrl;
    private final boolean enabled;

    public CommandeCustomerClient(
            RestTemplateBuilder builder,
            @Value("${app.commande-service.base-url:http://localhost:8082/api/commande}") String baseUrl,
            @Value("${app.commande-service.require-customer-for-fournisseur:false}") boolean enabled
    ) {
        this.baseUrl = baseUrl;
        this.enabled = enabled;
        this.restTemplate = builder
                .setConnectTimeout(Duration.ofSeconds(3))
                .setReadTimeout(Duration.ofSeconds(5))
                .build();
    }

    public boolean isEnabled() {
        return enabled;
    }

    /**
     * Si {@link #isEnabled()}, vérifie qu'un client existe dans commande pour cet email.
     */
    public void requireCustomerByEmail(String email) {
        if (!enabled) {
            return;
        }
        if (email == null || email.trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "L'email du fournisseur est requis");
        }

        String trimmed = email.trim().toLowerCase();
        String normalizedBase = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        var uri = UriComponentsBuilder
                .fromUriString(normalizedBase)
                .path("/customers/by-email")
                .queryParam("email", trimmed)
                .build()
                .encode(java.nio.charset.StandardCharsets.UTF_8)
                .toUri();

        try {
            ResponseEntity<Map> resp = restTemplate.getForEntity(uri, Map.class);
            if (!resp.getStatusCode().is2xxSuccessful() || resp.getBody() == null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_GATEWAY,
                        "Impossible de valider le client commande (url=" + uri + ")"
                );
            }
        } catch (HttpClientErrorException.NotFound e) {
            throw new ResponseStatusException(
                    HttpStatus.UNPROCESSABLE_ENTITY,
                    "Aucun client dans le service commande pour cet email (désactiver app.commande-service.require-customer-for-fournisseur ou créer le client)."
            );
        } catch (HttpClientErrorException ex) {
            String body = ex.getResponseBodyAsString();
            if (body == null || body.isBlank()) {
                body = "<empty>";
            }
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "commande-service erreur (status=" + ex.getStatusCode().value() + ", body=" + body + ")"
            );
        } catch (ResourceAccessException ex) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "commande-service inaccessible (url=" + normalizedBase + ")"
            );
        }
    }
}
