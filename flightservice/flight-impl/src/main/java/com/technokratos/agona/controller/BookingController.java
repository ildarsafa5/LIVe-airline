package com.technokratos.agona.controller;

import com.technokratos.agona.api.BookingApi;
import com.technokratos.agona.dtos.request.BookingCreateRequest;
import com.technokratos.agona.dtos.response.BookingResponse;
import com.technokratos.agona.mapper.BookingMapper;
import com.technokratos.agona.security.util.SecurityUtil;
import com.technokratos.agona.service.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class BookingController implements BookingApi {

    private final BookingService bookingService;
    private final BookingMapper bookingMapper;

    @Override
    public ResponseEntity<BookingResponse> create(BookingCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(bookingMapper.toResponse(bookingService.create(request, SecurityUtil.getCurrentUserEmail())));
    }

    @Override
    public ResponseEntity<List<BookingResponse>> getMy() {
        String email = SecurityUtil.getCurrentUserEmail();
        return ResponseEntity.ok(
                bookingService.getMyBookings(email).stream()
                        .map(bookingMapper::toResponse)
                        .toList()
        );
    }

    @Override
    public ResponseEntity<BookingResponse> getById(UUID id) {
        return ResponseEntity.ok(bookingMapper.toResponse(bookingService.getById(id)));
    }

    @Override
    @PreAuthorize("hasPermission(#id, 'Booking', 'owner')")
    public ResponseEntity<BookingResponse> getMyBooking(UUID id) {
        return ResponseEntity.ok(bookingMapper.toResponse(bookingService.getById(id)));
    }

    @Override
    @PreAuthorize("hasPermission(#id, 'Booking', 'owner')")
    public ResponseEntity<BookingResponse> cancel(UUID id) {
        return ResponseEntity.ok(bookingMapper.toResponse(bookingService.cancel(id)));
    }
}
