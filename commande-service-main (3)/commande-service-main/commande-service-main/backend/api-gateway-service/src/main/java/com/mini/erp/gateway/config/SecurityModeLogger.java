package com.mini.erp.gateway.config;

import java.util.Arrays;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Logs clearly whether Keycloak/OAuth2 is enforced or the dev "nokeycloak" profile is active.
 */
@Component
public class SecurityModeLogger {

    private static final Logger log = LoggerFactory.getLogger(SecurityModeLogger.class);

    @EventListener(ApplicationReadyEvent.class)
    public void logSecurityMode(ApplicationReadyEvent event) {
        var env = event.getApplicationContext().getEnvironment();
        String[] profiles = env.getActiveProfiles();
        boolean nokeycloak = Arrays.asList(profiles).contains("nokeycloak");

        if (profiles.length == 0) {
            log.info("Active Spring profiles: <default> (Keycloak security expected if not overridden)");
        } else {
            log.info("Active Spring profiles: {}", String.join(", ", profiles));
        }

        if (nokeycloak) {
            log.warn(
                    ">>> API GATEWAY: profile 'nokeycloak' is ACTIVE — Keycloak/OAuth2 is DISABLED (all routes permitAll). "
                            + "Remove this profile to enforce security. <<<"
            );
        } else {
            log.info("API Gateway: Keycloak/OAuth2 security chain is active (routes require authentication unless permitAll).");
        }
    }
}
