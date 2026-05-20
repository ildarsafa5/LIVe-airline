package com.technokratos.agona.model;

import com.technokratos.agona.enums.EventType;
import java.time.Instant;
import java.util.UUID;



public class OutboxEvent {
    private UUID eventId;
    private EventType eventType;
    private Instant createdAt;
    private boolean sent;
    private String payload;

    public UUID getEventId() {
        return eventId;
    }

    public void setEventId(UUID eventId) {
        this.eventId = eventId;
    }

    public boolean isSent() {
        return sent;
    }

    public void setSent(boolean sent) {
        this.sent = sent;
    }

    public String getPayload() {
        return payload;
    }

    public void setPayload(String payload) {
        this.payload = payload;
    }

    public EventType getEventType() {
        return eventType;
    }

    public void setEventType(EventType eventType) {
        this.eventType = eventType;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public String getTopic() {
        switch (eventType) {
            case CLIENT_REGISTERED: return "client-registered";
            case CABBIE_REGISTERED: return "cabbie-registered";
            default: return "unknown";
        }
    }
}
