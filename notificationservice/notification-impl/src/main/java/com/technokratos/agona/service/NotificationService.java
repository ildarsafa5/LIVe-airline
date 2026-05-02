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

    public NotificationService(@Value("${spring.mail.username}") String fromEmail,
                               JavaMailSender mailSender,
                               EmailTemplateService templateService) {
        this.fromEmail = fromEmail;
        this.mailSender = mailSender;
        this.templateService = templateService;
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
        String html = templateService.buildFlightCancelled(event);
        sendHtmlEmail(event.getEmail(), "Рейс отменён", html);
    }

    public void sendFlightUpdated(FlightRescheduledEvent event) {
        String html = templateService.buildFlightUpdated(event);
        sendHtmlEmail(event.getEmail(), "Время вылета и прилёта изменены", html);
    }

    public void sendBookingConfirmed(BookingConfirmedEvent event) {
        String html = templateService.buildBookingConfirmed(event);
        sendHtmlEmail(event.getEmail(), "Бронь создана", html);
    }

    public void sendBookingCancelled(BookingCancelledEvent event) {
        String html = templateService.buildBookingCancelled(event);
        sendHtmlEmail(event.getEmail(), "Бронь отменена", html);
    }

    public void sendFlightReminder(FlightReminderEvent event) {
        String html = templateService.buildFlightReminder(event);
        sendHtmlEmail(event.getEmail(), "Напоминание о вылете", html);
    }
}