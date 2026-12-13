package com.pricewise.common.dto;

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
public class PriceHistorySummaryDto implements Serializable {
    private Long productId;
    private String range;
    private BigDecimal currentPrice;
    private BigDecimal lowestPrice;
    private BigDecimal highestPrice;
    private BigDecimal averagePrice;
    private BigDecimal priceChangePercent;
    private String trend;
    private Boolean containsSampleData;
    private String disclaimer;
    private List<PricePointDto> points;
}
