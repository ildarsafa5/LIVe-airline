package com.technokratos.agona.model;

import jakarta.persistence.*;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "travel_passports")
public class TravelPassport {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "t_passport_id")
    private UUID tPassportId;
    @Column(nullable = false)
    private String series;
    @Column(nullable = false)
    private String number;
    @Column(name = "date_of_issue",nullable = false)
    private LocalDate dateOfIssue;
    @Column(name = "date_of_expiry",nullable = false)
    private LocalDate dateOfExpiry;
    @Column(name = "created_at",nullable = false)
    private Instant createdAt;
    @Column(name = "updated_at")
    private Instant updatedAt;

    public UUID getTPassportId() {
        return tPassportId;
    }

    public void setTPassportId(UUID tPassportId) {
        this.tPassportId = tPassportId;
    }

    public String getNumber() {
        return number;
    }

    public void setNumber(String number) {
        this.number = number;
    }

    public LocalDate getDateOfIssue() {
        return dateOfIssue;
    }

    public void setDateOfIssue(LocalDate dateOfIssue) {
        this.dateOfIssue = dateOfIssue;
    }

    public String getSeries() {
        return series;
    }

    public void setSeries(String series) {
        this.series = series;
    }

    public LocalDate getDateOfExpiry() {
        return dateOfExpiry;
    }

    public void setDateOfExpiry(LocalDate dateOfExpiry) {
        this.dateOfExpiry = dateOfExpiry;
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
