package com.pricewise.product.repository;

import com.pricewise.common.enums.MainCategory;
import com.pricewise.product.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    List<Category> findByActiveTrueOrderByDisplayOrderAsc();
    List<Category> findByMainCategoryAndActiveTrueOrderByDisplayOrderAsc(MainCategory mainCategory);
    Optional<Category> findBySlug(String slug);
}
