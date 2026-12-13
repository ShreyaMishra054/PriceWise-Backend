package com.pricewise.history.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "price_history")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PriceHistoryEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "product_id", nullable = false)
    private Long productId;

    @Column(name = "product_listing_id", nullable = false)
    private Long productListingId;

    @Column(name = "retailer_code", nullable = false, length = 50)
    private String retailerCode;

    @Column(name = "retailer_name", nullable = false, length = 120)
    private String retailerName;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal price;

    @Column(name = "original_price", precision = 12, scale = 2)
    private BigDecimal originalPrice;

    @Column(name = "is_sample_data", nullable = false)
    @Builder.Default
    private Boolean isSampleData = true;

    @Column(name = "recorded_at", nullable = false)
    private Instant recordedAt;
}
