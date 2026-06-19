package com.technokratos.agona.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.technokratos.agona.dtos.events.PaymentSucceededEvent;
import com.technokratos.agona.enums.OrderType;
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
public class PaymentSucceededConsumer {

    private final TransferService transferService;
    private final ObjectMapper objectMapper;

    @KafkaListener(
            topics = "${kafka.topics.payment-succeeded}",
            groupId = "${spring.kafka.consumer.group-id}"
    )
    public void handle(ConsumerRecord<String, String> record, Acknowledgment ack) {
        try {
            PaymentSucceededEvent event = objectMapper.readValue(record.value(), PaymentSucceededEvent.class);
            if (event.getOrderType() != OrderType.TRANSFER) {
                log.warn("Ignore payment event since order type is not TRANSFER");
                ack.acknowledge();
                return;
            }
            log.info("Payment succeeded for transfer: {}", event.getOrderId());
            transferService.confirm(event);
            ack.acknowledge();
        } catch (Exception e) {
            log.error("Failed to process payment-succeeded event: {}", record.value(), e);
        }
    }
}
