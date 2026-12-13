package com.pricewise.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RetailerDto implements Serializable {
    private Long id;
    private String code;
    private String retailerName;
    private String websiteUrl;
    private String logoText;
    private String supportedCategory;
    private String integrationStatus;
    private String dataSourceLabel;
    private Integer avgLatencyMs;
    private Instant lastSyncedAt;
}
