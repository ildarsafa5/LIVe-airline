package com.technokratos.agona.rowmapper;

import com.technokratos.agona.enums.EventType;
import com.technokratos.agona.model.OutboxEvent;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

@Component
public class OutboxEventRowMapper implements RowMapper<OutboxEvent> {

    @Override
    public OutboxEvent mapRow(ResultSet rs,int rowMun) throws SQLException {
        OutboxEvent outboxEvent = new OutboxEvent();
        outboxEvent.setEventType(EventType.valueOf(rs.getString("event_type")));
        outboxEvent.setSent(rs.getBoolean("sent"));
        outboxEvent.setEventId(UUID.fromString(rs.getString("event_id")));
        outboxEvent.setPayload(rs.getString("payload"));
        outboxEvent.setCreatedAt(rs.getTimestamp("created_at").toInstant());
        return outboxEvent;
    }
}
