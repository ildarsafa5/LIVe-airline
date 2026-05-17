package com.technokratos.agona.producer;

import com.technokratos.agona.model.OutboxEvent;
import com.technokratos.agona.repository.OutboxEventRepository;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Component
public class AuthProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final OutboxEventRepository outboxEventRepository;

    public AuthProducer(KafkaTemplate<String, String> kafkaTemplate, OutboxEventRepository outboxEventRepository) {
        this.kafkaTemplate = kafkaTemplate;
        this.outboxEventRepository = outboxEventRepository;
    }

    public void sendMessage() {
        List<OutboxEvent> outboxEvents = outboxEventRepository.findTop100BySentFalseOrderByCreatedAt();
        for(OutboxEvent outboxEvent : outboxEvents) {
            try {
                kafkaTemplate.send(outboxEvent.getTopic(),outboxEvent.getPayload())
                        .get(5L, TimeUnit.SECONDS);
                outboxEvent.setSent(true);
                outboxEventRepository.save(outboxEvent);
            } catch (TimeoutException e) {
                System.out.printf("Timeout for event %s%n",outboxEvent.getEventId());
            } catch (Exception e) {
                System.out.printf("Failed to send event %s%n",outboxEvent.getEventId());
            }
        }
    }
}
