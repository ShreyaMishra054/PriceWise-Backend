package com.pricewise.recommendation.service;

import com.pricewise.common.dto.ApiResponse;
import com.pricewise.common.dto.ComparisonResultDto;
import com.pricewise.common.dto.ProductDto;
import com.pricewise.common.dto.ProductListingDto;
import com.pricewise.common.enums.MainCategory;
import com.pricewise.recommendation.client.ComparisonClient;
import com.pricewise.recommendation.client.ProductCatalogClient;
import com.pricewise.recommendation.dto.RecommendedDealDto;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class RecommendationService {

    private final ComparisonClient comparisonClient;
    private final ProductCatalogClient productClient;

    @CircuitBreaker(name = "recommendationEngine", fallbackMethod = "fallbackBestDeals")
    public List<RecommendedDealDto> getBestValueDeals(MainCategory mainCategory, int limit) {
        ApiResponse<List<ComparisonResultDto>> dealsResp = comparisonClient.getTopDeals(mainCategory, 25);
        if (dealsResp == null || dealsResp.getData() == null) {
            return Collections.emptyList();
        }
        return dealsResp.getData().stream()
                .filter(c -> c.getLowestPriceListing() != null)
                .map(this::scoreComparison)
                .sorted(Comparator.comparing(RecommendedDealDto::getValueScore).reversed())
                .limit(limit)
                .toList();
    }

    @CircuitBreaker(name = "recommendationEngine", fallbackMethod = "fallbackProductRecs")
    public List<RecommendedDealDto> getRecommendationsForProduct(Long productId) {
        ApiResponse<ProductDto> currentResp = productClient.getProduct(productId);
        if (currentResp == null || currentResp.getData() == null) {
            return Collections.emptyList();
        }
        ProductDto current = currentResp.getData();

        ApiResponse<List<ProductDto>> relatedResp = productClient.getRelatedProducts(productId);
        List<ProductDto> candidates = (relatedResp != null && relatedResp.getData() != null && !relatedResp.getData().isEmpty())
                ? relatedResp.getData()
                : List.of();

        if (candidates.isEmpty()) {
            return getBestValueDeals(current.getMainCategory(), 4).stream()
                    .filter(r -> !r.getProduct().getId().equals(productId))
                    .toList();
        }

        return candidates.stream()
                .map(p -> comparisonClient.compareProduct(p.getId()))
                .filter(resp -> resp != null && resp.getData() != null && resp.getData().getLowestPriceListing() != null)
                .map(resp -> scoreComparison(resp.getData()))
                .sorted(Comparator.comparing(RecommendedDealDto::getValueScore).reversed())
                .limit(4)
                .toList();
    }

    public RecommendedDealDto scoreComparison(ComparisonResultDto comparison) {
        ProductListingDto best = comparison.getLowestPriceListing();
        BigDecimal discount = best.getDiscountPercentage() != null ? best.getDiscountPercentage() : BigDecimal.ZERO;
        BigDecimal rating = best.getRating() != null ? best.getRating() : BigDecimal.valueOf(4.2);
        BigDecimal savings = comparison.getSavingsAmount() != null ? comparison.getSavingsAmount() : BigDecimal.ZERO;

        BigDecimal score = discount.multiply(BigDecimal.valueOf(0.55))
                .add(rating.multiply(BigDecimal.valueOf(10)))
                .add(savings.compareTo(BigDecimal.ZERO) > 0 ? BigDecimal.valueOf(8) : BigDecimal.ZERO)
                .setScale(2, RoundingMode.HALF_UP);

        String reason;
        if (discount.compareTo(BigDecimal.valueOf(35)) >= 0) {
            reason = "High Discount Deal (" + discount.intValue() + "% OFF)";
        } else if (rating.compareTo(BigDecimal.valueOf(4.75)) >= 0) {
            reason = "Top Customer Rated (" + rating + "★)";
        } else if (savings.compareTo(BigDecimal.valueOf(500)) >= 0) {
            reason = "Best Multi-Platform Savings";
        } else {
            reason = "Best Value Pick";
        }

        return RecommendedDealDto.builder()
                .product(comparison.getProduct())
                .bestListing(best)
                .savingsAmount(savings)
                .valueScore(score)
                .recommendationReason(reason)
                .build();
    }

    public List<RecommendedDealDto> fallbackBestDeals(MainCategory mainCategory, int limit, Throwable ex) {
        log.warn("Recommendation fallback triggered: {}", ex.getMessage());
        return Collections.emptyList();
    }

    public List<RecommendedDealDto> fallbackProductRecs(Long productId, Throwable ex) {
        log.warn("Product recommendation fallback triggered for {}: {}", productId, ex.getMessage());
        return Collections.emptyList();
    }
}
