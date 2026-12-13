package com.pricewise.recommendation;

import com.pricewise.common.dto.ApiResponse;
import com.pricewise.common.dto.ComparisonResultDto;
import com.pricewise.common.dto.ProductDto;
import com.pricewise.common.dto.ProductListingDto;
import com.pricewise.common.enums.MainCategory;
import com.pricewise.recommendation.client.ComparisonClient;
import com.pricewise.recommendation.client.ProductCatalogClient;
import com.pricewise.recommendation.dto.RecommendedDealDto;
import com.pricewise.recommendation.service.RecommendationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@SpringBootTest
@ActiveProfiles("test")
class RecommendationServiceTest {

    @Autowired
    private RecommendationService recommendationService;

    @MockitoBean
    private ComparisonClient comparisonClient;

    @MockitoBean
    private ProductCatalogClient productCatalogClient;

    @Test
    void scoresAndRanksBestValueDealsInDescendingOrder() {
        ComparisonResultDto highValue = ComparisonResultDto.builder()
                .product(ProductDto.builder().id(1L).name("Men's Black Hoodie").mainCategory(MainCategory.FASHION).build())
                .lowestPriceListing(ProductListingDto.builder()
                        .retailerName("Myntra")
                        .discountPercentage(BigDecimal.valueOf(50))
                        .rating(BigDecimal.valueOf(4.7))
                        .finalPrice(BigDecimal.valueOf(1249))
                        .build())
                .savingsAmount(BigDecimal.valueOf(250))
                .build();

        ComparisonResultDto lowerValue = ComparisonResultDto.builder()
                .product(ProductDto.builder().id(2L).name("Oxford Shirt").mainCategory(MainCategory.FASHION).build())
                .lowestPriceListing(ProductListingDto.builder()
                        .retailerName("Shoppers Stop")
                        .discountPercentage(BigDecimal.valueOf(15))
                        .rating(BigDecimal.valueOf(4.1))
                        .finalPrice(BigDecimal.valueOf(1799))
                        .build())
                .savingsAmount(BigDecimal.valueOf(100))
                .build();

        when(comparisonClient.getTopDeals(MainCategory.FASHION, 25))
                .thenReturn(ApiResponse.ok(List.of(lowerValue, highValue)));

        List<RecommendedDealDto> recs = recommendationService.getBestValueDeals(MainCategory.FASHION, 5);

        assertThat(recs).hasSize(2);
        assertThat(recs.get(0).getProduct().getId()).isEqualTo(1L);
        assertThat(recs.get(0).getRecommendationReason()).contains("High Discount Deal");
        assertThat(recs.get(0).getValueScore()).isGreaterThan(recs.get(1).getValueScore());
    }
}
