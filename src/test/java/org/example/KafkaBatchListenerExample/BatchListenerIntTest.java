package org.example.KafkaBatchListenerExample;

import org.example.KafkaBatchListenerExample.containers.KafkaTestContainer;
import org.example.KafkaBatchListenerExample.service.NotificationsHistory;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.KafkaTemplate;

import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.stream.IntStream;

import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(classes = KafkaBatchListenerExample.class)
class BatchListenerIntTest extends KafkaTestContainer {

    @Autowired
    private KafkaTemplate<UUID, String> kafkaTemplate;

    @Autowired
    private NotificationsHistory notificationsHistory;

    @Value("${application.kafka-topics}")
    private String topic;

    @Test
    void consumesRecordsInBatchesAndPropagatesTraceparent() {
        assertTrue(kafkaContainer.isRunning());
        sendMessages(10);

        await().pollInterval(Duration.ofMillis(200))
                .atMost(Duration.ofSeconds(20))
                .until(() -> notificationsHistory.getSize() == 10);

        assertEquals(10, notificationsHistory.getNotifications().size());
        assertTrue(notificationsHistory.getNotifications().values().stream()
                .allMatch("Simple test message"::equals));
        assertEquals(10, notificationsHistory.getTraceParents().size());
        assertTrue(notificationsHistory.getTraceParents().values().stream()
                .allMatch(traceParent -> traceParent.startsWith("00-")));
    }

    private void sendMessages(int count) {
        CompletableFuture<?>[] sends = IntStream.range(0, count)
                .mapToObj(i -> kafkaTemplate.send(topic, UUID.randomUUID(), "Simple test message"))
                .toArray(CompletableFuture[]::new);
        CompletableFuture.allOf(sends).join();
    }
}
