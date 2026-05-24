package com.technokratos.agona.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.technokratos.agona.dtos.events.FlightCancelledEvent;
import com.technokratos.agona.service.TransferService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class FlightCancelledConsumer {

    private final TransferService transferService;
    private final ObjectMapper objectMapper;

    @KafkaListener(
            topics = "${kafka.topics.flight-cancelled}",
            groupId = "${spring.kafka.consumer.group-id}"
    )
    public void handle(ConsumerRecord<String, String> record, Acknowledgment ack) {
        try {
            FlightCancelledEvent event = objectMapper.readValue(record.value(), FlightCancelledEvent.class);
            log.info("Flight cancelled for booking: {}", event.getBookingId());
            transferService.cancelByFlight(event);
            ack.acknowledge();
        } catch (Exception e) {
            log.error("Failed to process flight-cancelled event: {}", record.value(), e);
        }
    }
}
