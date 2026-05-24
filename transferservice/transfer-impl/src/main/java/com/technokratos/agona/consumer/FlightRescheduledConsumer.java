package com.technokratos.agona.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.technokratos.agona.dtos.events.FlightRescheduledEvent;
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
public class FlightRescheduledConsumer {

    private final TransferService transferService;
    private final ObjectMapper objectMapper;

    @KafkaListener(
            topics = "${kafka.topics.flight-rescheduled}",
            groupId = "${spring.kafka.consumer.group-id}"
    )
    public void handle(ConsumerRecord<String, String> record, Acknowledgment ack) {
        try {
            FlightRescheduledEvent event = objectMapper.readValue(record.value(), FlightRescheduledEvent.class);
            log.info("Flight rescheduled for booking: {}", event.getBookingId());
            transferService.reschedule(event);
            ack.acknowledge();
        } catch (Exception e) {
            log.error("Failed to process flight-rescheduled event: {}", record.value(), e);
        }
    }
}
