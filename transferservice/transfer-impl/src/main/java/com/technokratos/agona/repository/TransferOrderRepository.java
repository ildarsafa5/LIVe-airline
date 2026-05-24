package com.technokratos.agona.repository;

import com.technokratos.agona.enums.TransferDirection;
import com.technokratos.agona.model.TransferOrder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TransferOrderRepository extends JpaRepository<TransferOrder, UUID> {

    Page<TransferOrder> findByClientAccountId(UUID clientAccountId, Pageable pageable);

    Optional<TransferOrder> findByIdAndClientAccountId(UUID id, UUID clientAccountId);

    List<TransferOrder> findByBookingId(UUID bookingId);

    Optional<TransferOrder> findByBookingIdAndDirection(UUID bookingId, TransferDirection direction);
}
