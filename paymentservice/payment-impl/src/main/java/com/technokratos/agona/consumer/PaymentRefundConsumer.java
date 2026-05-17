package com.technokratos.agona.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.technokratos.agona.dtos.events.PaymentRefundEvent;
import com.technokratos.agona.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentRefundConsumer {

    private final ObjectMapper objectMapper;
    private final PaymentService paymentService;

    @KafkaListener(
            topics = "${kafka.topics.payment-refund}",
            groupId = "${spring.kafka.consumer.group-id}"
    )
    public void handle(ConsumerRecord<String, String> record, Acknowledgment ack) {
        try {
            PaymentRefundEvent event = objectMapper.readValue(record.value(), PaymentRefundEvent.class);
            log.info("Refund requested for orderId={} orderType={}",
                    event.getOrderId(), event.getOrderType());
            paymentService.refund(event);
        } catch (Exception e) {
            log.error("Error while processing payment-refund event {}", record.value(), e);
        } finally {
            ack.acknowledge();
        }
    }
}
