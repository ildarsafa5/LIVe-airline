package com.technokratos.agona.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;

@Data
@Configuration
@ConfigurationProperties(prefix = "transfer.coefficient")
public class TransferCoefficientsProperties {
    private BigDecimal economy;
    private BigDecimal comfort;
    private BigDecimal business;
    private BigDecimal premium;
}
