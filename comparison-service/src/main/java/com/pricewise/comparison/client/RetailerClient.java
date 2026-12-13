package com.pricewise.comparison.client;

import com.pricewise.common.dto.ApiResponse;
import com.pricewise.common.dto.ProductListingDto;
import lombok.Data;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(name = "retailer-service", url = "${pricewise.services.retailer-url:}")
public interface RetailerClient {

    @GetMapping("/api/listings/product/{productId}")
    ApiResponse<RetailerListingsPayload> getListingsForProduct(@PathVariable("productId") Long productId);

    @Data
    class RetailerListingsPayload {
        private Long productId;
        private List<ProductListingDto> listings;
        private List<String> unavailableRetailers;
    }
}
