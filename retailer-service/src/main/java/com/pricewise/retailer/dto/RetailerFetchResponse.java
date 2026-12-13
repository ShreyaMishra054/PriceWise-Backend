package com.pricewise.retailer.dto;

import com.pricewise.common.dto.ProductListingDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RetailerFetchResponse implements Serializable {
    private Long productId;
    private List<ProductListingDto> listings;
    private List<String> unavailableRetailers;
}
