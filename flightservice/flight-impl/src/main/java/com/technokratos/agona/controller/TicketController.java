package com.technokratos.agona.controller;

import com.technokratos.agona.api.TicketApi;
import com.technokratos.agona.dtos.request.SeatSelectionRequest;
import com.technokratos.agona.dtos.response.TicketResponse;
import com.technokratos.agona.mapper.TicketMapper;
import com.technokratos.agona.service.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class TicketController implements TicketApi {

    private final BookingService bookingService;
    private final TicketMapper ticketMapper;

    @Override
    @PreAuthorize("hasPermission(#ticketId, 'Ticket', 'owner')")
    public ResponseEntity<TicketResponse> selectSeat(UUID ticketId, SeatSelectionRequest request) {
        return ResponseEntity.ok(ticketMapper.toResponse(bookingService.selectSeat(ticketId, request.getFlightSeatId())));
    }

    @Override
    @PreAuthorize("hasPermission(#ticketId, 'Ticket', 'owner')")
    public ResponseEntity<TicketResponse> deselectSeat(UUID ticketId) {
        return ResponseEntity.ok(ticketMapper.toResponse(bookingService.deselectSeat(ticketId)));
    }
}
