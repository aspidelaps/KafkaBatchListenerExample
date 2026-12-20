package org.example.KafkaBatchListenerExample.service

import org.springframework.stereotype.Service
import java.util.*
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.ConcurrentMap

@Service
class NotificationsHistory {
    private val notifications = ConcurrentHashMap<UUID, String>()
    private val traceParents = ConcurrentHashMap<UUID, String>()

    fun getSize(): Int {
        return notifications.size
    }

    fun save(id: UUID?, message: String?, traceParent: String?) {
        if (id == null) return
        notifications[id] = message ?: ""
        if (traceParent != null) {
            traceParents[id] = traceParent
        }
    }

    fun getNotifications(): Map<UUID, String> {
        return HashMap(notifications)
    }

    fun getTraceParents(): Map<UUID, String> {
        return HashMap(traceParents)
    }
}