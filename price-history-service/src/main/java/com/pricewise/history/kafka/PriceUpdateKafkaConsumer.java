package com.pricewise.history.kafka;

import com.pricewise.common.events.KafkaTopics;
import com.pricewise.common.events.ProductPriceUpdatedEvent;
import com.pricewise.history.service.PriceHistoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class PriceUpdateKafkaConsumer {

    private final PriceHistoryService historyService;

    @KafkaListener(topics = KafkaTopics.PRODUCT_PRICE_UPDATED, groupId = "pricewise-history-group")
    public void onPriceUpdated(ProductPriceUpdatedEvent event) {
        log.info("Received ProductPriceUpdatedEvent for product {} retailer {} price {}",
                event.getProductId(), event.getRetailerCode(), event.getNewPrice());
        historyService.recordFromEvent(event);
    }
}
