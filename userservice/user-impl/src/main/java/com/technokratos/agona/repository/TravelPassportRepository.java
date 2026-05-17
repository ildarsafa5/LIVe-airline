package com.technokratos.agona.repository;

import com.technokratos.agona.model.TravelPassport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface TravelPassportRepository extends JpaRepository<TravelPassport, UUID> {
}
