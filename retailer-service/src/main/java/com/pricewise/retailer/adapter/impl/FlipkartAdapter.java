package com.pricewise.retailer.adapter.impl;

import com.pricewise.retailer.adapter.AbstractRetailerAdapter;
import com.pricewise.retailer.repository.ProductListingRepository;
import com.pricewise.retailer.repository.RetailerRepository;
import org.springframework.stereotype.Component;

@Component
public class FlipkartAdapter extends AbstractRetailerAdapter {
    public FlipkartAdapter(ProductListingRepository listingRepository, RetailerRepository retailerRepository) {
        super(listingRepository, retailerRepository);
    }

    @Override
    public String getRetailerCode() {
        return "FLIPKART";
    }

    @Override
    public String getDisplayName() {
        return "Flipkart";
    }
}
