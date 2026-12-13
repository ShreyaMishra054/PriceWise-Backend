package com.pricewise.notification.kafka;

import com.pricewise.common.events.KafkaTopics;
import com.pricewise.common.events.ProductPriceUpdatedEvent;
import com.pricewise.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationKafkaConsumer {

    private final NotificationService notificationService;

    @KafkaListener(topics = KafkaTopics.PRODUCT_PRICE_UPDATED, groupId = "pricewise-notification-group")
    public void onProductPriceUpdated(ProductPriceUpdatedEvent event) {
        log.info("Checking active price alerts for product {} newPrice {}",
                event.getProductId(), event.getNewPrice());
        int triggered = notificationService.handlePriceUpdate(event);
        log.info("Triggered {} price alerts for product {}", triggered, event.getProductId());
    }
}
