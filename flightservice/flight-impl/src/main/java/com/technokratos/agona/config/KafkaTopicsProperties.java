package com.technokratos.agona.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "kafka.topics")
public class KafkaTopicsProperties {
    private String airportCreated;
    private String bookingCreated;
    private String bookingCancelled;
    private String bookingConfirmed;
    private String flightCancelled;
    private String flightRescheduled;
    private String paymentSucceeded;
    private String flightReminder;
    private String boardingPassGeneration;
    private String paymentRefund;
}