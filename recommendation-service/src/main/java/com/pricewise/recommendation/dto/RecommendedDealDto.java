package com.pricewise.recommendation.dto;

import com.pricewise.common.dto.ProductDto;
import com.pricewise.common.dto.ProductListingDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecommendedDealDto {
    private ProductDto product;
    private ProductListingDto bestListing;
    private BigDecimal savingsAmount;
    private BigDecimal valueScore;
    private String recommendationReason;
}
