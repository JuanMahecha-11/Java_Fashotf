package com.example.demo.notification;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;
import org.thymeleaf.exceptions.TemplateEngineException;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Service
public class NotificationService {

    private static final Logger logger = LoggerFactory.getLogger(NotificationService.class);

    private final JavaMailSender mailSender;
    private final String sender;
    private final String recipient;
    private final TemplateEngine templateEngine;

    public NotificationService(JavaMailSender mailSender,
                               @Value("${fashotf.mail.from:tareas@fashotf.local}") String sender,
                               @Value("${fashotf.mail.recipient:equipo@fashotf.local}") String recipient,
                               TemplateEngine templateEngine) {
        this.mailSender = mailSender;
        this.sender = sender;
        this.recipient = recipient;
        this.templateEngine = templateEngine;
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void notifyOrderCreated(OrderCreatedEvent event) {
        send("Nuevo pedido Fashotf #" + event.orderId(),
                "Se creó el pedido #" + event.orderId() + " para " + event.customerName() + ".");
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void notifyProductImportCompleted(ProductImportCompletedEvent event) {
        send("Carga masiva de productos finalizada",
                "Productos guardados: " + event.saved() + "\nFilas con errores: " + event.errors());
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void sendWelcomeEmail(WelcomeEmailEvent event) {
        try {
            Context context = new Context(Locale.forLanguageTag("es-CO"));
            context.setVariable("recipientName", event.name());
            String html = templateEngine.process("email/welcome", context);
            String plainText = "Hola, " + event.name() + "!\n\n"
                    + "Tu cuenta de Fashotf fue creada correctamente. "
                    + "Te damos la bienvenida a nuestra plataforma de domicilios y pedidos de comida.\n\n"
                    + "Ya puedes iniciar sesión con el correo que registraste.\n\n"
                    + "¡Que disfrutes tu próxima comida!\nEquipo Fashotf";
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, StandardCharsets.UTF_8.name());
            helper.setFrom(sender);
            helper.setTo(event.email());
            helper.setSubject("¡Bienvenido a Fashotf!");
            helper.setText(plainText, html);
            mailSender.send(message);
        } catch (MailException | MessagingException | TemplateEngineException exception) {
            logger.warn("No se pudo enviar el correo de bienvenida.", exception);
        }
    }

    private void send(String subject, String body) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(sender);
        message.setTo(recipient);
        message.setSubject(subject);
        message.setText(body);
        try {
            mailSender.send(message);
        } catch (MailException exception) {
            logger.warn("No se pudo enviar el correo de notificación.", exception);
        }
    }
}
