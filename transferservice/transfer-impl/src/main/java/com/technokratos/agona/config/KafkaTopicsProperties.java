package com.technokratos.agona.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "kafka.topics")
public class KafkaTopicsProperties {
    private String transferConfirmed;
    private String transferCancelled;
    private String paymentSucceeded;
    private String paymentRefund;
}