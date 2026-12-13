package com.pricewise.retailer.adapter.impl;

import com.pricewise.retailer.adapter.AbstractRetailerAdapter;
import com.pricewise.retailer.repository.ProductListingRepository;
import com.pricewise.retailer.repository.RetailerRepository;
import org.springframework.stereotype.Component;

@Component
public class ShoppersStopAdapter extends AbstractRetailerAdapter {
    public ShoppersStopAdapter(ProductListingRepository listingRepository, RetailerRepository retailerRepository) {
        super(listingRepository, retailerRepository);
    }

    @Override
    public String getRetailerCode() {
        return "SHOPPERS_STOP";
    }

    @Override
    public String getDisplayName() {
        return "Shoppers Stop";
    }
}
