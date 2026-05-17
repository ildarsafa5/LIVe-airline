package com.technokratos.agona.repository;

import com.technokratos.agona.enums.SeatClass;
import com.technokratos.agona.model.Flight;
import jakarta.persistence.LockModeType;
import jakarta.persistence.QueryHint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.QueryHints;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface FlightRepository extends JpaRepository<Flight, UUID> {

    @Query("""
        select f, (
            select count(t)
            from Ticket t
            where t.flight = f
                and t.seatClass = :seatClass
                and t.booking.status in ('PENDING', 'CONFIRMED')
        )
        from Flight f
        join fetch f.aircraft
        join fetch f.departureAirport
        join fetch f.arrivalAirport
        where f.departureAirport.code = :fromCode
            and f.arrivalAirport.code = :toCode
            and f.departureTime between :dateFrom and :dateTo
            and f.status = 'SCHEDULED'
        """)
    List<Object[]> searchFlightsWithSoldTickets(
            @Param("fromCode") String fromCode,
            @Param("toCode") String toCode,
            @Param("dateFrom") Instant dateFrom,
            @Param("dateTo") Instant dateTo,
            @Param("seatClass") SeatClass seatClass);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @QueryHints(@QueryHint(name = "jakarta.persistence.lock.timeout", value = "3000"))
    @Query("select f from Flight f where f.id = :id")
    Optional<Flight> findByIdForUpdate(@Param("id") UUID id);
}
