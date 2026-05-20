package com.technokratos.agona.repository;

import com.technokratos.agona.model.OutboxEvent;
import com.technokratos.agona.rowmapper.OutboxEventRowMapper;
import org.postgresql.util.PGobject;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Repository
public class OutboxEventRepository {

    private final JdbcTemplate jdbcTemplate;
    private final OutboxEventRowMapper outboxEventRowMapper;

    public OutboxEventRepository(JdbcTemplate jdbcTemplate, OutboxEventRowMapper outboxEventRowMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.outboxEventRowMapper = outboxEventRowMapper;
    }

    public OutboxEvent save(OutboxEvent outboxEvent) {
        if (outboxEvent.getEventId() == null) {
            KeyHolder keyHolder = new GeneratedKeyHolder();
            String sql = "insert into outbox_events " +
                    "(event_type,created_at,sent,payload) " +
                    "values (?,?,?,?)";

            jdbcTemplate.update(con -> {
                PreparedStatement ps = con.prepareStatement(sql, new String[]{"event_id"});
                ps.setString(1,outboxEvent.getEventType().name());
                ps.setTimestamp(2, Timestamp.from(outboxEvent.getCreatedAt()));
                ps.setBoolean(3, outboxEvent.isSent());
                PGobject jsonObject = new PGobject();
                jsonObject.setType("jsonb");
                jsonObject.setValue(outboxEvent.getPayload());
                ps.setObject(4, jsonObject);
                return ps;
            },keyHolder);

            Map<String,Object> keys = keyHolder.getKeys();
            if (keys != null && keys.containsKey("event_id")) {
                outboxEvent.setEventId((UUID)keys.get("event_id"));
            }
            return outboxEvent;
        } else {
            String sql = "update outbox_events " +
                    "set event_type=?,sent=?,payload=? " +
                    "where event_id=?";
            PGobject jsonObject = new PGobject();
            try {
                jsonObject.setType("jsonb");
                jsonObject.setValue(outboxEvent.getPayload());
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }

            jdbcTemplate.update(sql,
                    outboxEvent.getEventType().name(),
                    outboxEvent.isSent(),
                    jsonObject,
                    outboxEvent.getEventId());
            return outboxEvent;
        }
    }

    public List<OutboxEvent> findTop100BySentFalseOrderByCreatedAt() {
        String sql = "select * " +
                "from outbox_events " +
                "where sent=false " +
                "order by created_at " +
                "limit 100";
        return jdbcTemplate.query(sql, outboxEventRowMapper);
    }




}
