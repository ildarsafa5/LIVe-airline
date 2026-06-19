package com.technokratos.agona.repository;

import com.technokratos.agona.model.Ticket;
import com.technokratos.agona.repository.projection.SeatClassCount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TicketRepository extends JpaRepository<Ticket, UUID> {

    @Query("""
        select new com.technokratos.agona.repository.projection.SeatClassCount(
            t.seatClass,
            COUNT(t)        
        ) from Ticket t
        where t.flight.id = :flightId
        and t.booking.status in (
        com.technokratos.agona.enums.BookingStatus.PENDING,
        com.technokratos.agona.enums.BookingStatus.CONFIRMED
        )
        group by t.seatClass
""")
    List<SeatClassCount> countActiveTicketsByClass(@Param("flightId") UUID flightId);

    @Query("select t.booking.id from Ticket t where t.id = :ticketId")
    Optional<UUID> findBookingIdByTicketId(UUID ticketId);}
