package com.micro.teammanagement.security;

import com.micro.teammanagement.common.enums.Role;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Component
public class KeycloakJwtAuthenticationConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        String subject = jwt.getSubject();
        UUID userId;
        try {
            userId = UUID.fromString(subject);
        } catch (Exception e) {
            userId = UUID.nameUUIDFromBytes(subject.getBytes());
        }

        String tenantId = jwt.getClaimAsString("tenantId");
        if (tenantId == null || tenantId.isBlank()) {
            tenantId = "default";
        }

        Role role = Role.USER;
        Map<String, Object> realmAccess = jwt.getClaimAsMap("realm_access");
        if (realmAccess != null && realmAccess.containsKey("roles")) {
            @SuppressWarnings("unchecked")
            List<String> roles = (List<String>) realmAccess.get("roles");
            if (roles.contains("ADMIN")) role = Role.ADMIN;
            else if (roles.contains("MANAGER")) role = Role.MANAGER;
            else if (roles.contains("EMPLOYEE")) role = Role.EMPLOYEE;
        }

        String email = jwt.getClaimAsString("email");

        JwtUserPrincipal principal = new JwtUserPrincipal(
            userId, 
            subject, 
            tenantId, 
            role, 
            email, 
            Collections.emptyList()
        );

        return new UsernamePasswordAuthenticationToken(principal, jwt, principal.getAuthorities());
    }
}
