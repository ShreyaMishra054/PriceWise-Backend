package com.pricewise.retailer.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ListingSummaryDto implements Serializable {
    private Long productId;
    private BigDecimal lowestPrice;
    private BigDecimal originalPrice;
    private BigDecimal maxDiscountPercentage;
    private Integer retailerCount;
    private String lowestRetailerName;
    private List<String> retailerCodes;
    private Boolean isMockData;
}
