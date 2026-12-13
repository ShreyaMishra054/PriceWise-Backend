package com.pricewise.retailer.adapter;

import com.pricewise.common.dto.ProductListingDto;
import com.pricewise.retailer.entity.ProductListing;
import com.pricewise.retailer.entity.Retailer;
import com.pricewise.retailer.repository.ProductListingRepository;
import com.pricewise.retailer.repository.RetailerRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

@Slf4j
public abstract class AbstractRetailerAdapter implements RetailerAdapter {

    protected final ProductListingRepository listingRepository;
    protected final RetailerRepository retailerRepository;

    protected AbstractRetailerAdapter(ProductListingRepository listingRepository, RetailerRepository retailerRepository) {
        this.listingRepository = listingRepository;
        this.retailerRepository = retailerRepository;
    }

    @Override
    public boolean isAvailable() {
        return retailerRepository.findByCode(getRetailerCode())
                .map(r -> !"MAINTENANCE".equalsIgnoreCase(r.getIntegrationStatus())
                        && !"UNAVAILABLE".equalsIgnoreCase(r.getIntegrationStatus()))
                .orElse(false);
    }

    @Override
    @CircuitBreaker(name = "retailerAdapter", fallbackMethod = "fallbackListings")
    @Retry(name = "retailerAdapter")
    public List<ProductListingDto> fetchListingsForProduct(Long productId) {
        Retailer retailer = retailerRepository.findByCode(getRetailerCode()).orElse(null);
        if (retailer == null || "MAINTENANCE".equalsIgnoreCase(retailer.getIntegrationStatus())
                || "UNAVAILABLE".equalsIgnoreCase(retailer.getIntegrationStatus())) {
            throw new IllegalStateException("Retailer " + getRetailerCode() + " is currently unavailable");
        }
        List<ProductListing> raw = listingRepository.findByProductIdAndRetailerCode(productId, getRetailerCode());
        return raw.stream().map(this::normalize).toList();
    }

    protected List<ProductListingDto> fallbackListings(Long productId, Throwable ex) {
        log.warn("Circuit breaker fallback triggered for retailer {} on product {}: {}",
                getRetailerCode(), productId, ex.getMessage());
        return Collections.emptyList();
    }

    protected ProductListingDto normalize(ProductListing entity) {
        BigDecimal delivery = entity.getDeliveryCharge() != null ? entity.getDeliveryCharge() : BigDecimal.ZERO;
        BigDecimal finalPrice = entity.getPrice().add(delivery);
        return ProductListingDto.builder()
                .id(entity.getId())
                .productId(entity.getProductId())
                .productSku(entity.getProductSku())
                .retailerId(entity.getRetailer().getId())
                .retailerCode(entity.getRetailer().getCode())
                .retailerName(entity.getRetailer().getRetailerName())
                .retailerLogoText(entity.getRetailer().getLogoText())
                .retailerProductId(entity.getRetailerProductId())
                .matchedBrand(entity.getMatchedBrand())
                .matchedModel(entity.getMatchedModel())
                .size(entity.getSize())
                .colour(entity.getColour())
                .variant(entity.getVariant())
                .price(entity.getPrice())
                .originalPrice(entity.getOriginalPrice())
                .discountPercentage(entity.getDiscountPercentage())
                .rating(entity.getRating())
                .reviewCount(entity.getReviewCount())
                .deliveryCharge(delivery)
                .finalPrice(finalPrice)
                .estimatedDelivery(entity.getEstimatedDelivery())
                .returnPolicy(entity.getReturnPolicy())
                .inStock(entity.getInStock())
                .purchaseUrl(entity.getPurchaseUrl())
                .isMockData(entity.getIsMockData())
                .dataSourceNote(Boolean.TRUE.equals(entity.getIsMockData())
                        ? "Sample / Mock Retailer Data"
                        : "Authorized Retailer Feed")
                .isLowestPrice(false)
                .lastUpdated(entity.getLastUpdated())
                .build();
    }
}
