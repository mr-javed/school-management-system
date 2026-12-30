package com.school.backend.features.fees.payment.gateway;

import com.school.backend.common.exception.BusinessRuleException;
import com.school.backend.features.fees.payment.dto.PaymentDtos.ProviderInfo;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class PaymentGatewayRegistry {

    private final Map<String, PaymentGateway> gateways;

    public PaymentGatewayRegistry(List<PaymentGateway> discoveredGateways) {
        Map<String, PaymentGateway> map = new LinkedHashMap<>();
        discoveredGateways.stream()
                .sorted(Comparator.comparing(PaymentGateway::providerCode))
                .forEach(gw -> {
                    String code = normalize(gw.providerCode());
                    if (map.containsKey(code)) {
                        throw new IllegalStateException("Duplicate PaymentGateway code: " + code);
                    }
                    map.put(code, gw);
                });
        this.gateways = Map.copyOf(map);
    }

    public PaymentGateway get(String providerCode) {
        if (providerCode == null || providerCode.isBlank()) {
            throw new BusinessRuleException("payment providerCode is required");
        }
        String normalized = normalize(providerCode);
        if ("OFFLINE".equals(normalized)) {
            normalized = "MANUAL";
        }
        PaymentGateway gateway = gateways.get(normalized);
        if (gateway == null) {
            throw new BusinessRuleException("Unsupported payment provider: " + providerCode);
        }
        return gateway;
    }

    public List<ProviderInfo> listProviders() {
        return gateways.values().stream()
                .map(gw -> new ProviderInfo(
                        gw.providerCode(),
                        gw.displayName(),
                        gw.defaultPaymentMode(),
                        gw.supportsOnlineCheckout(),
                        gw.isConfigured()))
                .toList();
    }

    private String normalize(String code) {
        return code.trim().toUpperCase(Locale.ROOT);
    }
}