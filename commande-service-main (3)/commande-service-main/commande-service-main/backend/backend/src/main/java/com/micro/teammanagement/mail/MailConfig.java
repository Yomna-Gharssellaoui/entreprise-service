package com.micro.teammanagement.mail;

import java.util.Properties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;

@Configuration
public class MailConfig {

    @Bean
    public JavaMailSender javaMailSender(Environment environment) {
    String host = firstNonBlank(
        normalize(environment.getProperty("MAIL_HOST")),
        normalize(environment.getProperty("spring.mail.host")),
        ""
    );
    int port = parseInt(
        firstNonBlank(environment.getProperty("MAIL_PORT"), environment.getProperty("spring.mail.port")),
        587
    );
    String username = firstNonBlank(
        normalize(environment.getProperty("MAIL_USER")),
        normalize(environment.getProperty("spring.mail.username")),
        ""
    );
    String password = firstNonBlank(
        normalize(environment.getProperty("MAIL_PASSWORD")),
        normalize(environment.getProperty("spring.mail.password")),
        ""
    );

    boolean secure = parseBoolean(
        firstNonBlank(
            environment.getProperty("MAIL_SECURE"),
            environment.getProperty("spring.mail.properties.mail.smtp.ssl.enable")
        ),
        false
    );

    boolean tlsRejectUnauthorized = parseBoolean(
        firstNonBlank(
            environment.getProperty("MAIL_TLS_REJECT_UNAUTHORIZED"),
            environment.getProperty("spring.mail.properties.mail.smtp.ssl.checkserveridentity")
        ),
        true
    );

    boolean debug = parseBoolean(
        firstNonBlank(environment.getProperty("MAIL_DEBUG"), environment.getProperty("spring.mail.properties.mail.debug")),
        false
    );

    int connectionTimeoutMs = parseInt(
        firstNonBlank(environment.getProperty("MAIL_CONNECTION_TIMEOUT_MS"), environment.getProperty("spring.mail.properties.mail.smtp.connectiontimeout")),
        10000
    );
    int timeoutMs = parseInt(
        firstNonBlank(environment.getProperty("MAIL_TIMEOUT_MS"), environment.getProperty("spring.mail.properties.mail.smtp.timeout")),
        20000
    );
    int writeTimeoutMs = parseInt(
        firstNonBlank(environment.getProperty("MAIL_WRITE_TIMEOUT_MS"), environment.getProperty("spring.mail.properties.mail.smtp.writetimeout")),
        20000
    );

        JavaMailSenderImpl sender = new JavaMailSenderImpl();
        sender.setHost(host);
        sender.setPort(port);
        sender.setUsername(username);
        sender.setPassword(password);

        Properties props = sender.getJavaMailProperties();
        props.put("mail.transport.protocol", "smtp");
        props.put("mail.smtp.auth", String.valueOf(username != null && !username.isBlank()));
        props.put("mail.debug", String.valueOf(debug));
        props.put("mail.smtp.connectiontimeout", String.valueOf(connectionTimeoutMs));
        props.put("mail.smtp.timeout", String.valueOf(timeoutMs));
        props.put("mail.smtp.writetimeout", String.valueOf(writeTimeoutMs));

        if (secure) {
            props.put("mail.smtp.ssl.enable", "true");
            props.put("mail.smtp.starttls.enable", "false");
        } else {
            props.put("mail.smtp.ssl.enable", "false");
            props.put("mail.smtp.starttls.enable", "true");
        }

        if (!tlsRejectUnauthorized && host != null && !host.isBlank()) {
            props.put("mail.smtp.ssl.trust", host);
            props.put("mail.smtp.ssl.checkserveridentity", "false");
        }

        return sender;
    }

    private static String firstNonBlank(String... values) {
        if (values == null) {
            return "";
        }
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value;
            }
        }
        return "";
    }

    private static String normalize(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        if ((trimmed.startsWith("\"") && trimmed.endsWith("\"")) || (trimmed.startsWith("'") && trimmed.endsWith("'"))) {
            return trimmed.substring(1, trimmed.length() - 1).trim();
        }
        return trimmed;
    }

    private static int parseInt(String value, int fallback) {
        if (value == null || value.isBlank()) {
            return fallback;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException ex) {
            return fallback;
        }
    }

    private static boolean parseBoolean(String value, boolean fallback) {
        if (value == null || value.isBlank()) {
            return fallback;
        }
        return Boolean.parseBoolean(value.trim());
    }
}
