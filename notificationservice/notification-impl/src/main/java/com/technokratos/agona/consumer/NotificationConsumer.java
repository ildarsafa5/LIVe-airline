package com.technokratos.agona.consumer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.technokratos.agona.dtos.events.*;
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

    @KafkaListener(topics = "flight-cancelled")
    public void consumeFlightCancelling(String message, Acknowledgment ack) throws JsonProcessingException {
        FlightCancelledEvent flightCancelledEvent = objectMapper.readValue(message, FlightCancelledEvent.class);
        notificationService.sendFlightCancelled(flightCancelledEvent);
        ack.acknowledge();
    }

    @KafkaListener(topics = "flight-updated")
    public void consumeFlightUpdated(String message, Acknowledgment ack) throws JsonProcessingException {
        FlightRescheduledEvent flightRescheduledEvent = objectMapper.readValue(message,FlightRescheduledEvent.class);
        notificationService.sendFlightUpdated(flightRescheduledEvent);
        ack.acknowledge();
    }

    @KafkaListener(topics = "booking-cancelled")
    public void consumeBookingCancelled(String message, Acknowledgment ack) throws JsonProcessingException {
        BookingCancelledEvent bookingConfirmedEvent = objectMapper.readValue(message,BookingCancelledEvent.class);
        notificationService.sendBookingCancelled(bookingConfirmedEvent);
        ack.acknowledge();
    }

    @KafkaListener(topics = "booking-confirmed")
    public void consumeBookingCreated(String message, Acknowledgment ack) throws JsonProcessingException {
        BookingConfirmedEvent bookingConfirmedEvent = objectMapper.readValue(message,BookingConfirmedEvent.class);
        notificationService.sendBookingConfirmed(bookingConfirmedEvent);
        ack.acknowledge();
    }

    @KafkaListener(topics = "flight-reminder")
    public void consumeFlightReminder(String message, Acknowledgment ack) throws JsonProcessingException {
        FlightReminderEvent flightReminderEvent = objectMapper.readValue(message,FlightReminderEvent.class);
        notificationService.sendFlightReminder(flightReminderEvent);
        ack.acknowledge();
    }

    @KafkaListener(topics = "transfer-cancelled")
    public void consumeTransferCancelled(String message, Acknowledgment ack) throws JsonProcessingException {
        TransferCancelledEvent transferCancelledEvent = objectMapper.readValue(message,TransferCancelledEvent.class);
        notificationService.sendTransferCancelled(transferCancelledEvent);
        ack.acknowledge();
    }

    @KafkaListener(topics = "transfer-confirmed")
    public void consumeTransferConfirmed(String message, Acknowledgment ack) throws JsonProcessingException {
        TransferConfirmedEvent transferConfirmedEvent = objectMapper.readValue(message,TransferConfirmedEvent.class);
        notificationService.sendTransferConfirmed(transferConfirmedEvent);
        ack.acknowledge();
    }

    @KafkaListener(topics = "transfer-rescheduled")
    public void consumeTransferRescheduled(String message, Acknowledgment ack) throws JsonProcessingException {
        TransferRescheduledEvent transferRescheduledEvent = objectMapper.readValue(message,TransferRescheduledEvent.class);
        notificationService.sendTransferRescheduled(transferRescheduledEvent);
        ack.acknowledge();
    }

}
