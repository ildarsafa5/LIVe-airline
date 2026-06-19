package com.technokratos.agona.service;

import com.technokratos.agona.dtos.events.*;
import com.technokratos.agona.enums.CarClass;
import com.technokratos.agona.enums.TransferDirection;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class EmailTemplateServiceTest {

    private static EmailTemplateService service;

    @BeforeAll
    static void setUp() {
        ClassLoaderTemplateResolver resolver = new ClassLoaderTemplateResolver();
        resolver.setPrefix("templates/");
        resolver.setSuffix(".html");
        resolver.setTemplateMode("HTML");
        resolver.setCharacterEncoding("UTF-8");
        SpringTemplateEngine engine = new SpringTemplateEngine();
        engine.setTemplateResolver(resolver);
        service = new EmailTemplateService(engine,
                "https://app.example.com/transfer",
                "https://app.example.com/booking");
    }

    private FlightInfo flight() {
        return FlightInfo.builder()
                .flightNumber("LA-101")
                .departureAirportCode("KZN").departureCity("Казань")
                .arrivalAirportCode("SVO").arrivalCity("Москва")
                .departureTime(OffsetDateTime.of(2026, 7, 1, 10, 0, 0, 0, ZoneOffset.ofHours(3)))
                .arrivalTime(OffsetDateTime.of(2026, 7, 1, 12, 0, 0, 0, ZoneOffset.ofHours(3)))
                .build();
    }

    @Test
    void buildFlightCancelled_containsFlightNumberAndBookingUrl() {
        UUID bookingId = UUID.randomUUID();
        FlightCancelledEvent event = FlightCancelledEvent.builder()
                .bookingId(bookingId).flight(flight()).cancelledAt(Instant.now()).build();

        String html = service.buildFlightCancelled(event);
        assertThat(html).contains("LA-101").contains("KZN").contains("SVO")
                .contains("https://app.example.com/booking/" + bookingId);
    }

    @Test
    void buildFlightUpdated_showsOldAndNewTimes() {
        UUID bookingId = UUID.randomUUID();
        FlightRescheduledEvent event = FlightRescheduledEvent.builder()
                .bookingId(bookingId)
                .flightNumber("LA-202")
                .departureCity("Казань").arrivalCity("Москва")
                .oldDepartureTime(OffsetDateTime.of(2026, 7, 1, 10, 0, 0, 0, ZoneOffset.UTC))
                .newDepartureTime(OffsetDateTime.of(2026, 7, 1, 14, 0, 0, 0, ZoneOffset.UTC))
                .oldArrivalTime(OffsetDateTime.of(2026, 7, 1, 12, 0, 0, 0, ZoneOffset.UTC))
                .newArrivalTime(OffsetDateTime.of(2026, 7, 1, 16, 0, 0, 0, ZoneOffset.UTC))
                .build();

        String html = service.buildFlightUpdated(event);
        assertThat(html).contains("LA-202").contains("01.07.2026 10:00").contains("01.07.2026 14:00");
    }

    @Test
    void buildBookingConfirmed_includesBoardingPassUrl() {
        UUID bookingId = UUID.randomUUID();
        BookingConfirmedEvent event = BookingConfirmedEvent.builder()
                .bookingId(bookingId).flight(flight())
                .passengers(List.of())
                .totalPrice(new BigDecimal("1000.00"))
                .boardingPassPdfUrl("https://minio/boarding/" + bookingId + ".pdf")
                .build();

        String html = service.buildBookingConfirmed(event);
        assertThat(html).contains("LA-101").contains("minio/boarding/");
    }

    @Test
    void buildBookingCancelled_referencesBookingShortId() {
        UUID bookingId = UUID.fromString("00000000-0000-0000-0000-aabbccddeeff");
        BookingCancelledEvent event = BookingCancelledEvent.builder()
                .bookingId(bookingId).flight(flight()).build();

        String html = service.buildBookingCancelled(event);
        assertThat(html).contains("00000000").contains("LA-101");
    }

    @Test
    void buildFlightReminder_rendersDepartureInfo() {
        FlightReminderEvent event = FlightReminderEvent.builder()
                .bookingId(UUID.randomUUID())
                .flight(flight())
                .passengers(List.of())
                .build();
        String html = service.buildFlightReminder(event);
        assertThat(html).contains("LA-101").contains("Казань");
    }

    @Test
    void buildTransferConfirmed_renderersAllVariants() {
        TransferConfirmedEvent event = TransferConfirmedEvent.builder()
                .transferId(UUID.randomUUID()).bookingId(UUID.randomUUID())
                .direction(TransferDirection.TO_AIRPORT)
                .address("Ул. Баумана, 1").city("Казань").airportCode("KZN")
                .scheduledAt(OffsetDateTime.of(2026, 7, 1, 9, 0, 0, 0, ZoneOffset.ofHours(3)))
                .carClass(CarClass.COMFORT)
                .price(new BigDecimal("500.00"))
                .cabbieFirstName("Иван").cabbieLastName("Иванов").cabbiePhone("+79991234567")
                .carModel("Kia Rio").plateNumber("A123BC777")
                .build();

        String html = service.buildTransferConfirmed(event);
        assertThat(html).contains("в аэропорт").contains("Комфорт")
                .contains("Kia Rio").contains("A123BC777").contains("500,00");
    }

    @Test
    void buildTransferConfirmed_handlesNullsAndFromAirportBusiness() {
        TransferConfirmedEvent event = TransferConfirmedEvent.builder()
                .transferId(UUID.randomUUID()).bookingId(UUID.randomUUID())
                .direction(TransferDirection.FROM_AIRPORT)
                .address("Aэропорт").city("Москва").airportCode("SVO")
                .carClass(CarClass.BUSINESS)
                .build();

        String html = service.buildTransferConfirmed(event);
        assertThat(html).contains("из аэропорта").contains("Бизнес");
    }

    @Test
    void buildTransferRescheduled_rendersOldAndNew() {
        TransferRescheduledEvent event = TransferRescheduledEvent.builder()
                .transferId(UUID.randomUUID()).bookingId(UUID.randomUUID())
                .city("Казань").airportCode("KZN")
                .oldScheduledAt(OffsetDateTime.of(2026, 7, 1, 9, 0, 0, 0, ZoneOffset.UTC))
                .newScheduledAt(OffsetDateTime.of(2026, 7, 1, 11, 0, 0, 0, ZoneOffset.UTC))
                .cabbieFirstName("Иван").cabbieLastName("Иванов").cabbiePhone("+79991234567")
                .build();
        String html = service.buildTransferRescheduled(event);
        assertThat(html).contains("01.07.2026 09:00").contains("01.07.2026 11:00").contains("Иван");
    }

    @Test
    void buildTransferCancelled_includesUrls() {
        UUID transferId = UUID.fromString("11111111-2222-3333-4444-555566667777");
        UUID bookingId = UUID.fromString("aaaaaaaa-bbbb-cccc-dddd-eeeeffff0000");
        TransferCancelledEvent event = TransferCancelledEvent.builder()
                .transferId(transferId).bookingId(bookingId).build();
        String html = service.buildTransferCancelled(event);
        assertThat(html).contains("11111111").contains("aaaaaaaa")
                .contains("https://app.example.com/transfer/" + transferId);
    }
}
