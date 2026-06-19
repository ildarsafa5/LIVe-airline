package com.technokratos.agona.repository;

import com.technokratos.agona.enums.OrderType;
import com.technokratos.agona.enums.PaymentStatus;
import com.technokratos.agona.model.Payment;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Testcontainers(disabledWithoutDocker = true)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class PaymentRepositoryIT {

    @Container
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine");

    @DynamicPropertySource
    static void datasourceProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
    }

    @Autowired
    private PaymentRepository paymentRepository;

    @Test
    void liquibaseSchemaSupportsPaymentLookups() {
        UUID orderId = UUID.randomUUID();
        Payment payment = Payment.builder()
                .orderId(orderId)
                .orderType(OrderType.BOOKING)
                .amount(new BigDecimal("1000.00"))
                .status(PaymentStatus.SUCCEEDED)
                .yookassaPaymentId("yk-payment")
                .createdAt(Instant.now())
                .build();

        Payment saved = paymentRepository.saveAndFlush(payment);

        assertThat(saved.getId()).isNotNull();
        assertThat(paymentRepository.findByYookassaPaymentId("yk-payment")).contains(saved);
        assertThat(paymentRepository.findByOrderIdAndOrderTypeAndStatus(
                orderId, OrderType.BOOKING, PaymentStatus.SUCCEEDED)).contains(saved);
    }
}
