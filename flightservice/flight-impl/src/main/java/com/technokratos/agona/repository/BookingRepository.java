package com.technokratos.agona.repository;

import com.technokratos.agona.enums.BookingStatus;
import com.technokratos.agona.model.Booking;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BookingRepository extends JpaRepository<Booking, UUID> {

    @EntityGraph(attributePaths = {
            "tickets",
            "tickets.flight",
            "tickets.flightSeat.aircraftSeat"
    })
    List<Booking> findByUserEmailOrderByCreatedAtDesc(String userEmail);


    @EntityGraph(attributePaths = {
            "tickets",
            "tickets.flight",
            "tickets.flightSeat.aircraftSeat"
    })
    @Query("SELECT b FROM Booking b WHERE b.id = :id")
    Optional<Booking> findByIdWithDetails(@Param("id") UUID id);


    @EntityGraph(attributePaths = {"tickets", "tickets.flightSeat"})
    @Query("SELECT b FROM Booking b WHERE b.status = :status AND b.expiresAt < :now")
    List<Booking> findExpiredPending(@Param("status") BookingStatus status, @Param("now") Instant now);


    @Query("""
    SELECT DISTINCT b FROM Booking b
    JOIN b.tickets t
    WHERE t.flight.id = :flightId
      AND b.status IN (com.technokratos.agona.enums.BookingStatus.PENDING,
                       com.technokratos.agona.enums.BookingStatus.CONFIRMED)
""")
    List<Booking> findActiveBookingsByFlightId(UUID flightId);


    @EntityGraph(attributePaths = {
            "tickets",
            "tickets.flight",
            "tickets.flight.departureAirport",
            "tickets.flight.arrivalAirport",
            "tickets.flightSeat.aircraftSeat"
    })
    @Query("""
    SELECT DISTINCT b FROM Booking b
    JOIN b.tickets t
    WHERE b.status = com.technokratos.agona.enums.BookingStatus.CONFIRMED
      AND t.flight.departureTime BETWEEN :from AND :to
    """)
    List<Booking> findConfirmedForDepartureBetween(@Param("from") Instant tomorrowStart,
                                                   @Param("to") Instant tomorrowEnd);

    boolean existsByIdAndUserEmail(UUID id, String userEmail);
}
