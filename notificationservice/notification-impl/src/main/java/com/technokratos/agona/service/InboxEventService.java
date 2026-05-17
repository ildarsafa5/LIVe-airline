package com.technokratos.agona.service;

import com.technokratos.agona.model.InboxEvent;
import com.technokratos.agona.repository.InboxEventRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
public class InboxEventService {

    private final InboxEventRepository inboxEventRepository;

    public InboxEventService(InboxEventRepository inboxEventRepository) {
        this.inboxEventRepository = inboxEventRepository;
    }

    public InboxEvent findByMessageId(UUID messageId) {
        Optional<InboxEvent> inboxEvent = inboxEventRepository.findByMessageId(messageId);
        return inboxEvent.orElse(null);
    }

    public InboxEvent save(UUID messageId) {
        InboxEvent inboxEvent = new InboxEvent();
        inboxEvent.setMessageId(messageId);
        inboxEvent.setCreatedAt(Instant.now());
        return inboxEventRepository.save(inboxEvent);
    }


}
