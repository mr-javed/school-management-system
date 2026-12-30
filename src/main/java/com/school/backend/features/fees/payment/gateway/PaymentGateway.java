package com.school.backend.features.fees.payment.gateway;

import com.school.backend.features.fees.entity.PaymentMode;
import com.school.backend.features.fees.payment.dto.PaymentDtos.CreateOrderRequest;
import com.school.backend.features.fees.payment.dto.PaymentDtos.GatewayRefundResult;
import com.school.backend.features.fees.payment.dto.PaymentDtos.GatewayVerifyResult;
import com.school.backend.features.fees.payment.dto.PaymentDtos.PaymentOrderResponse;
import com.school.backend.features.fees.payment.dto.PaymentDtos.VerifyPaymentRequest;
import java.math.BigDecimal;

public interface PaymentGateway {

    /** Unique uppercase code, e.g. RAZORPAY, PHONEPE, STRIPE, MANUAL */
    String providerCode();

    String displayName();

    PaymentMode defaultPaymentMode();

    boolean supportsOnlineCheckout();

    /** Returns false when required API credentials are missing or disabled */
    boolean isConfigured();

    PaymentOrderResponse createOrder(CreateOrderRequest request, String receiptNumber);

    GatewayVerifyResult verifyPayment(VerifyPaymentRequest request);

    boolean verifyWebhookSignature(String rawPayload, String signatureHeader);

    GatewayRefundResult refund(String gatewayPaymentId, BigDecimal amount, String reason);
}