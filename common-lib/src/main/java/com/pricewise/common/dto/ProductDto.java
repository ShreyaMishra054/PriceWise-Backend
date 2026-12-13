package com.pricewise.common.dto;

import com.pricewise.common.enums.MainCategory;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductDto implements Serializable {
    private Long id;
    private String sku;
    private String name;
    private String brand;
    private Long categoryId;
    private String categoryName;
    private String categorySlug;
    private MainCategory mainCategory;
    private String modelNumber;
    private String variantGroup;
    private String description;
    private String imageUrl;
    private List<String> galleryUrls;
    private Map<String, String> specifications;
    private List<String> availableSizes;
    private List<String> availableColours;
    private String materialInfo;
    private BigDecimal averageRating;
    private Integer reviewCount;
    private Boolean active;
    private Instant createdAt;
}
