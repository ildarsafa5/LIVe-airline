package com.technokratos.agona.consumer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.technokratos.agona.dtos.request.BookingCreatedMessageRequest;
import com.technokratos.agona.dtos.request.FlightCancelledMessageRequest;
import com.technokratos.agona.dtos.request.FlightReminderMessageRequest;
import com.technokratos.agona.dtos.request.FlightUpdatedMessageRequest;
import com.technokratos.agona.service.NotificationService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

@Component
public class NotificationConsumer {

    private final NotificationService notificationService;
    private final ObjectMapper objectMapper;

    public NotificationConsumer(NotificationService notificationService, ObjectMapper objectMapper) {
        this.notificationService = notificationService;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "flight-cancelled",groupId = "notification-service-group")
    public void consumeFlightCancelling(String message, Acknowledgment ack) throws JsonProcessingException {
        FlightCancelledMessageRequest flightCancelledMessageRequest = objectMapper.readValue(message, FlightCancelledMessageRequest.class);
        notificationService.sendFlightCancelled(flightCancelledMessageRequest);
        ack.acknowledge();
    }

    @KafkaListener(topics = "flight-updated",groupId = "notification-service-group")
    public void consumeFlightUpdated(String message, Acknowledgment ack) throws JsonProcessingException {
        FlightUpdatedMessageRequest flightUpdatedMessageRequest = objectMapper.readValue(message,FlightUpdatedMessageRequest.class);
        notificationService.sendFlightUpdated(flightUpdatedMessageRequest);
        ack.acknowledge();
    }

    @KafkaListener(topics = "booking-created",groupId = "notification-service-group")
    public void consumeBookingCreated(String message, Acknowledgment ack) throws JsonProcessingException {
        BookingCreatedMessageRequest bookingCreatedMessageRequest = objectMapper.readValue(message,BookingCreatedMessageRequest.class);
        notificationService.sendBookingCreated(bookingCreatedMessageRequest);
        ack.acknowledge();
    }

    @KafkaListener(topics = "flight-reminder", groupId = "notification-service-group")
    public void consumeFlightReminder(String message, Acknowledgment ack) throws JsonProcessingException {
        FlightReminderMessageRequest flightReminderMessageRequest = objectMapper.readValue(message,FlightReminderMessageRequest.class);
        notificationService.sendFlightReminder(flightReminderMessageRequest);
        ack.acknowledge();
    }
}
