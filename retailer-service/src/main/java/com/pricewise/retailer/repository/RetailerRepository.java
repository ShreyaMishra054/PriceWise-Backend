package com.pricewise.retailer.repository;

import com.pricewise.retailer.entity.Retailer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RetailerRepository extends JpaRepository<Retailer, Long> {
    Optional<Retailer> findByCode(String code);
    List<Retailer> findBySupportedCategoryOrSupportedCategoryOrderByIdAsc(String category, String both);
}
