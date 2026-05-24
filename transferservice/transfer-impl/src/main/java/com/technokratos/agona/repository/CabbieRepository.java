package com.technokratos.agona.repository;

import com.technokratos.agona.enums.CarClass;
import com.technokratos.agona.enums.Day;
import com.technokratos.agona.model.Cabbie;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.time.Instant;
import java.time.LocalTime;
import java.util.Optional;
import java.util.UUID;

public interface CabbieRepository extends JpaRepository<Cabbie, UUID> {

    @Query("SELECT c FROM Cabbie c LEFT JOIN FETCH c.workingHours w WHERE c.id=:accountId")
    Optional<Cabbie> findByIdWithHours(UUID accountId);


    @Query("""
        SELECT c FROM Cabbie c
        JOIN c.car car
        JOIN c.workingHours wh
        WHERE c.status = com.technokratos.agona.enums.CabbieStatus.ACTIVE
          AND c.city = :city
          AND car.carClass = :carClass
          AND wh.dayOfWeek = :dayOfWeek
          AND :timeOfDay BETWEEN wh.startTime AND wh.endTime
          AND NOT EXISTS (
            SELECT 1 FROM TransferOrder o
            WHERE o.cabbie.id = c.id
              AND o.status IN (
                  com.technokratos.agona.enums.TransferStatus.CONFIRMED,
                  com.technokratos.agona.enums.TransferStatus.IN_PROGRESS
              )
              AND o.scheduledAt BETWEEN :busyFrom AND :busyTo
          )
        ORDER BY (
            SELECT COUNT(o2) FROM TransferOrder o2
            WHERE o2.cabbie.id = c.id
              AND o2.status IN (
                  com.technokratos.agona.enums.TransferStatus.CONFIRMED,
                  com.technokratos.agona.enums.TransferStatus.IN_PROGRESS
              )
        ) ASC
        """)
    Optional<Cabbie> findBestAvailable(
            String city,
            CarClass carClass,
            Day dayOfWeek,
            LocalTime timeOfDay,
            Instant busyFrom,
            Instant busyTo,
            Limit limit
    );
}
