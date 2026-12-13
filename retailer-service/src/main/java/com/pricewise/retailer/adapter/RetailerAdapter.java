package com.pricewise.retailer.adapter;

import com.pricewise.common.dto.ProductListingDto;

import java.util.List;

public interface RetailerAdapter {
    String getRetailerCode();
    String getDisplayName();
    boolean isAvailable();
    List<ProductListingDto> fetchListingsForProduct(Long productId);
}
