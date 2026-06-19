package com.technokratos.agona.controller;

import com.technokratos.agona.api.PaymentApi;
import com.technokratos.agona.dtos.request.PaymentCreateRequest;
import com.technokratos.agona.dtos.response.PaymentCreateResponse;
import com.technokratos.agona.dtos.yookassa.YooKassaWebhookNotification;
import com.technokratos.agona.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class PaymentController implements PaymentApi {

    private final PaymentService paymentService;

    @Override
    public ResponseEntity<PaymentCreateResponse> create(PaymentCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(paymentService.create(request));
    }

    @Override
    public ResponseEntity<Void> webhook(YooKassaWebhookNotification notification) {
        paymentService.handleWebhook(notification);
        return ResponseEntity.ok().build();
    }
}
