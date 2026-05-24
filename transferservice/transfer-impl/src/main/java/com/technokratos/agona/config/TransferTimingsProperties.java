package com.technokratos.agona.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Data
@Configuration
@ConfigurationProperties(prefix = "transfer.timing")
public class TransferTimingsProperties {
    private Duration pickupBeforeDeparture;
    private Duration busyWindow;
}
