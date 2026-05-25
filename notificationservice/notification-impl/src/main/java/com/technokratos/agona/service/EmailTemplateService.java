package com.technokratos.agona.service;

import com.technokratos.agona.dtos.events.*;
import com.technokratos.agona.enums.CarClass;
import com.technokratos.agona.enums.TransferDirection;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

import static com.technokratos.agona.enums.CarClass.BUSINESS;

@Service
public class EmailTemplateService {

    private final SpringTemplateEngine templateEngine;
    private final String bookingUrlBase;
    private final String transferUrlBase;

    public EmailTemplateService(SpringTemplateEngine templateEngine,
                                @Value("${transfer.url}") String transferUrlBase,
                                @Value("${booking.url}") String bookingUrlBase) {
        this.templateEngine = templateEngine;
        this.bookingUrlBase = bookingUrlBase;
        this.transferUrlBase = transferUrlBase;
    }

    private static final DateTimeFormatter DT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private String getBookingUrl(UUID bookingId) {
        return String.format("%s/%s",bookingUrlBase,bookingId);
    }

    private String getTransferUrl(UUID transferId) {return String.format("%s/%s",transferUrlBase,transferId);}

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

    public String buildTransferConfirmed(TransferConfirmedEvent event) {
        Context context = new Context();

        context.setVariable("transferId", shortId(event.getTransferId()));
        context.setVariable("bookingIdShort", shortId(event.getBookingId()));
        context.setVariable("direction", getDirectionText(event.getDirection()));
        context.setVariable("address", event.getAddress());
        context.setVariable("city", event.getCity());
        context.setVariable("airportCode", event.getAirportCode());
        context.setVariable("scheduledAt", event.getScheduledAt() != null
                ? event.getScheduledAt().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"))
                : "");
        context.setVariable("carClass", getCarClassText(event.getCarClass()));
        context.setVariable("price", event.getPrice() != null
                ? String.format("%.2f ₽", event.getPrice())
                : "");

        context.setVariable("cabbieFullName", String.format("%s %s",
                event.getCabbieFirstName() != null ? event.getCabbieFirstName() : "",
                event.getCabbieLastName() != null ? event.getCabbieLastName() : ""));
        context.setVariable("cabbiePhone", event.getCabbiePhone());
        context.setVariable("carModel", event.getCarModel());
        context.setVariable("plateNumber", event.getPlateNumber());
        context.setVariable("bookingUrl", getBookingUrl(event.getBookingId()));
        context.setVariable("transferUrl", getTransferUrl(event.getTransferId()));

        return templateEngine.process("email/transfer-confirmed", context);
    }

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    public String buildTransferRescheduled(TransferRescheduledEvent event) {
        Context context = new Context();

        context.setVariable("transferId", shortId(event.getTransferId()));
        context.setVariable("bookingIdShort", shortId(event.getBookingId()));
        context.setVariable("city", event.getCity());
        context.setVariable("airportCode", event.getAirportCode());

        context.setVariable("oldScheduledAt", event.getOldScheduledAt() != null
                ? event.getOldScheduledAt().format(TIME_FORMATTER)
                : "");
        context.setVariable("newScheduledAt", event.getNewScheduledAt() != null
                ? event.getNewScheduledAt().format(TIME_FORMATTER)
                : "");

        context.setVariable("cabbieFullName", String.format("%s %s",
                event.getCabbieFirstName() != null ? event.getCabbieFirstName() : "",
                event.getCabbieLastName() != null ? event.getCabbieLastName() : ""));
        context.setVariable("cabbiePhone", event.getCabbiePhone());
        context.setVariable("bookingUrl", getBookingUrl(event.getBookingId()));
        context.setVariable("transferUrl", getTransferUrl(event.getTransferId()));

        return templateEngine.process("email/transfer-rescheduled", context);
    }

    public String buildTransferCancelled(TransferCancelledEvent event) {
        Context context = new Context();

        context.setVariable("transferIdShort", shortId(event.getTransferId()));
        context.setVariable("bookingIdShort", shortId(event.getBookingId()));
        context.setVariable("transferUrl", getTransferUrl(event.getTransferId()));
        context.setVariable("bookingUrl", getBookingUrl(event.getBookingId()));

        return templateEngine.process("email/transfer-cancelled", context);
    }

    private String getDirectionText(TransferDirection direction) {
        if (direction == null) return "";
        switch (direction) {
            case TO_AIRPORT: return "в аэропорт";
            case FROM_AIRPORT: return "из аэропорта";
            default: return "";
        }
    }

    private String getCarClassText(CarClass carClass) {
        if (carClass == null) return "";
        switch (carClass) {
            case ECONOMY: return "Эконом";
            case COMFORT: return "Комфорт";
            case BUSINESS: return "Бизнес";
            default: return carClass.name();
        }
    }
}