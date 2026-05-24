package com.technokratos.agona.model;

import com.technokratos.agona.enums.Day;
import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.time.LocalTime;
import java.util.UUID;

@Entity
@Table(name = "working_hours")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class WorkingHours {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cabbie_id", nullable = false)
    private Cabbie cabbie;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Day dayOfWeek;

    @Column(nullable = false)
    private LocalTime startTime;

    @Column(nullable = false)
    private LocalTime endTime;

    private Instant createdAt;
}
