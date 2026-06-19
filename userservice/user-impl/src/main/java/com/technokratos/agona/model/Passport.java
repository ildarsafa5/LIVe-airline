package com.technokratos.agona.model;

import jakarta.persistence.*;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "passports")
public class Passport {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "passport_id")
    private UUID passportId;
    @Column(nullable = false)
    private String series;
    @Column(nullable = false)
    private String number;
    @Column(name = "date_of_issue", nullable = false)
    private LocalDate dateOfIssue;
    @Column(name = "created_at",nullable = false)
    private Instant createdAt;
    @Column(name = "updated_at")
    private Instant updatedAt;


    public UUID getPassportId() {
        return passportId;
    }

    public void setPassportId(UUID passportId) {
        this.passportId = passportId;
    }

    public String getNumber() {
        return number;
    }

    public void setNumber(String number) {
        this.number = number;
    }

    public String getSeries() {
        return series;
    }

    public void setSeries(String series) {
        this.series = series;
    }

    public LocalDate getDateOfIssue() {
        return dateOfIssue;
    }

    public void setDateOfIssue(LocalDate dateOfIssue) {
        this.dateOfIssue = dateOfIssue;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
}
