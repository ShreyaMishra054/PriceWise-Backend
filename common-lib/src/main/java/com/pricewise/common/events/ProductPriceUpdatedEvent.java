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
public class ProductPriceUpdatedEvent {
    private String eventId;
    private Long productId;
    private String productSku;
    private String productName;
    private Long productListingId;
    private String retailerCode;
    private String retailerName;
    private BigDecimal previousPrice;
    private BigDecimal newPrice;
    private BigDecimal originalPrice;
    private BigDecimal deliveryCharge;
    private Boolean isSampleData;
    private Instant occurredAt;
}
