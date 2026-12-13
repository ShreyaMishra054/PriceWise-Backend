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
public class ComparisonResultDto implements Serializable {
    private ProductDto product;
    private List<ProductListingDto> listings;
    private ProductListingDto lowestPriceListing;
    private BigDecimal lowestFinalPrice;
    private BigDecimal highestFinalPrice;
    private BigDecimal savingsAmount;
    private BigDecimal maxDiscountPercentage;
    private List<String> unavailableRetailers;
    private Boolean partialResult;
    private String dataDisclaimer;
    private Instant comparedAt;
}
