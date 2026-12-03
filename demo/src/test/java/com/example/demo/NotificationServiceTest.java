package com.example.demo;

import com.example.demo.notification.NotificationService;
import com.example.demo.notification.OrderCreatedEvent;
import com.example.demo.notification.ProductImportCompletedEvent;
import org.junit.jupiter.api.Test;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class NotificationServiceTest {

    @Test
    void sendsOrderAndImportNotifications() {
        JavaMailSender mailSender = mock(JavaMailSender.class);
        NotificationService service = new NotificationService(mailSender, "from@example.test",
                "team@example.test");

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
                "team@example.test");

        assertDoesNotThrow(() -> service.notifyOrderCreated(new OrderCreatedEvent(42L, "Ana")));
    }
}
