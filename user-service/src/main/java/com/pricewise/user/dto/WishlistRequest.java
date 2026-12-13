package com.pricewise.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class WishlistRequest {
    @NotNull(message = "Product ID is required")
    private Long productId;

    @NotBlank(message = "Product name is required")
    private String productName;

    private String brand;
    private String imageUrl;
    private BigDecimal trackedPrice;
    private BigDecimal currentLowestPrice;
}
