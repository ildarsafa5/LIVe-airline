package com.technokratos.agona.repository;

import com.technokratos.agona.model.OutboxEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface OutboxEventRepository extends JpaRepository<OutboxEvent, UUID> {

    List<OutboxEvent> findTop100BySentFalseOrderByCreatedAt();
}
