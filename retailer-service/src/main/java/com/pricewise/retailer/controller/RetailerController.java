package com.pricewise.retailer.controller;

import com.pricewise.common.dto.ApiResponse;
import com.pricewise.common.dto.ProductListingDto;
import com.pricewise.common.dto.RetailerDto;
import com.pricewise.retailer.dto.ListingSummaryDto;
import com.pricewise.retailer.dto.RetailerFetchResponse;
import com.pricewise.retailer.service.RetailerIntegrationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class RetailerController {

    private final RetailerIntegrationService retailerService;

    @GetMapping("/api/retailers")
    public ResponseEntity<ApiResponse<List<RetailerDto>>> getRetailers(
            @RequestParam(required = false) String category) {
        return ResponseEntity.ok(ApiResponse.ok(retailerService.getRetailers(category)));
    }

    @GetMapping("/api/listings/product/{productId}")
    public ResponseEntity<ApiResponse<RetailerFetchResponse>> getProductListings(@PathVariable Long productId) {
        return ResponseEntity.ok(ApiResponse.ok(retailerService.fetchNormalizedListings(productId)));
    }

    @GetMapping("/api/listings/summary")
    public ResponseEntity<ApiResponse<Map<String, ListingSummaryDto>>> getSummary() {
        return ResponseEntity.ok(ApiResponse.ok(retailerService.getListingSummaries()));
    }

    @GetMapping("/api/admin/listings")
    public ResponseEntity<ApiResponse<List<ProductListingDto>>> getAdminListings() {
        return ResponseEntity.ok(ApiResponse.ok(retailerService.getAllListingsForAdmin()));
    }

    @PatchMapping("/api/admin/listings/{listingId}/price")
    public ResponseEntity<ApiResponse<ProductListingDto>> updateListingPrice(
            @PathVariable Long listingId,
            @RequestBody Map<String, Object> body) {
        BigDecimal newPrice = new BigDecimal(String.valueOf(body.get("newPrice")));
        String productName = body.get("productName") != null ? String.valueOf(body.get("productName")) : null;
        return ResponseEntity.ok(ApiResponse.ok(
                retailerService.updateListingPrice(listingId, newPrice, productName),
                "Listing price updated and Kafka event published"));
    }

    @PatchMapping("/api/admin/retailers/{id}/status")
    public ResponseEntity<ApiResponse<RetailerDto>> updateRetailerStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(ApiResponse.ok(
                retailerService.updateRetailerStatus(id, body.get("integrationStatus")),
                "Retailer status updated"));
    }
}
