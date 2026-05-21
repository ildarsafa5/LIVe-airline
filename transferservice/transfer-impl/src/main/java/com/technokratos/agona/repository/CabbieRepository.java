package com.technokratos.agona.repository;

import com.technokratos.agona.model.Cabbie;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface CabbieRepository extends JpaRepository<Cabbie, UUID> {
}
