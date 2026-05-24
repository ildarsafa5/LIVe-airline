package com.technokratos.agona.repository;

import com.technokratos.agona.enums.TransferDirection;
import com.technokratos.agona.model.TransferOrder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TransferOrderRepository extends JpaRepository<TransferOrder, UUID> {

    List<TransferOrder> findByUserEmailOrderByCreatedAtDesc(String userEmail);

    List<TransferOrder> findByBookingId(UUID bookingId);

    Optional<TransferOrder> findByBookingIdAndDirection(UUID bookingId, TransferDirection direction);

    boolean existsByIdAndUserEmail(UUID id, String userEmail);
}
