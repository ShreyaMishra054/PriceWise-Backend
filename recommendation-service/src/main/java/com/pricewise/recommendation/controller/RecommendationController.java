package com.pricewise.recommendation.controller;

import com.pricewise.common.dto.ApiResponse;
import com.pricewise.common.enums.MainCategory;
import com.pricewise.recommendation.dto.RecommendedDealDto;
import com.pricewise.recommendation.service.RecommendationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recommendations")
@RequiredArgsConstructor
public class RecommendationController {

    private final RecommendationService recommendationService;

    @GetMapping("/best-deals")
    public ResponseEntity<ApiResponse<List<RecommendedDealDto>>> getBestDeals(
            @RequestParam(required = false) MainCategory mainCategory,
            @RequestParam(defaultValue = "8") int limit) {
        return ResponseEntity.ok(ApiResponse.ok(recommendationService.getBestValueDeals(mainCategory, limit)));
    }

    @GetMapping("/product/{productId}")
    public ResponseEntity<ApiResponse<List<RecommendedDealDto>>> getForProduct(@PathVariable Long productId) {
        return ResponseEntity.ok(ApiResponse.ok(recommendationService.getRecommendationsForProduct(productId)));
    }
}
