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

    @Operation(summary = "Initiate payment", description = "Create a YooKassa payment for an order (booking or transfer) and return the confirmation URL")
    @ApiResponse(responseCode = "201", description = "Payment initiated, confirmation URL returned")
    @ApiResponse(responseCode = "400", description = "Invalid request body")
    @ApiResponse(responseCode = "401", description = "Not authenticated")
    @ApiResponse(responseCode = "404", description = "Order not found")
    @ApiResponse(responseCode = "409", description = "Order is not in a payable state or already paid")
    @ApiResponse(responseCode = "503", description = "YooKassa unavailable")
    @PostMapping
    ResponseEntity<PaymentCreateResponse> create(@RequestBody @Valid PaymentCreateRequest request);

    @Operation(summary = "YooKassa payment webhook", description = "Receive payment status updates from YooKassa")
    @ApiResponse(responseCode = "200", description = "Webhook processed")
    @ApiResponse(responseCode = "400", description = "Malformed webhook payload")
    @PostMapping("/webhook")
    ResponseEntity<Void> webhook(@RequestBody YooKassaWebhookNotification notification);
}
