package com.pricewise.retailer.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "product_listings")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductListing {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "product_id", nullable = false)
    private Long productId;

    @Column(name = "product_sku", nullable = false, length = 80)
    private String productSku;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "retailer_id", nullable = false)
    private Retailer retailer;

    @Column(name = "retailer_product_id", nullable = false, length = 120)
    private String retailerProductId;

    @Column(name = "matched_brand", nullable = false, length = 120)
    private String matchedBrand;

    @Column(name = "matched_model", length = 120)
    private String matchedModel;

    @Column(length = 40)
    private String size;

    @Column(length = 60)
    private String colour;

    @Column(length = 100)
    private String variant;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal price;

    @Column(name = "original_price", precision = 12, scale = 2)
    private BigDecimal originalPrice;

    @Column(name = "discount_percentage", precision = 5, scale = 2)
    private BigDecimal discountPercentage;

    @Column(precision = 3, scale = 2)
    private BigDecimal rating;

    @Column(name = "review_count")
    private Integer reviewCount;

    @Column(name = "delivery_charge", precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal deliveryCharge = BigDecimal.ZERO;

    @Column(name = "estimated_delivery", length = 80)
    private String estimatedDelivery;

    @Column(name = "return_policy", length = 160)
    private String returnPolicy;

    @Column(name = "in_stock", nullable = false)
    @Builder.Default
    private Boolean inStock = true;

    @Column(name = "purchase_url", nullable = false, length = 512)
    private String purchaseUrl;

    @Column(name = "is_mock_data", nullable = false)
    @Builder.Default
    private Boolean isMockData = true;

    @UpdateTimestamp
    @Column(name = "last_updated")
    private Instant lastUpdated;
}
