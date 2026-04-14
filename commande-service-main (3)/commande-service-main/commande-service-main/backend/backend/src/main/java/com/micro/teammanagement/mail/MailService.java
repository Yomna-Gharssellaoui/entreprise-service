package com.micro.teammanagement.mail;

import com.micro.teammanagement.employees.dto.EmployeeDto;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import java.net.ConnectException;
import java.net.SocketException;
import java.net.SocketTimeoutException;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.mail.MailException;
import org.springframework.mail.MailSendException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.lang.Nullable;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class MailService {

    private static final Logger LOGGER = LoggerFactory.getLogger(MailService.class);
    private static final Pattern FROM_WITH_NAME_PATTERN = Pattern.compile("^(.+?)<([^>]+)>$");

    private final JavaMailSender mailSender;
    private final boolean mailEnabled;
    private final String from;

    public MailService(JavaMailSender mailSender,
                       @Value("${MAIL_FROM:no-reply@example.com}") String from,
                       @Value("${MAIL_HOST:${spring.mail.host:}}") @Nullable String mailHost) {
        this.mailSender = mailSender;
        this.from = normalize(from);
        this.mailEnabled = StringUtils.hasText(mailHost);
        if (!this.mailEnabled) {
            LOGGER.warn("MAIL_HOST/spring.mail.host not configured; email delivery disabled.");
        } else {
            LOGGER.info("Email delivery enabled (host configured). From={}", this.from);
        }
    }

    public void sendEmployeeTokenEmail(EmployeeDto employee, String token, Instant expiresAt) {
        if (!mailEnabled) {
            LOGGER.warn("No mail host configured; skipping email to {}", employee.email());
            return;
        }

        int maxAttempts = 2;
        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                MimeMessage message = mailSender.createMimeMessage();
                MimeMessageHelper helper = new MimeMessageHelper(message, true);
                String to = normalize(employee.email());
                setFrom(helper, from);
                helper.setTo(to);
                helper.setSubject("Votre accès Mini ERP");
                helper.setText(buildPlainMessage(employee, token, expiresAt), buildHtmlMessage(employee, token, expiresAt));
                mailSender.send(message);
                LOGGER.info("Onboarding email sent (from='{}', to='{}') (attempt {}/{})", from, to, attempt, maxAttempts);
                return;
            } catch (MessagingException ex) {
                if (attempt < maxAttempts && isTransient(ex)) {
                    LOGGER.warn("Transient mail failure (from='{}', to='{}') (attempt {}/{}). Retrying...", from, employee.email(), attempt, maxAttempts, ex);
                    continue;
                }
                LOGGER.error("Failed to send onboarding email (from='{}', to='{}') (attempt {}/{})", from, employee.email(), attempt, maxAttempts, ex);
                return;
            } catch (MailException ex) {
                if (attempt < maxAttempts && isTransient(ex)) {
                    LOGGER.warn("Transient mail failure (from='{}', to='{}') (attempt {}/{}). Retrying...", from, employee.email(), attempt, maxAttempts, ex);
                    continue;
                }
                LOGGER.error("Failed to send onboarding email (from='{}', to='{}') (attempt {}/{})", from, employee.email(), attempt, maxAttempts, ex);
                return;
            } catch (RuntimeException ex) {
                if (attempt < maxAttempts && isTransient(ex)) {
                    LOGGER.warn("Transient mail failure (from='{}', to='{}') (attempt {}/{}). Retrying...", from, employee.email(), attempt, maxAttempts, ex);
                    continue;
                }
                LOGGER.error("Failed to send onboarding email (from='{}', to='{}') (attempt {}/{})", from, employee.email(), attempt, maxAttempts, ex);
                return;
            }
        }
    }

    public void sendEmployeeCredentialsEmail(EmployeeDto employee, String temporaryPassword) {
        if (!mailEnabled) {
            LOGGER.warn("No mail host configured; skipping credentials email to {}", employee.email());
            return;
        }

        int maxAttempts = 2;
        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                MimeMessage message = mailSender.createMimeMessage();
                MimeMessageHelper helper = new MimeMessageHelper(message, true);
                String to = normalize(employee.email());
                setFrom(helper, from);
                helper.setTo(to);
                helper.setSubject("Vos identifiants Mini ERP");
                helper.setText(
                        buildPlainCredentialsMessage(employee, temporaryPassword),
                        buildHtmlCredentialsMessage(employee, temporaryPassword));
                mailSender.send(message);
                LOGGER.info("Credentials email sent (from='{}', to='{}') (attempt {}/{})", from, to, attempt, maxAttempts);
                return;
            } catch (MessagingException | RuntimeException ex) {
                if (attempt < maxAttempts && isTransient(ex)) {
                    LOGGER.warn("Transient mail failure (from='{}', to='{}') (attempt {}/{}). Retrying...", from, employee.email(), attempt, maxAttempts, ex);
                    continue;
                }
                LOGGER.error("Failed to send credentials email (from='{}', to='{}') (attempt {}/{})", from, employee.email(), attempt, maxAttempts, ex);
                return;
            }
        }
    }

    private static void setFrom(MimeMessageHelper helper, String rawFrom) throws MessagingException {
        String value = normalize(rawFrom);
        if (value == null || value.isBlank()) {
            throw new MessagingException("MAIL_FROM is blank");
        }

        Matcher matcher = FROM_WITH_NAME_PATTERN.matcher(value);
        if (matcher.matches()) {
            String personal = matcher.group(1).trim();
            String address = matcher.group(2).trim();
            try {
                helper.setFrom(address, personal);
                return;
            } catch (Exception ex) {
                helper.setFrom(address);
                return;
            }
        }

        helper.setFrom(value);
    }

    private static boolean isTransient(Throwable ex) {
        if (ex == null) {
            return false;
        }
        if (ex instanceof MailSendException) {
            return true;
        }
        if (ex instanceof SocketTimeoutException || ex instanceof ConnectException || ex instanceof SocketException) {
            return true;
        }
        Throwable cause = ex.getCause();
        while (cause != null && cause != ex) {
            if (cause instanceof SocketTimeoutException || cause instanceof ConnectException || cause instanceof SocketException) {
                return true;
            }
            if (cause instanceof MailSendException) {
                return true;
            }
            ex = cause;
            cause = cause.getCause();
        }
        return false;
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

    private String buildPlainMessage(EmployeeDto employee, String token, Instant expiresAt) {
        return "Bonjour " + employee.firstName() + ",\n\n" +
                "Voici votre jeton d'accès pour l'application Mini ERP :\n" +
                token + "\n\n" +
                "Expiration : " + formatInstant(expiresAt) + "\n\n" +
                "Copiez ce jeton dans le formulaire de connexion. Ne le partagez pas.";
    }

    private String buildHtmlMessage(EmployeeDto employee, String token, Instant expiresAt) {
        return """
                <p>Bonjour %s,</p>
                <p>Voici votre jeton d'accès pour l'application Mini ERP :</p>
                <pre style="padding:12px;border-radius:8px;background:#0f172a;color:#f8fafc;">%s</pre>
                <p><strong>Expiration :</strong> %s</p>
                <p>Copiez ce jeton dans le formulaire de connexion et ne le partagez pas.</p>
                """.formatted(employee.firstName(), token, formatInstant(expiresAt));
    }

    private String buildPlainCredentialsMessage(EmployeeDto employee, String temporaryPassword) {
        return "Bonjour " + employee.firstName() + ",\n\n" +
                "Votre compte Mini ERP a été créé.\n\n" +
                "Email : " + employee.email() + "\n" +
                "Mot de passe temporaire : " + temporaryPassword + "\n\n" +
                "Connectez-vous via l'écran de connexion habituel.\n" +
                "Conseil: changez ce mot de passe dès que possible.";
    }

    private String buildHtmlCredentialsMessage(EmployeeDto employee, String temporaryPassword) {
        return """
                <p>Bonjour %s,</p>
                <p>Votre compte Mini ERP a été créé.</p>
                <p><strong>Email :</strong> %s</p>
                <p><strong>Mot de passe temporaire :</strong></p>
                <pre style="padding:12px;border-radius:8px;background:#0f172a;color:#f8fafc;">%s</pre>
                <p>Connectez-vous via l'écran de connexion habituel.</p>
                <p><em>Conseil: changez ce mot de passe dès que possible.</em></p>
                """.formatted(employee.firstName(), employee.email(), temporaryPassword);
    }

    private String formatInstant(Instant instant) {
        if (instant == null) {
            return "Aucune (n'expire pas)";
        }
        return DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
                .withZone(ZoneId.systemDefault())
                .format(instant);
    }
}
