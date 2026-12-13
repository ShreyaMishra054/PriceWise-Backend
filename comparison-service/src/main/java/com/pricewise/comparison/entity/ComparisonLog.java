package com.pricewise.comparison.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "comparison_logs")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ComparisonLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "product_id", nullable = false)
    private Long productId;

    @Column(name = "product_sku", length = 80)
    private String productSku;

    @Column(name = "lowest_listing_id")
    private Long lowestListingId;

    @Column(name = "lowest_retailer_name", length = 120)
    private String lowestRetailerName;

    @Column(name = "lowest_final_price", precision = 12, scale = 2)
    private BigDecimal lowestFinalPrice;

    @Column(name = "highest_final_price", precision = 12, scale = 2)
    private BigDecimal highestFinalPrice;

    @Column(name = "savings_amount", precision = 12, scale = 2)
    private BigDecimal savingsAmount;

    @Column(name = "listings_count")
    private Integer listingsCount;

    @Column(name = "unavailable_retailers", columnDefinition = "JSON")
    private String unavailableRetailers;

    @CreationTimestamp
    @Column(name = "compared_at", updatable = false)
    private Instant comparedAt;
}
