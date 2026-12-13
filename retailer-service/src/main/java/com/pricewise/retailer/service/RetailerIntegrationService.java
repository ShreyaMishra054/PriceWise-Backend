package com.pricewise.retailer.service;

import com.pricewise.common.dto.ProductListingDto;
import com.pricewise.common.dto.RetailerDto;
import com.pricewise.common.exception.BadRequestException;
import com.pricewise.common.exception.ResourceNotFoundException;
import com.pricewise.retailer.adapter.RetailerAdapter;
import com.pricewise.retailer.dto.ListingSummaryDto;
import com.pricewise.retailer.dto.RetailerFetchResponse;
import com.pricewise.retailer.entity.ProductListing;
import com.pricewise.retailer.entity.Retailer;
import com.pricewise.retailer.repository.ProductListingRepository;
import com.pricewise.retailer.repository.RetailerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class RetailerIntegrationService {

    private final List<RetailerAdapter> adapters;
    private final RetailerRepository retailerRepository;
    private final ProductListingRepository listingRepository;
    private final PriceEventPublisher eventPublisher;

    @Transactional(readOnly = true)
    public List<RetailerDto> getRetailers(String category) {
        List<Retailer> retailers = (category == null || category.isBlank())
                ? retailerRepository.findAll()
                : retailerRepository.findBySupportedCategoryOrSupportedCategoryOrderByIdAsc(category.toUpperCase(), "BOTH");
        return retailers.stream().map(this::toRetailerDto).toList();
    }

    @Cacheable(value = "retailer-listings", key = "#productId")
    @Transactional(readOnly = true)
    public RetailerFetchResponse fetchNormalizedListings(Long productId) {
        List<ProductListingDto> collected = new ArrayList<>();
        List<String> unavailable = new ArrayList<>();

        for (RetailerAdapter adapter : adapters) {
            try {
                if (!adapter.isAvailable()) {
                    unavailable.add(adapter.getDisplayName());
                    continue;
                }
                List<ProductListingDto> items = adapter.fetchListingsForProduct(productId);
                if (items != null) {
                    collected.addAll(items);
                }
            } catch (Exception ex) {
                log.warn("Adapter {} failed gracefully for product {}: {}",
                        adapter.getRetailerCode(), productId, ex.getMessage());
                unavailable.add(adapter.getDisplayName());
            }
        }

        collected.sort(Comparator.comparing(ProductListingDto::getFinalPrice));
        return RetailerFetchResponse.builder()
                .productId(productId)
                .listings(collected)
                .unavailableRetailers(unavailable)
                .build();
    }

    @Cacheable(value = "listing-summary", key = "'ALL'")
    @Transactional(readOnly = true)
    public Map<String, ListingSummaryDto> getListingSummaries() {
        List<ProductListing> all = listingRepository.findAll();
        Map<Long, List<ProductListing>> grouped = new HashMap<>();
        for (ProductListing l : all) {
            if (Boolean.TRUE.equals(l.getInStock())) {
                grouped.computeIfAbsent(l.getProductId(), k -> new ArrayList<>()).add(l);
            }
        }

        Map<String, ListingSummaryDto> summaryMap = new HashMap<>();
        for (Map.Entry<Long, List<ProductListing>> entry : grouped.entrySet()) {
            List<ProductListing> list = entry.getValue();
            ProductListing cheapest = list.stream()
                    .min(Comparator.comparing(l -> l.getPrice().add(
                            l.getDeliveryCharge() != null ? l.getDeliveryCharge() : BigDecimal.ZERO)))
                    .orElse(list.get(0));

            BigDecimal maxDisc = list.stream()
                    .map(l -> l.getDiscountPercentage() != null ? l.getDiscountPercentage() : BigDecimal.ZERO)
                    .max(BigDecimal::compareTo)
                    .orElse(BigDecimal.ZERO);

            List<String> retailerCodes = new ArrayList<>(list.stream()
                    .map(l -> l.getRetailer().getCode())
                    .distinct()
                    .toList());

            summaryMap.put(String.valueOf(entry.getKey()), ListingSummaryDto.builder()
                    .productId(entry.getKey())
                    .lowestPrice(cheapest.getPrice().add(
                            cheapest.getDeliveryCharge() != null ? cheapest.getDeliveryCharge() : BigDecimal.ZERO))
                    .originalPrice(cheapest.getOriginalPrice())
                    .maxDiscountPercentage(maxDisc)
                    .retailerCount(list.size())
                    .lowestRetailerName(cheapest.getRetailer().getRetailerName())
                    .retailerCodes(retailerCodes)
                    .isMockData(true)
                    .build());
        }
        return summaryMap;
    }

    @Transactional(readOnly = true)
    public List<ProductListingDto> getAllListingsForAdmin() {
        return listingRepository.findAll().stream()
                .map(l -> ProductListingDto.builder()
                        .id(l.getId())
                        .productId(l.getProductId())
                        .productSku(l.getProductSku())
                        .retailerId(l.getRetailer().getId())
                        .retailerCode(l.getRetailer().getCode())
                        .retailerName(l.getRetailer().getRetailerName())
                        .retailerProductId(l.getRetailerProductId())
                        .matchedBrand(l.getMatchedBrand())
                        .matchedModel(l.getMatchedModel())
                        .size(l.getSize())
                        .colour(l.getColour())
                        .variant(l.getVariant())
                        .price(l.getPrice())
                        .originalPrice(l.getOriginalPrice())
                        .discountPercentage(l.getDiscountPercentage())
                        .rating(l.getRating())
                        .reviewCount(l.getReviewCount())
                        .deliveryCharge(l.getDeliveryCharge())
                        .finalPrice(l.getPrice().add(l.getDeliveryCharge() != null ? l.getDeliveryCharge() : BigDecimal.ZERO))
                        .estimatedDelivery(l.getEstimatedDelivery())
                        .returnPolicy(l.getReturnPolicy())
                        .inStock(l.getInStock())
                        .purchaseUrl(l.getPurchaseUrl())
                        .isMockData(l.getIsMockData())
                        .lastUpdated(l.getLastUpdated())
                        .build())
                .toList();
    }

    @Caching(evict = {
            @CacheEvict(value = "retailer-listings", key = "#result.productId"),
            @CacheEvict(value = "listing-summary", allEntries = true)
    })
    @Transactional
    public ProductListingDto updateListingPrice(Long listingId, BigDecimal newPrice, String productName) {
        if (newPrice == null || newPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("New price must be greater than zero");
        }
        ProductListing listing = listingRepository.findById(listingId)
                .orElseThrow(() -> new ResourceNotFoundException("Listing not found: " + listingId));

        BigDecimal previousPrice = listing.getPrice();
        listing.setPrice(newPrice);

        if (listing.getOriginalPrice() != null && listing.getOriginalPrice().compareTo(newPrice) > 0) {
            BigDecimal discount = listing.getOriginalPrice().subtract(newPrice)
                    .multiply(BigDecimal.valueOf(100))
                    .divide(listing.getOriginalPrice(), 2, RoundingMode.HALF_UP);
            listing.setDiscountPercentage(discount);
        } else {
            listing.setDiscountPercentage(BigDecimal.ZERO);
        }

        ProductListing saved = listingRepository.save(listing);

        eventPublisher.publishPriceUpdated(
                saved.getProductId(),
                saved.getProductSku(),
                productName != null ? productName : saved.getMatchedBrand() + " " + saved.getMatchedModel(),
                saved.getId(),
                saved.getRetailer().getCode(),
                saved.getRetailer().getRetailerName(),
                previousPrice,
                newPrice,
                saved.getOriginalPrice(),
                saved.getDeliveryCharge()
        );

        return ProductListingDto.builder()
                .id(saved.getId())
                .productId(saved.getProductId())
                .productSku(saved.getProductSku())
                .retailerCode(saved.getRetailer().getCode())
                .retailerName(saved.getRetailer().getRetailerName())
                .price(saved.getPrice())
                .originalPrice(saved.getOriginalPrice())
                .discountPercentage(saved.getDiscountPercentage())
                .deliveryCharge(saved.getDeliveryCharge())
                .finalPrice(saved.getPrice().add(saved.getDeliveryCharge() != null ? saved.getDeliveryCharge() : BigDecimal.ZERO))
                .inStock(saved.getInStock())
                .isMockData(saved.getIsMockData())
                .lastUpdated(saved.getLastUpdated())
                .build();
    }

    @Caching(evict = {
            @CacheEvict(value = "retailer-listings", allEntries = true),
            @CacheEvict(value = "listing-summary", allEntries = true)
    })
    @Transactional
    public RetailerDto updateRetailerStatus(Long retailerId, String status) {
        Retailer retailer = retailerRepository.findById(retailerId)
                .orElseThrow(() -> new ResourceNotFoundException("Retailer not found"));
        retailer.setIntegrationStatus(status.toUpperCase());
        return toRetailerDto(retailerRepository.save(retailer));
    }

    private RetailerDto toRetailerDto(Retailer r) {
        return RetailerDto.builder()
                .id(r.getId())
                .code(r.getCode())
                .retailerName(r.getRetailerName())
                .websiteUrl(r.getWebsiteUrl())
                .logoText(r.getLogoText())
                .supportedCategory(r.getSupportedCategory())
                .integrationStatus(r.getIntegrationStatus())
                .dataSourceLabel(r.getDataSourceLabel())
                .avgLatencyMs(r.getAvgLatencyMs())
                .lastSyncedAt(r.getLastSyncedAt())
                .build();
    }
}
