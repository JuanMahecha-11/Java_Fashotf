package com.example.demo;

import com.example.demo.notification.NotificationService;
import com.example.demo.notification.OrderCreatedEvent;
import com.example.demo.notification.ProductImportCompletedEvent;
import com.example.demo.notification.WelcomeEmailEvent;
import jakarta.mail.Session;
import jakarta.mail.BodyPart;
import jakarta.mail.Multipart;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.Test;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.templatemode.TemplateMode;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;

import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

class NotificationServiceTest {

    @Test
    void sendsOrderAndImportNotifications() {
        JavaMailSender mailSender = mock(JavaMailSender.class);
        NotificationService service = new NotificationService(mailSender, "from@example.test",
                "team@example.test", templateEngine());

        service.notifyOrderCreated(new OrderCreatedEvent(42L, "Ana"));
        service.notifyProductImportCompleted(new ProductImportCompletedEvent(8, 2));

        verify(mailSender, org.mockito.Mockito.times(2)).send(any(SimpleMailMessage.class));
    }

    @Test
    void smtpFailureDoesNotFailTheBusinessOperation() {
        JavaMailSender mailSender = mock(JavaMailSender.class);
        org.mockito.Mockito.doThrow(new MailSendException("SMTP offline"))
                .when(mailSender).send(any(SimpleMailMessage.class));
        NotificationService service = new NotificationService(mailSender, "from@example.test",
                "team@example.test", templateEngine());

        assertDoesNotThrow(() -> service.notifyOrderCreated(new OrderCreatedEvent(42L, "Ana")));
    }

    @Test
    void sendsPersonalizedResponsiveWelcomeEmailToNewAccount() throws Exception {
        JavaMailSender mailSender = mock(JavaMailSender.class);
        MimeMessage message = new MimeMessage(Session.getInstance(new Properties()));
        when(mailSender.createMimeMessage()).thenReturn(message);
        NotificationService service = new NotificationService(mailSender, "from@example.test",
                "team@example.test", templateEngine());

        service.sendWelcomeEmail(new WelcomeEmailEvent("ana@example.test", "Ana <script>alert(1)</script>"));

        verify(mailSender).send(message);
        message.saveChanges();
        assertEquals("ana@example.test", message.getAllRecipients()[0].toString());
        assertEquals("¡Bienvenido a Fashotf!", message.getSubject());
        String html = findHtmlPart((Multipart) message.getContent());
        assertNotNull(html);
        assertTrue(html.contains("tu cuenta fue creada correctamente"));
        assertTrue(html.contains("Ana &lt;script&gt;alert(1)&lt;/script&gt;"));
        assertTrue(html.contains("@media only screen and (max-width: 600px)"));
        assertFalse(html.contains("<script>alert(1)</script>"));
    }

    @Test
    void welcomeEmailSmtpFailureDoesNotEscapeNotificationHandler() {
        JavaMailSender mailSender = mock(JavaMailSender.class);
        when(mailSender.createMimeMessage())
                .thenReturn(new MimeMessage(Session.getInstance(new Properties())));
        doThrow(new MailSendException("SMTP offline")).when(mailSender).send(any(MimeMessage.class));
        NotificationService service = new NotificationService(mailSender, "from@example.test",
                "team@example.test", templateEngine());

        assertDoesNotThrow(() -> service.sendWelcomeEmail(
                new WelcomeEmailEvent("ana@example.test", "Ana")));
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

    private String findHtmlPart(Multipart multipart) throws Exception {
        for (int i = 0; i < multipart.getCount(); i++) {
            BodyPart part = multipart.getBodyPart(i);
            if (part.isMimeType("text/html")) {
                return part.getContent().toString();
            }
            if (part.getContent() instanceof Multipart nested) {
                String html = findHtmlPart(nested);
                if (html != null) {
                    return html;
                }
            }
        }
        return null;
    }
}
