package com.school.backend.features.notification.gateway;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class SmsWhatsAppGatewayService {

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    @Value("${app.messaging.sms.enabled:false}")
    private boolean smsEnabled;

    @Value("${app.messaging.sms.api-url:}")
    private String smsApiUrl;

    @Value("${app.messaging.sms.api-key:}")
    private String smsApiKey;

    @Value("${app.messaging.sms.sender-id:SCHSMS}")
    private String smsSenderId;

    @Value("${app.messaging.whatsapp.enabled:false}")
    private boolean whatsappEnabled;

    @Value("${app.messaging.whatsapp.api-url:}")
    private String whatsappApiUrl;

    @Value("${app.messaging.whatsapp.access-token:}")
    private String whatsappAccessToken;

    @Value("${app.messaging.whatsapp.phone-number-id:}")
    private String whatsappPhoneNumberId;

    public String sendSms(String phone, String message) {
        if (!smsEnabled) {
            log.info("[SMS skipped - app.messaging.sms.enabled=false] to={}", phone);
            return "SKIPPED_NOT_CONFIGURED";
        }
        String payload = "{\"channel\":\"SMS\",\"senderId\":\"" + jsonEscape(smsSenderId)
                + "\",\"to\":\"" + jsonEscape(phone != null ? phone.trim() : "")
                + "\",\"message\":\"" + jsonEscape(message) + "\"}";
        return dispatch("SMS", smsApiUrl, smsApiKey, phone, payload);
    }

    public String sendWhatsApp(String phone, String message) {
        if (!whatsappEnabled) {
            log.info("[WHATSAPP skipped - app.messaging.whatsapp.enabled=false] to={}", phone);
            return "SKIPPED_NOT_CONFIGURED";
        }
        String payload = "{\"channel\":\"WHATSAPP\",\"phoneNumberId\":\"" + jsonEscape(whatsappPhoneNumberId)
                + "\",\"to\":\"" + jsonEscape(phone != null ? phone.trim() : "")
                + "\",\"message\":\"" + jsonEscape(message) + "\"}";
        return dispatch("WHATSAPP", whatsappApiUrl, whatsappAccessToken, phone, payload);
    }

    private String dispatch(String channel, String url, String bearerToken, String phone, String payload) {
        if (phone == null || phone.isBlank()) {
            return "FAILED: Missing recipient phone";
        }
        if (url == null || url.isBlank()) {
            log.info("[{} skipped - API URL not configured] to={}", channel, phone);
            return "SKIPPED_NOT_CONFIGURED";
        }
        try {
            HttpRequest.Builder reqBuilder = HttpRequest.newBuilder()
                    .uri(URI.create(url.trim()))
                    .timeout(Duration.ofSeconds(15))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(payload));

            if (bearerToken != null && !bearerToken.isBlank()) {
                reqBuilder.header("Authorization", "Bearer " + bearerToken.trim());
            }

            HttpResponse<String> resp = httpClient.send(reqBuilder.build(), HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() >= 200 && resp.statusCode() < 300) {
                return "SENT";
            }
            return "FAILED: HTTP " + resp.statusCode();
        } catch (Exception e) {
            log.error("{} dispatch failed for {}", channel, phone, e);
            return "FAILED: " + e.getMessage();
        }
    }

    private String jsonEscape(String raw) {
        if (raw == null) {
            return "";
        }
        return raw.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}