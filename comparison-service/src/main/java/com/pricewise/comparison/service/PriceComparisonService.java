package com.pricewise.comparison.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pricewise.common.dto.ApiResponse;
import com.pricewise.common.dto.ComparisonResultDto;
import com.pricewise.common.dto.ProductDto;
import com.pricewise.common.dto.ProductListingDto;
import com.pricewise.common.enums.MainCategory;
import com.pricewise.common.exception.ResourceNotFoundException;
import com.pricewise.comparison.client.ProductClient;
import com.pricewise.comparison.client.RetailerClient;
import com.pricewise.comparison.entity.ComparisonLog;
import com.pricewise.comparison.repository.ComparisonLogRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class PriceComparisonService {

    private final ProductClient productClient;
    private final RetailerClient retailerClient;
    private final ProductMatchingEngine matchingEngine;
    private final ComparisonLogRepository comparisonLogRepository;
    private final ObjectMapper objectMapper;

    @Cacheable(value = "product-comparison",
            key = "T(String).format('%d|%s|%s', #productId, #size, #colour)")
    public ComparisonResultDto compareProduct(Long productId, String size, String colour) {
        ApiResponse<ProductDto> productResp = productClient.getProduct(productId);
        if (productResp == null || productResp.getData() == null) {
            throw new ResourceNotFoundException("Product not found: " + productId);
        }
        ProductDto product = productResp.getData();

        RetailerClient.RetailerListingsPayload listingsPayload = fetchListingsSafely(productId);
        List<ProductListingDto> rawListings = listingsPayload.getListings() != null
                ? listingsPayload.getListings() : Collections.emptyList();
        List<String> unavailable = listingsPayload.getUnavailableRetailers() != null
                ? new ArrayList<>(listingsPayload.getUnavailableRetailers()) : new ArrayList<>();

        List<ProductListingDto> matched = new ArrayList<>();
        for (ProductListingDto listing : rawListings) {
            if (Boolean.TRUE.equals(listing.getInStock())
                    && matchingEngine.isExactProductMatch(product, listing, size, colour)) {
                listing.setFinalPrice(matchingEngine.calculateFinalPrice(listing));
                listing.setDealScore(matchingEngine.calculateDealScore(listing));
                listing.setIsLowestPrice(false);
                matched.add(listing);
            }
        }

        matched.sort(Comparator.comparing(ProductListingDto::getFinalPrice));

        ProductListingDto lowest = null;
        BigDecimal lowestFinal = null;
        BigDecimal highestFinal = null;
        BigDecimal savings = BigDecimal.ZERO;
        BigDecimal maxDiscount = BigDecimal.ZERO;

        if (!matched.isEmpty()) {
            lowest = matched.get(0);
            lowest.setIsLowestPrice(true);
            lowestFinal = lowest.getFinalPrice();
            highestFinal = matched.get(matched.size() - 1).getFinalPrice();
            savings = highestFinal.subtract(lowestFinal).max(BigDecimal.ZERO);
            maxDiscount = matched.stream()
                    .map(l -> l.getDiscountPercentage() != null ? l.getDiscountPercentage() : BigDecimal.ZERO)
                    .max(BigDecimal::compareTo)
                    .orElse(BigDecimal.ZERO);
        }

        ComparisonResultDto result = ComparisonResultDto.builder()
                .product(product)
                .listings(matched)
                .lowestPriceListing(lowest)
                .lowestFinalPrice(lowestFinal)
                .highestFinalPrice(highestFinal)
                .savingsAmount(savings)
                .maxDiscountPercentage(maxDiscount)
                .unavailableRetailers(unavailable)
                .partialResult(!unavailable.isEmpty())
                .dataDisclaimer("Sample / Mock Retailer Data: Prices and availability are demonstration feeds; verify final checkout price on retailer website.")
                .comparedAt(Instant.now())
                .build();

        persistAuditLog(result);
        return result;
    }

    public List<ComparisonResultDto> getTopDeals(MainCategory mainCategory, int limit) {
        ApiResponse<List<ProductDto>> productsResp = productClient.listProducts(mainCategory);
        if (productsResp == null || productsResp.getData() == null) {
            return Collections.emptyList();
        }
        return productsResp.getData().stream()
                .map(p -> compareProduct(p.getId(), null, null))
                .filter(c -> c.getLowestPriceListing() != null)
                .sorted(Comparator.comparing(
                        (ComparisonResultDto c) -> c.getMaxDiscountPercentage() != null
                                ? c.getMaxDiscountPercentage() : BigDecimal.ZERO
                ).reversed())
                .limit(limit)
                .toList();
    }

    @CircuitBreaker(name = "retailerService", fallbackMethod = "fallbackRetailerListings")
    public RetailerClient.RetailerListingsPayload fetchListingsSafely(Long productId) {
        ApiResponse<RetailerClient.RetailerListingsPayload> resp = retailerClient.getListingsForProduct(productId);
        return resp != null && resp.getData() != null ? resp.getData() : new RetailerClient.RetailerListingsPayload();
    }

    public RetailerClient.RetailerListingsPayload fallbackRetailerListings(Long productId, Throwable ex) {
        log.warn("Retailer service unavailable for product {}: {}", productId, ex.getMessage());
        RetailerClient.RetailerListingsPayload payload = new RetailerClient.RetailerListingsPayload();
        payload.setProductId(productId);
        payload.setListings(Collections.emptyList());
        payload.setUnavailableRetailers(List.of("All Retailers (Service Temporarily Unavailable)"));
        return payload;
    }

    private void persistAuditLog(ComparisonResultDto result) {
        try {
            comparisonLogRepository.save(ComparisonLog.builder()
                    .productId(result.getProduct().getId())
                    .productSku(result.getProduct().getSku())
                    .lowestListingId(result.getLowestPriceListing() != null ? result.getLowestPriceListing().getId() : null)
                    .lowestRetailerName(result.getLowestPriceListing() != null ? result.getLowestPriceListing().getRetailerName() : null)
                    .lowestFinalPrice(result.getLowestFinalPrice())
                    .highestFinalPrice(result.getHighestFinalPrice())
                    .savingsAmount(result.getSavingsAmount())
                    .listingsCount(result.getListings().size())
                    .unavailableRetailers(objectMapper.writeValueAsString(result.getUnavailableRetailers()))
                    .build());
        } catch (Exception ex) {
            log.warn("Failed to log comparison snapshot: {}", ex.getMessage());
        }
    }
}
