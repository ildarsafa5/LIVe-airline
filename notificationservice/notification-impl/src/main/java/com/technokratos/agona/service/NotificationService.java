package com.technokratos.agona.service;

import com.technokratos.agona.dtos.events.*;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;


@Service
public class NotificationService {

    private final JavaMailSender mailSender;
    private final EmailTemplateService templateService;
    private final String fromEmail;
    private final InboxEventService inboxEventService;

    public NotificationService(@Value("${spring.mail.username}") String fromEmail,
                               JavaMailSender mailSender,
                               EmailTemplateService templateService,
                               InboxEventService inboxEventService) {
        this.fromEmail = fromEmail;
        this.mailSender = mailSender;
        this.templateService = templateService;
        this.inboxEventService = inboxEventService;
    }


    private void sendHtmlEmail(String to, String subject, String htmlContent) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlContent, true);
            mailSender.send(message);
        } catch (MessagingException e) {
            throw new RuntimeException("Failed to send email to " + to, e);
        }
    }

    public void sendFlightCancelled(FlightCancelledEvent event) {
        if (inboxEventService.findByMessageId(event.getMessageId())==null) {
            String html = templateService.buildFlightCancelled(event);
            sendHtmlEmail(event.getEmail(), "Рейс отменён", html);
            inboxEventService.save(event.getMessageId());
        }
    }

    public void sendFlightUpdated(FlightRescheduledEvent event) {
        if (inboxEventService.findByMessageId(event.getMessageId())==null) {
            String html = templateService.buildFlightUpdated(event);
            sendHtmlEmail(event.getEmail(), "Время вылета и прилёта изменены", html);
            inboxEventService.save(event.getMessageId());
        }
    }

    public void sendBookingConfirmed(BookingConfirmedEvent event) {
        if (inboxEventService.findByMessageId(event.getMessageId())==null) {
            String html = templateService.buildBookingConfirmed(event);
            sendHtmlEmail(event.getEmail(), "Бронь создана", html);
            inboxEventService.save(event.getMessageId());
        }
    }

    public void sendBookingCancelled(BookingCancelledEvent event) {
        if (inboxEventService.findByMessageId(event.getMessageId())==null) {
            String html = templateService.buildBookingCancelled(event);
            sendHtmlEmail(event.getEmail(), "Бронь отменена", html);
            inboxEventService.save(event.getMessageId());
        }
    }

    public void sendFlightReminder(FlightReminderEvent event) {
        if (inboxEventService.findByMessageId(event.getMessageId())==null) {
            String html = templateService.buildFlightReminder(event);
            sendHtmlEmail(event.getEmail(), "Напоминание о вылете", html);
            inboxEventService.save(event.getMessageId());
        }
    }

    public void sendTransferCancelled(TransferCancelledEvent event) {
        if (inboxEventService.findByMessageId(event.getMessageId())==null) {
            String html = templateService.buildTransferCancelled(event);
            sendHtmlEmail(event.getEmail(),"Трансфер отменён", html);
            inboxEventService.save(event.getMessageId());
        }
    }

    public void sendTransferConfirmed(TransferConfirmedEvent event) {
        if (inboxEventService.findByMessageId(event.getMessageId())==null) {
            String html = templateService.buildTransferConfirmed(event);
            sendHtmlEmail(event.getEmail(),"Трансфер создан", html);
            inboxEventService.save(event.getMessageId());
        }
    }

    public void sendTransferRescheduled(TransferRescheduledEvent event) {
        if (inboxEventService.findByMessageId(event.getMessageId())==null) {
            String html = templateService.buildTransferRescheduled(event);
            sendHtmlEmail(event.getEmail(),"Трансфер изменён",html);
            inboxEventService.save(event.getMessageId());
        }
    }
}