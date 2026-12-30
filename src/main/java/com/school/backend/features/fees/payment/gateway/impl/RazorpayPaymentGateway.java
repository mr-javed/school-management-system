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
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.Base64;
import java.util.HexFormat;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class RazorpayPaymentGateway implements PaymentGateway {

    private static final String HMAC_SHA256 = "HmacSHA256";
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    @Value("${app.payment.razorpay-enabled:false}")
    private boolean enabled;

    @Value("${app.payment.currency:INR}")
    private String defaultCurrency;

    @Value("${app.payment.razorpay-key-id:}")
    private String keyId;

    @Value("${app.payment.razorpay-key-secret:}")
    private String keySecret;

    @Value("${app.payment.webhook-secret:}")
    private String webhookSecret;

    @Override
    public String providerCode() {
        return "RAZORPAY";
    }

    @Override
    public String displayName() {
        return "Razorpay (UPI / Card / NetBanking)";
    }

    @Override
    public PaymentMode defaultPaymentMode() {
        return PaymentMode.UPI;
    }

    @Override
    public boolean supportsOnlineCheckout() {
        return true;
    }

    @Override
    public boolean isConfigured() {
        return enabled && notBlank(keyId) && notBlank(keySecret);
    }

    @Override
    public PaymentOrderResponse createOrder(CreateOrderRequest request, String receiptNumber) {
        if (!isConfigured()) {
            throw new BusinessRuleException(
                    "Razorpay is disabled or credentials are not configured in application.yml/.env");
        }
        String currency = notBlank(request.currency())
                ? request.currency().trim().toUpperCase()
                : defaultCurrency.trim().toUpperCase();
        long amountPaise = request.amount().multiply(BigDecimal.valueOf(100)).longValueExact();

        String body = "{\"amount\":" + amountPaise
                + ",\"currency\":\"" + jsonEscape(currency)
                + "\",\"receipt\":\"" + jsonEscape(receiptNumber) + "\"}";

        String basicAuth = Base64.getEncoder()
                .encodeToString((keyId.trim() + ":" + keySecret.trim()).getBytes(StandardCharsets.UTF_8));

        try {
            HttpRequest httpReq = HttpRequest.newBuilder()
                    .uri(URI.create("https://api.razorpay.com/v1/orders"))
                    .timeout(Duration.ofSeconds(15))
                    .header("Authorization", "Basic " + basicAuth)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();

            HttpResponse<String> resp = httpClient.send(httpReq, HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() < 200 || resp.statusCode() >= 300) {
                log.error("Razorpay order creation failed (HTTP {}): {}", resp.statusCode(), resp.body());
                throw new BusinessRuleException("Razorpay order creation failed (HTTP " + resp.statusCode() + ")");
            }

            String orderId = extractJsonString(resp.body(), "id");
            return new PaymentOrderResponse(
                    providerCode(),
                    request.invoiceId(),
                    orderId,
                    request.amount(),
                    currency,
                    keyId,
                    resp.body());
        } catch (BusinessRuleException ex) {
            throw ex;
        } catch (Exception e) {
            log.error("Razorpay order error", e);
            throw new BusinessRuleException("Unable to reach Razorpay: " + e.getMessage());
        }
    }

    @Override
    public GatewayVerifyResult verifyPayment(VerifyPaymentRequest request) {
        if (!isConfigured()) {
            return new GatewayVerifyResult(false, request.gatewayPaymentId(), "Razorpay not enabled or configured");
        }
        if (!notBlank(request.gatewayOrderId()) || !notBlank(request.signature())) {
            return new GatewayVerifyResult(false, request.gatewayPaymentId(), "Missing orderId or signature");
        }
        String payload = request.gatewayOrderId().trim() + "|" + request.gatewayPaymentId().trim();
        boolean valid = verifyHmacHex(payload, request.signature().trim(), keySecret.trim());
        return valid
                ? new GatewayVerifyResult(true, request.gatewayPaymentId().trim(), null)
                : new GatewayVerifyResult(false, request.gatewayPaymentId().trim(), "Invalid Razorpay signature");
    }

    @Override
    public boolean verifyWebhookSignature(String rawPayload, String signatureHeader) {
        if (!enabled || !notBlank(webhookSecret) || !notBlank(rawPayload) || !notBlank(signatureHeader)) {
            return false;
        }
        return verifyHmacHex(rawPayload, signatureHeader.trim(), webhookSecret.trim());
    }

    @Override
    public GatewayRefundResult refund(String gatewayPaymentId, BigDecimal amount, String reason) {
        if (!isConfigured()) {
            return new GatewayRefundResult(false, null, "FAILED", "Razorpay not enabled or configured");
        }
        if (!notBlank(gatewayPaymentId)) {
            return new GatewayRefundResult(false, null, "FAILED", "Missing gatewayPaymentId");
        }
        long amountPaise = amount.multiply(BigDecimal.valueOf(100)).longValueExact();
        String body = "{\"amount\":" + amountPaise + "}";
        String basicAuth = Base64.getEncoder()
                .encodeToString((keyId.trim() + ":" + keySecret.trim()).getBytes(StandardCharsets.UTF_8));
        try {
            HttpRequest httpReq = HttpRequest.newBuilder()
                    .uri(URI.create("https://api.razorpay.com/v1/payments/" + gatewayPaymentId.trim() + "/refund"))
                    .timeout(Duration.ofSeconds(15))
                    .header("Authorization", "Basic " + basicAuth)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();

            HttpResponse<String> resp = httpClient.send(httpReq, HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() >= 200 && resp.statusCode() < 300) {
                String refId = extractJsonString(resp.body(), "id");
                return new GatewayRefundResult(true, refId, "PROCESSED", "Razorpay refund initiated");
            }
            return new GatewayRefundResult(false, null, "FAILED", "Razorpay refund HTTP " + resp.statusCode());
        } catch (Exception e) {
            log.error("Razorpay refund failed", e);
            return new GatewayRefundResult(false, null, "FAILED", e.getMessage());
        }
    }

    private boolean verifyHmacHex(String data, String expectedHex, String secret) {
        try {
            Mac mac = Mac.getInstance(HMAC_SHA256);
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), HMAC_SHA256));
            String computed = HexFormat.of().formatHex(mac.doFinal(data.getBytes(StandardCharsets.UTF_8)));
            return MessageDigest.isEqual(
                    computed.getBytes(StandardCharsets.UTF_8),
                    expectedHex.toLowerCase().getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            return false;
        }
    }

    private boolean notBlank(String s) {
        return s != null && !s.isBlank();
    }

    private String jsonEscape(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private String extractJsonString(String json, String key) {
        String token = "\"" + key + "\"";
        int idx = json.indexOf(token);
        if (idx < 0) {
            return "";
        }
        int colon = json.indexOf(':', idx + token.length());
        if (colon < 0) {
            return "";
        }
        int start = json.indexOf('"', colon + 1);
        int end = start >= 0 ? json.indexOf('"', start + 1) : -1;
        return (start >= 0 && end > start) ? json.substring(start + 1, end) : "";
    }
}