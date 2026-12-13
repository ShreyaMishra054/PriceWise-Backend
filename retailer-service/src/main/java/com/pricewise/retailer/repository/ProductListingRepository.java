package com.pricewise.retailer.repository;

import com.pricewise.retailer.entity.ProductListing;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductListingRepository extends JpaRepository<ProductListing, Long> {
    List<ProductListing> findByProductIdOrderByPriceAsc(Long productId);
    List<ProductListing> findByProductIdAndRetailerCode(Long productId, String retailerCode);
}
