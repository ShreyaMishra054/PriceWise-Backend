package com.pricewise.retailer.adapter.impl;

import com.pricewise.retailer.adapter.AbstractRetailerAdapter;
import com.pricewise.retailer.repository.ProductListingRepository;
import com.pricewise.retailer.repository.RetailerRepository;
import org.springframework.stereotype.Component;

@Component
public class AmazonFashionAdapter extends AbstractRetailerAdapter {
    public AmazonFashionAdapter(ProductListingRepository listingRepository, RetailerRepository retailerRepository) {
        super(listingRepository, retailerRepository);
    }

    @Override
    public String getRetailerCode() {
        return "AMAZON_FASHION";
    }

    @Override
    public String getDisplayName() {
        return "Amazon Fashion";
    }
}
