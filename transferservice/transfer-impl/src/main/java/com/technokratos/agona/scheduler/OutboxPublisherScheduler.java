package com.technokratos.agona.scheduler;

import com.technokratos.agona.model.OutboxEvent;
import com.technokratos.agona.repository.OutboxEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class OutboxPublisherScheduler {

    private final OutboxEventRepository outboxRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;

    @Scheduled(fixedDelayString = "${kafka.outbox.publish-delay}")
    @Transactional
    public void publish() {
        List<OutboxEvent> events = outboxRepository.findUnpublished();
        if (events.isEmpty()) return;

        log.debug("Publishing {} outbox events", events.size());

        for (OutboxEvent event : events) {
            try {
                kafkaTemplate.send(event.getTopic(), event.getKafkaKey(), event.getPayload()).get();
                event.setPublishedAt(Instant.now());
            } catch (Exception e) {
                log.error("Failed to publish outbox event {} to {}", event.getId(), event.getTopic(), e);
                event.setAttemptCount(event.getAttemptCount() + 1);
                event.setLastError(e.getMessage());
            }
        }
    }

    @Scheduled(cron = "${kafka.outbox.cleanup-cron}")
    @Transactional
    public void cleanup() {
        Instant threshold = Instant.now().minus(Duration.ofDays(7));
        outboxRepository.deleteByPublishedAtBefore((threshold));
    }
}