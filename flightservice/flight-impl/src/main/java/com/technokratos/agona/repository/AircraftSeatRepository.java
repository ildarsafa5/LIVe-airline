package com.technokratos.agona.repository;

import com.technokratos.agona.model.AircraftSeat;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AircraftSeatRepository extends JpaRepository<AircraftSeat, UUID> {

    List<AircraftSeat> findByAircraftId(UUID id);
    void deleteAllByAircraftId(UUID id);
}
