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
public class ProductListingUpdatedEvent {
    private String eventId;
    private Long productId;
    private Long productListingId;
    private String retailerCode;
    private BigDecimal price;
    private Boolean inStock;
    private Instant occurredAt;
}
