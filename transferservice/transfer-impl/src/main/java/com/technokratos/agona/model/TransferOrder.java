package com.technokratos.agona.model;

import com.technokratos.agona.enums.CarClass;
import com.technokratos.agona.enums.TransferDirection;
import com.technokratos.agona.enums.TransferStatus;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "transfer_order")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TransferOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID clientAccountId;

    @Column(nullable = false)
    private String userEmail;

    @Column(nullable = false)
    private UUID bookingId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cabbie_id")
    private Cabbie cabbie;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "car_id")
    private Car car;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TransferDirection direction;

    @Column(nullable = false, columnDefinition = "text")
    private String address;

    @Column(nullable = false, length = 100)
    private String city;

    @Column(nullable = false, length = 3)
    private String airportCode;

    @Column(nullable = false, length = 6)
    private String scheduledOffset;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CarClass carClass;

    @Column(nullable = false)
    private Instant scheduledAt;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private TransferStatus status = TransferStatus.PENDING;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column
    private Instant confirmedAt;

    @PrePersist
    void onCreate() {
        if (createdAt == null) createdAt = Instant.now();
    }

}
