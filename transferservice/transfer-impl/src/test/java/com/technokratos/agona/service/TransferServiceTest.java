package com.technokratos.agona.service;

import com.technokratos.agona.client.FlightClient;
import com.technokratos.agona.config.KafkaTopicsProperties;
import com.technokratos.agona.config.TransferCoefficientsProperties;
import com.technokratos.agona.config.TransferTimingsProperties;
import com.technokratos.agona.dtos.events.PaymentSucceededEvent;
import com.technokratos.agona.dtos.request.TransferCreateRequest;
import com.technokratos.agona.dtos.response.BookingResponse;
import com.technokratos.agona.dtos.response.FlightResponse;
import com.technokratos.agona.dtos.response.TicketResponse;
import com.technokratos.agona.enums.*;
import com.technokratos.agona.exception.TransferNotModifiableException;
import com.technokratos.agona.exceptions.ConflictException;
import com.technokratos.agona.kafka.OutboxWriter;
import com.technokratos.agona.model.Cabbie;
import com.technokratos.agona.model.Car;
import com.technokratos.agona.model.TransferOrder;
import com.technokratos.agona.repository.CabbieRepository;
import com.technokratos.agona.repository.TransferOrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Limit;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransferServiceTest {

    @Mock
    private CabbieRepository cabbieRepository;
    @Mock
    private TransferOrderRepository transferRepository;
    @Mock
    private FlightClient flightClient;
    @Mock
    private OutboxWriter outboxWriter;

    private TransferService transferService;

    @BeforeEach
    void setUp() {
        TransferCoefficientsProperties coefficients = new TransferCoefficientsProperties();
        coefficients.setEconomy(new BigDecimal("1.00"));
        coefficients.setComfort(new BigDecimal("1.30"));
        coefficients.setBusiness(new BigDecimal("1.70"));
        coefficients.setPremium(new BigDecimal("2.20"));
        TransferTimingsProperties timings = new TransferTimingsProperties();
        timings.setPickupBeforeDeparture(Duration.ofHours(3));
        timings.setBusyWindow(Duration.ofHours(1));
        KafkaTopicsProperties topics = new KafkaTopicsProperties();
        topics.setTransferConfirmed("transfer-confirmed");
        topics.setTransferCancelled("transfer-cancelled");
        topics.setTransferRescheduled("transfer-rescheduled");
        topics.setPaymentRefund("payment-refund");
        transferService = new TransferService(cabbieRepository, transferRepository, flightClient,
                coefficients, timings, outboxWriter, topics);
    }

    @Test
    void createBuildsPendingTransferForConfirmedBooking() {
        UUID bookingId = UUID.randomUUID();
        UUID clientId = UUID.randomUUID();
        UUID flightId = UUID.randomUUID();
        when(flightClient.getBookingById(bookingId)).thenReturn(booking(bookingId, flightId, BookingStatus.CONFIRMED));
        when(flightClient.getFlightById(flightId)).thenReturn(flight(flightId));
        when(transferRepository.findByBookingIdAndDirection(bookingId, TransferDirection.TO_AIRPORT))
                .thenReturn(Optional.empty());
        Cabbie cabbie = cabbie();
        when(cabbieRepository.findBestAvailable(anyString(), eq(CarClass.COMFORT), any(Day.class), any(),
                any(), any(), eq(Limit.of(1)))).thenReturn(Optional.of(cabbie));
        when(transferRepository.save(any(TransferOrder.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TransferOrder order = transferService.create(TransferCreateRequest.builder()
                .bookingId(bookingId)
                .direction(TransferDirection.TO_AIRPORT)
                .carClass(CarClass.COMFORT)
                .address("Main street, 1")
                .build(), clientId, "client@test.local");

        assertThat(order.getStatus()).isEqualTo(TransferStatus.PENDING);
        assertThat(order.getClientAccountId()).isEqualTo(clientId);
        assertThat(order.getCity()).isEqualTo("Kazan");
        assertThat(order.getAirportCode()).isEqualTo("KZN");
        assertThat(order.getPrice()).isEqualByComparingTo("650.0000");
    }

    @Test
    void createRejectsUnpaidBooking() {
        UUID bookingId = UUID.randomUUID();
        when(flightClient.getBookingById(bookingId))
                .thenReturn(booking(bookingId, UUID.randomUUID(), BookingStatus.PENDING));

        assertThatThrownBy(() -> transferService.create(TransferCreateRequest.builder()
                .bookingId(bookingId)
                .direction(TransferDirection.TO_AIRPORT)
                .carClass(CarClass.ECONOMY)
                .address("Main street, 1")
                .build(), UUID.randomUUID(), "client@test.local"))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void confirmPendingTransferPublishesConfirmationEvent() {
        TransferOrder order = transfer(TransferStatus.PENDING);
        when(transferRepository.findById(order.getId())).thenReturn(Optional.of(order));

        transferService.confirm(PaymentSucceededEvent.builder().orderId(order.getId()).build());

        assertThat(order.getStatus()).isEqualTo(TransferStatus.CONFIRMED);
        assertThat(order.getConfirmedAt()).isNotNull();
        verify(outboxWriter).write(eq("transfer-confirmed"), eq("transfer"), eq(order.getId().toString()),
                eq(order.getUserEmail()), any());
    }

    @Test
    void confirmNonPendingTransferRequestsRefund() {
        TransferOrder order = transfer(TransferStatus.CANCELLED);
        when(transferRepository.findById(order.getId())).thenReturn(Optional.of(order));

        transferService.confirm(PaymentSucceededEvent.builder().orderId(order.getId()).build());

        verify(outboxWriter).write(eq("payment-refund"), eq("transfer"), eq(order.getId().toString()),
                eq(order.getUserEmail()), any());
    }

    @Test
    void cancelRejectsCompletedTransfer() {
        TransferOrder order = transfer(TransferStatus.COMPLETED);
        when(transferRepository.findById(order.getId())).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> transferService.cancel(order.getId()))
                .isInstanceOf(TransferNotModifiableException.class);
    }

    private static BookingResponse booking(UUID bookingId, UUID flightId, BookingStatus status) {
        return BookingResponse.builder()
                .id(bookingId)
                .bookingStatus(status)
                .tickets(List.of(TicketResponse.builder().flightId(flightId).build()))
                .build();
    }

    private static FlightResponse flight(UUID flightId) {
        return FlightResponse.builder()
                .id(flightId)
                .fromCity("Kazan")
                .fromCode("KZN")
                .toCity("Moscow")
                .toCode("SVO")
                .departureTime(OffsetDateTime.now().plusDays(2))
                .arrivalTime(OffsetDateTime.now().plusDays(2).plusHours(2))
                .build();
    }

    private static Cabbie cabbie() {
        Cabbie cabbie = Cabbie.builder()
                .id(UUID.randomUUID())
                .firstName("Petr")
                .lastName("Petrov")
                .phone("+79999999999")
                .city("Kazan")
                .price(new BigDecimal("500.00"))
                .build();
        Car car = Car.builder()
                .cabbie(cabbie)
                .carClass(CarClass.COMFORT)
                .model("Kia")
                .plateNumber("A001AA")
                .build();
        cabbie.setCar(car);
        return cabbie;
    }

    private static TransferOrder transfer(TransferStatus status) {
        Cabbie cabbie = cabbie();
        return TransferOrder.builder()
                .id(UUID.randomUUID())
                .clientAccountId(UUID.randomUUID())
                .bookingId(UUID.randomUUID())
                .userEmail("client@test.local")
                .cabbie(cabbie)
                .car(cabbie.getCar())
                .direction(TransferDirection.TO_AIRPORT)
                .address("Main street, 1")
                .city("Kazan")
                .airportCode("KZN")
                .carClass(CarClass.COMFORT)
                .scheduledAt(OffsetDateTime.now().plusDays(1).toInstant())
                .scheduledOffset("+03:00")
                .price(new BigDecimal("650.00"))
                .status(status)
                .build();
    }
}
