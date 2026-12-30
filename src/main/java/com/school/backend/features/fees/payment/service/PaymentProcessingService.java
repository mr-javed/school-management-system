package com.school.backend.features.fees.payment.service;

import com.school.backend.features.fees.entity.FeePaymentTransaction;
import com.school.backend.features.fees.entity.FeeRefund;
import com.school.backend.features.fees.payment.dto.PaymentDtos.CreateOrderRequest;
import com.school.backend.features.fees.payment.dto.PaymentDtos.GatewayRefundRequest;
import com.school.backend.features.fees.payment.dto.PaymentDtos.PaymentOrderResponse;
import com.school.backend.features.fees.payment.dto.PaymentDtos.ProviderInfo;
import com.school.backend.features.fees.payment.dto.PaymentDtos.VerifyPaymentRequest;
import com.school.backend.features.fees.payment.dto.PaymentDtos.WebhookAckResponse;
import java.util.List;

public interface PaymentProcessingService {

    List<ProviderInfo> availableProviders();

    PaymentOrderResponse createOrder(CreateOrderRequest request);

    FeePaymentTransaction verifyAndRecord(VerifyPaymentRequest request);

    WebhookAckResponse handleWebhook(String providerCode, String rawBody, String signatureHeader);

    FeeRefund processRefund(GatewayRefundRequest request);
}