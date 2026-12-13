package com.pricewise.comparison.service;

import com.pricewise.common.dto.ProductDto;
import com.pricewise.common.dto.ProductListingDto;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class ProductMatchingEngine {

    /**
     * Strictly verifies that a retailer listing represents the same product as the canonical catalog item.
     * Evaluates brand, SKU/model identifier, and optional variant/size/colour attributes.
     */
    public boolean isExactProductMatch(ProductDto product, ProductListingDto listing,
                                       String requestedSize, String requestedColour) {
        if (product == null || listing == null) {
            return false;
        }
        if (listing.getMatchedBrand() == null || product.getBrand() == null
                || !listing.getMatchedBrand().trim().equalsIgnoreCase(product.getBrand().trim())) {
            return false;
        }

        boolean skuMatches = listing.getProductSku() != null && product.getSku() != null
                && listing.getProductSku().trim().equalsIgnoreCase(product.getSku().trim());
        boolean modelMatches = listing.getMatchedModel() != null && product.getModelNumber() != null
                && listing.getMatchedModel().trim().equalsIgnoreCase(product.getModelNumber().trim());

        if (!skuMatches && !modelMatches) {
            return false;
        }

        if (requestedSize != null && !requestedSize.isBlank() && listing.getSize() != null) {
            if (!listing.getSize().trim().equalsIgnoreCase(requestedSize.trim())) {
                return false;
            }
        }

        if (requestedColour != null && !requestedColour.isBlank() && listing.getColour() != null) {
            if (!listing.getColour().toLowerCase().contains(requestedColour.trim().toLowerCase())) {
                return false;
            }
        }

        return listing.getPrice() != null && listing.getPrice().compareTo(BigDecimal.ZERO) > 0;
    }

    public BigDecimal calculateFinalPrice(ProductListingDto listing) {
        BigDecimal delivery = listing.getDeliveryCharge() != null ? listing.getDeliveryCharge() : BigDecimal.ZERO;
        return listing.getPrice().add(delivery);
    }

    public BigDecimal calculateDealScore(ProductListingDto listing) {
        BigDecimal discount = listing.getDiscountPercentage() != null ? listing.getDiscountPercentage() : BigDecimal.ZERO;
        BigDecimal rating = listing.getRating() != null ? listing.getRating() : BigDecimal.valueOf(4.0);
        BigDecimal freeDeliveryBonus = (listing.getDeliveryCharge() == null
                || listing.getDeliveryCharge().compareTo(BigDecimal.ZERO) == 0)
                ? BigDecimal.valueOf(10) : BigDecimal.ZERO;

        return discount.multiply(BigDecimal.valueOf(0.6))
                .add(rating.multiply(BigDecimal.valueOf(8)))
                .add(freeDeliveryBonus)
                .setScale(2, RoundingMode.HALF_UP);
    }
}
