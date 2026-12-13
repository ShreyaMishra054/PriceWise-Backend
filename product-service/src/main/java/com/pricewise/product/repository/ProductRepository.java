package com.pricewise.product.repository;

import com.pricewise.common.enums.MainCategory;
import com.pricewise.product.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    Optional<Product> findBySku(String sku);

    @Query("""
            SELECT p FROM Product p
            WHERE p.active = true
              AND (:mainCategory IS NULL OR p.mainCategory = :mainCategory)
              AND (:categorySlug IS NULL OR LOWER(p.category.slug) = LOWER(:categorySlug))
              AND (:brand IS NULL OR LOWER(p.brand) = LOWER(:brand))
              AND (:minRating IS NULL OR p.averageRating >= :minRating)
              AND (:q IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :q, '%'))
                   OR LOWER(p.brand) LIKE LOWER(CONCAT('%', :q, '%'))
                   OR LOWER(p.description) LIKE LOWER(CONCAT('%', :q, '%'))
                   OR LOWER(p.category.name) LIKE LOWER(CONCAT('%', :q, '%')))
            ORDER BY p.id ASC
            """)
    List<Product> searchProducts(
            @Param("q") String q,
            @Param("mainCategory") MainCategory mainCategory,
            @Param("categorySlug") String categorySlug,
            @Param("brand") String brand,
            @Param("minRating") BigDecimal minRating
    );

    List<Product> findByCategoryIdAndIdNotAndActiveTrue(Long categoryId, Long excludeId);
}
