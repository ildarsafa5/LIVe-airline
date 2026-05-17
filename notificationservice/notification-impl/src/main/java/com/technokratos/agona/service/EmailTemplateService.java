package com.technokratos.agona.service;

import com.technokratos.agona.dtos.events.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Service
public class EmailTemplateService {

    private final SpringTemplateEngine templateEngine;
    private final String bookingUrlBase;

    public EmailTemplateService(SpringTemplateEngine templateEngine,
                                @Value("${booking.url}") String bookingUrlBase) {
        this.templateEngine = templateEngine;
        this.bookingUrlBase = bookingUrlBase;
    }

    private String getBookingUrl(UUID bookingId) {
        return bookingUrlBase + "/" + bookingId;
    }

    public String buildFlightCancelled(FlightCancelledEvent event) {
        Context context = new Context();
        context.setVariable("flightNumber", event.getFlight().getFlightNumber());
        context.setVariable("bookingUrl", getBookingUrl(event.getBookingId()));
        return templateEngine.process("email/flight-cancelled", context);
    }

    public String buildFlightUpdated(FlightRescheduledEvent event) {
        Context context = new Context();
        context.setVariable("flightNumber", event.getFlightNumber());
        context.setVariable("oldDepartureTime", event.getOldDepartureTime()
                .format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")));
        context.setVariable("oldArrivalTime", event.getOldArrivalTime()
                .format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")));
        context.setVariable("newDepartureTime", event.getNewDepartureTime()
                .format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")));
        context.setVariable("newArrivalTime", event.getNewArrivalTime()
                .format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")));
        context.setVariable("bookingUrl", getBookingUrl(event.getBookingId()));
        return templateEngine.process("email/flight-updated", context);
    }

    public String buildBookingConfirmed(BookingConfirmedEvent event) {
        Context context = new Context();
        context.setVariable("flightNumber", event.getFlight().getFlightNumber());
        context.setVariable("departureTime", event.getFlight().getDepartureTime()
                .format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")));
        context.setVariable("departureCity", event.getFlight().getDepartureCity());
        context.setVariable("arrivalTime", event.getFlight().getArrivalTime()
                .format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")));
        context.setVariable("arrivalCity", event.getFlight().getArrivalCity());
        context.setVariable("passengers", event.getPassengers());
        context.setVariable("totalPrice", event.getTotalPrice());
        context.setVariable("boardingPassUrl", event.getBoardingPassPdfUrl());
        context.setVariable("bookingUrl", getBookingUrl(event.getBookingId()));
        return templateEngine.process("email/booking-confirmed", context);
    }

    public String buildBookingCancelled(BookingCancelledEvent event) {
        Context context = new Context();
        context.setVariable("flightNumber", event.getFlight().getFlightNumber());
        context.setVariable("bookingUrl", getBookingUrl(event.getBookingId()));
        return templateEngine.process("email/booking-cancelled", context);
    }

    public String buildFlightReminder(FlightReminderEvent event) {
        Context context = new Context();
        context.setVariable("flightNumber", event.getFlight().getFlightNumber());
        context.setVariable("departureTime", event.getFlight().getDepartureTime()
                .format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")));
        context.setVariable("departureCity", event.getFlight().getDepartureCity());
        context.setVariable("arrivalTime", event.getFlight().getArrivalTime()
                .format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")));
        context.setVariable("arrivalCity", event.getFlight().getArrivalCity());
        context.setVariable("passengers", event.getPassengers());
        context.setVariable("bookingUrl", getBookingUrl(event.getBookingId()));
        return templateEngine.process("email/flight-reminder", context);
    }
}