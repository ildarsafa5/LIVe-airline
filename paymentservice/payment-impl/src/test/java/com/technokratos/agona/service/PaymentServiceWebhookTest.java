package com.technokratos.agona.service;

import com.technokratos.agona.client.YooKassaClient;
import com.technokratos.agona.config.KafkaTopicsProperties;
import com.technokratos.agona.dtos.events.PaymentRefundEvent;
import com.technokratos.agona.dtos.yookassa.YooKassaAmount;
import com.technokratos.agona.dtos.yookassa.YooKassaWebhookNotification;
import com.technokratos.agona.dtos.yookassa.YooKassaWebhookObject;
import com.technokratos.agona.enums.OrderType;
import com.technokratos.agona.enums.PaymentStatus;
import com.technokratos.agona.exception.PaymentNotFoundException;
import com.technokratos.agona.kafka.OutboxWriter;
import com.technokratos.agona.model.Payment;
import com.technokratos.agona.repository.PaymentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceWebhookTest {

    @Mock private PaymentRepository paymentRepository;
    @Mock private YooKassaClient yooKassaClient;
    @Mock private OutboxWriter outboxWriter;

    private final KafkaTopicsProperties topics = new KafkaTopicsProperties();

    private PaymentService service;

    @BeforeEach
    void setUp() {
        topics.setPaymentSucceeded("payment-succeeded");
        service = new PaymentService(paymentRepository, yooKassaClient, outboxWriter, topics);
    }

    private static YooKassaWebhookNotification notification(String event, String yookassaPaymentId) {
        return YooKassaWebhookNotification.builder()
                .type("notification")
                .event(event)
                .object(YooKassaWebhookObject.builder()
                        .id(yookassaPaymentId)
                        .status("succeeded")
                        .amount(YooKassaAmount.builder().value("100.00").currency("RUB").build())
                        .build())
                .build();
    }

    @Test
    void handleWebhookIgnoresNullPayload() {
        service.handleWebhook(null);
        verifyNoInteractions(paymentRepository, outboxWriter);
    }

    @Test
    void handleWebhookIgnoresEmptyObject() {
        YooKassaWebhookNotification n = YooKassaWebhookNotification.builder()
                .type("notification").event("payment.succeeded").build();
        service.handleWebhook(n);
        verifyNoInteractions(paymentRepository);
    }

    @Test
    void handleWebhookIgnoresUnknownEvent() {
        YooKassaWebhookNotification n = notification("unknown.event", "yk-1");
        service.handleWebhook(n);
        verifyNoInteractions(paymentRepository);
    }

    @Test
    void paymentSucceededMarksPaidAndWritesOutbox() {
        Payment payment = pending();
        when(paymentRepository.findByYookassaPaymentId("yk-1")).thenReturn(Optional.of(payment));

        service.handleWebhook(notification("payment.succeeded", "yk-1"));

        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.SUCCEEDED);
        assertThat(payment.getPaidAt()).isNotNull();
        verify(outboxWriter).write(eq("payment-succeeded"), eq("payment"),
                eq(payment.getId().toString()), eq(payment.getOrderId().toString()), any());
    }

    @Test
    void paymentSucceededSkipsNonPending() {
        Payment payment = pending();
        payment.setStatus(PaymentStatus.SUCCEEDED);
        when(paymentRepository.findByYookassaPaymentId("yk-1")).thenReturn(Optional.of(payment));

        service.handleWebhook(notification("payment.succeeded", "yk-1"));

        verify(outboxWriter, never()).write(any(), any(), any(), any(), any());
    }

    @Test
    void paymentSucceededThrowsWhenPaymentMissing() {
        when(paymentRepository.findByYookassaPaymentId("yk-1")).thenReturn(Optional.empty());
        YooKassaWebhookNotification n = notification("payment.succeeded", "yk-1");

        assertThatThrownBy(() -> service.handleWebhook(n))
                .isInstanceOf(PaymentNotFoundException.class);
    }

    @Test
    void paymentCanceledChangesStatus() {
        Payment payment = pending();
        when(paymentRepository.findByYookassaPaymentId("yk-1")).thenReturn(Optional.of(payment));

        service.handleWebhook(notification("payment.canceled", "yk-1"));

        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.CANCELLED);
    }

    @Test
    void paymentCanceledSkipsNonPending() {
        Payment payment = pending();
        payment.setStatus(PaymentStatus.SUCCEEDED);
        when(paymentRepository.findByYookassaPaymentId("yk-1")).thenReturn(Optional.of(payment));

        service.handleWebhook(notification("payment.canceled", "yk-1"));

        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.SUCCEEDED);
    }

    @Test
    void refundSucceededSetsRefundedStatus() {
        Payment payment = pending();
        payment.setStatus(PaymentStatus.SUCCEEDED);
        when(paymentRepository.findByYookassaPaymentId("yk-1")).thenReturn(Optional.of(payment));

        service.handleWebhook(notification("refund.succeeded", "yk-1"));

        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.REFUNDED);
    }

    @Test
    void refundSucceededIsIdempotent() {
        Payment payment = pending();
        payment.setStatus(PaymentStatus.REFUNDED);
        when(paymentRepository.findByYookassaPaymentId("yk-1")).thenReturn(Optional.of(payment));

        service.handleWebhook(notification("refund.succeeded", "yk-1"));

        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.REFUNDED);
    }

    @Test
    void refundCallsYooKassaWhenSucceededPaymentExists() {
        Payment payment = pending();
        payment.setStatus(PaymentStatus.SUCCEEDED);
        payment.setYookassaPaymentId("yk-9");
        PaymentRefundEvent event = PaymentRefundEvent.builder()
                .orderId(payment.getOrderId()).orderType(payment.getOrderType()).build();
        when(paymentRepository.findByOrderIdAndOrderTypeAndStatus(
                payment.getOrderId(), payment.getOrderType(), PaymentStatus.SUCCEEDED))
                .thenReturn(Optional.of(payment));

        service.refund(event);

        verify(yooKassaClient).refundPayment(eq("yk-9"), eq(payment.getAmount()), any(UUID.class));
    }

    @Test
    void refundIsNoopWhenNoSucceededPayment() {
        PaymentRefundEvent event = PaymentRefundEvent.builder()
                .orderId(UUID.randomUUID()).orderType(OrderType.BOOKING).build();
        when(paymentRepository.findByOrderIdAndOrderTypeAndStatus(any(), any(), any()))
                .thenReturn(Optional.empty());

        service.refund(event);

        verifyNoInteractions(yooKassaClient);
    }

    private static Payment pending() {
        Payment p = new Payment();
        p.setId(UUID.randomUUID());
        p.setOrderId(UUID.randomUUID());
        p.setOrderType(OrderType.BOOKING);
        p.setAmount(new BigDecimal("100.00"));
        p.setStatus(PaymentStatus.PENDING);
        p.setYookassaPaymentId("yk-1");
        return p;
    }
}
