package com.pricewise.recommendation.client;

import com.pricewise.common.dto.ApiResponse;
import com.pricewise.common.dto.ProductDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(name = "product-service", url = "${pricewise.services.product-url:}")
public interface ProductCatalogClient {
    @GetMapping("/api/products/{id}")
    ApiResponse<ProductDto> getProduct(@PathVariable("id") Long id);

    @GetMapping("/api/products/{id}/related")
    ApiResponse<List<ProductDto>> getRelatedProducts(@PathVariable("id") Long id);
}
