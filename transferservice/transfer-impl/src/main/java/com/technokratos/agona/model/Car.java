package com.technokratos.agona.model;

import com.technokratos.agona.enums.CarClass;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Car {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cabbie_id", nullable = false, unique = true)
    private Cabbie cabbie;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CarClass carClass;

    @Column(nullable = false, length = 100)
    private String model;

    @Column(nullable = false, length = 20)
    private String plateNumber;

    private Instant createdAt;


}
