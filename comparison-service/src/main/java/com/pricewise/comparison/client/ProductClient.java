package com.pricewise.comparison.client;

import com.pricewise.common.dto.ApiResponse;
import com.pricewise.common.dto.ProductDto;
import com.pricewise.common.enums.MainCategory;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = "product-service", url = "${pricewise.services.product-url:}")
public interface ProductClient {
    @GetMapping("/api/products/{id}")
    ApiResponse<ProductDto> getProduct(@PathVariable("id") Long id);

    @GetMapping("/api/products")
    ApiResponse<List<ProductDto>> listProducts(@RequestParam(value = "mainCategory", required = false) MainCategory mainCategory);
}
