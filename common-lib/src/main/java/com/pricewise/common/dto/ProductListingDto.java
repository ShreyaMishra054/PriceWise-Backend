package com.pricewise.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductListingDto implements Serializable {
    private Long id;
    private Long productId;
    private String productSku;
    private Long retailerId;
    private String retailerCode;
    private String retailerName;
    private String retailerLogoText;
    private String retailerProductId;
    private String matchedBrand;
    private String matchedModel;
    private String size;
    private String colour;
    private String variant;
    private BigDecimal price;
    private BigDecimal originalPrice;
    private BigDecimal discountPercentage;
    private BigDecimal rating;
    private Integer reviewCount;
    private BigDecimal deliveryCharge;
    private BigDecimal finalPrice;
    private String estimatedDelivery;
    private String returnPolicy;
    private Boolean inStock;
    private String purchaseUrl;
    private Boolean isMockData;
    private String dataSourceNote;
    private Boolean isLowestPrice;
    private BigDecimal dealScore;
    private Instant lastUpdated;
}
