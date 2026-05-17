package com.technokratos.agona.model;

import com.technokratos.agona.enums.SeatClass;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(uniqueConstraints =  @UniqueConstraint(columnNames = {
        "aircraft_id", "seat_number"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AircraftSeat {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(length = 4, nullable = false)
    private String seatNumber;

    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    private SeatClass seatClass;

    @Column(nullable = false)
    private BigDecimal extraPrice;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "aircraft_id", nullable = false)
    private Aircraft aircraft;
}
