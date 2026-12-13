package com.pricewise.notification.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class PriceAlertRequest {
    @NotNull(message = "Product ID is required")
    private Long productId;

    @NotBlank(message = "Product name is required")
    private String productName;

    @NotNull(message = "Target price is required")
    @DecimalMin(value = "1.0", message = "Target price must be at least 1.0")
    private BigDecimal targetPrice;

    private BigDecimal currentPrice;
}
