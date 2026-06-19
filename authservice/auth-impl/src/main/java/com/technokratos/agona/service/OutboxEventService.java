package com.technokratos.agona.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.technokratos.agona.dtos.request.CabbieRequest;
import com.technokratos.agona.dtos.request.ClientRequest;
import com.technokratos.agona.enums.EventType;
import com.technokratos.agona.model.OutboxEvent;
import com.technokratos.agona.repository.OutboxEventRepository;
import io.swagger.v3.core.util.Json;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;


@Service
public class OutboxEventService {
    private final OutboxEventRepository outboxEventRepository;
    private final ObjectMapper objectMapper;

    public OutboxEventService(OutboxEventRepository outboxEventRepository, ObjectMapper objectMapper) {
        this.outboxEventRepository = outboxEventRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public OutboxEvent saveClientRequest(ClientRequest clientRequest) {
        try {
            OutboxEvent outboxEvent = new OutboxEvent();
            outboxEvent.setCreatedAt(Instant.now());
            outboxEvent.setSent(false);
            outboxEvent.setEventType(EventType.CLIENT_REGISTERED);
            outboxEvent.setPayload(objectMapper.writeValueAsString(clientRequest));
            return outboxEventRepository.save(outboxEvent);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize cabbie request", e);
        }
    }

    @Transactional
    public OutboxEvent saveCabbieRequest(CabbieRequest cabbieRequest) {
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            OutboxEvent outboxEvent = new OutboxEvent();
            outboxEvent.setCreatedAt(Instant.now());
            outboxEvent.setSent(false);
            outboxEvent.setEventType(EventType.CABBIE_REGISTERED);
            outboxEvent.setPayload(objectMapper.writeValueAsString(cabbieRequest));
            return outboxEventRepository.save(outboxEvent);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize cabbie request", e);
        }
    }
}
