package com.pricewise.retailer.adapter.impl;

import com.pricewise.retailer.adapter.AbstractRetailerAdapter;
import com.pricewise.retailer.repository.ProductListingRepository;
import com.pricewise.retailer.repository.RetailerRepository;
import org.springframework.stereotype.Component;

@Component
public class RelianceDigitalAdapter extends AbstractRetailerAdapter {
    public RelianceDigitalAdapter(ProductListingRepository listingRepository, RetailerRepository retailerRepository) {
        super(listingRepository, retailerRepository);
    }

    @Override
    public String getRetailerCode() {
        return "RELIANCE_DIGITAL";
    }

    @Override
    public String getDisplayName() {
        return "Reliance Digital";
    }
}
