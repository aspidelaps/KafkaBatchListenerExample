package org.example.KafkaBatchListenerExample.service;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Service
public class NotificationsHistory {

    private final ConcurrentMap<UUID, String> notifications = new ConcurrentHashMap<>();
    private final ConcurrentMap<UUID, String> traceParents = new ConcurrentHashMap<>();

    public int getSize() {
        return notifications.size();
    }

    public void save(UUID id, String message, String traceParent) {
        if (id == null) {
            return;
        }
        notifications.put(id, message);
        if (traceParent != null) {
            traceParents.put(id, traceParent);
        }
    }

    public Map<UUID, String> getNotifications() {
        return Map.copyOf(notifications);
    }

    public Map<UUID, String> getTraceParents() {
        return Map.copyOf(traceParents);
    }
}
