package com.technokratos.agona.service;

import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import com.openhtmltopdf.svgsupport.BatikSVGDrawer;
import com.technokratos.agona.config.KafkaTopicsProperties;
import com.technokratos.agona.dtos.events.BookingConfirmedEvent;
import com.technokratos.agona.dtos.events.FlightInfo;
import com.technokratos.agona.dtos.events.PassengerSeat;
import com.technokratos.agona.exception.MinioUploadException;
import com.technokratos.agona.kafka.OutboxWriter;
import com.technokratos.agona.model.Booking;
import com.technokratos.agona.model.Flight;
import com.technokratos.agona.service.model.BoardingPassPassengerModel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class BoardingPassService {

    private final MinioService minioService;
    private final BookingService bookingService;
    private final TemplateEngine templateEngine;
    private final OutboxWriter outboxWriter;
    private final KafkaTopicsProperties topics;

    @Transactional
    public void generate(UUID bookingId) {
        Booking booking = bookingService.getById(bookingId);
        Flight flight = booking.getTickets().get(0).getFlight();
        byte[] pdf = renderPdf(booking);
        String objectName = "boarding-passes/%s.pdf"
                .formatted(bookingId);
        if (minioService.exists(objectName)) {
            return;
        }
        minioService.uploadPdf(pdf, objectName);
        String pdfUrl = minioService.getPresignedUrl(objectName);

        BookingConfirmedEvent event = buildBookingConfirmEvent(bookingId, pdfUrl, booking, flight);

        outboxWriter.write(
                topics.getBookingConfirmed(),
                "booking",
                bookingId.toString(),
                booking.getUserEmail(),
                event
        );

    }

    private byte[] renderPdf(Booking booking) {
        Context ctx = new Context();
        ctx.setVariable("bookingId", booking.getId().toString());
        ctx.setVariable("generatedAt", formatNow());
        ctx.setVariable("passengers", buildPassengerModels(booking));

        String html = templateEngine.process("boarding-pass", ctx);

        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            PdfRendererBuilder builder = new PdfRendererBuilder();
            builder.useFont(
                    new File(getClass().getClassLoader().getResource("fonts/DejaVuSans.ttf").toURI()),
                    "DejaVu Sans"
            );
            builder.useSVGDrawer(new BatikSVGDrawer());
            builder.withHtmlContent(html, null);
            builder.toStream(out);
            builder.run();
            return out.toByteArray();
        } catch (Exception e) {
            log.error("PDF rendering failed for booking {}: {}", booking.getId(), e.getMessage(), e);
            throw new MinioUploadException("PDF rendering failed for booking: %s".formatted(booking.getId()), e);
        }
    }

    private List<BoardingPassPassengerModel> buildPassengerModels(Booking booking) {
        return booking.getTickets().stream()
                .map(ticket -> BoardingPassPassengerModel.builder()
                        .firstName(ticket.getFirstName())
                        .lastName(ticket.getLastName())
                        .middleName(ticket.getMiddleName())
                        .passport(ticket.getPassport())
                        .flightNumber(ticket.getFlight().getFlightNumber())
                        .seatNumber(ticket.getFlightSeat() != null ?
                                ticket.getFlightSeat().getAircraftSeat().getSeatNumber() : null)
                        .seatClass(ticket.getFlightSeat() != null ?
                                ticket.getFlightSeat().getAircraftSeat().getSeatClass()
                                        .getDisplayName() : null).departureCode(
                                                ticket.getFlight().getDepartureAirport().getCode())
                        .departureCity(ticket.getFlight().getDepartureAirport().getCity())
                        .departureTime(formatTime(toOffsetDateTime(ticket.getFlight().getDepartureTime(),
                                ticket.getFlight().getDepartureAirport().getTimezone())))
                        .departureDate(formatDate(toOffsetDateTime(ticket.getFlight().getDepartureTime(),
                                ticket.getFlight().getDepartureAirport().getTimezone())))
                        .arrivalCode(ticket.getFlight().getArrivalAirport().getCode())
                        .arrivalCity(ticket.getFlight().getArrivalAirport().getCity())
                        .arrivalTime(formatTime(toOffsetDateTime(ticket.getFlight().getArrivalTime(),
                                ticket.getFlight().getArrivalAirport().getTimezone())))
                        .arrivalDate(formatDate(toOffsetDateTime(ticket.getFlight().getArrivalTime(),
                                ticket.getFlight().getArrivalAirport().getTimezone())))
                        .build())
                .toList();
    }

    private BookingConfirmedEvent buildBookingConfirmEvent(UUID bookingId, String pdfUrl, Booking booking, Flight flight) {
        BookingConfirmedEvent event = BookingConfirmedEvent.builder()
                .messageId(UUID.randomUUID())
                .email(booking.getUserEmail())
                .bookingId(bookingId)
                .boardingPassPdfUrl(pdfUrl)
                .confirmedAt(Instant.now())
                .totalPrice(booking.getTotalPrice())
                .flight(FlightInfo.builder()
                        .flightNumber(flight.getFlightNumber())
                        .departureCity(flight.getDepartureAirport().getCity())
                        .arrivalCity(flight.getArrivalAirport().getCity())
                        .departureTime(toOffsetDateTime(flight.getDepartureTime(), flight.getDepartureAirport().getTimezone()))
                        .arrivalTime(toOffsetDateTime(flight.getArrivalTime(), flight.getArrivalAirport().getTimezone()))
                        .build())
                .passengers(booking.getTickets().stream()
                .map(ticket -> PassengerSeat.builder()
                        .firstName(ticket.getFirstName())
                        .lastName(ticket.getLastName())
                        .middleName(ticket.getMiddleName())
                        .seatNumber(ticket.getFlightSeat() != null
                                ? ticket.getFlightSeat().getAircraftSeat().getSeatNumber()
                                : null)
                        .build())
                .toList())
                .build();
        return event;
    }

    private OffsetDateTime toOffsetDateTime(Instant instant, String timezone) {
        return instant.atZone(ZoneId.of(timezone)).toOffsetDateTime();
    }

    private String formatTime(OffsetDateTime dt) {
        return dt.format(DateTimeFormatter.ofPattern("HH:mm"));
    }

    private String formatDate(OffsetDateTime dt) {
        return dt.format(DateTimeFormatter.ofPattern("dd MMM yyyy", new Locale("ru")));
    }

    private String formatNow() {
        return OffsetDateTime.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"));
    }
}
