package com.technokratos.agona.mapper;

import com.technokratos.agona.dtos.response.BookingResponse;
import com.technokratos.agona.model.Booking;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

@Component
@RequiredArgsConstructor
public class BookingMapper {

    private final TicketMapper ticketMapper;

    public BookingResponse toResponse(Booking booking) {
        return BookingResponse.builder()
                .id(booking.getId())
                .userEmail(booking.getUserEmail())
                .bookingStatus(booking.getStatus())
                .totalPrice(booking.getTotalPrice())
                .createdAt(toOffset(booking.getCreatedAt()))
                .tickets(booking.getTickets().stream()
                        .map(ticketMapper::toResponse)
                        .toList())
                .build();
    }

    private OffsetDateTime toOffset(Instant instant) {
        return instant != null ? instant.atOffset(ZoneOffset.UTC) : null;
    }
}