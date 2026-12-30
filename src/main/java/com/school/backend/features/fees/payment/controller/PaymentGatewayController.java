package com.school.backend.features.fees.payment.controller;

import com.school.backend.common.dto.ApiResponse;
import com.school.backend.features.fees.entity.FeePaymentTransaction;
import com.school.backend.features.fees.entity.FeeRefund;
import com.school.backend.features.fees.payment.dto.PaymentDtos.CreateOrderRequest;
import com.school.backend.features.fees.payment.dto.PaymentDtos.GatewayRefundRequest;
import com.school.backend.features.fees.payment.dto.PaymentDtos.PaymentOrderResponse;
import com.school.backend.features.fees.payment.dto.PaymentDtos.ProviderInfo;
import com.school.backend.features.fees.payment.dto.PaymentDtos.VerifyPaymentRequest;
import com.school.backend.features.fees.payment.dto.PaymentDtos.WebhookAckResponse;
import com.school.backend.features.fees.payment.service.PaymentProcessingService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/fees/gateway")
@RequiredArgsConstructor
public class PaymentGatewayController {

    private final PaymentProcessingService paymentProcessingService;

    @GetMapping("/providers")
    public ApiResponse<List<ProviderInfo>> providers() {
        return ApiResponse.ok(paymentProcessingService.availableProviders());
    }

    @PostMapping("/orders")
    public ApiResponse<PaymentOrderResponse> createOrder(@Valid @RequestBody CreateOrderRequest request) {
        return ApiResponse.ok("Payment order created", paymentProcessingService.createOrder(request));
    }

    @PostMapping("/verify")
    public ApiResponse<FeePaymentTransaction> verify(@Valid @RequestBody VerifyPaymentRequest request) {
        return ApiResponse.ok("Payment verified and recorded", paymentProcessingService.verifyAndRecord(request));
    }

    @PostMapping("/refund")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN','PRINCIPAL')")
    public ApiResponse<FeeRefund> refund(@Valid @RequestBody GatewayRefundRequest request) {
        return ApiResponse.ok("Refund processed", paymentProcessingService.processRefund(request));
    }

    @PostMapping("/webhook/{provider}")
    public ApiResponse<WebhookAckResponse> webhook(
            @PathVariable String provider,
            @RequestBody String rawBody,
            @RequestHeader(value = "X-Razorpay-Signature", required = false) String razorpaySig,
            @RequestHeader(value = "X-Webhook-Signature", required = false) String genericSig) {
        String signature = razorpaySig != null ? razorpaySig : genericSig;
        return ApiResponse.ok(paymentProcessingService.handleWebhook(provider, rawBody, signature));
    }
}