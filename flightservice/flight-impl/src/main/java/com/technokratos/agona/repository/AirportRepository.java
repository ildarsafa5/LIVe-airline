package com.technokratos.agona.repository;

import com.technokratos.agona.model.Airport;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface AirportRepository extends JpaRepository<Airport, UUID> {

    Optional<Airport> findByCode(String code);

    boolean existsByCode(String code);
}
