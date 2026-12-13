package com.pricewise.common.events;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PriceAlertTriggeredEvent {
    private String eventId;
    private Long alertId;
    private Long userId;
    private String userEmail;
    private Long productId;
    private String productName;
    private BigDecimal targetPrice;
    private BigDecimal currentPrice;
    private String retailerName;
    private Instant occurredAt;
}
