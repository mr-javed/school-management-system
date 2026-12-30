package com.school.backend.features.fees.payment.gateway.impl;

import com.school.backend.common.exception.BusinessRuleException;
import com.school.backend.features.fees.entity.PaymentMode;
import com.school.backend.features.fees.payment.dto.PaymentDtos.CreateOrderRequest;
import com.school.backend.features.fees.payment.dto.PaymentDtos.GatewayRefundResult;
import com.school.backend.features.fees.payment.dto.PaymentDtos.GatewayVerifyResult;
import com.school.backend.features.fees.payment.dto.PaymentDtos.PaymentOrderResponse;
import com.school.backend.features.fees.payment.dto.PaymentDtos.VerifyPaymentRequest;
import com.school.backend.features.fees.payment.gateway.PaymentGateway;
import java.math.BigDecimal;
import org.springframework.stereotype.Component;

@Component
public class OfflineManualPaymentGateway implements PaymentGateway {

    @Override
    public String providerCode() {
        return "MANUAL";
    }

    @Override
    public String displayName() {
        return "Cash / Cheque / Counter UPI";
    }

    @Override
    public PaymentMode defaultPaymentMode() {
        return PaymentMode.CASH;
    }

    @Override
    public boolean supportsOnlineCheckout() {
        return false;
    }

    @Override
    public boolean isConfigured() {
        return true;
    }

    @Override
    public PaymentOrderResponse createOrder(CreateOrderRequest request, String receiptNumber) {
        throw new BusinessRuleException("Online order creation is not used for MANUAL counter payments.");
    }

    @Override
    public GatewayVerifyResult verifyPayment(VerifyPaymentRequest request) {
        return new GatewayVerifyResult(true, request.gatewayPaymentId(), null);
    }

    @Override
    public boolean verifyWebhookSignature(String rawPayload, String signatureHeader) {
        return false;
    }

    @Override
    public GatewayRefundResult refund(String gatewayPaymentId, BigDecimal amount, String reason) {
        return new GatewayRefundResult(
                true, "MAN-REF-" + System.currentTimeMillis(), "PROCESSED", "Manual refund logged");
    }
}