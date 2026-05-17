package com.technokratos.agona.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.technokratos.agona.dtos.events.BoardingPassGenerationEvent;
import com.technokratos.agona.dtos.events.PaymentSucceededEvent;
import com.technokratos.agona.service.BoardingPassService;
import com.technokratos.agona.service.BookingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class BoardingPassConsumer {

    private final BoardingPassService boardingPassService;
    private final ObjectMapper objectMapper;

    @KafkaListener(
            topics = "${kafka.topics.boarding-pass-generation}",
            groupId = "${spring.kafka.consumer.group-id}"
    )
    public void handle(ConsumerRecord<String, String> record, Acknowledgment ack) {
        try {
            BoardingPassGenerationEvent event = objectMapper.readValue(record.value(), BoardingPassGenerationEvent.class);
            log.info("Get request to generate boarding pass: {}", event.getBookingId());
            boardingPassService.generate(event.getBookingId());
            ack.acknowledge();
        } catch (Exception e) {
            log.error("Failed to process boarding-pass-generation event: {}", record.value(), e);
        }

    }

}
