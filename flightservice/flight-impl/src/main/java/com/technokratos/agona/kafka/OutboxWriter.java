package com.technokratos.agona.kafka;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.technokratos.agona.exception.KafkaPublishException;
import com.technokratos.agona.model.OutboxEvent;
import com.technokratos.agona.repository.OutboxEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OutboxWriter {

    private final OutboxEventRepository outboxRepository;
    private final ObjectMapper objectMapper;

    public void write(String topic, String aggregateType, String aggregateId, String key, Object payload) {
        try {
            String json = objectMapper.writeValueAsString(payload);
            OutboxEvent event = OutboxEvent.builder()
                    .topic(topic)
                    .aggregateType(aggregateType)
                    .aggregateId(aggregateId)
                    .kafkaKey(key)
                    .payload(json)
                    .build();
            outboxRepository.save(event);
        } catch (JsonProcessingException e) {
            throw new KafkaPublishException("Failed to serialize event for outbox");
        }
    }
}