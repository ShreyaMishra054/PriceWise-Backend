package com.pricewise.notification;

import com.pricewise.common.events.KafkaTopics;
import com.pricewise.common.events.ProductPriceUpdatedEvent;
import com.pricewise.notification.dto.PriceAlertRequest;
import com.pricewise.notification.entity.PriceAlert;
import com.pricewise.notification.repository.NotificationRepository;
import com.pricewise.notification.repository.PriceAlertRepository;
import com.pricewise.notification.service.NotificationService;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@EmbeddedKafka(partitions = 1, topics = {
        KafkaTopics.PRODUCT_PRICE_UPDATED,
        KafkaTopics.PRICE_ALERT_TRIGGERED,
        KafkaTopics.NOTIFICATION_REQUESTED
})
@ActiveProfiles("test")
class NotificationServiceTest {

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private PriceAlertRepository alertRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    @BeforeEach
    void setup() {
        notificationRepository.deleteAll();
        alertRepository.deleteAll();
    }

    @Test
    void kafkaPriceUpdateTriggersMatchingAlertOnceWithoutDuplicates() {
        PriceAlertRequest req = new PriceAlertRequest();
        req.setProductId(1L);
        req.setProductName("Men's Black Hoodie");
        req.setTargetPrice(BigDecimal.valueOf(1150));
        req.setCurrentPrice(BigDecimal.valueOf(1249));

        PriceAlert created = notificationService.createAlert(10L, "priya@pricewise.in", req);
        assertThat(created.getStatus()).isEqualTo("ACTIVE");

        ProductPriceUpdatedEvent event = ProductPriceUpdatedEvent.builder()
                .eventId("evt-drop-1")
                .productId(1L)
                .productName("Men's Black Hoodie")
                .retailerName("Myntra")
                .previousPrice(BigDecimal.valueOf(1249))
                .newPrice(BigDecimal.valueOf(1099))
                .occurredAt(Instant.now())
                .build();

        kafkaTemplate.send(KafkaTopics.PRODUCT_PRICE_UPDATED, "1", event);

        Awaitility.await().atMost(Duration.ofSeconds(10)).untilAsserted(() -> {
            PriceAlert updated = alertRepository.findById(created.getId()).orElseThrow();
            assertThat(updated.getStatus()).isEqualTo("TRIGGERED");
            assertThat(updated.getLastTriggeredPrice()).isEqualByComparingTo("1099");
            assertThat(notificationRepository.findByUserIdOrderByCreatedAtDesc(10L)).hasSize(1);
        });

        // Replaying the same event directly should not create a duplicate notification
        int duplicateTriggered = notificationService.handlePriceUpdate(event);
        assertThat(duplicateTriggered).isZero();
        assertThat(notificationRepository.findByUserIdOrderByCreatedAtDesc(10L)).hasSize(1);
    }
}
