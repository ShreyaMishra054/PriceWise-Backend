package com.pricewise.history;

import com.pricewise.common.dto.PriceHistorySummaryDto;
import com.pricewise.common.events.KafkaTopics;
import com.pricewise.common.events.ProductPriceUpdatedEvent;
import com.pricewise.history.entity.PriceHistoryEntry;
import com.pricewise.history.repository.PriceHistoryRepository;
import com.pricewise.history.service.PriceHistoryService;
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
import java.time.temporal.ChronoUnit;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@EmbeddedKafka(partitions = 1, topics = {KafkaTopics.PRODUCT_PRICE_UPDATED})
@ActiveProfiles("test")
class PriceHistoryServiceTest {

    @Autowired
    private PriceHistoryService historyService;

    @Autowired
    private PriceHistoryRepository repository;

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    @BeforeEach
    void clean() {
        repository.deleteAll();
    }

    @Test
    void calculatesMinMaxAverageAndTrendAcrossRanges() {
        repository.save(PriceHistoryEntry.builder()
                .productId(1L).productListingId(2L).retailerCode("MYNTRA").retailerName("Myntra")
                .price(BigDecimal.valueOf(1800)).isSampleData(true)
                .recordedAt(Instant.now().minus(20, ChronoUnit.DAYS)).build());
        repository.save(PriceHistoryEntry.builder()
                .productId(1L).productListingId(2L).retailerCode("MYNTRA").retailerName("Myntra")
                .price(BigDecimal.valueOf(1500)).isSampleData(true)
                .recordedAt(Instant.now().minus(5, ChronoUnit.DAYS)).build());
        repository.save(PriceHistoryEntry.builder()
                .productId(1L).productListingId(2L).retailerCode("MYNTRA").retailerName("Myntra")
                .price(BigDecimal.valueOf(1200)).isSampleData(true)
                .recordedAt(Instant.now()).build());

        PriceHistorySummaryDto summary30d = historyService.getHistory(1L, "30d");
        assertThat(summary30d.getPoints()).hasSize(3);
        assertThat(summary30d.getLowestPrice()).isEqualByComparingTo("1200");
        assertThat(summary30d.getHighestPrice()).isEqualByComparingTo("1800");
        assertThat(summary30d.getAveragePrice()).isEqualByComparingTo("1500.00");
        assertThat(summary30d.getTrend()).isEqualTo("FALLING");
        assertThat(summary30d.getContainsSampleData()).isTrue();

        PriceHistorySummaryDto summary7d = historyService.getHistory(1L, "7d");
        assertThat(summary7d.getPoints()).hasSize(2);
    }

    @Test
    void kafkaConsumerPersistsNewPriceObservation() {
        ProductPriceUpdatedEvent event = ProductPriceUpdatedEvent.builder()
                .eventId("evt-hist-100")
                .productId(77L)
                .productListingId(500L)
                .retailerCode("CROMA")
                .retailerName("Croma")
                .previousPrice(BigDecimal.valueOf(25990))
                .newPrice(BigDecimal.valueOf(24490))
                .originalPrice(BigDecimal.valueOf(34990))
                .isSampleData(true)
                .occurredAt(Instant.now())
                .build();

        kafkaTemplate.send(KafkaTopics.PRODUCT_PRICE_UPDATED, "77", event);

        Awaitility.await().atMost(Duration.ofSeconds(10)).untilAsserted(() -> {
            var entries = repository.findByProductIdOrderByRecordedAtAsc(77L);
            assertThat(entries).hasSize(1);
            assertThat(entries.get(0).getPrice()).isEqualByComparingTo("24490");
        });
    }
}
