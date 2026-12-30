package com.school.backend.features.fees.payment.dto;

import com.school.backend.features.fees.entity.PaymentMode;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public final class PaymentDtos {

    private PaymentDtos() {}

    public record ProviderInfo(
            String providerCode,
            String displayName,
            PaymentMode defaultPaymentMode,
            boolean onlineCheckout,
            boolean configured) {}

    public record CreateOrderRequest(
            @NotBlank String providerCode,
            @NotNull Long invoiceId,
            @NotNull @DecimalMin("0.01") BigDecimal amount,
            String currency,
            String customerName,
            String customerEmail,
            String customerPhone) {}

    public record PaymentOrderResponse(
            String providerCode,
            Long invoiceId,
            String gatewayOrderId,
            BigDecimal amount,
            String currency,
            String publicKey,
            String checkoutPayloadJson) {}

    public record VerifyPaymentRequest(
            @NotBlank String providerCode,
            @NotNull Long invoiceId,
            @NotNull @DecimalMin("0.01") BigDecimal amount,
            PaymentMode paymentMode,
            String gatewayOrderId,
            @NotBlank String gatewayPaymentId,
            String signature,
            String remarks) {}

    public record GatewayVerifyResult(
            boolean verified,
            String referenceId,
            String failureReason) {}

    public record GatewayRefundRequest(
            @NotBlank String providerCode,
            @NotNull Long invoiceId,
            Long paymentTransactionId,
            @NotNull @DecimalMin("0.01") BigDecimal amount,
            @NotBlank String reason) {}

    public record GatewayRefundResult(
            boolean success,
            String refundReference,
            String status,
            String message) {}

    public record WebhookAckResponse(
            String providerCode,
            boolean accepted,
            String message) {}
}