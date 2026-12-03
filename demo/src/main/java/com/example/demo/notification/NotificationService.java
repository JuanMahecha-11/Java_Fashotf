package com.example.demo.notification;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Service
public class NotificationService {

    private static final Logger logger = LoggerFactory.getLogger(NotificationService.class);

    private final JavaMailSender mailSender;
    private final String sender;
    private final String recipient;

    public NotificationService(JavaMailSender mailSender,
                               @Value("${fashotf.mail.from:tareas@fashotf.local}") String sender,
                               @Value("${fashotf.mail.recipient:equipo@fashotf.local}") String recipient) {
        this.mailSender = mailSender;
        this.sender = sender;
        this.recipient = recipient;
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
