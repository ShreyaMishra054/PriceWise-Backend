package com.pricewise.retailer.service;

import com.pricewise.common.events.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class PriceEventPublisher {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void publishPriceUpdated(Long productId, String productSku, String productName,
                                    Long listingId, String retailerCode, String retailerName,
                                    BigDecimal previousPrice, BigDecimal newPrice,
                                    BigDecimal originalPrice, BigDecimal deliveryCharge) {
        Instant now = Instant.now();
        ProductPriceUpdatedEvent priceEvent = ProductPriceUpdatedEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .productId(productId)
                .productSku(productSku)
                .productName(productName)
                .productListingId(listingId)
                .retailerCode(retailerCode)
                .retailerName(retailerName)
                .previousPrice(previousPrice)
                .newPrice(newPrice)
                .originalPrice(originalPrice)
                .deliveryCharge(deliveryCharge)
                .isSampleData(true)
                .occurredAt(now)
                .build();

        sendSafe(KafkaTopics.PRODUCT_PRICE_UPDATED, String.valueOf(productId), priceEvent);

        ProductListingUpdatedEvent listingEvent = ProductListingUpdatedEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .productId(productId)
                .productListingId(listingId)
                .retailerCode(retailerCode)
                .price(newPrice)
                .inStock(true)
                .occurredAt(now)
                .build();

        sendSafe(KafkaTopics.PRODUCT_LISTING_UPDATED, String.valueOf(listingId), listingEvent);

        if (previousPrice != null && newPrice.compareTo(previousPrice) < 0) {
            BigDecimal dropPct = previousPrice.subtract(newPrice)
                    .multiply(BigDecimal.valueOf(100))
                    .divide(previousPrice, 2, RoundingMode.HALF_UP);

            PriceDropDetectedEvent dropEvent = PriceDropDetectedEvent.builder()
                    .eventId(UUID.randomUUID().toString())
                    .productId(productId)
                    .productName(productName)
                    .retailerName(retailerName)
                    .oldPrice(previousPrice)
                    .newPrice(newPrice)
                    .dropPercentage(dropPct)
                    .occurredAt(now)
                    .build();

            sendSafe(KafkaTopics.PRICE_DROP_DETECTED, String.valueOf(productId), dropEvent);
        }
    }

    private void sendSafe(String topic, String key, Object payload) {
        try {
            kafkaTemplate.send(topic, key, payload).whenComplete((res, ex) -> {
                if (ex != null) {
                    log.warn("Kafka publish failed for topic {} key {}: {}", topic, key, ex.getMessage());
                } else {
                    log.info("Published Kafka event to {} with key {}", topic, key);
                }
            });
        } catch (Exception ex) {
            log.warn("Kafka broker unavailable while publishing to {}: {}", topic, ex.getMessage());
        }
    }
}
