package com.technokratos.agona.repository;

import com.technokratos.agona.model.TransferOrder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface TransferOrderRepository extends JpaRepository<TransferOrder, UUID> {
}
