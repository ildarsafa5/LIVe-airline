package com.technokratos.agona.repository;

import com.technokratos.agona.model.Cabbie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.Optional;
import java.util.UUID;

public interface CabbieRepository extends JpaRepository<Cabbie, UUID> {

    @Query("SELECT c FROM Cabbie c LEFT JOIN FETCH c.workingHours w WHERE c.id=:accountId")
    Optional<Cabbie> findByIdWithHours(UUID accountId);

}
