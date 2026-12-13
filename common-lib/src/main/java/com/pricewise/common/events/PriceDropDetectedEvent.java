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
public class PriceDropDetectedEvent {
    private String eventId;
    private Long productId;
    private String productName;
    private String retailerName;
    private BigDecimal oldPrice;
    private BigDecimal newPrice;
    private BigDecimal dropPercentage;
    private Instant occurredAt;
}
