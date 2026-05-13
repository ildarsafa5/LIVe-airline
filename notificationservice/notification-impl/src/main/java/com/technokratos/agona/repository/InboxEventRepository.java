package com.technokratos.agona.repository;

import com.technokratos.agona.model.InboxEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface InboxEventRepository extends JpaRepository<InboxEvent, UUID> {

    Optional<InboxEvent> findByMessageId(UUID messageId);
}
