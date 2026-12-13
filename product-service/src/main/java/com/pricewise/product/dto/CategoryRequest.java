package com.pricewise.product.dto;

import com.pricewise.common.enums.MainCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CategoryRequest {
    @NotBlank(message = "Category name is required")
    private String name;

    @NotBlank(message = "Slug is required")
    private String slug;

    @NotNull(message = "Main category (FASHION or ELECTRONICS) is required")
    private MainCategory mainCategory;

    private String description;
    private String icon;
    private Integer displayOrder = 0;
    private Boolean active = true;
}
