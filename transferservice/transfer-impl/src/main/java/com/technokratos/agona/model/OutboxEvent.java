package com.technokratos.agona.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "outbox_event")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OutboxEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 50)
    private String aggregateType;

    @Column(nullable = false, length = 100)
    private String aggregateId;

    @Column(length = 100)
    private String topic;

    @Column(length = 255)
    private String kafkaKey;

    @Column(nullable = false, columnDefinition = "text")
    private String payload;

    @Column(nullable = false)
    private Instant createdAt;

    @Column
    private Instant publishedAt;

    @Column(nullable = false)
    private Integer attemptCount = 0;

    @Column(columnDefinition = "text")
    private String lastError;

    @PrePersist
    void onCreate() {
        if (createdAt == null) createdAt = Instant.now();
        if (attemptCount == null) attemptCount = 0;
    }
}
