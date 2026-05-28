package com.technokratos.agona.service;

import com.technokratos.agona.dtos.events.BookingConfirmedEvent;
import com.technokratos.agona.model.InboxEvent;
import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.javamail.JavaMailSender;

import java.util.Properties;
import java.util.UUID;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private JavaMailSender mailSender;
    @Mock
    private EmailTemplateService templateService;
    @Mock
    private InboxEventService inboxEventService;

    private NotificationService notificationService;

    @BeforeEach
    void setUp() {
        notificationService = new NotificationService("noreply@test.local", mailSender, templateService, inboxEventService);
    }

    @Test
    void sendBookingConfirmedSendsEmailAndStoresInboxEventForNewMessage() {
        UUID messageId = UUID.randomUUID();
        BookingConfirmedEvent event = BookingConfirmedEvent.builder()
                .messageId(messageId)
                .email("client@test.local")
                .build();
        when(inboxEventService.findByMessageId(messageId)).thenReturn(null);
        when(templateService.buildBookingConfirmed(event)).thenReturn("<html>confirmed</html>");
        when(mailSender.createMimeMessage()).thenReturn(new MimeMessage(Session.getInstance(new Properties())));

        notificationService.sendBookingConfirmed(event);

        verify(mailSender).send(any(MimeMessage.class));
        verify(inboxEventService).save(messageId);
    }

    @Test
    void sendBookingConfirmedIsIdempotentForKnownMessage() {
        UUID messageId = UUID.randomUUID();
        BookingConfirmedEvent event = BookingConfirmedEvent.builder()
                .messageId(messageId)
                .email("client@test.local")
                .build();
        when(inboxEventService.findByMessageId(messageId)).thenReturn(new InboxEvent());

        notificationService.sendBookingConfirmed(event);

        verifyNoInteractions(templateService, mailSender);
        verify(inboxEventService, never()).save(any());
    }
}
