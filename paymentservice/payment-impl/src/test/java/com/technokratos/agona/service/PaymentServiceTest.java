package com.technokratos.agona.service;

import com.technokratos.agona.client.YooKassaClient;
import com.technokratos.agona.config.KafkaTopicsProperties;
import com.technokratos.agona.dtos.events.PaymentRefundEvent;
import com.technokratos.agona.dtos.request.PaymentCreateRequest;
import com.technokratos.agona.dtos.response.PaymentCreateResponse;
import com.technokratos.agona.dtos.yookassa.YooKassaConfirmation;
import com.technokratos.agona.dtos.yookassa.YooKassaPaymentResponse;
import com.technokratos.agona.dtos.yookassa.YooKassaWebhookNotification;
import com.technokratos.agona.dtos.yookassa.YooKassaWebhookObject;
import com.technokratos.agona.enums.OrderType;
import com.technokratos.agona.enums.PaymentStatus;
import com.technokratos.agona.kafka.OutboxWriter;
import com.technokratos.agona.model.Payment;
import com.technokratos.agona.repository.PaymentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    private PaymentRepository paymentRepository;
    @Mock
    private YooKassaClient yooKassaClient;
    @Mock
    private OutboxWriter outboxWriter;

    private KafkaTopicsProperties topics;
    private PaymentService paymentService;

    @BeforeEach
    void setUp() {
        topics = new KafkaTopicsProperties();
        topics.setPaymentSucceeded("payment-succeeded");
        topics.setPaymentRefund("payment-refund");
        paymentService = new PaymentService(paymentRepository, yooKassaClient, outboxWriter, topics);
    }

    @Test
    void createPersistsPendingPaymentAndReturnsConfirmationUrl() {
        UUID paymentId = UUID.randomUUID();
        UUID orderId = UUID.randomUUID();
        PaymentCreateRequest request = PaymentCreateRequest.builder()
                .orderId(orderId)
                .orderType(OrderType.BOOKING)
                .amount(new BigDecimal("1200.00"))
                .returnUrl("https://example.test/return")
                .build();

        when(paymentRepository.save(any(Payment.class))).thenAnswer(invocation -> {
            Payment payment = invocation.getArgument(0);
            payment.setId(paymentId);
            return payment;
        });
        when(yooKassaClient.createPayment(any(), anyString(), anyString(), eq(paymentId)))
                .thenReturn(YooKassaPaymentResponse.builder()
                        .id("yk-payment")
                        .confirmation(YooKassaConfirmation.builder()
                                .confirmationUrl("https://pay.test/confirm")
                                .build())
                        .build());

        PaymentCreateResponse response = paymentService.create(request);

        assertThat(response.getPaymentId()).isEqualTo(paymentId);
        assertThat(response.getConfirmationUrl()).isEqualTo("https://pay.test/confirm");
        ArgumentCaptor<Payment> paymentCaptor = ArgumentCaptor.forClass(Payment.class);
        verify(paymentRepository).save(paymentCaptor.capture());
        assertThat(paymentCaptor.getValue().getStatus()).isEqualTo(PaymentStatus.PENDING);
        assertThat(paymentCaptor.getValue().getOrderId()).isEqualTo(orderId);
        assertThat(paymentCaptor.getValue().getYookassaPaymentId()).isEqualTo("yk-payment");
    }

    @Test
    void paymentSucceededWebhookMarksPaymentAndWritesOutboxEvent() {
        Payment payment = payment(PaymentStatus.PENDING);
        when(paymentRepository.findByYookassaPaymentId("yk-payment")).thenReturn(Optional.of(payment));

        paymentService.handleWebhook(webhook("payment.succeeded", "yk-payment"));

        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.SUCCEEDED);
        assertThat(payment.getPaidAt()).isNotNull();
        verify(outboxWriter).write(eq("payment-succeeded"), eq("payment"), eq(payment.getId().toString()),
                eq(payment.getOrderId().toString()), any());
    }

    @Test
    void paymentSucceededWebhookIsIdempotentForNonPendingPayment() {
        Payment payment = payment(PaymentStatus.SUCCEEDED);
        payment.setPaidAt(Instant.now());
        when(paymentRepository.findByYookassaPaymentId("yk-payment")).thenReturn(Optional.of(payment));

        paymentService.handleWebhook(webhook("payment.succeeded", "yk-payment"));

        verifyNoInteractions(outboxWriter);
    }

    @Test
    void refundSkipsWhenSucceededPaymentIsMissing() {
        PaymentRefundEvent event = PaymentRefundEvent.builder()
                .orderId(UUID.randomUUID())
                .orderType(OrderType.TRANSFER)
                .build();
        when(paymentRepository.findByOrderIdAndOrderTypeAndStatus(
                event.getOrderId(), event.getOrderType(), PaymentStatus.SUCCEEDED))
                .thenReturn(Optional.empty());

        paymentService.refund(event);

        verifyNoInteractions(yooKassaClient);
    }

    @Test
    void refundCallsYooKassaForSucceededPayment() {
        Payment payment = payment(PaymentStatus.SUCCEEDED);
        PaymentRefundEvent event = PaymentRefundEvent.builder()
                .orderId(payment.getOrderId())
                .orderType(payment.getOrderType())
                .build();
        when(paymentRepository.findByOrderIdAndOrderTypeAndStatus(
                event.getOrderId(), event.getOrderType(), PaymentStatus.SUCCEEDED))
                .thenReturn(Optional.of(payment));

        paymentService.refund(event);

        verify(yooKassaClient).refundPayment(eq("yk-payment"), eq(new BigDecimal("500.00")), any(UUID.class));
    }

    private static Payment payment(PaymentStatus status) {
        return Payment.builder()
                .id(UUID.randomUUID())
                .yookassaPaymentId("yk-payment")
                .orderId(UUID.randomUUID())
                .orderType(OrderType.BOOKING)
                .amount(new BigDecimal("500.00"))
                .status(status)
                .createdAt(Instant.now())
                .build();
    }

    private static YooKassaWebhookNotification webhook(String event, String paymentId) {
        return YooKassaWebhookNotification.builder()
                .event(event)
                .object(YooKassaWebhookObject.builder().id(paymentId).build())
                .build();
    }
}
