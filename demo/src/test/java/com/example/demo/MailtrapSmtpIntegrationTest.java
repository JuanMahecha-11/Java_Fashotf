package com.example.demo;

import com.example.demo.notification.NotificationService;
import com.example.demo.notification.WelcomeEmailEvent;
import org.springframework.mail.MailException;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.templatemode.TemplateMode;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;

import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertTrue;

class MailtrapSmtpIntegrationTest {

    @Test
    @EnabledIfEnvironmentVariable(named = "MAILTRAP_INTEGRATION_TEST", matches = "true")
    void sendsMessageToMailtrapSandboxInbox() throws Exception {
        VerifyingMailSender mailSender = new VerifyingMailSender();
        mailSender.setHost(requiredEnvironment("MAIL_HOST"));
        mailSender.setPort(Integer.parseInt(requiredEnvironment("MAIL_PORT")));
        mailSender.setUsername(requiredEnvironment("MAIL_USERNAME"));
        mailSender.setPassword(requiredEnvironment("MAIL_PASSWORD"));

        Properties mailProperties = mailSender.getJavaMailProperties();
        mailProperties.put("mail.smtp.auth", "true");
        mailProperties.put("mail.smtp.starttls.enable", "true");
        mailProperties.put("mail.smtp.starttls.required", "true");
        mailProperties.put("mail.smtp.connectiontimeout", "5000");
        mailProperties.put("mail.smtp.timeout", "5000");
        mailProperties.put("mail.smtp.writetimeout", "5000");

        NotificationService notificationService = new NotificationService(
                mailSender,
                requiredEnvironment("MAIL_FROM"),
                "tests@fashotf.local",
                templateEngine());
        notificationService.sendWelcomeEmail(new WelcomeEmailEvent(
                requiredEnvironment("MAILTRAP_TEST_RECIPIENT"), "Prueba Mailtrap"));

        assertTrue(mailSender.wasAcceptedBySmtp(),
                "Mailtrap debe aceptar el mensaje de bienvenida de Fashotf.");
    }

    private TemplateEngine templateEngine() {
        ClassLoaderTemplateResolver resolver = new ClassLoaderTemplateResolver();
        resolver.setPrefix("templates/");
        resolver.setSuffix(".html");
        resolver.setTemplateMode(TemplateMode.HTML);
        resolver.setCharacterEncoding("UTF-8");
        SpringTemplateEngine engine = new SpringTemplateEngine();
        engine.setTemplateResolver(resolver);
        return engine;
    }

    private String requiredEnvironment(String name) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException(
                    "La prueba Mailtrap está habilitada, pero falta la variable " + name + ".");
        }
        return value;
    }

    private static final class VerifyingMailSender extends JavaMailSenderImpl {
        private boolean acceptedBySmtp;

        @Override
        public void send(MimeMessage message) throws MailException {
            super.send(message);
            acceptedBySmtp = true;
        }

        boolean wasAcceptedBySmtp() {
            return acceptedBySmtp;
        }
    }
}
