package com.technokratos.agona.repository;

import com.technokratos.agona.enums.OrderType;
import com.technokratos.agona.enums.PaymentStatus;
import com.technokratos.agona.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, UUID> {
     Optional<Payment> findByYookassaPaymentId(String yookassaPaymentId);
     Optional<Payment> findByOrderIdAndOrderTypeAndStatus(UUID orderId, OrderType orderType, PaymentStatus status);
}
