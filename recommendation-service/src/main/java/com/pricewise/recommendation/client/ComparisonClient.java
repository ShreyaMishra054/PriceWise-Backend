package com.pricewise.recommendation.client;

import com.pricewise.common.dto.ApiResponse;
import com.pricewise.common.dto.ComparisonResultDto;
import com.pricewise.common.enums.MainCategory;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = "comparison-service", url = "${pricewise.services.comparison-url:}")
public interface ComparisonClient {
    @GetMapping("/api/comparisons/deals")
    ApiResponse<List<ComparisonResultDto>> getTopDeals(
            @RequestParam(value = "mainCategory", required = false) MainCategory mainCategory,
            @RequestParam(value = "limit", defaultValue = "20") int limit);

    @GetMapping("/api/comparisons/product/{productId}")
    ApiResponse<ComparisonResultDto> compareProduct(@PathVariable("productId") Long productId);
}
