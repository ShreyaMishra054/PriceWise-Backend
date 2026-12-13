package com.pricewise.product.controller;

import com.pricewise.common.dto.ApiResponse;
import com.pricewise.common.dto.CategoryDto;
import com.pricewise.common.dto.ProductDto;
import com.pricewise.common.enums.MainCategory;
import com.pricewise.product.dto.CategoryRequest;
import com.pricewise.product.dto.ProductRequest;
import com.pricewise.product.service.ProductCatalogService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequiredArgsConstructor
public class ProductController {

    private final ProductCatalogService catalogService;

    @GetMapping("/api/categories")
    public ResponseEntity<ApiResponse<List<CategoryDto>>> getCategories(
            @RequestParam(required = false) MainCategory mainCategory) {
        return ResponseEntity.ok(ApiResponse.ok(catalogService.getCategories(mainCategory)));
    }

    @GetMapping("/api/products")
    public ResponseEntity<ApiResponse<List<ProductDto>>> listProducts(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) MainCategory mainCategory,
            @RequestParam(required = false) String categorySlug,
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) BigDecimal minRating) {
        return ResponseEntity.ok(ApiResponse.ok(
                catalogService.searchProducts(q, mainCategory, categorySlug, brand, minRating)));
    }

    @GetMapping("/api/products/search")
    public ResponseEntity<ApiResponse<List<ProductDto>>> searchProducts(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) MainCategory mainCategory,
            @RequestParam(required = false) String categorySlug,
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) BigDecimal minRating) {
        return ResponseEntity.ok(ApiResponse.ok(
                catalogService.searchProducts(q, mainCategory, categorySlug, brand, minRating)));
    }

    @GetMapping("/api/products/brands")
    public ResponseEntity<ApiResponse<List<String>>> getBrands(
            @RequestParam(required = false) MainCategory mainCategory) {
        return ResponseEntity.ok(ApiResponse.ok(catalogService.getAllBrands(mainCategory)));
    }

    @GetMapping("/api/products/{id}")
    public ResponseEntity<ApiResponse<ProductDto>> getProduct(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(catalogService.getProductById(id)));
    }

    @GetMapping("/api/products/{id}/related")
    public ResponseEntity<ApiResponse<List<ProductDto>>> getRelatedProducts(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(catalogService.getRelatedProducts(id)));
    }

    @PostMapping("/api/admin/products")
    public ResponseEntity<ApiResponse<ProductDto>> createProduct(@Valid @RequestBody ProductRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(catalogService.createProduct(request), "Product created"));
    }

    @PutMapping("/api/admin/products/{id}")
    public ResponseEntity<ApiResponse<ProductDto>> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(catalogService.updateProduct(id, request), "Product updated"));
    }

    @DeleteMapping("/api/admin/products/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteProduct(@PathVariable Long id) {
        catalogService.deactivateProduct(id);
        return ResponseEntity.ok(ApiResponse.ok(null, "Product deactivated"));
    }

    @PostMapping("/api/admin/categories")
    public ResponseEntity<ApiResponse<CategoryDto>> createCategory(@Valid @RequestBody CategoryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(catalogService.createCategory(request), "Category created"));
    }

    @PutMapping("/api/admin/categories/{id}")
    public ResponseEntity<ApiResponse<CategoryDto>> updateCategory(
            @PathVariable Long id,
            @Valid @RequestBody CategoryRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(catalogService.updateCategory(id, request), "Category updated"));
    }
}
