package com.technokratos.agona.client;

import com.technokratos.agona.config.YooKassaProperties;
import com.technokratos.agona.dtos.yookassa.*;
import com.technokratos.agona.exception.YooKassaException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

@Slf4j
@Component
public class YooKassaClient {

    private final RestClient restClient;

    public YooKassaClient(YooKassaProperties properties) {
        this.restClient = RestClient.builder()
                .baseUrl(properties.getUrl())
                .defaultHeaders(headers -> {
                    headers.setBasicAuth(properties.getShopId(), properties.getSecretKey());
                    headers.setContentType(MediaType.APPLICATION_JSON);
                })
                .build();
    }

    public YooKassaPaymentResponse createPayment(BigDecimal amount, String returnUrl,
                                                 String description, UUID idempotencyKey) {

        YooKassaCreatePaymentRequest request = YooKassaCreatePaymentRequest.builder()
                .amount(YooKassaAmount.builder()
                        .value(amount.setScale(2, RoundingMode.HALF_UP).toPlainString())
                        .currency("RUB")
                        .build())
                .capture(true)
                .confirmation(YooKassaConfirmation.builder()
                        .type("redirect")
                        .returnUrl(returnUrl)
                        .build())
                .description(description)
                .build();

        try {
            return restClient.post()
                    .uri("/payments")
                    .header("Idempotence-Key", idempotencyKey.toString())
                    .body(request)
                    .retrieve()
                    .body(YooKassaPaymentResponse.class);
        } catch (RestClientException e) {
            log.error("YooKassa createPayment failed", e);
            throw new YooKassaException("Failed to create payment in YooKassa");
        }
    }

    public void refundPayment(String yookassaPaymentId, BigDecimal amount, UUID idempotencyKey) {
        YooKassaRefundRequest request = YooKassaRefundRequest.builder()
                .paymentId(yookassaPaymentId)
                .amount(YooKassaAmount.builder()
                        .value(amount.setScale(2, RoundingMode.HALF_UP).toPlainString())
                        .currency("RUB")
                        .build())
                .build();

        try {
            restClient.post()
                    .uri("/refunds")
                    .header("Idempotence-Key", idempotencyKey.toString())
                    .body(request)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException e) {
            log.error("YooKassa refund failed for payment {}", yookassaPaymentId, e);
            throw new YooKassaException("Failed to refund payment in YooKassa");
        }
    }
}