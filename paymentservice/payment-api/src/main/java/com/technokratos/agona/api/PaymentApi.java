package com.technokratos.agona.api;

import com.technokratos.agona.dtos.request.PaymentCreateRequest;
import com.technokratos.agona.dtos.response.PaymentCreateResponse;
import com.technokratos.agona.dtos.yookassa.YooKassaWebhookNotification;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Payments", description = "Payment management API")
@RequestMapping("/api/payments")
public interface PaymentApi {

    @Operation(summary = "Initiate payment")
    @ApiResponse(responseCode = "201", description = "Payment initiated")
    @PostMapping
    ResponseEntity<PaymentCreateResponse> create(@RequestBody @Valid PaymentCreateRequest request);

    @Operation(summary = "YooKassa payment webhook")
    @ApiResponse(responseCode = "200", description = "Webhook processed")
    @PostMapping("/webhook")
    ResponseEntity<Void> webhook(@RequestBody YooKassaWebhookNotification notification);
}
