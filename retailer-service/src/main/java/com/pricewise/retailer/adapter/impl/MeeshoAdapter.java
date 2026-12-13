package com.pricewise.retailer.adapter.impl;

import com.pricewise.retailer.adapter.AbstractRetailerAdapter;
import com.pricewise.retailer.repository.ProductListingRepository;
import com.pricewise.retailer.repository.RetailerRepository;
import org.springframework.stereotype.Component;

@Component
public class MeeshoAdapter extends AbstractRetailerAdapter {
    public MeeshoAdapter(ProductListingRepository listingRepository, RetailerRepository retailerRepository) {
        super(listingRepository, retailerRepository);
    }

    @Override
    public String getRetailerCode() {
        return "MEESHO";
    }

    @Override
    public String getDisplayName() {
        return "Meesho";
    }
}
