package com.pricewise.product.service;

import com.pricewise.common.dto.CategoryDto;
import com.pricewise.common.dto.ProductDto;
import com.pricewise.common.enums.MainCategory;
import com.pricewise.common.exception.BadRequestException;
import com.pricewise.common.exception.ResourceNotFoundException;
import com.pricewise.product.dto.CategoryRequest;
import com.pricewise.product.dto.ProductRequest;
import com.pricewise.product.entity.Category;
import com.pricewise.product.entity.Product;
import com.pricewise.product.repository.CategoryRepository;
import com.pricewise.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

@Service
@RequiredArgsConstructor
public class ProductCatalogService {

    private static final Set<String> BAG_KEYWORDS = Set.of(
            "bag", "bags", "backpack", "backpacks", "tote", "totes", "handbag", "handbags"
    );

    private static final Set<String> ACCESSORY_MODIFIERS = Set.of(
            "bag", "bags", "backpack", "backpacks", "tote", "totes", "handbag", "handbags",
            "sleeve", "sleeves", "case", "cases", "cover", "covers", "stand", "stands",
            "hub", "hubs", "charger", "chargers", "cable", "cables", "accessory", "accessories"
    );

    private static final Map<String, Set<String>> CATEGORY_SLUG_HINTS = Map.ofEntries(
            Map.entry("laptop", Set.of("laptops")),
            Map.entry("laptops", Set.of("laptops")),
            Map.entry("notebook", Set.of("laptops")),
            Map.entry("notebooks", Set.of("laptops")),
            Map.entry("macbook", Set.of("laptops")),
            Map.entry("thinkpad", Set.of("laptops")),
            Map.entry("vivobook", Set.of("laptops")),
            Map.entry("zenbook", Set.of("laptops")),
            Map.entry("inspiron", Set.of("laptops")),
            Map.entry("xps", Set.of("laptops")),
            Map.entry("pavilion", Set.of("laptops")),
            Map.entry("victus", Set.of("laptops")),
            Map.entry("ideapad", Set.of("laptops")),
            Map.entry("tablet", Set.of("tablets")),
            Map.entry("tablets", Set.of("tablets")),
            Map.entry("ipad", Set.of("tablets")),
            Map.entry("smartphone", Set.of("smartphones")),
            Map.entry("smartphones", Set.of("smartphones")),
            Map.entry("phone", Set.of("smartphones")),
            Map.entry("phones", Set.of("smartphones")),
            Map.entry("iphone", Set.of("smartphones")),
            Map.entry("smartwatch", Set.of("smartwatches")),
            Map.entry("smartwatches", Set.of("smartwatches")),
            Map.entry("watch", Set.of("watches", "smartwatches")),
            Map.entry("watches", Set.of("watches", "smartwatches")),
            Map.entry("headphone", Set.of("headphones")),
            Map.entry("headphones", Set.of("headphones")),
            Map.entry("earbud", Set.of("earbuds")),
            Map.entry("earbuds", Set.of("earbuds")),
            Map.entry("airpods", Set.of("earbuds")),
            Map.entry("monitor", Set.of("monitors")),
            Map.entry("monitors", Set.of("monitors")),
            Map.entry("keyboard", Set.of("keyboards")),
            Map.entry("keyboards", Set.of("keyboards")),
            Map.entry("mouse", Set.of("mouse")),
            Map.entry("mice", Set.of("mouse")),
            Map.entry("camera", Set.of("cameras")),
            Map.entry("cameras", Set.of("cameras")),
            Map.entry("hoodie", Set.of("hoodies")),
            Map.entry("hoodies", Set.of("hoodies")),
            Map.entry("tshirt", Set.of("t-shirts")),
            Map.entry("tshirts", Set.of("t-shirts")),
            Map.entry("t-shirt", Set.of("t-shirts")),
            Map.entry("t-shirts", Set.of("t-shirts")),
            Map.entry("polo", Set.of("t-shirts")),
            Map.entry("shirt", Set.of("shirts")),
            Map.entry("shirts", Set.of("shirts")),
            Map.entry("jacket", Set.of("jackets")),
            Map.entry("jackets", Set.of("jackets")),
            Map.entry("blazer", Set.of("jackets")),
            Map.entry("bomber", Set.of("jackets")),
            Map.entry("jeans", Set.of("jeans")),
            Map.entry("denim", Set.of("jeans")),
            Map.entry("trouser", Set.of("trousers")),
            Map.entry("trousers", Set.of("trousers")),
            Map.entry("chino", Set.of("trousers")),
            Map.entry("chinos", Set.of("trousers")),
            Map.entry("dress", Set.of("dresses")),
            Map.entry("dresses", Set.of("dresses")),
            Map.entry("shoe", Set.of("shoes")),
            Map.entry("shoes", Set.of("shoes")),
            Map.entry("loafer", Set.of("shoes")),
            Map.entry("loafers", Set.of("shoes")),
            Map.entry("sneaker", Set.of("sneakers")),
            Map.entry("sneakers", Set.of("sneakers"))
    );

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    @Cacheable(value = "categories", key = "#mainCategory != null ? #mainCategory.name() : 'ALL'")
    @Transactional(readOnly = true)
    public List<CategoryDto> getCategories(MainCategory mainCategory) {
        List<Category> categories = mainCategory == null
                ? categoryRepository.findByActiveTrueOrderByDisplayOrderAsc()
                : categoryRepository.findByMainCategoryAndActiveTrueOrderByDisplayOrderAsc(mainCategory);
        return new java.util.ArrayList<>(categories.stream().map(this::toCategoryDto).toList());
    }

    @Cacheable(value = "product-search",
            key = "T(String).format('%s|%s|%s|%s|%s', #q, #mainCategory, #categorySlug, #brand, #minRating)")
    @Transactional(readOnly = true)
    public List<ProductDto> searchProducts(String q, MainCategory mainCategory, String categorySlug,
                                           String brand, BigDecimal minRating) {
        String cleanQ = (q != null && !q.isBlank()) ? q.trim() : null;
        String cleanSlug = (categorySlug != null && !categorySlug.isBlank()) ? categorySlug.trim() : null;
        String cleanBrand = (brand != null && !brand.isBlank()) ? brand.trim() : null;

        List<Product> baseMatches = productRepository.searchProducts(null, mainCategory, cleanSlug, cleanBrand, minRating);
        if (cleanQ == null) {
            return new java.util.ArrayList<>(baseMatches.stream().map(this::toProductDto).toList());
        }

        String[] rawTokens = cleanQ.toLowerCase().split("\\s+");
        List<String> tokens = Arrays.stream(rawTokens).filter(t -> !t.isBlank()).toList();
        boolean hasAccessoryModifier = tokens.stream().anyMatch(ACCESSORY_MODIFIERS::contains);

        Set<String> targetCategorySlugs = new HashSet<>();
        List<String> nonCategoryTokens = new ArrayList<>();

        if (hasAccessoryModifier) {
            boolean wantsBag = tokens.stream().anyMatch(BAG_KEYWORDS::contains);
            if (wantsBag) {
                targetCategorySlugs.add("accessories");
                targetCategorySlugs.add("computer-accessories");
            }
            nonCategoryTokens.addAll(tokens);
        } else {
            for (String token : tokens) {
                Set<String> hinted = CATEGORY_SLUG_HINTS.get(token);
                if (hinted != null) {
                    targetCategorySlugs.addAll(hinted);
                } else {
                    nonCategoryTokens.add(token);
                }
            }
        }

        return new java.util.ArrayList<>(baseMatches.stream()
                .filter(p -> matchesSearchCriteria(p, targetCategorySlugs, nonCategoryTokens))
                .map(this::toProductDto)
                .toList());
    }

    private boolean matchesSearchCriteria(Product p, Set<String> targetCategorySlugs, List<String> tokens) {
        String slug = p.getCategory() != null && p.getCategory().getSlug() != null
                ? p.getCategory().getSlug().toLowerCase()
                : "";

        if (!targetCategorySlugs.isEmpty() && !targetCategorySlugs.contains(slug)) {
            return false;
        }

        String haystack = buildSearchHaystack(p);
        for (String token : tokens) {
            if (BAG_KEYWORDS.contains(token)) {
                boolean isBagProduct = BAG_KEYWORDS.stream().anyMatch(haystack::contains);
                if (!isBagProduct) {
                    return false;
                }
            } else if (!haystack.contains(token)) {
                return false;
            }
        }
        return true;
    }

    private String buildSearchHaystack(Product p) {
        StringBuilder sb = new StringBuilder();
        if (p.getName() != null) sb.append(p.getName()).append(' ');
        if (p.getBrand() != null) sb.append(p.getBrand()).append(' ');
        if (p.getModelNumber() != null) sb.append(p.getModelNumber()).append(' ');
        if (p.getCategory() != null) {
            if (p.getCategory().getName() != null) sb.append(p.getCategory().getName()).append(' ');
            if (p.getCategory().getSlug() != null) sb.append(p.getCategory().getSlug()).append(' ');
        }
        if (p.getDescription() != null) sb.append(p.getDescription()).append(' ');
        if (p.getMaterialInfo() != null) sb.append(p.getMaterialInfo()).append(' ');
        if (p.getAvailableColours() != null) {
            p.getAvailableColours().forEach(c -> sb.append(c).append(' '));
        }
        if (p.getSpecifications() != null) {
            p.getSpecifications().values().forEach(v -> sb.append(v).append(' '));
        }
        return sb.toString().toLowerCase();
    }

    @Cacheable(value = "product-details", key = "#id")
    @Transactional(readOnly = true)
    public ProductDto getProductById(Long id) {
        Product product = productRepository.findById(id)
                .filter(p -> Boolean.TRUE.equals(p.getActive()))
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
        return toProductDto(product);
    }

    @Transactional(readOnly = true)
    public List<ProductDto> getRelatedProducts(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + productId));
        return productRepository.findByCategoryIdAndIdNotAndActiveTrue(product.getCategory().getId(), productId)
                .stream()
                .map(this::toProductDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<String> getAllBrands(MainCategory mainCategory) {
        return searchProducts(null, mainCategory, null, null, null)
                .stream()
                .map(ProductDto::getBrand)
                .distinct()
                .sorted()
                .toList();
    }

    @Caching(evict = {
            @CacheEvict(value = "product-search", allEntries = true),
            @CacheEvict(value = "product-details", allEntries = true)
    })
    @Transactional
    public ProductDto createProduct(ProductRequest request) {
        if (productRepository.findBySku(request.getSku().trim()).isPresent()) {
            throw new BadRequestException("Product SKU already exists: " + request.getSku());
        }
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        Product product = Product.builder()
                .sku(request.getSku().trim())
                .name(request.getName().trim())
                .brand(request.getBrand().trim())
                .category(category)
                .mainCategory(category.getMainCategory())
                .modelNumber(request.getModelNumber())
                .variantGroup(request.getVariantGroup())
                .description(request.getDescription())
                .imageUrl(request.getImageUrl())
                .galleryUrls(request.getGalleryUrls())
                .specifications(request.getSpecifications())
                .availableSizes(request.getAvailableSizes())
                .availableColours(request.getAvailableColours())
                .materialInfo(request.getMaterialInfo())
                .averageRating(request.getAverageRating() != null ? request.getAverageRating() : BigDecimal.valueOf(4.5))
                .reviewCount(request.getReviewCount() != null ? request.getReviewCount() : 0)
                .active(request.getActive() != null ? request.getActive() : true)
                .build();

        return toProductDto(productRepository.save(product));
    }

    @Caching(evict = {
            @CacheEvict(value = "product-search", allEntries = true),
            @CacheEvict(value = "product-details", key = "#id")
    })
    @Transactional
    public ProductDto updateProduct(Long id, ProductRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        product.setName(request.getName().trim());
        product.setBrand(request.getBrand().trim());
        product.setCategory(category);
        product.setMainCategory(category.getMainCategory());
        product.setModelNumber(request.getModelNumber());
        product.setVariantGroup(request.getVariantGroup());
        product.setDescription(request.getDescription());
        product.setImageUrl(request.getImageUrl());
        product.setGalleryUrls(request.getGalleryUrls());
        product.setSpecifications(request.getSpecifications());
        product.setAvailableSizes(request.getAvailableSizes());
        product.setAvailableColours(request.getAvailableColours());
        product.setMaterialInfo(request.getMaterialInfo());
        if (request.getActive() != null) product.setActive(request.getActive());

        return toProductDto(productRepository.save(product));
    }

    @Caching(evict = {
            @CacheEvict(value = "product-search", allEntries = true),
            @CacheEvict(value = "product-details", key = "#id")
    })
    @Transactional
    public void deactivateProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        product.setActive(false);
        productRepository.save(product);
    }

    @CacheEvict(value = "categories", allEntries = true)
    @Transactional
    public CategoryDto createCategory(CategoryRequest request) {
        if (categoryRepository.findBySlug(request.getSlug().trim()).isPresent()) {
            throw new BadRequestException("Category slug already exists: " + request.getSlug());
        }
        Category saved = categoryRepository.save(Category.builder()
                .name(request.getName().trim())
                .slug(request.getSlug().trim().toLowerCase())
                .mainCategory(request.getMainCategory())
                .description(request.getDescription())
                .icon(request.getIcon())
                .displayOrder(request.getDisplayOrder() != null ? request.getDisplayOrder() : 0)
                .active(request.getActive() != null ? request.getActive() : true)
                .build());
        return toCategoryDto(saved);
    }

    @CacheEvict(value = "categories", allEntries = true)
    @Transactional
    public CategoryDto updateCategory(Long id, CategoryRequest request) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
        category.setName(request.getName().trim());
        category.setMainCategory(request.getMainCategory());
        category.setDescription(request.getDescription());
        category.setIcon(request.getIcon());
        if (request.getDisplayOrder() != null) category.setDisplayOrder(request.getDisplayOrder());
        if (request.getActive() != null) category.setActive(request.getActive());
        return toCategoryDto(categoryRepository.save(category));
    }

    public CategoryDto toCategoryDto(Category c) {
        return CategoryDto.builder()
                .id(c.getId())
                .name(c.getName())
                .slug(c.getSlug())
                .mainCategory(c.getMainCategory())
                .description(c.getDescription())
                .icon(c.getIcon())
                .displayOrder(c.getDisplayOrder())
                .active(c.getActive())
                .build();
    }

    public ProductDto toProductDto(Product p) {
        return ProductDto.builder()
                .id(p.getId())
                .sku(p.getSku())
                .name(p.getName())
                .brand(p.getBrand())
                .categoryId(p.getCategory().getId())
                .categoryName(p.getCategory().getName())
                .categorySlug(p.getCategory().getSlug())
                .mainCategory(p.getMainCategory())
                .modelNumber(p.getModelNumber())
                .variantGroup(p.getVariantGroup())
                .description(p.getDescription())
                .imageUrl(p.getImageUrl())
                .galleryUrls(p.getGalleryUrls())
                .specifications(p.getSpecifications())
                .availableSizes(p.getAvailableSizes())
                .availableColours(p.getAvailableColours())
                .materialInfo(p.getMaterialInfo())
                .averageRating(p.getAverageRating())
                .reviewCount(p.getReviewCount())
                .active(p.getActive())
                .createdAt(p.getCreatedAt())
                .build();
    }
}
