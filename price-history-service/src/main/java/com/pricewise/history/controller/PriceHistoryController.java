package com.pricewise.history.controller;

import com.pricewise.common.dto.ApiResponse;
import com.pricewise.common.dto.PriceHistorySummaryDto;
import com.pricewise.common.events.ProductPriceUpdatedEvent;
import com.pricewise.history.entity.PriceHistoryEntry;
import com.pricewise.history.service.PriceHistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/price-history")
@RequiredArgsConstructor
public class PriceHistoryController {

    private final PriceHistoryService historyService;

    @GetMapping("/product/{productId}")
    public ResponseEntity<ApiResponse<PriceHistorySummaryDto>> getHistory(
            @PathVariable Long productId,
            @RequestParam(defaultValue = "30d") String range) {
        return ResponseEntity.ok(ApiResponse.ok(historyService.getHistory(productId, range)));
    }

    @PostMapping("/record")
    public ResponseEntity<ApiResponse<PriceHistoryEntry>> recordObservation(@RequestBody ProductPriceUpdatedEvent event) {
        return ResponseEntity.ok(ApiResponse.ok(historyService.recordFromEvent(event), "Price observation recorded"));
    }
}
