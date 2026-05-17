package com.technokratos.agona.scheduler;


import com.technokratos.agona.enums.BookingStatus;
import com.technokratos.agona.enums.SeatStatus;
import com.technokratos.agona.model.Booking;
import com.technokratos.agona.model.FlightSeat;
import com.technokratos.agona.model.Ticket;
import com.technokratos.agona.repository.BookingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class BookingExpirationScheduler {

    private final BookingRepository bookingRepository;

    @Scheduled(fixedDelayString = "${booking.expiration.delay}")
    @Transactional
    public void setExpired() {
        List<Booking> expired = bookingRepository.findExpiredPending(BookingStatus.PENDING, Instant.now());

        if (expired.isEmpty()) {
            return;
        }

        log.info("Expiring {} bookings", expired.size());

        for (Booking booking : expired) {
            for (Ticket ticket : booking.getTickets()) {
                FlightSeat seat = ticket.getFlightSeat();
                if (seat != null) {
                    seat.setStatus(SeatStatus.FREE);
                }
            }
            booking.setStatus(BookingStatus.EXPIRED);
        }
    }
}
