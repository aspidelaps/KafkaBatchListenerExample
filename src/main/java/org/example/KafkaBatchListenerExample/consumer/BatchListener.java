package org.example.KafkaBatchListenerExample.consumer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.header.Header;
import org.example.KafkaBatchListenerExample.service.NotificationsHistory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class BatchListener {

    private final NotificationsHistory notificationsHistory;

    @KafkaListener(
            topics = "${application.kafka-topics}",
            groupId = "${spring.kafka.consumer.group-id}",
            batch = "true"
    )
    public void consume(List<ConsumerRecord<UUID, String>> records) {
        log.info("Start processing batch of {} records", records.size());
        for (ConsumerRecord<UUID, String> record : records) {
            processRecord(record);
        }
        log.info("End processing batch of {} records", records.size());
    }

    private void processRecord(ConsumerRecord<UUID, String> record) {
        String traceParent = traceParent(record);
        if (traceParent == null) {
            log.warn("No traceparent header on record with key {}", record.key());
        } else {
            log.info("traceparent={}", traceParent);
        }

        if (record.key() == null) {
            log.warn("Skipping record with null key at offset {}", record.offset());
            return;
        }

        log.info("Start processing notification with id: {}", record.key());
        notificationsHistory.save(record.key(), record.value(), traceParent);
        log.info("End processing notification with id: {}", record.key());
    }

    private static String traceParent(ConsumerRecord<?, ?> record) {
        Header header = record.headers().lastHeader("traceparent");
        if (header == null || header.value() == null) {
            return null;
        }
        return new String(header.value(), StandardCharsets.UTF_8);
    }
}
