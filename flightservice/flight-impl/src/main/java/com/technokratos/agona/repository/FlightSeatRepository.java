package com.technokratos.agona.repository;

import com.technokratos.agona.model.FlightSeat;
import jakarta.persistence.LockModeType;
import jakarta.persistence.QueryHint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.QueryHints;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface FlightSeatRepository extends JpaRepository<FlightSeat, UUID> {

    @Query("""
            select fs from FlightSeat fs
            join fetch fs.aircraftSeat
            where fs.flight.id = :flightId
            """)
    List<FlightSeat> findAllByFlightId(@Param("flightId") UUID flightId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @QueryHints(@QueryHint(name = "jakarta.persistence.lock.timeout", value = "3000"))
    @Query("select fs from FlightSeat fs where fs.id = :id")
    Optional<FlightSeat> findByIdForUpdate(@Param("id") UUID id);
}
