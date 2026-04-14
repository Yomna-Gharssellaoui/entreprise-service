package com.micro.teammanagement;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
@EntityScan(basePackages = {
        "com.micro.teammanagement",
        "com.example.entrepriseservice.entity"
})
@EnableJpaRepositories(basePackages = {
        "com.micro.teammanagement",
        "com.micro.teammanagement.teams"
})
public class TeamManagementApplication {

    private static final Logger LOGGER = LoggerFactory.getLogger(TeamManagementApplication.class);

    public static void main(String[] args) {
        loadDotenvIfPresent();
        SpringApplication.run(TeamManagementApplication.class, args);
    }

    private static void loadDotenvIfPresent() {
        Path dotenvPath = Paths.get(".env").toAbsolutePath().normalize();
        if (!Files.exists(dotenvPath) || !Files.isRegularFile(dotenvPath)) {
            return;
        }
        try {
            List<String> lines = Files.readAllLines(dotenvPath, StandardCharsets.UTF_8);
            int loadedCount = 0;
            for (String rawLine : lines) {
                if (rawLine == null) continue;
                String line = rawLine.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                if (line.startsWith("export ")) {
                    line = line.substring("export ".length()).trim();
                }
                int eq = line.indexOf('=');
                if (eq <= 0) continue;
                String key = line.substring(0, eq).trim();
                String value = line.substring(eq + 1).trim();
                if (key.isEmpty()) continue;
                value = stripInlineComment(value);
                value = unquote(value);
                if (value == null) continue;
                boolean alreadyProvided = (System.getProperty(key) != null && !System.getProperty(key).isBlank())
                        || (System.getenv(key) != null && !System.getenv(key).isBlank());
                if (alreadyProvided) continue;
                System.setProperty(key, value);
                loadedCount++;
            }
            if (loadedCount > 0) {
                LOGGER.info("Loaded {} entries from .env into system properties", loadedCount);
            }
        } catch (IOException ex) {
            LOGGER.warn("Failed to read .env from {}", dotenvPath, ex);
        }
    }

    private static String stripInlineComment(String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        if (trimmed.startsWith("\"") || trimmed.startsWith("'")) return trimmed;
        int hash = trimmed.indexOf('#');
        if (hash < 0) return trimmed;
        return trimmed.substring(0, hash).trim();
    }

    private static String unquote(String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        if ((trimmed.startsWith("\"") && trimmed.endsWith("\"")) ||
                (trimmed.startsWith("'") && trimmed.endsWith("'"))) {
            return trimmed.substring(1, trimmed.length() - 1).trim();
        }
        return trimmed;
    }
}