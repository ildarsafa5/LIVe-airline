package com.technokratos.agona.mapper;

import com.technokratos.agona.dtos.response.TransferResponse;
import com.technokratos.agona.model.Cabbie;
import com.technokratos.agona.model.Car;
import com.technokratos.agona.model.TransferOrder;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

@Component
public class TransferMapper {

    public TransferResponse toResponse(TransferOrder order) {
        Cabbie cabbie = order.getCabbie();
        Car car = order.getCar();

        OffsetDateTime scheduledAt = order.getScheduledAt()
                .atOffset(ZoneOffset.of(order.getScheduledOffset()));

        return TransferResponse.builder()
                .id(order.getId())
                .bookingId(order.getBookingId())
                .direction(order.getDirection())
                .carClass(order.getCarClass())
                .address(order.getAddress())
                .city(order.getCity())
                .airportCode(order.getAirportCode())
                .scheduledAt(scheduledAt)
                .price(order.getPrice())
                .status(order.getStatus())
                .cabbieFirstName(cabbie.getFirstName())
                .cabbieLastName(cabbie.getLastName())
                .cabbiePhone(cabbie.getPhone())
                .carModel(car.getModel())
                .plateNumber(car.getPlateNumber())
                .build();
    }
}
