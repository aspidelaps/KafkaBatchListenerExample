package org.example.KafkaBatchListenerExample.consumer

import io.micrometer.core.annotation.Timed
import org.apache.kafka.clients.consumer.ConsumerRecord
import org.apache.kafka.common.header.Header
import org.example.KafkaBatchListenerExample.service.NotificationsHistory
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.stereotype.Service
import java.nio.charset.StandardCharsets
import java.util.UUID

@Service
class BatchListener(private val notificationsHistory: NotificationsHistory) {
    @KafkaListener(
        topics = ["{")
    fun consume(records: List<ConsumerRecord<UUID, String>>) {
        println("Start processing batch of ")
        for (record in records) {
            processRecord(record)
        }
        println("End processing batch of ")
    }

    private fun processRecord(record: ConsumerRecord<UUID, String>) {
        val traceParent = record.headers().filter { it.key() == "traceparent" }.firstOrNull()?.value()
        if (traceParent == null) {
            println("No traceparent header on record with key ")
        } else {
            println("traceparent=")
        }

        if (record.key() == null) {
            println("Skipping record with null key at offset ")
            return
        }

        println("Start processing notification with id: ")
        notificationsHistory.save(record.key(), record.value(), traceParent?.toString())
        println("End processing notification with id: ")
    }
}