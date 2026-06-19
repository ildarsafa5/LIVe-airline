package com.technokratos.agona.repository;

import com.technokratos.agona.model.OutboxEvent;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Testcontainers(disabledWithoutDocker = true)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class OutboxEventRepositoryIT {

    @Container
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine");

    @DynamicPropertySource
    static void datasourceProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
    }

    @Autowired
    private OutboxEventRepository outboxEventRepository;

    @Test
    void findsOnlyUnpublishedEventsOrderedByCreationTime() {
        OutboxEvent older = event("older", Instant.parse("2026-01-01T00:00:00Z"), null);
        OutboxEvent newer = event("newer", Instant.parse("2026-01-02T00:00:00Z"), null);
        OutboxEvent published = event("published", Instant.parse("2026-01-03T00:00:00Z"), Instant.now());
        outboxEventRepository.save(older);
        outboxEventRepository.save(newer);
        outboxEventRepository.save(published);
        outboxEventRepository.flush();

        assertThat(outboxEventRepository.findUnpublished())
                .extracting(OutboxEvent::getAggregateId)
                .containsExactly("older", "newer");
    }

    private static OutboxEvent event(String aggregateId, Instant createdAt, Instant publishedAt) {
        return OutboxEvent.builder()
                .aggregateType("payment")
                .aggregateId(aggregateId)
                .topic("payment-succeeded")
                .kafkaKey(aggregateId)
                .payload("{}")
                .createdAt(createdAt)
                .publishedAt(publishedAt)
                .build();
    }
}
