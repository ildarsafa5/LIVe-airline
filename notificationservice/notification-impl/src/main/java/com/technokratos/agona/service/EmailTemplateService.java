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

    private static final DateTimeFormatter DT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private String getBookingUrl(UUID bookingId) {
        return String.format("%s/%s",bookingUrlBase,bookingId);
    }

    private String shortId(UUID id) {
        return id == null ? "" : id.toString().substring(0, 8);
    }

    public String buildFlightCancelled(FlightCancelledEvent event) {
        Context context = new Context();
        FlightInfo f = event.getFlight();
        context.setVariable("flightNumber", f.getFlightNumber());
        context.setVariable("departureCode", f.getDepartureAirportCode());
        context.setVariable("departureCity", f.getDepartureCity());
        context.setVariable("departureTime", f.getDepartureTime() != null ? f.getDepartureTime().format(DT) : "");
        context.setVariable("arrivalCode", f.getArrivalAirportCode());
        context.setVariable("arrivalCity", f.getArrivalCity());
        context.setVariable("arrivalTime", f.getArrivalTime() != null ? f.getArrivalTime().format(DT) : "");
        context.setVariable("bookingIdShort", shortId(event.getBookingId()));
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
        context.setVariable("bookingIdShort", shortId(event.getBookingId()));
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
        context.setVariable("bookingIdShort", shortId(event.getBookingId()));
        context.setVariable("bookingUrl", getBookingUrl(event.getBookingId()));
        return templateEngine.process("email/booking-confirmed", context);
    }

    public String buildBookingCancelled(BookingCancelledEvent event) {
        Context context = new Context();
        context.setVariable("flightNumber", event.getFlight().getFlightNumber());
        context.setVariable("departureCity", event.getFlight().getDepartureCity());
        context.setVariable("arrivalCity", event.getFlight().getArrivalCity());
        context.setVariable("bookingIdShort", shortId(event.getBookingId()));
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
        context.setVariable("bookingIdShort", shortId(event.getBookingId()));
        context.setVariable("bookingUrl", getBookingUrl(event.getBookingId()));
        return templateEngine.process("email/flight-reminder", context);
    }
}