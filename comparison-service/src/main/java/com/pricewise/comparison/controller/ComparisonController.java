package com.pricewise.comparison.controller;

import com.pricewise.common.dto.ApiResponse;
import com.pricewise.common.dto.ComparisonResultDto;
import com.pricewise.common.enums.MainCategory;
import com.pricewise.comparison.service.PriceComparisonService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/comparisons")
@RequiredArgsConstructor
public class ComparisonController {

    private final PriceComparisonService comparisonService;

    @GetMapping("/product/{productId}")
    public ResponseEntity<ApiResponse<ComparisonResultDto>> compareProduct(
            @PathVariable Long productId,
            @RequestParam(required = false) String size,
            @RequestParam(required = false) String colour) {
        return ResponseEntity.ok(ApiResponse.ok(comparisonService.compareProduct(productId, size, colour)));
    }

    @GetMapping("/deals")
    public ResponseEntity<ApiResponse<List<ComparisonResultDto>>> getDeals(
            @RequestParam(required = false) MainCategory mainCategory,
            @RequestParam(defaultValue = "12") int limit) {
        return ResponseEntity.ok(ApiResponse.ok(comparisonService.getTopDeals(mainCategory, limit)));
    }
}
