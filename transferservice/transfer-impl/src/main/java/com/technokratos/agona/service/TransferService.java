package com.technokratos.agona.service;

import com.technokratos.agona.client.FlightClient;
import com.technokratos.agona.config.TransferCoefficientsProperties;
import com.technokratos.agona.config.TransferTimingsProperties;
import com.technokratos.agona.dtos.request.TransferCreateRequest;
import com.technokratos.agona.dtos.response.BookingResponse;
import com.technokratos.agona.dtos.response.FlightResponse;
import com.technokratos.agona.enums.BookingStatus;
import com.technokratos.agona.enums.CarClass;
import com.technokratos.agona.enums.Day;
import com.technokratos.agona.enums.TransferDirection;
import com.technokratos.agona.enums.TransferStatus;
import com.technokratos.agona.exception.NoAvailableCabbieException;
import com.technokratos.agona.exceptions.ConflictException;
import com.technokratos.agona.exceptions.NotFoundException;
import com.technokratos.agona.model.Cabbie;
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
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TransferService {

    private final CabbieRepository cabbieRepository;
    private final TransferOrderRepository orderRepository;
    private final FlightClient flightClient;
    private final TransferCoefficientsProperties coefficients;
    private final TransferTimingsProperties timings;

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

        orderRepository.findByBookingIdAndDirection(request.getBookingId(), request.getDirection())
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
        return orderRepository.save(order);
    }

    private BigDecimal coefficientFor(CarClass carClass) {
        return switch (carClass) {
            case ECONOMY -> coefficients.getEconomy();
            case COMFORT -> coefficients.getComfort();
            case BUSINESS -> coefficients.getBusiness();
            case PREMIUM -> coefficients.getPremium();
        };
    }
}
