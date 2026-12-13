package com.pricewise.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PricePointDto implements Serializable {
    private Long id;
    private Long productId;
    private Long productListingId;
    private String retailerCode;
    private String retailerName;
    private BigDecimal price;
    private BigDecimal originalPrice;
    private Boolean isSampleData;
    private Instant recordedAt;
}
