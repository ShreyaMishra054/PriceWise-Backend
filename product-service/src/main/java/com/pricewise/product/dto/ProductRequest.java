package com.pricewise.product.dto;

import com.pricewise.common.enums.MainCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
public class ProductRequest {
    @NotBlank(message = "SKU is required")
    private String sku;

    @NotBlank(message = "Product name is required")
    private String name;

    @NotBlank(message = "Brand is required")
    private String brand;

    @NotNull(message = "Category ID is required")
    private Long categoryId;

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
    private Boolean active = true;
}
