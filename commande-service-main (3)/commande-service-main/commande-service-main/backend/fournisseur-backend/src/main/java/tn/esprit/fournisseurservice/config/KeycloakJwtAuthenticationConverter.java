package tn.esprit.fournisseurservice.config;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

@Component
public class KeycloakJwtAuthenticationConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        Collection<SimpleGrantedAuthority> authorities = new ArrayList<>();
        
        // 1. Map Roles
        Map<String, Object> realmAccess = jwt.getClaimAsMap("realm_access");
        if (realmAccess != null && realmAccess.containsKey("roles")) {
            @SuppressWarnings("unchecked")
            List<String> roles = (List<String>) realmAccess.get("roles");
            roles.forEach(role -> authorities.add(new SimpleGrantedAuthority("ROLE_" + role)));
        }

        // 2. Extract Tenant ID (mapped from Keycloak attribute)
        String tenantId = jwt.getClaimAsString("tenantId");
        
        // We can't easily change the principal type here without a custom class, 
        // but we can store the tenantId In the credentials or a custom map if needed.
        // Better: just use the JWT claims directly in controllers if possible,
        // or create a simple Principal wrapper.
        
        return new UsernamePasswordAuthenticationToken(jwt, null, authorities);
    }
}
