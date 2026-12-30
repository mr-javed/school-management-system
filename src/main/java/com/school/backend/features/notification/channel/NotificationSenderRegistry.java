package com.school.backend.features.notification.channel;

import com.school.backend.common.exception.BusinessRuleException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class NotificationSenderRegistry {

    private final Map<String, NotificationSender> senders;

    public NotificationSenderRegistry(List<NotificationSender> discovered) {
        Map<String, NotificationSender> map = new LinkedHashMap<>();
        for (NotificationSender sender : discovered) {
            String key = normalize(sender.channel());
            if (map.containsKey(key)) {
                throw new IllegalStateException("Duplicate NotificationSender channel: " + key);
            }
            map.put(key, sender);
        }
        this.senders = Map.copyOf(map);
    }

    public NotificationSender get(String channel) {
        if (channel == null || channel.isBlank()) {
            throw new BusinessRuleException("Notification channel is required");
        }
        NotificationSender sender = senders.get(normalize(channel));
        if (sender == null) {
            throw new BusinessRuleException("Unsupported notification channel: " + channel);
        }
        return sender;
    }

    public List<String> availableChannels() {
        return senders.keySet().stream().sorted().toList();
    }

    private String normalize(String value) {
        return value.trim().toUpperCase(Locale.ROOT);
    }
}