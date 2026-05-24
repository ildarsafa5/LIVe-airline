package com.technokratos.agona.service;

import com.technokratos.agona.client.FlightClient;
import com.technokratos.agona.config.KafkaTopicsProperties;
import com.technokratos.agona.config.TransferCoefficientsProperties;
import com.technokratos.agona.config.TransferTimingsProperties;
import com.technokratos.agona.dtos.events.FlightCancelledEvent;
import com.technokratos.agona.dtos.events.FlightRescheduledEvent;
import com.technokratos.agona.dtos.events.PaymentRefundEvent;
import com.technokratos.agona.dtos.events.PaymentSucceededEvent;
import com.technokratos.agona.dtos.events.TransferCancelledEvent;
import com.technokratos.agona.dtos.events.TransferConfirmedEvent;
import com.technokratos.agona.dtos.events.TransferRescheduledEvent;
import com.technokratos.agona.dtos.request.TransferCreateRequest;
import com.technokratos.agona.dtos.response.BookingResponse;
import com.technokratos.agona.dtos.response.FlightResponse;
import com.technokratos.agona.enums.*;
import com.technokratos.agona.exception.NoAvailableCabbieException;
import com.technokratos.agona.exception.TransferNotFoundException;
import com.technokratos.agona.exception.TransferNotModifiableException;
import com.technokratos.agona.exceptions.ConflictException;
import com.technokratos.agona.exceptions.NotFoundException;
import com.technokratos.agona.kafka.OutboxWriter;
import com.technokratos.agona.model.Cabbie;
import com.technokratos.agona.model.Car;
import com.technokratos.agona.model.TransferOrder;
import com.technokratos.agona.repository.CabbieRepository;
import com.technokratos.agona.repository.TransferOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TransferService {

    private final CabbieRepository cabbieRepository;
    private final TransferOrderRepository transferRepository;
    private final FlightClient flightClient;
    private final TransferCoefficientsProperties coefficients;
    private final TransferTimingsProperties timings;
    private final OutboxWriter outboxWriter;
    private final KafkaTopicsProperties topics;

    @Transactional
    public TransferOrder create(TransferCreateRequest request, UUID clientAccountId, String userEmail) {

        BookingResponse booking = flightClient.getBookingById(request.getBookingId());
        if (booking.getBookingStatus() != BookingStatus.CONFIRMED) {
            throw new ConflictException("Бронирование не оплачено или отменено");
        }
        if (booking.getTickets() == null || booking.getTickets().isEmpty()) {
            throw new ConflictException("В бронировании нет билетов");
        }

        UUID flightId = booking.getTickets().get(0).getFlightId();
        FlightResponse flight = flightClient.getFlightById(flightId);

        OffsetDateTime pickupTime;
        String city;
        String airportCode;
        if (request.getDirection() == TransferDirection.TO_AIRPORT) {
            pickupTime = flight.getDepartureTime().minus(timings.getPickupBeforeDeparture());
            city = flight.getFromCity();
            airportCode = flight.getFromCode();
        } else {
            pickupTime = flight.getArrivalTime();
            city = flight.getToCity();
            airportCode = flight.getToCode();
        }

        if (pickupTime.toInstant().isBefore(Instant.now())) {
            throw new ConflictException("Время поездки уже прошло");
        }

        transferRepository.findByBookingIdAndDirection(request.getBookingId(), request.getDirection())
                .ifPresent(o -> {
                    throw new ConflictException("На эту бронь уже есть трансфер в этом направлении");
                });

        Instant scheduledAt = pickupTime.toInstant();
        Cabbie cabbie = cabbieRepository.findBestAvailable(
                city,
                request.getCarClass(),
                Day.valueOf(pickupTime.getDayOfWeek().name()),
                pickupTime.toLocalTime(),
                scheduledAt.minus(timings.getBusyWindow()),
                scheduledAt.plus(timings.getBusyWindow()),
                Limit.of(1)
        ).orElseThrow(() -> new NoAvailableCabbieException(
                "Нет свободных таксистов в %s для класса %s на %s"
                        .formatted(city, request.getCarClass(), pickupTime)
        ));

        if (cabbie.getCar() == null) {
            throw new NotFoundException("У таксиста не зарегистрирована машина");
        }

        BigDecimal price = cabbie.getPrice().multiply(coefficientFor(request.getCarClass()));

        TransferOrder order = TransferOrder.builder()
                .clientAccountId(clientAccountId)
                .userEmail(userEmail)
                .bookingId(request.getBookingId())
                .cabbie(cabbie)
                .car(cabbie.getCar())
                .direction(request.getDirection())
                .address(request.getAddress())
                .city(city)
                .airportCode(airportCode)
                .carClass(request.getCarClass())
                .scheduledAt(scheduledAt)
                .scheduledOffset(pickupTime.getOffset().getId())
                .price(price)
                .status(TransferStatus.PENDING)
                .build();
        return transferRepository.save(order);
    }

    private BigDecimal coefficientFor(CarClass carClass) {
        return switch (carClass) {
            case ECONOMY -> coefficients.getEconomy();
            case COMFORT -> coefficients.getComfort();
            case BUSINESS -> coefficients.getBusiness();
            case PREMIUM -> coefficients.getPremium();
        };
    }

    public List<TransferOrder> getMyTransfers(String userEmail) {
        return transferRepository.findByUserEmailOrderByCreatedAtDesc(userEmail);
    }

    public TransferOrder getById(UUID transferId) {
        return transferRepository.findById(transferId)
                .orElseThrow(() -> new TransferNotFoundException(transferId.toString()));
    }

    @Transactional
    public void confirm(PaymentSucceededEvent event) {
        TransferOrder transfer = transferRepository.findById(event.getOrderId())
                .orElseThrow(() -> new TransferNotFoundException(event.getOrderId().toString()));
        if (transfer.getStatus() == TransferStatus.CONFIRMED) {
            return;
        }
        if (transfer.getStatus() != TransferStatus.PENDING) {
            publishPaymentRefundRequested(transfer);
            return;
        }
        transfer.setStatus(TransferStatus.CONFIRMED);
        transfer.setConfirmedAt(Instant.now());

        publishTransferConfirmed(transfer);
    }

    @Transactional
    public void reschedule(FlightRescheduledEvent event) {
        List<TransferOrder> transfers = transferRepository.findByBookingId(event.getBookingId());
        for (TransferOrder transfer : transfers) {
            if (transfer.getStatus() == TransferStatus.CANCELLED || transfer.getStatus() == TransferStatus.COMPLETED) {
                continue;
            }
            OffsetDateTime newPickupTime = transfer.getDirection() == TransferDirection.TO_AIRPORT
                    ? event.getNewDepartureTime().minus(timings.getPickupBeforeDeparture())
                    : event.getNewArrivalTime();
            OffsetDateTime oldPickupTime = transfer.getScheduledAt()
                    .atOffset(ZoneOffset.of(transfer.getScheduledOffset()));

            transfer.setScheduledAt(newPickupTime.toInstant());
            transfer.setScheduledOffset(newPickupTime.getOffset().getId());

            publishTransferRescheduled(transfer, oldPickupTime, newPickupTime);
        }
    }

    @Transactional
    public void cancelByFlight(FlightCancelledEvent event) {
        List<TransferOrder> transfers = transferRepository.findByBookingId(event.getBookingId());
        for (TransferOrder transfer : transfers) {
            if (transfer.getStatus() == TransferStatus.CANCELLED || transfer.getStatus() == TransferStatus.COMPLETED) {
                continue;
            }
            boolean wasConfirmed = transfer.getStatus() == TransferStatus.CONFIRMED;
            transfer.setStatus(TransferStatus.CANCELLED);

            if (wasConfirmed) {
                publishPaymentRefundRequested(transfer);
            }
            publishTransferCancelled(transfer);
        }
    }

    @Transactional
    public TransferOrder cancel(UUID transferId) {
        TransferOrder transfer = transferRepository.findById(transferId)
                .orElseThrow(() -> new TransferNotFoundException(transferId.toString()));

        if (transfer.getStatus() != TransferStatus.PENDING && transfer.getStatus() != TransferStatus.CONFIRMED) {
            throw new TransferNotModifiableException(transferId, transfer.getStatus());
        }

        boolean wasConfirmed = transfer.getStatus() == TransferStatus.CONFIRMED;
        transfer.setStatus(TransferStatus.CANCELLED);

        if (wasConfirmed) {
            publishPaymentRefundRequested(transfer);
            publishTransferCancelled(transfer);
        }
        return transfer;
    }


    private void publishPaymentRefundRequested(TransferOrder transfer) {
        PaymentRefundEvent event = PaymentRefundEvent.builder()
                .orderId(transfer.getId())
                .orderType(OrderType.TRANSFER)
                .build();

        outboxWriter.write(
                topics.getPaymentRefund(),
                "transfer",
                transfer.getId().toString(),
                transfer.getUserEmail(),
                event
        );
    }

    private void publishTransferConfirmed(TransferOrder transfer) {
        Cabbie cabbie = transfer.getCabbie();
        Car car = transfer.getCar();
        OffsetDateTime scheduledAt = transfer.getScheduledAt()
                .atOffset(ZoneOffset.of(transfer.getScheduledOffset()));

        TransferConfirmedEvent event = TransferConfirmedEvent.builder()
                .messageId(UUID.randomUUID())
                .email(transfer.getUserEmail())
                .transferId(transfer.getId())
                .bookingId(transfer.getBookingId())
                .direction(transfer.getDirection())
                .address(transfer.getAddress())
                .city(transfer.getCity())
                .airportCode(transfer.getAirportCode())
                .scheduledAt(scheduledAt)
                .carClass(transfer.getCarClass())
                .price(transfer.getPrice())
                .cabbieFirstName(cabbie.getFirstName())
                .cabbieLastName(cabbie.getLastName())
                .cabbiePhone(cabbie.getPhone())
                .carModel(car.getModel())
                .plateNumber(car.getPlateNumber())
                .build();

        outboxWriter.write(
                topics.getTransferConfirmed(),
                "transfer",
                transfer.getId().toString(),
                transfer.getUserEmail(),
                event
        );
    }

    private void publishTransferRescheduled(TransferOrder transfer, OffsetDateTime oldTime, OffsetDateTime newTime) {
        Cabbie cabbie = transfer.getCabbie();
        TransferRescheduledEvent event = TransferRescheduledEvent.builder()
                .messageId(UUID.randomUUID())
                .email(transfer.getUserEmail())
                .transferId(transfer.getId())
                .bookingId(transfer.getBookingId())
                .oldScheduledAt(oldTime)
                .newScheduledAt(newTime)
                .city(transfer.getCity())
                .airportCode(transfer.getAirportCode())
                .cabbieFirstName(cabbie.getFirstName())
                .cabbieLastName(cabbie.getLastName())
                .cabbiePhone(cabbie.getPhone())
                .build();

        outboxWriter.write(
                topics.getTransferRescheduled(),
                "transfer",
                transfer.getId().toString(),
                transfer.getUserEmail(),
                event
        );
    }

    private void publishTransferCancelled(TransferOrder transfer) {
        TransferCancelledEvent event = TransferCancelledEvent.builder()
                .messageId(UUID.randomUUID())
                .email(transfer.getUserEmail())
                .bookingId(transfer.getBookingId())
                .transferId(transfer.getId())
                .build();
        outboxWriter.write(
                topics.getTransferCancelled(),
                "transfer",
                transfer.getId().toString(),
                transfer.getUserEmail(),
                event
        );
    }
}
