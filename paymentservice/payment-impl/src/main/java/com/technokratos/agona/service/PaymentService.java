package com.technokratos.agona.service;

import com.technokratos.agona.client.YooKassaClient;
import com.technokratos.agona.config.KafkaTopicsProperties;
import com.technokratos.agona.dtos.events.PaymentRefundEvent;
import com.technokratos.agona.dtos.events.PaymentSucceededEvent;
import com.technokratos.agona.dtos.request.PaymentCreateRequest;
import com.technokratos.agona.dtos.response.PaymentCreateResponse;
import com.technokratos.agona.dtos.yookassa.YooKassaPaymentResponse;
import com.technokratos.agona.dtos.yookassa.YooKassaWebhookNotification;
import com.technokratos.agona.enums.OrderType;
import com.technokratos.agona.enums.PaymentStatus;
import com.technokratos.agona.exception.PaymentNotFoundException;
import com.technokratos.agona.kafka.OutboxWriter;
import com.technokratos.agona.model.Payment;
import com.technokratos.agona.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final YooKassaClient yooKassaClient;
    private final OutboxWriter outboxWriter;
    private final KafkaTopicsProperties topics;

    @Transactional
    public PaymentCreateResponse create(PaymentCreateRequest request) {
        Instant now = Instant.now();

        Payment payment = Payment.builder()
                .orderId(request.getOrderId())
                .orderType(request.getOrderType())
                .amount(request.getAmount())
                .status(PaymentStatus.PENDING)
                .createdAt(now)
                .build();

        payment = paymentRepository.save(payment);

        String description = buildDescription(payment);
        YooKassaPaymentResponse response = yooKassaClient.createPayment(
                payment.getAmount(),
                request.getReturnUrl(),
                description,
                payment.getId()
        );

        payment.setYookassaPaymentId(response.getId());

        return PaymentCreateResponse.builder()
                .paymentId(payment.getId())
                .confirmationUrl(response.getConfirmation().getConfirmationUrl())
                .build();
    }

    @Transactional
    public void handleWebhook(YooKassaWebhookNotification notification) {
        String event = notification.getEvent();
        String yookassaPaymentId = notification.getObject().getId();

        log.info("Received YooKassa webhook: event={}, paymentId={}", event, yookassaPaymentId);

        switch (event) {
            case "payment.succeeded" -> handlePaymentSucceeded(yookassaPaymentId);
            case "payment.canceled" -> handlePaymentCanceled(yookassaPaymentId);
            case "refund.succeeded" -> handleRefundSucceeded(yookassaPaymentId);
            default -> log.warn("Unknown YooKassa event: {}", event);
        }
    }

    private void handlePaymentSucceeded(String yookassaPaymentId) {
        Payment payment = paymentRepository.findByYookassaPaymentId(yookassaPaymentId)
                .orElseThrow(() -> new PaymentNotFoundException(yookassaPaymentId));

        if (payment.getStatus() != PaymentStatus.PENDING) {
            log.warn("Payment {} is not PENDING, skipping. Status: {}", payment.getId(), payment.getStatus());
            return;
        }

        payment.setStatus(PaymentStatus.SUCCEEDED);
        payment.setPaidAt(Instant.now());

        PaymentSucceededEvent event = PaymentSucceededEvent.builder()
                .paymentId(payment.getId())
                .orderId(payment.getOrderId())
                .orderType(payment.getOrderType())
                .amount(payment.getAmount())
                .paidAt(payment.getPaidAt())
                .build();

        outboxWriter.write(
                topics.getPaymentSucceeded(),
                "payment",
                payment.getId().toString(),
                payment.getOrderId().toString(),
                event
        );
    }

    private void handlePaymentCanceled(String yookassaPaymentId) {
        Payment payment = paymentRepository.findByYookassaPaymentId(yookassaPaymentId)
                .orElseThrow(() -> new PaymentNotFoundException(yookassaPaymentId));

        if (payment.getStatus() != PaymentStatus.PENDING) {
            log.warn("Payment {} is not PENDING, skipping cancel. Status: {}", payment.getId(), payment.getStatus());
            return;
        }

        payment.setStatus(PaymentStatus.CANCELLED);
    }

    private void handleRefundSucceeded(String yookassaPaymentId) {
        Payment payment = paymentRepository.findByYookassaPaymentId(yookassaPaymentId)
                .orElseThrow(() -> new PaymentNotFoundException(yookassaPaymentId));

        if (payment.getStatus() == PaymentStatus.REFUNDED) {
            return;
        }

        payment.setStatus(PaymentStatus.REFUNDED);
    }

    private String buildDescription(Payment payment) {
        return "Оплата %s #%s".formatted(
                payment.getOrderType() == OrderType.BOOKING ? "бронирования" : "трансфера",
                payment.getOrderId()
        );
    }

    public void refund(PaymentRefundEvent event) {
        Payment payment = paymentRepository.findByOrderIdAndOrderTypeAndStatus(
                event.getOrderId(),
                event.getOrderType(),
                PaymentStatus.SUCCEEDED
        ).orElse(null);

        if (payment == null) {
            log.warn("No succeeded payment found for orderId={} orderType={}, skipping refund",
                    event.getOrderId(), event.getOrderType());
            return;
        }

        yooKassaClient.refundPayment(
                payment.getYookassaPaymentId(),
                payment.getAmount(),
                UUID.randomUUID());
    }
}