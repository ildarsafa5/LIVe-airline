package com.technokratos.agona.service;

import com.technokratos.agona.dtos.events.*;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.javamail.JavaMailSender;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationServiceExtendedTest {

    @Mock private JavaMailSender mailSender;
    @Mock private EmailTemplateService templateService;
    @Mock private InboxEventService inboxEventService;
    @Mock private MimeMessage mimeMessage;

    private NotificationService service;

    @BeforeEach
    void setUp() {
        service = new NotificationService("noreply@x.ru", mailSender, templateService, inboxEventService);
        lenient().when(mailSender.createMimeMessage()).thenReturn(mimeMessage);
    }

    @Test
    void sendFlightCancelledSavesInboxAndSends() {
        UUID msgId = UUID.randomUUID();
        FlightCancelledEvent event = FlightCancelledEvent.builder()
                .messageId(msgId).email("u@x.ru").build();
        when(inboxEventService.findByMessageId(msgId)).thenReturn(null);
        when(templateService.buildFlightCancelled(event)).thenReturn("<html/>");

        service.sendFlightCancelled(event);

        verify(mailSender).send(mimeMessage);
        verify(inboxEventService).save(msgId);
    }

    @Test
    void sendFlightCancelledSkipsWhenAlreadyProcessed() {
        UUID msgId = UUID.randomUUID();
        FlightCancelledEvent event = FlightCancelledEvent.builder()
                .messageId(msgId).email("u@x.ru").build();
        when(inboxEventService.findByMessageId(msgId)).thenReturn(new com.technokratos.agona.model.InboxEvent());

        service.sendFlightCancelled(event);

        verify(mailSender, never()).send(any(MimeMessage.class));
        verify(inboxEventService, never()).save(any());
    }

    @Test
    void sendFlightUpdatedSends() {
        UUID msgId = UUID.randomUUID();
        FlightRescheduledEvent event = FlightRescheduledEvent.builder()
                .messageId(msgId).email("u@x.ru").build();
        when(inboxEventService.findByMessageId(msgId)).thenReturn(null);
        when(templateService.buildFlightUpdated(event)).thenReturn("<html/>");

        service.sendFlightUpdated(event);

        verify(mailSender).send(mimeMessage);
        verify(inboxEventService).save(msgId);
    }

    @Test
    void sendBookingConfirmedSends() {
        UUID msgId = UUID.randomUUID();
        BookingConfirmedEvent event = BookingConfirmedEvent.builder()
                .messageId(msgId).email("u@x.ru").build();
        when(inboxEventService.findByMessageId(msgId)).thenReturn(null);
        when(templateService.buildBookingConfirmed(event)).thenReturn("<html/>");

        service.sendBookingConfirmed(event);

        verify(mailSender).send(mimeMessage);
        verify(inboxEventService).save(msgId);
    }

    @Test
    void sendBookingCancelledSends() {
        UUID msgId = UUID.randomUUID();
        BookingCancelledEvent event = BookingCancelledEvent.builder()
                .messageId(msgId).email("u@x.ru").build();
        when(inboxEventService.findByMessageId(msgId)).thenReturn(null);
        when(templateService.buildBookingCancelled(event)).thenReturn("<html/>");

        service.sendBookingCancelled(event);

        verify(mailSender).send(mimeMessage);
        verify(inboxEventService).save(msgId);
    }

    @Test
    void sendFlightReminderSends() {
        UUID msgId = UUID.randomUUID();
        FlightReminderEvent event = FlightReminderEvent.builder()
                .messageId(msgId).email("u@x.ru").build();
        when(inboxEventService.findByMessageId(msgId)).thenReturn(null);
        when(templateService.buildFlightReminder(event)).thenReturn("<html/>");

        service.sendFlightReminder(event);

        verify(mailSender).send(mimeMessage);
        verify(inboxEventService).save(msgId);
    }

    @Test
    void sendTransferCancelledSends() {
        UUID msgId = UUID.randomUUID();
        TransferCancelledEvent event = TransferCancelledEvent.builder()
                .messageId(msgId).email("u@x.ru").build();
        when(inboxEventService.findByMessageId(msgId)).thenReturn(null);
        when(templateService.buildTransferCancelled(event)).thenReturn("<html/>");

        service.sendTransferCancelled(event);

        verify(mailSender).send(mimeMessage);
        verify(inboxEventService).save(msgId);
    }

    @Test
    void sendTransferConfirmedSends() {
        UUID msgId = UUID.randomUUID();
        TransferConfirmedEvent event = TransferConfirmedEvent.builder()
                .messageId(msgId).email("u@x.ru").build();
        when(inboxEventService.findByMessageId(msgId)).thenReturn(null);
        when(templateService.buildTransferConfirmed(event)).thenReturn("<html/>");

        service.sendTransferConfirmed(event);

        verify(mailSender).send(mimeMessage);
        verify(inboxEventService).save(msgId);
    }

    @Test
    void sendTransferRescheduledSends() {
        UUID msgId = UUID.randomUUID();
        TransferRescheduledEvent event = TransferRescheduledEvent.builder()
                .messageId(msgId).email("u@x.ru").build();
        when(inboxEventService.findByMessageId(msgId)).thenReturn(null);
        when(templateService.buildTransferRescheduled(event)).thenReturn("<html/>");

        service.sendTransferRescheduled(event);

        verify(mailSender).send(mimeMessage);
        verify(inboxEventService).save(msgId);
    }

    @Test
    void allSendersSkipDuplicatesByInboxId() {
        UUID msgId = UUID.randomUUID();
        when(inboxEventService.findByMessageId(msgId)).thenReturn(new com.technokratos.agona.model.InboxEvent());

        service.sendFlightUpdated(FlightRescheduledEvent.builder().messageId(msgId).email("u@x.ru").build());
        service.sendBookingConfirmed(BookingConfirmedEvent.builder().messageId(msgId).email("u@x.ru").build());
        service.sendBookingCancelled(BookingCancelledEvent.builder().messageId(msgId).email("u@x.ru").build());
        service.sendTransferCancelled(TransferCancelledEvent.builder().messageId(msgId).email("u@x.ru").build());
        service.sendTransferConfirmed(TransferConfirmedEvent.builder().messageId(msgId).email("u@x.ru").build());
        service.sendTransferRescheduled(TransferRescheduledEvent.builder().messageId(msgId).email("u@x.ru").build());
        service.sendFlightReminder(FlightReminderEvent.builder().messageId(msgId).email("u@x.ru").build());

        verify(mailSender, never()).send(any(MimeMessage.class));
        verify(inboxEventService, never()).save(any());
    }
}
