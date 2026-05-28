package com.technokratos.agona.repository;

import com.technokratos.agona.model.InboxEvent;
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
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Testcontainers(disabledWithoutDocker = true)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class InboxEventRepositoryIT {

    @Container
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine");

    @DynamicPropertySource
    static void datasourceProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
    }

    @Autowired
    private InboxEventRepository inboxEventRepository;

    @Test
    void liquibaseSchemaSupportsInboxDeduplicationLookup() {
        UUID messageId = UUID.randomUUID();
        InboxEvent event = new InboxEvent();
        event.setMessageId(messageId);
        event.setCreatedAt(Instant.now());

        InboxEvent saved = inboxEventRepository.saveAndFlush(event);

        assertThat(saved.getEventId()).isNotNull();
        assertThat(inboxEventRepository.findByMessageId(messageId)).contains(saved);
    }
}
