package com.technokratos.agona.service;

import com.technokratos.agona.dtos.request.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;

@Service
public class NotificationService {

    private final JavaMailSender mailSender;
    private final String email;


    public NotificationService(@Value("${spring.mail.username}") String email,JavaMailSender mailSender) {
        this.mailSender = mailSender;
        this.email = email;
    }

    public void sendFlightCancelled(FlightCancelledMessageRequest flightCancelledMessageRequest) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(email);
        message.setTo(flightCancelledMessageRequest.getEmail());
        message.setSubject("Рейс отменён");
        message.setText(String.format("Рейс %s отменён",flightCancelledMessageRequest.getFlightNumber()));
        mailSender.send(message);
    }

    public void sendFlightUpdated(FlightUpdatedMessageRequest flightUpdatedMessageRequest) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(email);
        message.setTo(flightUpdatedMessageRequest.getEmail());
        message.setSubject("Время вылета и прилёта изменены");
        StringBuilder text = new StringBuilder();
        text.append(String.format("Рейс %s изменён\n",flightUpdatedMessageRequest.getFlightNumber()));
        text.append(String.format("Новое время вылета: %s\n",flightUpdatedMessageRequest.getDepartureDate().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"))));
        text.append(String.format("Новое время прилёта: %s\n",flightUpdatedMessageRequest.getArrivalDate().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"))));
        message.setText(text.toString());
        mailSender.send(message);
    }

    public void sendBookingCreated(BookingCreatedMessageRequest bookingCreatedMessageRequest) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(email);
        message.setTo(bookingCreatedMessageRequest.getEmail());
        message.setSubject("Покупка успешно выполнена");
        StringBuilder text = new StringBuilder();
        text.append(String.format("Покупатель: %s %s %s\n",bookingCreatedMessageRequest.getFirstName(),bookingCreatedMessageRequest.getLastName(),bookingCreatedMessageRequest.getFlightNumber()));
        text.append(String.format("Количество билетов: %s",bookingCreatedMessageRequest.getNumberOfTickets()));
        text.append(String.format("Стоимость: %s\n",bookingCreatedMessageRequest.getPrice()));
        text.append(String.format("Рейс: %s\n",bookingCreatedMessageRequest.getFlightNumber()));
        text.append(String.format("Новое время вылета: %s\n",bookingCreatedMessageRequest.getDepartureDate().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"))));
        text.append(String.format("Новое время прилёта: %s\n",bookingCreatedMessageRequest.getArrivalDate().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"))));
        message.setText(text.toString());
        mailSender.send(message);
    }

    public void sendFlightReminder(FlightReminderMessageRequest flightReminderMessageRequest) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(email);
        message.setTo(flightReminderMessageRequest.getEmail());
        message.setSubject("Напоминание");
        StringBuilder text = new StringBuilder();
        text.append("Напоминаем, что скоро у вас вылет.\n");
        text.append(String.format("Рейс %s \n", flightReminderMessageRequest.getFlightNumber()));
        text.append(String.format("Время вылета: %s\n",flightReminderMessageRequest.getDepartureDate().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"))));
        text.append(String.format("Аэропорт: %s,%s",flightReminderMessageRequest.getCity(),flightReminderMessageRequest.getAirportCode()));
        message.setText(text.toString());
        mailSender.send(message);
    }

}
