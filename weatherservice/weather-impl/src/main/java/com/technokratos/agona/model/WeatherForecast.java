package com.technokratos.agona.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;
import org.springframework.data.redis.core.index.Indexed;

import java.time.Instant;
import java.util.List;


@RedisHash(value = "weather-service:weather-forecast")
public class WeatherForecast {
    @Id
    private String id;
    @Indexed
    private String city;
    private Instant updatedAt;

    private List<DailySummary> days;

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public List<DailySummary> getDays() {
        return days;
    }

    public void setDays(List<DailySummary> days) {
        this.days = days;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
}
