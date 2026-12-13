package com.pricewise.retailer.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@Entity
@Table(name = "retailers")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Retailer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String code;

    @Column(name = "retailer_name", nullable = false, length = 120)
    private String retailerName;

    @Column(name = "website_url", nullable = false, length = 255)
    private String websiteUrl;

    @Column(name = "logo_text", length = 50)
    private String logoText;

    @Column(name = "supported_category", nullable = false, length = 30)
    private String supportedCategory;

    @Column(name = "integration_status", nullable = false, length = 30)
    @Builder.Default
    private String integrationStatus = "ACTIVE_MOCK";

    @Column(name = "data_source_label", nullable = false, length = 120)
    @Builder.Default
    private String dataSourceLabel = "Sample / Mock Retailer Feed";

    @Column(name = "avg_latency_ms")
    private Integer avgLatencyMs;

    @UpdateTimestamp
    @Column(name = "last_synced_at")
    private Instant lastSyncedAt;
}
