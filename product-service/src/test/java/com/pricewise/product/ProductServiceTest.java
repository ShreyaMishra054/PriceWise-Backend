package com.pricewise.product;

import com.pricewise.common.dto.ProductDto;
import com.pricewise.common.enums.MainCategory;
import com.pricewise.product.dto.ProductRequest;
import com.pricewise.product.entity.Category;
import com.pricewise.product.entity.Product;
import com.pricewise.product.repository.CategoryRepository;
import com.pricewise.product.repository.ProductRepository;
import com.pricewise.product.service.ProductCatalogService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.CacheManager;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ProductServiceTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ProductCatalogService catalogService;

    @Autowired
    private CacheManager cacheManager;

    private Product savedHoodie;

    @BeforeEach
    void setup() {
        productRepository.deleteAll();
        categoryRepository.deleteAll();
        cacheManager.getCacheNames().forEach(name -> {
            var c = cacheManager.getCache(name);
            if (c != null) c.clear();
        });

        Category hoodies = categoryRepository.save(Category.builder()
                .name("Hoodies")
                .slug("hoodies")
                .mainCategory(MainCategory.FASHION)
                .displayOrder(1)
                .active(true)
                .build());

        Category phones = categoryRepository.save(Category.builder()
                .name("Smartphones")
                .slug("smartphones")
                .mainCategory(MainCategory.ELECTRONICS)
                .displayOrder(2)
                .active(true)
                .build());

        Category laptops = categoryRepository.save(Category.builder()
                .name("Laptops")
                .slug("laptops")
                .mainCategory(MainCategory.ELECTRONICS)
                .displayOrder(3)
                .active(true)
                .build());

        Category tablets = categoryRepository.save(Category.builder()
                .name("Tablets")
                .slug("tablets")
                .mainCategory(MainCategory.ELECTRONICS)
                .displayOrder(4)
                .active(true)
                .build());

        Category accessories = categoryRepository.save(Category.builder()
                .name("Accessories")
                .slug("accessories")
                .mainCategory(MainCategory.FASHION)
                .displayOrder(5)
                .active(true)
                .build());

        savedHoodie = productRepository.save(Product.builder()
                .sku("PW-TEST-HOOD-1")
                .name("Men's Black Hoodie")
                .brand("UrbanThread")
                .category(hoodies)
                .mainCategory(MainCategory.FASHION)
                .modelNumber("UT-HD-BLK")
                .description("400 GSM fleece hoodie")
                .specifications(Map.of("Brand", "UrbanThread", "Fabric", "Cotton Fleece"))
                .availableSizes(List.of("M", "L"))
                .availableColours(List.of("Jet Black"))
                .averageRating(BigDecimal.valueOf(4.6))
                .reviewCount(500)
                .active(true)
                .build());

        productRepository.save(Product.builder()
                .sku("PW-TEST-PHN-1")
                .name("Galaxy S25 Ultra")
                .brand("Samsung")
                .category(phones)
                .mainCategory(MainCategory.ELECTRONICS)
                .modelNumber("SM-S938B")
                .description("Flagship 5G smartphone")
                .specifications(Map.of("Brand", "Samsung", "RAM", "12 GB"))
                .averageRating(BigDecimal.valueOf(4.8))
                .reviewCount(900)
                .active(true)
                .build());

        productRepository.save(Product.builder()
                .sku("PW-TEST-LAP-1")
                .name("MacBook Air 13-inch M4")
                .brand("Apple")
                .category(laptops)
                .mainCategory(MainCategory.ELECTRONICS)
                .modelNumber("MBA-M4")
                .description("Apple M4 ultrabook")
                .specifications(Map.of("Brand", "Apple", "RAM", "16 GB"))
                .averageRating(BigDecimal.valueOf(4.9))
                .reviewCount(1200)
                .active(true)
                .build());

        productRepository.save(Product.builder()
                .sku("PW-TEST-LAP-2")
                .name("XPS 13 9340 OLED")
                .brand("Dell")
                .category(laptops)
                .mainCategory(MainCategory.ELECTRONICS)
                .modelNumber("DELL-XPS13")
                .description("Dell Core Ultra 7 ultrabook")
                .specifications(Map.of("Brand", "Dell", "RAM", "16 GB"))
                .averageRating(BigDecimal.valueOf(4.7))
                .reviewCount(650)
                .active(true)
                .build());

        productRepository.save(Product.builder()
                .sku("PW-TEST-TAB-1")
                .name("Galaxy Tab S10+")
                .brand("Samsung")
                .category(tablets)
                .mainCategory(MainCategory.ELECTRONICS)
                .modelNumber("SM-X820")
                .description("AMOLED tablet")
                .specifications(Map.of("Brand", "Samsung", "Storage", "256 GB"))
                .averageRating(BigDecimal.valueOf(4.8))
                .reviewCount(420)
                .active(true)
                .build());

        productRepository.save(Product.builder()
                .sku("PW-TEST-BAG-1")
                .name("Minimalist Everyday Laptop Backpack 22L")
                .brand("Tommy Hilfiger")
                .category(accessories)
                .mainCategory(MainCategory.FASHION)
                .modelNumber("TH-BPK-22L")
                .description("Water-repellent backpack with padded 16-inch laptop sleeve")
                .specifications(Map.of("Brand", "Tommy Hilfiger"))
                .averageRating(BigDecimal.valueOf(4.5))
                .reviewCount(300)
                .active(true)
                .build());
    }

    @Test
    void searchAndCategoryFilteringWorks() throws Exception {
        mockMvc.perform(get("/api/products/search")
                        .param("q", "Black Hoodie")
                        .param("mainCategory", "FASHION"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].name").value("Men's Black Hoodie"));

        mockMvc.perform(get("/api/products/search")
                        .param("mainCategory", "ELECTRONICS"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(4))
                .andExpect(jsonPath("$.data[0].brand").value("Samsung"));

        mockMvc.perform(get("/api/products/search")
                        .param("q", "UrbanThread Hoodie"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].name").value("Men's Black Hoodie"));
    }

    @Test
    void laptopSearchExcludesBagsAndLaptopBagReturnsOnlyBags() throws Exception {
        mockMvc.perform(get("/api/products/search").param("q", "Laptop"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(2))
                .andExpect(jsonPath("$.data[0].categorySlug").value("laptops"))
                .andExpect(jsonPath("$.data[1].categorySlug").value("laptops"));

        mockMvc.perform(get("/api/products/search").param("q", "Dell Laptop"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].brand").value("Dell"));

        mockMvc.perform(get("/api/products/search").param("q", "Apple Laptop"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].brand").value("Apple"));

        mockMvc.perform(get("/api/products/search").param("q", "Laptop Bag"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].categorySlug").value("accessories"));

        mockMvc.perform(get("/api/products/search").param("q", "Tablet"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].categorySlug").value("tablets"));
    }

    @Test
    void productDetailsAreCachedAndEvictedOnUpdate() {
        ProductDto firstFetch = catalogService.getProductById(savedHoodie.getId());
        assertThat(firstFetch.getName()).isEqualTo("Men's Black Hoodie");

        var cache = cacheManager.getCache("product-details");
        assertThat(cache).isNotNull();
        assertThat(cache.get(savedHoodie.getId())).isNotNull();

        ProductRequest updateReq = new ProductRequest();
        updateReq.setSku(savedHoodie.getSku());
        updateReq.setName("Men's Jet Black Fleece Hoodie");
        updateReq.setBrand("UrbanThread");
        updateReq.setCategoryId(savedHoodie.getCategory().getId());
        catalogService.updateProduct(savedHoodie.getId(), updateReq);

        ProductDto afterUpdate = catalogService.getProductById(savedHoodie.getId());
        assertThat(afterUpdate.getName()).isEqualTo("Men's Jet Black Fleece Hoodie");
    }

    @Test
    void adminValidationRejectsBlankFields() throws Exception {
        mockMvc.perform(post("/api/admin/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sku\":\"\",\"name\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_ERROR"));
    }
}
